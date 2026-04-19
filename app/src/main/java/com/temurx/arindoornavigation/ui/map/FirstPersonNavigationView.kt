package com.temurx.arindoornavigation.ui.map

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.temurx.arindoornavigation.data.models.BuildingNode
import com.temurx.arindoornavigation.data.models.NavigationInstruction
import kotlin.math.atan2
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withRotation

class FirstPersonNavigationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, 500f,
            "#87CEEB".toColorInt(),
            "#E0F6FF".toColorInt(),
            Shader.TileMode.CLAMP
        )
    }

    private val floorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#D3D3D3".toColorInt()
    }

    private val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#A0A0A0".toColorInt()
        style = Paint.Style.FILL
    }

    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#2196F3".toColorInt()
        strokeWidth = 20f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#4CAF50".toColorInt()
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 48f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        setShadowLayer(4f, 2f, 2f, Color.BLACK)
    }

    private val instructionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 36f
        textAlign = Paint.Align.CENTER
        setShadowLayer(4f, 2f, 2f, Color.BLACK)
    }

    private var currentPosition: BuildingNode? = null
    private var nextWaypoint: BuildingNode? = null
    private var currentInstruction: NavigationInstruction? = null
    private var distanceToNext: Float = 0f
    private var viewingAngle: Float = 0f // User's viewing direction in degrees

    fun setNavigationData(
        position: BuildingNode,
        next: BuildingNode?,
        instruction: NavigationInstruction?,
        distance: Float
    ) {
        currentPosition = position
        nextWaypoint = next
        currentInstruction = instruction
        distanceToNext = distance

        // Calculate direction to next waypoint
        if (next != null) {
            val dx = next.position.x - position.position.x
            val dz = next.position.z - position.position.z
            viewingAngle = Math.toDegrees(atan2(dz.toDouble(), dx.toDouble())).toFloat()
        }

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()
        val horizonY = height * 0.45f

        // Draw sky
        canvas.drawRect(0f, 0f, width, horizonY, skyPaint)

        // Draw floor
        canvas.drawRect(0f, horizonY, width, height, floorPaint)

        // Draw walls (perspective)
        drawPerspectiveWalls(canvas, width, height, horizonY)

        // Draw path on ground
        drawPathOnGround(canvas, width, height, horizonY)

        // Draw navigation arrow
        drawNavigationArrow(canvas, width, height)

        // Draw instruction text
        drawInstructionText(canvas, width, height)

        // Draw distance indicator
        drawDistanceIndicator(canvas, width)
    }

    private fun drawPerspectiveWalls(canvas: Canvas, width: Float, height: Float, horizonY: Float) {
        val wallPath = Path()

        // Left wall
        wallPath.moveTo(0f, horizonY)
        wallPath.lineTo(0f, height)
        wallPath.lineTo(width * 0.2f, height)
        wallPath.lineTo(width * 0.3f, horizonY)
        wallPath.close()

        val leftWallPaint = Paint(wallPaint).apply {
            color = "#8A8A8A".toColorInt()
        }
        canvas.drawPath(wallPath, leftWallPaint)

        // Right wall
        val rightPath = Path()
        rightPath.moveTo(width, horizonY)
        rightPath.lineTo(width, height)
        rightPath.lineTo(width * 0.8f, height)
        rightPath.lineTo(width * 0.7f, horizonY)
        rightPath.close()

        val rightWallPaint = Paint(wallPaint).apply {
            color = "#969696".toColorInt()
        }
        canvas.drawPath(rightPath, rightWallPaint)
    }

    private fun drawPathOnGround(canvas: Canvas, width: Float, height: Float, horizonY: Float) {
        // Draw blue path leading forward
        val pathPath = Path()
        val centerX = width / 2

        pathPath.moveTo(centerX - 40, height)
        pathPath.lineTo(centerX + 40, height)
        pathPath.lineTo(centerX + 20, horizonY + 50)
        pathPath.lineTo(centerX - 20, horizonY + 50)
        pathPath.close()

        canvas.drawPath(pathPath, pathPaint)
    }

    private fun drawNavigationArrow(canvas: Canvas, width: Float, height: Float) {
        val instruction = currentInstruction ?: return

        val centerX = width / 2
        val arrowY = height * 0.3f
        val arrowSize = 80f

        when (instruction.type) {
            NavigationInstruction.InstructionType.STRAIGHT -> {
                drawUpArrow(canvas, centerX, arrowY, arrowSize)
            }
            NavigationInstruction.InstructionType.TURN_LEFT -> {
                drawLeftArrow(canvas, centerX, arrowY, arrowSize)
            }
            NavigationInstruction.InstructionType.TURN_RIGHT -> {
                drawRightArrow(canvas, centerX, arrowY, arrowSize)
            }
            NavigationInstruction.InstructionType.GO_UPSTAIRS -> {
                drawUpStairsIcon(canvas, centerX, arrowY, arrowSize)
            }
            NavigationInstruction.InstructionType.GO_DOWNSTAIRS -> {
                drawDownStairsIcon(canvas, centerX, arrowY, arrowSize)
            }
            else -> {}
        }
    }

    private fun drawUpArrow(canvas: Canvas, x: Float, y: Float, size: Float) {
        val path = Path()
        path.moveTo(x, y - size)
        path.lineTo(x + size/2, y)
        path.lineTo(x + size/4, y)
        path.lineTo(x + size/4, y + size)
        path.lineTo(x - size/4, y + size)
        path.lineTo(x - size/4, y)
        path.lineTo(x - size/2, y)
        path.close()
        canvas.drawPath(path, arrowPaint)
    }

    private fun drawLeftArrow(canvas: Canvas, x: Float, y: Float, size: Float) {
        canvas.withRotation(-90f, x, y) {
            drawUpArrow(this, x, y, size)
        }
    }

    private fun drawRightArrow(canvas: Canvas, x: Float, y: Float, size: Float) {
        canvas.withRotation(90f, x, y) {
            drawUpArrow(this, x, y, size)
        }
    }

    private fun drawUpStairsIcon(canvas: Canvas, x: Float, y: Float, size: Float) {
        val stairPaint = Paint(arrowPaint)
        val stepHeight = size / 4

        for (i in 0..3) {
            canvas.drawRect(
                x - size/2 + i * size/4,
                y + size - (i + 1) * stepHeight,
                x - size/2 + (i + 1) * size/4,
                y + size,
                stairPaint
            )
        }
    }

    private fun drawDownStairsIcon(canvas: Canvas, x: Float, y: Float, size: Float) {
        val stairPaint = Paint(arrowPaint)
        val stepHeight = size / 4

        for (i in 0..3) {
            canvas.drawRect(
                x - size/2 + i * size/4,
                y + i * stepHeight,
                x - size/2 + (i + 1) * size/4,
                y + size,
                stairPaint
            )
        }
    }

    private fun drawInstructionText(canvas: Canvas, width: Float, height: Float) {
        val instruction = currentInstruction ?: return

        val text = when (instruction.type) {
            NavigationInstruction.InstructionType.STRAIGHT -> "Continue Straight"
            NavigationInstruction.InstructionType.TURN_LEFT -> "Turn Left"
            NavigationInstruction.InstructionType.TURN_RIGHT -> "Turn Right"
            NavigationInstruction.InstructionType.GO_UPSTAIRS -> "Go Upstairs"
            NavigationInstruction.InstructionType.GO_DOWNSTAIRS -> "Go Downstairs"
            NavigationInstruction.InstructionType.DESTINATION -> "Arriving at Destination"
            else -> "Follow the path"
        }

        canvas.drawText(text, width / 2, height * 0.55f, textPaint)
    }

    private fun drawDistanceIndicator(canvas: Canvas, width: Float) {
        if (distanceToNext > 0) {
            val distText = String.format("%.1f m", distanceToNext)
            canvas.drawText(distText, width / 2, 100f, instructionPaint)
        }
    }
}