package com.weida.inputvisualizer.ui.canvas

import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.weida.inputvisualizer.model.CoalescedSample
import com.weida.inputvisualizer.model.PointerAction
import com.weida.inputvisualizer.model.PointerInfo
import com.weida.inputvisualizer.model.PointerToolType
import com.weida.inputvisualizer.model.StrokePath
import com.weida.inputvisualizer.model.getPointerColor
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VisualizerCanvas(
    activePointers: Map<Int, PointerInfo>,
    completedStrokes: List<StrokePath>,
    showSamplePoints: Boolean,
    showPrecisionGrid: Boolean,
    onMotionEvent: (MotionEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInteropFilter { motionEvent ->
                onMotionEvent(motionEvent)
                true
            },
    ) {
        // 1. Draw Canvas Background (Dark slate theme for optimal contrast)
        drawRect(color = Color(0xFF0F172A))

        // 2. Draw Precision Edge Testing Grid
        if (showPrecisionGrid) {
            drawPrecisionEdgeGrid()
        }

        // 3. Render Completed Stroke Paths
        drawCompletedStrokes(completedStrokes)

        // 4. Render Active Pointer Paths
        drawActivePointers(
            activePointers = activePointers,
            showSamplePoints = showSamplePoints,
        )
    }
}

/**
 * Renders the precision edge-testing grid: grid lines, screen border outline, and edge tick marks.
 */
private fun DrawScope.drawPrecisionEdgeGrid() {
    val gridStepPx = 50.dp.toPx()
    val edgeInsetPx = 16.dp.toPx()
    val majorTickPx = 10.dp.toPx()
    val minorTickPx = 4.dp.toPx()

    val gridLineColor = Color(0xFF334155).copy(alpha = 0.5f)
    val borderOutlineColor = Color(0xFF38BDF8).copy(alpha = 0.7f)
    val deadZoneFillColor = Color(0xFFFF5252).copy(alpha = 0.08f)
    val deadZoneBorderColor = Color(0xFFFF5252).copy(alpha = 0.35f)
    val tickColorMajor = Color(0xFF38BDF8)
    val tickColorMinor = Color(0xFF94A3B8)

    // Vertical grid lines
    var x = gridStepPx
    while (x < size.width) {
        drawLine(
            color = gridLineColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.dp.toPx(),
        )
        x += gridStepPx
    }

    // Horizontal grid lines
    var y = gridStepPx
    while (y < size.height) {
        drawLine(
            color = gridLineColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
        )
        y += gridStepPx
    }

    // Edge Touch Dead-Zone Shaded Inset (Top, Bottom, Left, Right 16dp)
    // Left edge dead-zone
    drawRect(color = deadZoneFillColor, topLeft = Offset.Zero, size = Size(edgeInsetPx, size.height))
    // Right edge dead-zone
    drawRect(color = deadZoneFillColor, topLeft = Offset(size.width - edgeInsetPx, 0f), size = Size(edgeInsetPx, size.height))
    // Top edge dead-zone
    drawRect(color = deadZoneFillColor, topLeft = Offset.Zero, size = Size(size.width, edgeInsetPx))
    // Bottom edge dead-zone
    drawRect(color = deadZoneFillColor, topLeft = Offset(0f, size.height - edgeInsetPx), size = Size(size.width, edgeInsetPx))

    // Dead-zone boundary dashed line
    drawRect(
        color = deadZoneBorderColor,
        topLeft = Offset(edgeInsetPx, edgeInsetPx),
        size = Size(size.width - (2 * edgeInsetPx), size.height - (2 * edgeInsetPx)),
        style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)),
        ),
    )

    // Outer Screen Border Outline
    drawRect(
        color = borderOutlineColor,
        topLeft = Offset.Zero,
        size = size,
        style = Stroke(width = 2.dp.toPx()),
    )

    // Ruler Tick Marks along screen edges
    val step10dp = 10.dp.toPx()
    val step50dp = 50.dp.toPx()

    // Top & Bottom Edge Ticks
    var tickX = 0f
    while (tickX <= size.width) {
        val isMajor = ((tickX % step50dp) < 1f) || ((step50dp - (tickX % step50dp)) < 1f)
        val tickLen = if (isMajor) majorTickPx else minorTickPx
        val color = if (isMajor) tickColorMajor else tickColorMinor

        // Top edge
        drawLine(color = color, start = Offset(tickX, 0f), end = Offset(tickX, tickLen), strokeWidth = 1.5.dp.toPx())
        // Bottom edge
        drawLine(color = color, start = Offset(tickX, size.height), end = Offset(tickX, size.height - tickLen), strokeWidth = 1.5.dp.toPx())

        tickX += step10dp
    }

    // Left & Right Edge Ticks
    var tickY = 0f
    while (tickY <= size.height) {
        val isMajor = ((tickY % step50dp) < 1f) || ((step50dp - (tickY % step50dp)) < 1f)
        val tickLen = if (isMajor) majorTickPx else minorTickPx
        val color = if (isMajor) tickColorMajor else tickColorMinor

        // Left edge
        drawLine(color = color, start = Offset(0f, tickY), end = Offset(tickLen, tickY), strokeWidth = 1.5.dp.toPx())
        // Right edge
        drawLine(color = color, start = Offset(size.width, tickY), end = Offset(size.width - tickLen, tickY), strokeWidth = 1.5.dp.toPx())

        tickY += step10dp
    }
}

