package com.temurx.arindoornavigation.ui.map

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.temurx.arindoornavigation.data.models.BuildingNode
import com.temurx.arindoornavigation.data.models.NavigationPath
import com.temurx.arindoornavigation.utils.Logger
import kotlin.math.*

class MapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "MapView"
        private const val ROOM_SIZE = 7f          // room rectangle half-size in world units
        private const val CORRIDOR_WIDTH = 2.5f   // corridor visual width
        private const val PATH_WIDTH = 3.5f
        private const val PATH_GLOW_WIDTH = 8f
        private const val MARKER_RADIUS = 3.5f
        private const val MARKER_GLOW_RADIUS = 6f
        private const val ARROW_SPACING = 6f      // distance between direction arrows on path
        private const val ICON_SIZE = 14f          // icon text size in screen px (drawn unscaled)
    }

    // ── Dark theme colors ─────────────────────────────────────────
    private val colorBackground = Color.parseColor("#0F1117")
    private val colorSurface = Color.parseColor("#161B22")
    private val colorSurface2 = Color.parseColor("#1C2333")
    private val colorGrid = Color.parseColor("#1E2536")
    private val colorCorridor = Color.parseColor("#232B3E")
    private val colorCorridorStroke = Color.parseColor("#2E3A52")
    private val colorRoom = Color.parseColor("#1C2333")
    private val colorRoomStroke = Color.parseColor("#2E3A52")
    private val colorRoomHighlight = Color.parseColor("#263A37")   // rooms on path
    private val colorRoomHighlightStroke = Color.parseColor("#1DE9B6")
    private val colorPathMain = Color.parseColor("#1DE9B6")
    private val colorPathGlow = Color.parseColor("#331DE9B6")      // 20% alpha teal
    private val colorStartMarker = Color.parseColor("#00E676")
    private val colorEndMarker = Color.parseColor("#FF5252")
    private val colorStartGlow = Color.parseColor("#3300E676")
    private val colorEndGlow = Color.parseColor("#33FF5252")
    private val colorNodeDefault = Color.parseColor("#3D4663")
    private val colorTextPrimary = Color.parseColor("#FFFFFF")
    private val colorTextSecondary = Color.parseColor("#B3FFFFFF")
    private val colorTextDim = Color.parseColor("#73FFFFFF")

    // Node type colors
    private val colorEntrance = Color.parseColor("#00E676")
    private val colorStairs = Color.parseColor("#FFAB40")
    private val colorRestroom = Color.parseColor("#40C4FF")
    private val colorFacility = Color.parseColor("#EA80FC")
    private val colorRoomNode = Color.parseColor("#FFD740")

    // ── Paints ────────────────────────────────────────────────────
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorBackground
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorGrid
        strokeWidth = 0.3f
        style = Paint.Style.STROKE
    }

    private val corridorFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorCorridor
        style = Paint.Style.FILL
    }

    private val corridorStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorCorridorStroke
        strokeWidth = 0.4f
        style = Paint.Style.STROKE
    }

    private val roomFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorRoom
        style = Paint.Style.FILL
    }

    private val roomStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorRoomStroke
        strokeWidth = 0.5f
        style = Paint.Style.STROKE
    }

    private val roomHighlightFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorRoomHighlight
        style = Paint.Style.FILL
    }

    private val roomHighlightStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorRoomHighlightStroke
        strokeWidth = 0.7f
        style = Paint.Style.STROKE
    }

    private val pathGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorPathGlow
        strokeWidth = PATH_GLOW_WIDTH
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        maskFilter = BlurMaskFilter(2f, BlurMaskFilter.Blur.NORMAL)
    }

    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorPathMain
        strokeWidth = PATH_WIDTH
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val pathDashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorPathMain
        strokeWidth = PATH_WIDTH
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorPathMain
        style = Paint.Style.FILL
    }

    // ── Data ──────────────────────────────────────────────────────
    private var allNodes = listOf<BuildingNode>()
    private var currentPath: NavigationPath? = null
    private var currentFloor = 1
    private var startNode: BuildingNode? = null
    private var endNode: BuildingNode? = null
    private var pathNodeIds = setOf<String>()

    // ── Transform ─────────────────────────────────────────────────
    private var scaleFactor = 1f
    private var translateX = 0f
    private var translateY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f

    private val scaleDetector = ScaleGestureDetector(context, ScaleListener())
    private val gestureDetector = GestureDetector(context, GestureListener())

    // ── Bounds ────────────────────────────────────────────────────
    private var minX = 0f
    private var maxX = 100f
    private var minZ = -20f
    private var maxZ = 20f

    // ── Animation ─────────────────────────────────────────────────
    private var animStartTime = 0L

    // ── Legend state ──────────────────────────────────────────────
    private var showLegend = true

    fun setNodes(nodes: List<BuildingNode>) {
        allNodes = nodes
        calculateBounds()
        centerMap()
        animStartTime = SystemClock.elapsedRealtime()
        invalidate()
        Logger.d(TAG, "Set ${nodes.size} nodes")
    }

    fun setPath(path: NavigationPath) {
        currentPath = path
        pathNodeIds = path.nodes.map { it.id }.toSet()

        if (path.nodes.isNotEmpty()) {
            startNode = path.nodes.first()
            endNode = path.nodes.last()
            currentFloor = startNode?.floor ?: 1
        }

        animStartTime = SystemClock.elapsedRealtime()
        invalidate()
        Logger.d(TAG, "Set path with ${path.nodes.size} waypoints")
    }

    fun setFloor(floor: Int) {
        currentFloor = floor
        invalidate()
        Logger.d(TAG, "Changed to floor $floor")
    }

    fun getCurrentFloor(): Int = currentFloor

    private fun calculateBounds() {
        if (allNodes.isEmpty()) return

        minX = allNodes.minOf { it.position.x }
        maxX = allNodes.maxOf { it.position.x }
        minZ = allNodes.minOf { it.position.z }
        maxZ = allNodes.maxOf { it.position.z }

        val paddingX = (maxX - minX) * 0.2f
        val paddingZ = (maxZ - minZ) * 0.35f
        minX -= paddingX
        maxX += paddingX
        minZ -= paddingZ
        maxZ += paddingZ
    }

    private fun centerMap() {
        val mapWidth = maxX - minX
        val mapHeight = maxZ - minZ

        if (mapWidth <= 0 || mapHeight <= 0 || width == 0 || height == 0) return

        val scaleX = width / mapWidth
        val scaleZ = height / mapHeight
        scaleFactor = min(scaleX, scaleZ) * 0.85f

        val centerX = (minX + maxX) / 2f
        val centerZ = (minZ + maxZ) / 2f

        translateX = width / 2f - centerX * scaleFactor
        translateY = height / 2f - centerZ * scaleFactor
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (allNodes.isNotEmpty()) {
            centerMap()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Fill dark background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        canvas.save()
        canvas.translate(translateX, translateY)
        canvas.scale(scaleFactor, scaleFactor)

        // Layer 1: Grid
        drawGrid(canvas)

        // Layer 2: Corridors (thick lines connecting hallway nodes)
        drawCorridors(canvas)

        // Layer 3: Room shapes
        drawRoomShapes(canvas)

        // Layer 4: Navigation path with glow
        drawNavigationPath(canvas)

        // Layer 5: Direction arrows on path
        drawDirectionArrows(canvas)

        // Layer 6: Node icons/symbols
        drawNodeIcons(canvas)

        // Layer 7: Room labels
        drawRoomLabels(canvas)

        // Layer 8: Start / End markers
        drawMarkers(canvas)

        canvas.restore()

        // UI overlays (not transformed)
        drawLegend(canvas)

        // Animate path dash offset
        postInvalidateDelayed(50)
    }

    // ── Grid ──────────────────────────────────────────────────────
    private fun drawGrid(canvas: Canvas) {
        val step = 5f
        var x = (floor(minX / step) * step)
        while (x <= maxX) {
            canvas.drawLine(x, minZ, x, maxZ, gridPaint)
            x += step
        }
        var z = (floor(minZ / step) * step)
        while (z <= maxZ) {
            canvas.drawLine(minX, z, maxX, z, gridPaint)
            z += step
        }
    }

    // ── Corridors ─────────────────────────────────────────────────
    private fun drawCorridors(canvas: Canvas) {
        val nodesOnFloor = allNodes.filter { it.floor == currentFloor }
        val drawn = mutableSetOf<String>()

        for (node in nodesOnFloor) {
            for (connectedId in node.connectedNodes) {
                val key = if (node.id < connectedId) "${node.id}-$connectedId" else "$connectedId-${node.id}"
                if (key in drawn) continue
                drawn.add(key)

                val other = allNodes.find { it.id == connectedId } ?: continue
                if (other.floor != currentFloor) continue

                // Draw corridor as a thick rounded-rect between two nodes
                val cx1 = node.position.x
                val cz1 = node.position.z
                val cx2 = other.position.x
                val cz2 = other.position.z

                val dx = cx2 - cx1
                val dz = cz2 - cz1
                val len = sqrt(dx * dx + dz * dz)
                if (len == 0f) continue

                val nx = -dz / len * CORRIDOR_WIDTH
                val nz = dx / len * CORRIDOR_WIDTH

                val path = Path()
                path.moveTo(cx1 + nx, cz1 + nz)
                path.lineTo(cx2 + nx, cz2 + nz)
                path.lineTo(cx2 - nx, cz2 - nz)
                path.lineTo(cx1 - nx, cz1 - nz)
                path.close()

                canvas.drawPath(path, corridorFillPaint)
                canvas.drawPath(path, corridorStrokePaint)
            }
        }
    }

    // ── Room shapes ───────────────────────────────────────────────
    private fun drawRoomShapes(canvas: Canvas) {
        val nodesOnFloor = allNodes.filter {
            it.floor == currentFloor && it.type in listOf(
                BuildingNode.NodeType.ROOM,
                BuildingNode.NodeType.FACILITY,
                BuildingNode.NodeType.RESTROOM
            )
        }

        for (node in nodesOnFloor) {
            val x = node.position.x
            val z = node.position.z
            val half = ROOM_SIZE / 2f
            val rect = RectF(x - half, z - half, x + half, z + half)

            val onPath = node.id in pathNodeIds
            val fill = if (onPath) roomHighlightFillPaint else roomFillPaint
            val stroke = if (onPath) roomHighlightStrokePaint else roomStrokePaint
            val cornerRadius = 0.8f

            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, fill)
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, stroke)
        }
    }

    // ── Navigation path ───────────────────────────────────────────
    private fun drawNavigationPath(canvas: Canvas) {
        val navPath = currentPath ?: return
        val nodesOnFloor = navPath.nodes.filter { it.floor == currentFloor }
        if (nodesOnFloor.size < 2) return

        val pathObj = Path()
        pathObj.moveTo(nodesOnFloor[0].position.x, nodesOnFloor[0].position.z)
        for (i in 1 until nodesOnFloor.size) {
            pathObj.lineTo(nodesOnFloor[i].position.x, nodesOnFloor[i].position.z)
        }

        // Glow layer
        val glowP = Paint(pathGlowPaint).apply {
            strokeWidth = PATH_GLOW_WIDTH / scaleFactor
        }
        canvas.drawPath(pathObj, glowP)

        // Animated dashed path
        val elapsed = (SystemClock.elapsedRealtime() - animStartTime) / 1000f
        val dashOffset = (elapsed * 8f) % 7f   // animate dash
        val dashP = Paint(pathDashPaint).apply {
            strokeWidth = PATH_WIDTH / scaleFactor
            pathEffect = DashPathEffect(
                floatArrayOf(4f / scaleFactor, 3f / scaleFactor),
                dashOffset / scaleFactor
            )
        }
        canvas.drawPath(pathObj, dashP)
    }

    // ── Direction arrows on path ──────────────────────────────────
    private fun drawDirectionArrows(canvas: Canvas) {
        val navPath = currentPath ?: return
        val nodesOnFloor = navPath.nodes.filter { it.floor == currentFloor }
        if (nodesOnFloor.size < 2) return

        val arrowSize = 1.8f / scaleFactor

        for (i in 0 until nodesOnFloor.size - 1) {
            val ax = nodesOnFloor[i].position.x
            val az = nodesOnFloor[i].position.z
            val bx = nodesOnFloor[i + 1].position.x
            val bz = nodesOnFloor[i + 1].position.z

            val dx = bx - ax
            val dz = bz - az
            val segLen = sqrt(dx * dx + dz * dz)
            if (segLen < ARROW_SPACING) continue

            val angle = atan2(dz, dx)
            val numArrows = (segLen / ARROW_SPACING).toInt()

            for (a in 1..numArrows) {
                val t = a.toFloat() / (numArrows + 1)
                val px = ax + dx * t
                val pz = az + dz * t

                canvas.save()
                canvas.translate(px, pz)
                canvas.rotate(Math.toDegrees(angle.toDouble()).toFloat() + 90f)

                val arrowPath = Path()
                arrowPath.moveTo(0f, -arrowSize)
                arrowPath.lineTo(-arrowSize * 0.6f, arrowSize * 0.4f)
                arrowPath.lineTo(arrowSize * 0.6f, arrowSize * 0.4f)
                arrowPath.close()

                canvas.drawPath(arrowPath, arrowPaint)
                canvas.restore()
            }
        }
    }

    // ── Node icons ────────────────────────────────────────────────
    private fun drawNodeIcons(canvas: Canvas) {
        val nodesOnFloor = allNodes.filter { it.floor == currentFloor }

        for (node in nodesOnFloor) {
            // Skip rooms/facilities (they have room shapes already)
            if (node.type in listOf(
                    BuildingNode.NodeType.ROOM,
                    BuildingNode.NodeType.FACILITY,
                    BuildingNode.NodeType.RESTROOM
                )
            ) continue

            // Skip start/end nodes (they have markers)
            if (node.id == startNode?.id || node.id == endNode?.id) continue

            val x = node.position.x
            val z = node.position.z

            val (icon, nodeColor) = when (node.type) {
                BuildingNode.NodeType.ENTRANCE -> Pair("\u25C8", colorEntrance)    // ◈
                BuildingNode.NodeType.STAIRS -> Pair("\u2B61", colorStairs)        // ⭡
                BuildingNode.NodeType.ELEVATOR -> Pair("\u25A3", colorStairs)      // ▣
                BuildingNode.NodeType.HALLWAY -> Pair("\u2022", colorNodeDefault)  // •
                else -> Pair("\u2022", colorNodeDefault)
            }

            // Draw a small background circle for non-hallway nodes
            if (node.type != BuildingNode.NodeType.HALLWAY) {
                val bgRadius = 2.2f
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(60,
                        Color.red(nodeColor),
                        Color.green(nodeColor),
                        Color.blue(nodeColor))
                    style = Paint.Style.FILL
                }
                canvas.drawCircle(x, z, bgRadius, bgPaint)

                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = nodeColor
                    style = Paint.Style.STROKE
                    strokeWidth = 0.4f
                }
                canvas.drawCircle(x, z, bgRadius, borderPaint)
            } else {
                // Hallway: tiny dot
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = colorNodeDefault
                    style = Paint.Style.FILL
                }
                canvas.drawCircle(x, z, 0.8f, dotPaint)
            }
        }
    }

    // ── Room labels ───────────────────────────────────────────────
    private fun drawRoomLabels(canvas: Canvas) {
        val nodesOnFloor = allNodes.filter {
            it.floor == currentFloor && it.type in listOf(
                BuildingNode.NodeType.ROOM,
                BuildingNode.NodeType.FACILITY,
                BuildingNode.NodeType.RESTROOM
            )
        }

        for (node in nodesOnFloor) {
            val x = node.position.x
            val z = node.position.z

            canvas.save()
            canvas.scale(1f / scaleFactor, 1f / scaleFactor, x, z)

            // Icon for type
            val typeIcon = when (node.type) {
                BuildingNode.NodeType.RESTROOM -> "WC"
                BuildingNode.NodeType.FACILITY -> {
                    when {
                        node.name.contains("Library", ignoreCase = true) -> "\uD83D\uDCDA"
                        node.name.contains("Cafeteria", ignoreCase = true) -> "\uD83C\uDF7D"
                        else -> "\u2605"
                    }
                }
                else -> ""
            }

            // Shortened label
            val label = node.name
                .replace("Classroom ", "")
                .replace("Computer Lab ", "Lab ")
                .replace("Lecture Hall ", "LH ")
                .replace("Professor's Office ", "Office ")
                .replace("Research Lab ", "RLab ")
                .replace("Server Room ", "Server ")
                .replace("Restroom Floor ${node.floor}", "Restroom")

            val onPath = node.id in pathNodeIds
            val labelColor = if (onPath) colorPathMain else colorTextSecondary

            // Draw type icon above
            if (typeIcon.isNotEmpty()) {
                val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = labelColor
                    textSize = 18f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(typeIcon, x, z - 2f, iconPaint)
            }

            // Draw name below
            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = labelColor
                textSize = 16f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(label, x, z + 18f, namePaint)

            canvas.restore()
        }

        // Also label special nodes (entrance, stairs) when zoomed enough
        val specialNodes = allNodes.filter {
            it.floor == currentFloor && it.type in listOf(
                BuildingNode.NodeType.ENTRANCE,
                BuildingNode.NodeType.STAIRS,
                BuildingNode.NodeType.ELEVATOR
            )
        }

        for (node in specialNodes) {
            if (node.id == startNode?.id || node.id == endNode?.id) continue

            val x = node.position.x
            val z = node.position.z

            canvas.save()
            canvas.scale(1f / scaleFactor, 1f / scaleFactor, x, z)

            val shortName = when (node.type) {
                BuildingNode.NodeType.ENTRANCE -> "Entrance"
                BuildingNode.NodeType.STAIRS -> {
                    when {
                        node.name.contains("Main") -> "Main Stairs"
                        node.name.contains("East") -> "East Stairs"
                        else -> "Stairs"
                    }
                }
                BuildingNode.NodeType.ELEVATOR -> "Elevator"
                else -> ""
            }

            val color = when (node.type) {
                BuildingNode.NodeType.ENTRANCE -> colorEntrance
                BuildingNode.NodeType.STAIRS -> colorStairs
                BuildingNode.NodeType.ELEVATOR -> colorStairs
                else -> colorTextDim
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = 13f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(shortName, x, z + 16f, paint)

            canvas.restore()
        }
    }

    // ── Start / End markers ───────────────────────────────────────
    private fun drawMarkers(canvas: Canvas) {
        val start = startNode
        val end = endNode

        if (start != null && start.floor == currentFloor) {
            drawMarker(canvas, start.position.x, start.position.z,
                colorStartMarker, colorStartGlow, "S", start.name)
        }

        if (end != null && end.floor == currentFloor) {
            drawMarker(canvas, end.position.x, end.position.z,
                colorEndMarker, colorEndGlow, "E", end.name)
        }
    }

    private fun drawMarker(
        canvas: Canvas, x: Float, z: Float,
        color: Int, glowColor: Int, letter: String, fullName: String
    ) {
        // Pulsing glow
        val elapsed = (SystemClock.elapsedRealtime() - animStartTime) / 1000f
        val pulse = 1f + 0.3f * sin(elapsed * 3f)
        val glowR = MARKER_GLOW_RADIUS * pulse

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = glowColor
            style = Paint.Style.FILL
            maskFilter = BlurMaskFilter(2f, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(x, z, glowR, glowPaint)

        // Solid circle
        val solidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawCircle(x, z, MARKER_RADIUS, solidPaint)

        // White border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
        }
        canvas.drawCircle(x, z, MARKER_RADIUS, borderPaint)

        // Letter
        canvas.save()
        canvas.scale(1f / scaleFactor, 1f / scaleFactor, x, z)

        val letterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
            textSize = 20f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(letter, x, z + 7f, letterPaint)

        // Label below marker
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.argb(180, 22, 27, 34)
            style = Paint.Style.FILL
        }
        val shortName = fullName
            .replace("Classroom ", "Room ")
            .replace("Computer Lab ", "Lab ")

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = 14f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelWidth = labelPaint.measureText(shortName)
        val labelY = z + 30f

        canvas.drawRoundRect(
            x - labelWidth / 2 - 6f, labelY - 14f,
            x + labelWidth / 2 + 6f, labelY + 5f,
            6f, 6f, bgPaint
        )
        canvas.drawText(shortName, x, labelY, labelPaint)

        canvas.restore()
    }

    // ── Legend ─────────────────────────────────────────────────────
    private fun drawLegend(canvas: Canvas) {
        if (!showLegend) return

        val legendX = 16f
        val legendY = 16f
        val lineHeight = 26f
        val dotRadius = 7f

        data class LegendItem(val color: Int, val label: String)

        val items = listOf(
            LegendItem(colorStartMarker, "Start"),
            LegendItem(colorEndMarker, "Destination"),
            LegendItem(colorPathMain, "Route"),
            LegendItem(colorEntrance, "Entrance"),
            LegendItem(colorStairs, "Stairs"),
            LegendItem(colorRestroom, "Restroom"),
            LegendItem(colorFacility, "Facility")
        )

        val bgWidth = 140f
        val bgHeight = items.size * lineHeight + 16f

        // Background
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 22, 27, 34)
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(
            legendX, legendY,
            legendX + bgWidth, legendY + bgHeight,
            12f, 12f, bg
        )

        // Border
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(50, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(
            legendX, legendY,
            legendX + bgWidth, legendY + bgHeight,
            12f, 12f, border
        )

        for ((i, item) in items.withIndex()) {
            val cy = legendY + 20f + i * lineHeight

            // Dot
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = item.color
                style = Paint.Style.FILL
            }

            if (item.label == "Route") {
                // Draw a short line instead of dot
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = item.color
                    strokeWidth = 3f
                    style = Paint.Style.STROKE
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(
                    legendX + 14f, cy,
                    legendX + 34f, cy,
                    linePaint
                )
            } else {
                canvas.drawCircle(legendX + 24f, cy, dotRadius, dotPaint)
            }

            // Label
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colorTextSecondary
                textSize = 16f
            }
            canvas.drawText(item.label, legendX + 40f, cy + 5f, labelPaint)
        }
    }

    // ── Touch handling ────────────────────────────────────────────
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                if (!scaleDetector.isInProgress) {
                    val dx = event.x - lastTouchX
                    val dy = event.y - lastTouchY
                    translateX += dx
                    translateY += dy
                    lastTouchX = event.x
                    lastTouchY = event.y
                    invalidate()
                }
            }
        }

        return true
    }

    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val previousScale = scaleFactor
            scaleFactor *= detector.scaleFactor
            scaleFactor = max(0.3f, min(scaleFactor, 8.0f))

            val focusX = detector.focusX
            val focusY = detector.focusY
            translateX = focusX - (focusX - translateX) * (scaleFactor / previousScale)
            translateY = focusY - (focusY - translateY) * (scaleFactor / previousScale)

            invalidate()
            return true
        }
    }

    private inner class GestureListener : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            centerMap()
            invalidate()
            return true
        }
    }
}
