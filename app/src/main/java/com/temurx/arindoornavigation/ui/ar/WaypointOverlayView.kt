package com.temurx.arindoornavigation.ui.ar

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.temurx.arindoornavigation.domain.alignment.BearingStateMachine
import kotlin.math.*

/**
 * AR Navigation Overlay View — world-anchored 2D rendering.
 *
 * This view does not compute any geometry from bearings/distances. Its input
 * is a list of already-projected 2D screen points for each waypoint, computed
 * by the ARNavigationActivity using ARCore's real view+projection matrices
 * applied to the building graph (through the FrameAlignment transform).
 * That means the path sits correctly on the floor from the camera's point of
 * view and responds to real head/body motion instead of being a hallucinated
 * 2D curve.
 *
 * Rendering is driven by a BearingStateMachine:
 *   ON_TRACK  → full magenta floor path + destination pin
 *   DRIFTING  → same path at 40 percent opacity + edge chevron
 *   OFF_AXIS  → hide path; show large 2D rotating arrow + "Turn left/right"
 *   WRONG_WAY → full-screen dim overlay + U-turn glyph + "Turn around"
 */
class WaypointOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    /**
     * A waypoint projected to screen space with explicit 3D-projected
     * left/right edge points, so the rendered path has correct perspective
     * foreshortening (wide near the camera, narrow at the horizon).
     *
     * [cx],[cy] — screen coords of the centerline point (for chevrons and pin)
     * [lx],[ly] — screen coords of the LEFT edge of a 3D ribbon of width
     *             `pathHalfWidthMeters`, perpendicular to the path tangent,
     *             projected through the real ARCore view+projection matrices
     * [rx],[ry] — same for the RIGHT edge
     * [distanceMeters] — planar distance from camera to the centerline point
     *                    (used for pin sizing and z-ordering only; not for
     *                    width — width comes from lx/rx)
     * [onScreen] — false if the 3D point was behind the camera (clip w <= 0).
     */
    data class ScreenWaypoint(
        val cx: Float,
        val cy: Float,
        val lx: Float,
        val ly: Float,
        val rx: Float,
        val ry: Float,
        val distanceMeters: Float,
        val onScreen: Boolean,
    )

    // ─── Navigation State ────────────────────────────────────────────────────
    private var projectedPath: List<ScreenWaypoint> = emptyList()
    private var state: BearingStateMachine.State = BearingStateMachine.State.ON_TRACK
    private var signedBearingDeg: Float = 0f
    private var instructionText: String = ""
    private var distanceToNext: Float = 0f
    private var totalDistanceRemaining: Float = 0f
    private var currentFloor: Int = 0
    private var destinationName: String = ""
    private var deviceYawDeg: Float = 0f
    private var wrongWayWarning: Boolean = false
    private var isActive: Boolean = false

    // ─── Animation ───────────────────────────────────────────────────────────
    private var animationPhase = 0f
    private val animationRunnable = object : Runnable {
        override fun run() {
            animationPhase = (animationPhase + 0.015f) % 1f
            invalidate()
            postDelayed(this, 16)
        }
    }

    // ─── Colors — Google Maps Live View blue for best floor contrast ────────
    private val pathCoreColor = Color.parseColor("#4285F4")   // Google blue
    private val pathEdgeColor = Color.parseColor("#8AB4F8")   // lighter blue border
    private val pathGlowColor = Color.argb(100, 66, 133, 244) // subtle blue glow
    private val pinFillColor = Color.parseColor("#EA4335")    // Google red for destination
    private val chevronColor = Color.argb(240, 255, 255, 255) // white chevrons
    private val warnColor = Color.parseColor("#FF5252")
    private val turnAccentColor = Color.parseColor("#FBBC04") // Google yellow for turns

    // ─── Paints ──────────────────────────────────────────────────────────────
    private val pathGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = pathGlowColor
        maskFilter = BlurMaskFilter(55f, BlurMaskFilter.Blur.NORMAL)
    }
    private val pathCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = pathCoreColor
    }
    private val pathEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
        strokeJoin = Paint.Join.ROUND
        color = pathEdgeColor
    }
    private val chevronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = chevronColor
    }
    private val pinShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(120, 255, 20, 147)
        maskFilter = BlurMaskFilter(40f, BlurMaskFilter.Blur.NORMAL)
    }
    private val pinFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = pinFillColor
    }
    private val pinRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.WHITE
    }
    private val pinIconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#CC000000")
    }
    private val titleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val subtitleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT
    }
    private val distanceTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = pathEdgeColor
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val minimapPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null) // BlurMaskFilter requires software layer
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(animationRunnable)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(animationRunnable)
    }

    // ─── Main Draw ───────────────────────────────────────────────────────────
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isActive) return

        val w = width.toFloat()
        val h = height.toFloat()

        when (state) {
            BearingStateMachine.State.ON_TRACK -> {
                drawFloorPathAndPin(canvas, w, h, alpha = 1.0f)
                drawInstructionCard(canvas, w, h)
            }
            BearingStateMachine.State.DRIFTING -> {
                drawFloorPathAndPin(canvas, w, h, alpha = 0.4f)
                drawEdgeChevron(canvas, w, h)
                drawInstructionCard(canvas, w, h)
            }
            BearingStateMachine.State.OFF_AXIS -> {
                drawTurnArrow(canvas, w, h)
                drawInstructionCard(canvas, w, h)
            }
            BearingStateMachine.State.WRONG_WAY -> {
                drawTurnAroundOverlay(canvas, w, h)
            }
        }

        drawMinimap(canvas, w, h)
        if (wrongWayWarning && state != BearingStateMachine.State.WRONG_WAY) {
            drawWrongWayToast(canvas, w, h)
        }
    }

    // ─── On-track / drifting path + pin ──────────────────────────────────────

    private fun drawFloorPathAndPin(canvas: Canvas, w: Float, h: Float, alpha: Float) {
        val onScreenPts = projectedPath.filter { it.onScreen }
        if (onScreenPts.size < 2) return

        val n = onScreenPts.size

        // Compute per-waypoint screen-space half-widths FIRST (needed for
        // arrow head sizing and chevron rendering).
        val halfWs = FloatArray(n)
        for (i in 0 until n) {
            val p = onScreenPts[i]
            val dx = p.rx - p.lx
            val dy = p.ry - p.ly
            halfWs[i] = 0.5f * sqrt(dx * dx + dy * dy)
        }

        // Build the filled polygon from 3D-projected edge points + arrow head
        val fillPath = Path().apply {
            moveTo(onScreenPts[0].lx, onScreenPts[0].ly)
            for (i in 1 until n) lineTo(onScreenPts[i].lx, onScreenPts[i].ly)
            // Arrow head: converge to a sharp point beyond the last waypoint
            val last = onScreenPts[n - 1]
            val secondLast = if (n >= 2) onScreenPts[n - 2] else last
            val arrowDx = last.cx - secondLast.cx
            val arrowDy = last.cy - secondLast.cy
            val arrowLen = sqrt(arrowDx * arrowDx + arrowDy * arrowDy).coerceAtLeast(1f)
            val tipX = last.cx + (arrowDx / arrowLen) * halfWs[n - 1] * 1.8f
            val tipY = last.cy + (arrowDy / arrowLen) * halfWs[n - 1] * 1.8f
            lineTo(tipX, tipY)
            for (i in n - 1 downTo 0) lineTo(onScreenPts[i].rx, onScreenPts[i].ry)
            close()
        }

        val aInt = (alpha * 200).toInt().coerceIn(0, 255)

        // Drop shadow for depth
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb((aInt * 0.3f).toInt(), 0, 0, 0)
            maskFilter = BlurMaskFilter(18f, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.save()
        canvas.translate(0f, 6f)
        canvas.drawPath(fillPath, shadowPaint)
        canvas.restore()

        pathGlowPaint.alpha = (aInt * 0.5f).toInt()
        pathCorePaint.alpha = aInt
        pathEdgePaint.alpha = aInt
        canvas.drawPath(fillPath, pathGlowPaint)
        canvas.drawPath(fillPath, pathCorePaint)
        canvas.drawPath(fillPath, pathEdgePaint)

        drawFlowingChevrons(canvas, onScreenPts, halfWs, alpha)
        drawTurnMarkers(canvas, onScreenPts, halfWs)

        // Destination pin at the farthest visible waypoint's centerline
        val last2 = onScreenPts.last()
        drawDestinationPin(canvas, last2.cx, last2.cy, w, h, alpha)
    }

    private fun drawFlowingChevrons(
        canvas: Canvas,
        pts: List<ScreenWaypoint>,
        halfWs: FloatArray,
        alphaMul: Float
    ) {
        if (pts.size < 2) return
        val segLens = FloatArray(pts.size - 1)
        var total = 0f
        for (i in 0 until pts.size - 1) {
            val dx = pts[i + 1].cx - pts[i].cx
            val dy = pts[i + 1].cy - pts[i].cy
            segLens[i] = sqrt(dx * dx + dy * dy)
            total += segLens[i]
        }
        if (total < 8f) return

        val chevronCount = 6
        for (k in 0 until chevronCount) {
            val raw = ((k.toFloat() / chevronCount) - animationPhase) % 1f
            val tGlobal = if (raw < 0f) raw + 1f else raw
            if (tGlobal < 0.04f || tGlobal > 0.94f) continue

            val targetLen = tGlobal * total
            var acc = 0f
            var segIdx = 0
            var segT = 0f
            for (j in segLens.indices) {
                if (acc + segLens[j] >= targetLen) {
                    segIdx = j
                    segT = (targetLen - acc) / segLens[j].coerceAtLeast(0.0001f)
                    break
                }
                acc += segLens[j]
            }

            val p0 = pts[segIdx]
            val p1 = pts[segIdx + 1]
            val cx = lerp(p0.cx, p1.cx, segT)
            val cy = lerp(p0.cy, p1.cy, segT)
            val dx = p1.cx - p0.cx
            val dy = p1.cy - p0.cy
            val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f

            val hw = lerp(halfWs[segIdx], halfWs[segIdx + 1], segT)
            val chevW = hw * 0.7f
            val chevH = hw * 0.55f

            val alpha = (255 * (1f - tGlobal).pow(0.55f) * alphaMul)
                .toInt().coerceIn(60, 255)
            chevronPaint.alpha = alpha

            canvas.save()
            canvas.rotate(angle, cx, cy)
            val path = Path().apply {
                moveTo(cx - chevW, cy + chevH * 0.5f)
                lineTo(cx, cy - chevH * 0.5f)
                lineTo(cx + chevW, cy + chevH * 0.5f)
                lineTo(cx + chevW * 0.6f, cy + chevH * 0.5f)
                lineTo(cx, cy - chevH * 0.1f)
                lineTo(cx - chevW * 0.6f, cy + chevH * 0.5f)
                close()
            }
            canvas.drawPath(path, chevronPaint)
            canvas.restore()
        }
    }

    private fun drawTurnMarkers(
        canvas: Canvas,
        pts: List<ScreenWaypoint>,
        halfWs: FloatArray
    ) {
        if (pts.size < 3) return
        val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = turnAccentColor
        }
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.WHITE
        }
        for (i in 1 until pts.size - 1) {
            val prev = pts[i - 1]; val cur = pts[i]; val nxt = pts[i + 1]
            val d1x = cur.cx - prev.cx; val d1y = cur.cy - prev.cy
            val d2x = nxt.cx - cur.cx; val d2y = nxt.cy - cur.cy
            val l1 = sqrt(d1x * d1x + d1y * d1y).coerceAtLeast(0.0001f)
            val l2 = sqrt(d2x * d2x + d2y * d2y).coerceAtLeast(0.0001f)
            val dot = (d1x * d2x + d1y * d2y) / (l1 * l2)
            if (dot > 0.95f) continue
            val r = halfWs[i] * 0.45f
            canvas.drawCircle(cur.cx, cur.cy, r, markerPaint)
            canvas.drawCircle(cur.cx, cur.cy, r, ringPaint)
        }
    }

    private fun drawDestinationPin(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, alphaMul: Float) {
        val pinR = w * 0.06f
        val pinCY = y - h * 0.07f

        val pulse = 0.5f + 0.5f * sin(animationPhase * 2 * PI.toFloat())
        val ringR = pinR * (1.25f + 0.25f * pulse)
        val ringAlpha = (180 * (1f - pulse * 0.6f) * alphaMul).toInt().coerceIn(40, 200)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.argb(ringAlpha, 255, 105, 180)
        }
        canvas.drawCircle(x, pinCY, ringR, ringPaint)

        pinShadowPaint.alpha = (120 * alphaMul).toInt().coerceIn(0, 255)
        canvas.drawCircle(x, pinCY + pinR * 0.1f, pinR * 1.15f, pinShadowPaint)

        pinFillPaint.color = pinFillColor
        pinFillPaint.alpha = (255 * alphaMul).toInt().coerceIn(0, 255)
        canvas.drawCircle(x, pinCY, pinR, pinFillPaint)

        pinRingPaint.alpha = (255 * alphaMul).toInt().coerceIn(0, 255)
        canvas.drawCircle(x, pinCY, pinR, pinRingPaint)

        pinIconPaint.alpha = (255 * alphaMul).toInt().coerceIn(0, 255)
        val iconH = pinR * 1.05f
        val iconW = pinR * 0.7f
        val tear = Path().apply {
            moveTo(x, pinCY - iconH * 0.5f)
            cubicTo(
                x + iconW, pinCY - iconH * 0.5f,
                x + iconW * 0.85f, pinCY + iconH * 0.15f,
                x, pinCY + iconH * 0.45f
            )
            cubicTo(
                x - iconW * 0.85f, pinCY + iconH * 0.15f,
                x - iconW, pinCY - iconH * 0.5f,
                x, pinCY - iconH * 0.5f
            )
            close()
        }
        canvas.drawPath(tear, pinIconPaint)
        pinFillPaint.color = pinFillColor
        canvas.drawCircle(x, pinCY - iconH * 0.08f, iconW * 0.28f, pinFillPaint)
    }

    // ─── DRIFTING: edge chevron indicator ────────────────────────────────────

    /**
     * When the target is off to the side (25-60 degrees), draw a pulsing
     * chevron at the edge of the screen pointing toward it. Follows Baudisch
     * Halo (CHI 2003): simpler than Wedge for a single active target.
     */
    private fun drawEdgeChevron(canvas: Canvas, w: Float, h: Float) {
        val cx = w / 2f
        val cy = h / 2f
        // Inset rectangle 48dp in — the chevron rides on this rectangle's edge
        val inset = dp(48f)
        val left = inset
        val right = w - inset
        val top = inset * 2
        val bottom = h - inset * 4 // leave room for bottom HUD

        // Direction vector from screen center to the target — the signed
        // bearing (in the building frame) tells us clockwise degrees from
        // "forward" which is straight up on the screen.
        val angRad = Math.toRadians(signedBearingDeg.toDouble())
        val dirX = sin(angRad).toFloat()
        val dirY = -cos(angRad).toFloat()

        // Find intersection of a ray from (cx, cy) in direction (dirX, dirY)
        // with the inset rectangle — that's where the chevron lives.
        val tRight = if (dirX > 0) (right - cx) / dirX else Float.MAX_VALUE
        val tLeft = if (dirX < 0) (left - cx) / dirX else Float.MAX_VALUE
        val tBottom = if (dirY > 0) (bottom - cy) / dirY else Float.MAX_VALUE
        val tTop = if (dirY < 0) (top - cy) / dirY else Float.MAX_VALUE
        val t = minOf(tRight, tLeft, tBottom, tTop)
        val ex = cx + dirX * t
        val ey = cy + dirY * t

        // Pulsing alpha
        val pulse = 0.5f + 0.5f * sin(animationPhase * 2 * PI.toFloat())
        val alpha = (180 + 75 * pulse).toInt().coerceIn(0, 255)

        val angleDeg = Math.toDegrees(atan2(dirY.toDouble(), dirX.toDouble())).toFloat() + 90f

        canvas.save()
        canvas.rotate(angleDeg, ex, ey)
        val chevSize = dp(44f)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb((alpha * 0.6f).toInt(), 255, 20, 147)
            maskFilter = BlurMaskFilter(30f, BlurMaskFilter.Blur.NORMAL)
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(alpha, 255, 20, 147)
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = Color.argb(alpha, 255, 255, 255)
        }

        val path = Path().apply {
            moveTo(ex - chevSize, ey + chevSize * 0.4f)
            lineTo(ex, ey - chevSize * 0.6f)
            lineTo(ex + chevSize, ey + chevSize * 0.4f)
            lineTo(ex + chevSize * 0.55f, ey + chevSize * 0.4f)
            lineTo(ex, ey - chevSize * 0.1f)
            lineTo(ex - chevSize * 0.55f, ey + chevSize * 0.4f)
            close()
        }
        canvas.drawPath(path, glowPaint)
        canvas.drawPath(path, fillPaint)
        canvas.drawPath(path, strokePaint)
        canvas.restore()
    }

    // ─── OFF_AXIS: giant 2D turn arrow ────────────────────────────────────────

    /**
     * Big screen-space rotating arrow, opaque, dead-center. Rotates by the
     * relative bearing so the user can physically rotate until the arrow
     * points "up" — an intuitive calibration gesture. "Turn left" or "Turn
     * right" copy comes from the instruction card below.
     */
    private fun drawTurnArrow(canvas: Canvas, w: Float, h: Float) {
        val cx = w / 2f
        val cy = h * 0.52f
        val radius = min(w, h) * 0.20f

        canvas.save()
        canvas.rotate(signedBearingDeg, cx, cy)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(140, 255, 20, 147)
            maskFilter = BlurMaskFilter(60f, BlurMaskFilter.Blur.NORMAL)
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = pathCoreColor
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = Color.WHITE
        }

        val arrow = Path().apply {
            moveTo(cx, cy - radius)                       // tip (up)
            lineTo(cx + radius * 0.75f, cy + radius * 0.3f)
            lineTo(cx + radius * 0.3f, cy + radius * 0.3f)
            lineTo(cx + radius * 0.3f, cy + radius * 0.95f)
            lineTo(cx - radius * 0.3f, cy + radius * 0.95f)
            lineTo(cx - radius * 0.3f, cy + radius * 0.3f)
            lineTo(cx - radius * 0.75f, cy + radius * 0.3f)
            close()
        }
        canvas.drawPath(arrow, glowPaint)
        canvas.drawPath(arrow, fillPaint)
        canvas.drawPath(arrow, strokePaint)
        canvas.restore()
    }

    // ─── WRONG_WAY: full-screen "turn around" ─────────────────────────────────

    private fun drawTurnAroundOverlay(canvas: Canvas, w: Float, h: Float) {
        val dim = Paint().apply { color = Color.argb((0.6f * 255).toInt(), 0, 0, 0) }
        canvas.drawRect(0f, 0f, w, h, dim)

        val cx = w / 2f
        val cy = h * 0.48f
        val radius = min(w, h) * 0.24f

        // U-turn glyph: half-circle arc + arrow head
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 18f
            strokeCap = Paint.Cap.ROUND
            color = warnColor
        }
        val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(oval, 180f, 180f, false, arcPaint)

        // Arrow head at the right end pointing up
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = warnColor
        }
        val headX = cx + radius
        val headY = cy
        val headPath = Path().apply {
            moveTo(headX - radius * 0.18f, headY - radius * 0.10f)
            lineTo(headX, headY - radius * 0.55f)
            lineTo(headX + radius * 0.22f, headY - radius * 0.05f)
            close()
        }
        canvas.drawPath(headPath, headPaint)

        // Text below
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = dp(36f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Turn around", cx, cy + radius + dp(80f), titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 255, 255, 255)
            textAlign = Paint.Align.CENTER
            textSize = dp(18f)
        }
        canvas.drawText(
            "Destination is behind you — rotate until the path returns",
            cx, cy + radius + dp(112f), subPaint
        )
    }

    // ─── Wrong-way toast (distance-trend detector) ────────────────────────────

    private fun drawWrongWayToast(canvas: Canvas, w: Float, h: Float) {
        val toastW = w * 0.82f
        val toastH = dp(48f)
        val left = (w - toastW) / 2f
        val top = h * 0.21f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(230, 255, 82, 82)
        }
        val rect = RectF(left, top, left + toastW, top + toastH)
        canvas.drawRoundRect(rect, toastH / 2f, toastH / 2f, paint)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = dp(14f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            "You're heading away from your destination",
            left + toastW / 2f, top + toastH * 0.65f, textPaint
        )
    }

    // ─── Instruction card (top) ───────────────────────────────────────────────

    private fun drawInstructionCard(canvas: Canvas, w: Float, h: Float) {
        val cardW = w * 0.80f
        val cardH = h * 0.10f
        val cardLeft = (w - cardW) / 2f
        val cardTop = h * 0.08f
        val cardRight = cardLeft + cardW
        val cardBottom = cardTop + cardH
        val radius = cardH * 0.35f

        cardPaint.color = Color.argb(200, 0, 0, 0)
        canvas.drawRoundRect(cardLeft, cardTop, cardRight, cardBottom, radius, radius, cardPaint)

        // Colored accent strip by state
        val accentColor = when (state) {
            BearingStateMachine.State.WRONG_WAY -> warnColor
            BearingStateMachine.State.OFF_AXIS -> Color.parseColor("#4285F4")
            BearingStateMachine.State.DRIFTING -> Color.parseColor("#FBBC04")
            BearingStateMachine.State.ON_TRACK -> Color.parseColor("#34A853") // Google green
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(
            cardLeft, cardTop,
            cardLeft + cardW * 0.06f, cardBottom,
            radius, radius, accentPaint
        )

        val icon = when (state) {
            BearingStateMachine.State.WRONG_WAY -> "↺"
            BearingStateMachine.State.OFF_AXIS -> if (signedBearingDeg >= 0) "↱" else "↰"
            BearingStateMachine.State.DRIFTING -> if (signedBearingDeg >= 0) "→" else "←"
            BearingStateMachine.State.ON_TRACK -> "⬆"
        }
        val label = when (state) {
            BearingStateMachine.State.WRONG_WAY -> "Turn around"
            BearingStateMachine.State.OFF_AXIS -> if (signedBearingDeg >= 0) "Turn right" else "Turn left"
            BearingStateMachine.State.DRIFTING -> "Adjust heading"
            BearingStateMachine.State.ON_TRACK -> instructionText.ifEmpty { "Go straight" }
        }

        titleTextPaint.apply {
            color = accentColor
            textSize = cardH * 0.55f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(icon, cardLeft + cardW * 0.10f, cardTop + cardH * 0.67f, titleTextPaint)

        titleTextPaint.apply {
            color = Color.WHITE
            textSize = cardH * 0.36f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(label, cardLeft + cardW * 0.22f, cardTop + cardH * 0.50f, titleTextPaint)

        distanceTextPaint.textSize = cardH * 0.30f
        distanceTextPaint.textAlign = Paint.Align.LEFT
        val distStr = if (distanceToNext > 0) formatDistance(distanceToNext) else ""
        canvas.drawText(distStr, cardLeft + cardW * 0.22f, cardTop + cardH * 0.82f, distanceTextPaint)

        subtitleTextPaint.apply {
            color = Color.argb(180, 200, 200, 200)
            textSize = cardH * 0.24f
            textAlign = Paint.Align.RIGHT
        }
        if (totalDistanceRemaining > 0) {
            canvas.drawText(
                "Total: ${formatDistance(totalDistanceRemaining)}",
                cardRight - cardW * 0.04f, cardTop + cardH * 0.65f, subtitleTextPaint
            )
        }
        if (destinationName.isNotEmpty()) {
            canvas.drawText(
                "→ $destinationName",
                cardRight - cardW * 0.04f, cardTop + cardH * 0.40f, subtitleTextPaint
            )
        }
    }

    // ─── Minimap (unchanged from previous version) ───────────────────────────

    private fun drawMinimap(canvas: Canvas, w: Float, h: Float) {
        val mapRadius = w * 0.10f
        val mapCX = w * 0.13f
        val mapCY = h * 0.74f

        minimapPaint.apply {
            color = Color.argb(200, 10, 20, 30)
            style = Paint.Style.FILL
            maskFilter = null
        }
        canvas.drawCircle(mapCX, mapCY, mapRadius, minimapPaint)
        minimapPaint.apply {
            color = pathEdgeColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(mapCX, mapCY, mapRadius, minimapPaint)

        val floorTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pathEdgeColor
            textSize = mapRadius * 0.38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("F$currentFloor", mapCX, mapCY - mapRadius * 0.15f, floorTextPaint)

        val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 255, 255, 255)
            textSize = mapRadius * 0.28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Floor", mapCX, mapCY + mapRadius * 0.45f, subTextPaint)

        canvas.save()
        canvas.rotate(-deviceYawDeg, mapCX, mapCY)
        val arrowR = mapRadius * 0.55f
        val arrowPath = Path().apply {
            moveTo(mapCX, mapCY - arrowR)
            lineTo(mapCX - arrowR * 0.3f, mapCY + arrowR * 0.3f)
            lineTo(mapCX + arrowR * 0.3f, mapCY + arrowR * 0.3f)
            close()
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF6B35")
            style = Paint.Style.FILL
        }
        canvas.drawPath(arrowPath, headingPaint)
        canvas.restore()
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t.coerceIn(0f, 1f)

    private fun formatDistance(m: Float) =
        if (m < 10f) String.format("%.1fm", m) else String.format("%.0fm", m)

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    // ─── Public API — called from ARNavigationActivity each frame ─────────────

    /**
     * Updates everything in one call so the view state is always internally
     * consistent. Caller computes screen-space waypoints via ARCore matrices
     * and the current bearing via the FrameAlignment + BearingStateMachine.
     */
    fun updateFrame(
        projectedWaypoints: List<ScreenWaypoint>,
        state: BearingStateMachine.State,
        signedBearingDeg: Float,
        instructionText: String,
        distanceToNext: Float,
        totalDistanceRemaining: Float,
        deviceYawDeg: Float,
        floor: Int,
        destination: String,
        wrongWayWarning: Boolean,
    ) {
        this.projectedPath = projectedWaypoints
        this.state = state
        this.signedBearingDeg = signedBearingDeg
        this.instructionText = instructionText
        this.distanceToNext = distanceToNext
        this.totalDistanceRemaining = totalDistanceRemaining
        this.deviceYawDeg = deviceYawDeg
        this.currentFloor = floor
        this.destinationName = destination
        this.wrongWayWarning = wrongWayWarning
        this.isActive = true
    }

    fun stopNavigation() {
        isActive = false
        projectedPath = emptyList()
        invalidate()
    }
}