/**
 * Renders all completed stroke paths with pressure modulation.
 */
private fun DrawScope.drawCompletedStrokes(completedStrokes: List<StrokePath>) {
    val baseWidth = 8.dp.toPx()

    for ((_, _, _, color, points) in completedStrokes) {
        if (points.isEmpty()) continue

        if (points.size == 1) {
            val (px, py, pPressure) = points[0]
            val radius = ((baseWidth * pPressure) / 2f).coerceAtLeast(3.dp.toPx())
            drawCircle(
                color = color.copy(alpha = 0.85f),
                radius = radius,
                center = Offset(px, py),
            )
        } else {
            for (i in 0 until (points.size - 1)) {
                val (p1x, p1y, p1Pressure) = points[i]
                val (p2x, p2y, p2Pressure) = points[i + 1]
                val avgPressure = (p1Pressure + p2Pressure) / 2f
                val strokeWidth = (baseWidth * avgPressure).coerceAtLeast(2.dp.toPx())

                drawLine(
                    color = color.copy(alpha = 0.85f),
                    start = Offset(p1x, p1y),
                    end = Offset(p2x, p2y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * Renders active pointer stroke trails, contact ellipses, tilt vectors, hover rings, and sample nodes.
 */
private fun DrawScope.drawActivePointers(
    activePointers: Map<Int, PointerInfo>,
    showSamplePoints: Boolean,
) {
    val baseStrokeWidth = 10.dp.toPx()

    for (pointer in activePointers.values) {
        val history = pointer.history

        // 1. Render Active Smooth Stroke Trail
        if (history.size >= 2) {
            for (i in 0 until (history.size - 1)) {
                val p1 = history[i]
                val p2 = history[i + 1]
                val avgPressure = (p1.pressure + p2.pressure) / 2f
                val strokeWidth = (baseStrokeWidth * avgPressure).coerceAtLeast(2.5.dp.toPx())

                drawLine(
                    color = pointer.color,
                    start = Offset(p1.x, p1.y),
                    end = Offset(p2.x, p2.y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        }

        // Connect last historical point to active pointer coordinate if different
        val lastSample = history.lastOrNull()
        if ((lastSample != null) && ((lastSample.x != pointer.x) || (lastSample.y != pointer.y))) {
            val avgPressure = (lastSample.pressure + pointer.pressure) / 2f
            val strokeWidth = (baseStrokeWidth * avgPressure).coerceAtLeast(2.5.dp.toPx())
            drawLine(
                color = pointer.color,
                start = Offset(lastSample.x, lastSample.y),
                end = Offset(pointer.x, pointer.y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }

        // 2. Render Contact Bounding Ellipse (translucent fill & stroke rotated by orientation)
        val major = if (pointer.touchMajor > 0f) pointer.touchMajor else 48.dp.toPx() * pointer.pressure.coerceAtLeast(0.3f)
        val minor = if (pointer.touchMinor > 0f) pointer.touchMinor else 36.dp.toPx() * pointer.pressure.coerceAtLeast(0.3f)

        withTransform(
            transformBlock = {
                translate(pointer.x, pointer.y)
                rotate(Math.toDegrees(pointer.orientation.toDouble()).toFloat())
            },
        ) {
            val ellipseRect = Rect(-minor / 2f, -major / 2f, minor / 2f, major / 2f)
            // Translucent fill
            drawOval(
                color = pointer.color.copy(alpha = 0.22f),
                topLeft = ellipseRect.topLeft,
                size = ellipseRect.size,
            )
            // Stroke outline
            drawOval(
                color = pointer.color.copy(alpha = 0.85f),
                topLeft = ellipseRect.topLeft,
                size = ellipseRect.size,
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        // 3. Render Tilt / Orientation Vector Ray for Stylus pointers
        if ((pointer.toolType == PointerToolType.STYLUS) || (pointer.tilt > 0.001f)) {
            val maxRayLen = 110.dp.toPx()
            val rayLen = (maxRayLen * (pointer.tilt / (Math.PI.toFloat() / 2f))).coerceIn(24.dp.toPx(), 150.dp.toPx())
            val dx = sin(pointer.orientation) * rayLen
            val dy = -cos(pointer.orientation) * rayLen

            val start = Offset(pointer.x, pointer.y)
            val end = Offset(pointer.x + dx, pointer.y + dy)

            // Vector Ray Line
            drawLine(
                color = pointer.color.copy(alpha = 0.9f),
                start = start,
                end = end,
                strokeWidth = 2.5.dp.toPx(),
            )

            // Vector Tip Indicator Dot
            drawCircle(
                color = pointer.color,
                radius = 4.dp.toPx(),
                center = end,
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = end,
            )
        }

        // 4. Render Hover Indicator Ring for Hovering Stylus / Mouse pointers
        val isHovering = (pointer.lastAction == PointerAction.HOVER_MOVE) ||
                ((pointer.pressure <= 0f) && (pointer.toolType != PointerToolType.TOUCH))

        if (isHovering) {
            val hoverRadius = 22.dp.toPx()
            val center = Offset(pointer.x, pointer.y)

            // Dashed hover circle
            drawCircle(
                color = pointer.color.copy(alpha = 0.8f),
                radius = hoverRadius,
                center = center,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                ),
            )

            // Inner crosshair
            val chLen = 6.dp.toPx()
            drawLine(color = pointer.color.copy(alpha = 0.8f), start = Offset(center.x - chLen, center.y), end = Offset(center.x + chLen, center.y), strokeWidth = 1.5.dp.toPx())
            drawLine(color = pointer.color.copy(alpha = 0.8f), start = Offset(center.x, center.y - chLen), end = Offset(center.x, center.y + chLen), strokeWidth = 1.5.dp.toPx())
        }

        // 5. Render Event Sample Nodes (when showSamplePoints is true)
        if (showSamplePoints) {
            // Historical coalesced samples: hollow rings
            for (sample in history) {
                drawCircle(
                    color = pointer.color.copy(alpha = 0.75f),
                    radius = 4.dp.toPx(),
                    center = Offset(sample.x, sample.y),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }

            // Current pointer position: solid dot with inner white core
            drawCircle(
                color = pointer.color,
                radius = 6.dp.toPx(),
                center = Offset(pointer.x, pointer.y),
            )
            drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = Offset(pointer.x, pointer.y),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VisualizerCanvasPreview() {
    MaterialTheme {
        val sampleColor = getPointerColor(0, PointerToolType.TOUCH)
        val activePointers = mapOf(
            0 to PointerInfo(
                id = 0,
                toolType = PointerToolType.TOUCH,
                x = 300f,
                y = 400f,
                pressure = 0.8f,
                touchMajor = 80f,
                touchMinor = 50f,
                color = sampleColor,
                history = listOf(
                    CoalescedSample(250f, 350f, 0.6f),
                    CoalescedSample(280f, 380f, 0.7f),
                    CoalescedSample(300f, 400f, 0.8f),
                ),
                lastAction = PointerAction.MOVE,
            ),
        )

        VisualizerCanvas(
            activePointers = activePointers,
            completedStrokes = emptyList(),
            showSamplePoints = true,
            showPrecisionGrid = true,
            onMotionEvent = {},
        )
    }
}
