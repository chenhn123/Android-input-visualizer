package com.weida.inputvisualizer.input

import android.view.MotionEvent
import com.weida.inputvisualizer.model.CoalescedSample
import com.weida.inputvisualizer.model.PointerAction
import com.weida.inputvisualizer.model.PointerInfo
import com.weida.inputvisualizer.model.PointerToolType
import com.weida.inputvisualizer.model.StrokePath
import com.weida.inputvisualizer.model.TelemetryLog
import com.weida.inputvisualizer.model.getPointerColor
import java.util.UUID

data class MotionEventProcessResult(
    val updatedActivePointers: Map<Int, PointerInfo>,
    val completedStrokes: List<StrokePath>,
    val telemetryLog: TelemetryLog
)

class MotionEventProcessor {

    /**
     * Processes an incoming [MotionEvent] given current active pointers and completed strokes state.
     * Returns a [MotionEventProcessResult] containing the updated active pointers map,
     * any newly completed strokes, and a new telemetry log entry.
     */
    fun process(
        event: MotionEvent,
        currentActivePointers: Map<Int, PointerInfo>,
        currentCompletedStrokes: List<StrokePath>
    ): MotionEventProcessResult {
        val actionMasked = event.actionMasked
        val actionIndex = event.actionIndex
        val pointerAction = mapPointerAction(actionMasked)

        val activePointers = currentActivePointers.toMutableMap()
        val completedStrokes = currentCompletedStrokes.toMutableList()

        // Extract button states
        val buttonState = event.buttonState
        val stylusPrimary = (buttonState and MotionEvent.BUTTON_STYLUS_PRIMARY) != 0
        val stylusSecondary = (buttonState and MotionEvent.BUTTON_STYLUS_SECONDARY) != 0
        val mousePrimary = (buttonState and MotionEvent.BUTTON_PRIMARY) != 0
        val mouseSecondary = (buttonState and MotionEvent.BUTTON_SECONDARY) != 0
        val mouseMiddle = (buttonState and MotionEvent.BUTTON_TERTIARY) != 0

        // Scroll axes
        val scrollDeltaX = if (actionMasked == MotionEvent.ACTION_SCROLL) {
            event.getAxisValue(MotionEvent.AXIS_HSCROLL)
        } else 0.0f
        val scrollDeltaY = if (actionMasked == MotionEvent.ACTION_SCROLL) {
            event.getAxisValue(MotionEvent.AXIS_VSCROLL)
        } else 0.0f

        when (actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val p = 0
                val pointerId = event.getPointerId(p)
                val toolType = mapToolType(event.getToolType(p))
                val samples = extractCoalescedSamples(event, p)
                val latestSample = samples.lastOrNull() ?: CoalescedSample(event.getX(p), event.getY(p))

                val color = getPointerColor(
                    pointerId = pointerId,
                    toolType = toolType,
                    stylusPrimaryBtn = stylusPrimary,
                    stylusSecondaryBtn = stylusSecondary,
                    mousePrimaryBtn = mousePrimary,
                    mouseSecondaryBtn = mouseSecondary,
                    mouseMiddleBtn = mouseMiddle
                )

                val info = PointerInfo(
                    id = pointerId,
                    toolType = toolType,
                    x = latestSample.x,
                    y = latestSample.y,
                    pressure = latestSample.pressure,
                    tilt = latestSample.tilt,
                    orientation = latestSample.orientation,
                    touchMajor = latestSample.touchMajor,
                    touchMinor = latestSample.touchMinor,
                    stylusPrimaryButton = stylusPrimary,
                    stylusSecondaryButton = stylusSecondary,
                    mousePrimaryButton = mousePrimary,
                    mouseSecondaryButton = mouseSecondary,
                    mouseMiddleButton = mouseMiddle,
                    scrollDeltaX = scrollDeltaX,
                    scrollDeltaY = scrollDeltaY,
                    color = color,
                    history = samples,
                    lastAction = pointerAction
                )
                activePointers[pointerId] = info
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                val p = actionIndex
                if (p in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(p)
                    val toolType = mapToolType(event.getToolType(p))
                    val samples = extractCoalescedSamples(event, p)
                    val latestSample = samples.lastOrNull() ?: CoalescedSample(event.getX(p), event.getY(p))

                    val color = getPointerColor(
                        pointerId = pointerId,
                        toolType = toolType,
                        stylusPrimaryBtn = stylusPrimary,
                        stylusSecondaryBtn = stylusSecondary,
                        mousePrimaryBtn = mousePrimary,
                        mouseSecondaryBtn = mouseSecondary,
                        mouseMiddleBtn = mouseMiddle
                    )

                    val info = PointerInfo(
                        id = pointerId,
                        toolType = toolType,
                        x = latestSample.x,
                        y = latestSample.y,
                        pressure = latestSample.pressure,
                        tilt = latestSample.tilt,
                        orientation = latestSample.orientation,
                        touchMajor = latestSample.touchMajor,
                        touchMinor = latestSample.touchMinor,
                        stylusPrimaryButton = stylusPrimary,
                        stylusSecondaryButton = stylusSecondary,
                        mousePrimaryButton = mousePrimary,
                        mouseSecondaryButton = mouseSecondary,
                        mouseMiddleButton = mouseMiddle,
                        scrollDeltaX = scrollDeltaX,
                        scrollDeltaY = scrollDeltaY,
                        color = color,
                        history = samples,
                        lastAction = pointerAction
                    )
                    activePointers[pointerId] = info
                }
            }

            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_HOVER_MOVE -> {
                for (p in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(p)
                    val toolType = mapToolType(event.getToolType(p))
                    val newSamples = extractCoalescedSamples(event, p)
                    val latestSample = newSamples.lastOrNull() ?: CoalescedSample(event.getX(p), event.getY(p))

                    val existingInfo = activePointers[pointerId]
                    val combinedHistory = (existingInfo?.history ?: emptyList()) + newSamples

                    val color = getPointerColor(
                        pointerId = pointerId,
                        toolType = toolType,
                        stylusPrimaryBtn = stylusPrimary,
                        stylusSecondaryBtn = stylusSecondary,
                        mousePrimaryBtn = mousePrimary,
                        mouseSecondaryBtn = mouseSecondary,
                        mouseMiddleBtn = mouseMiddle
                    )

                    val info = PointerInfo(
                        id = pointerId,
                        toolType = toolType,
                        x = latestSample.x,
                        y = latestSample.y,
                        pressure = latestSample.pressure,
                        tilt = latestSample.tilt,
                        orientation = latestSample.orientation,
                        touchMajor = latestSample.touchMajor,
                        touchMinor = latestSample.touchMinor,
                        stylusPrimaryButton = stylusPrimary,
                        stylusSecondaryButton = stylusSecondary,
                        mousePrimaryButton = mousePrimary,
                        mouseSecondaryButton = mouseSecondary,
                        mouseMiddleButton = mouseMiddle,
                        scrollDeltaX = scrollDeltaX,
                        scrollDeltaY = scrollDeltaY,
                        color = color,
                        history = combinedHistory,
                        lastAction = pointerAction
                    )
                    activePointers[pointerId] = info
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val p = actionIndex
                if (p in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(p)
                    val toolType = mapToolType(event.getToolType(p))
                    val newSamples = extractCoalescedSamples(event, p)
                    val existingInfo = activePointers[pointerId]
                    val combinedHistory = (existingInfo?.history ?: emptyList()) + newSamples

                    val color = existingInfo?.color ?: getPointerColor(
                        pointerId = pointerId,
                        toolType = toolType,
                        stylusPrimaryBtn = stylusPrimary,
                        stylusSecondaryBtn = stylusSecondary,
                        mousePrimaryBtn = mousePrimary,
                        mouseSecondaryBtn = mouseSecondary,
                        mouseMiddleBtn = mouseMiddle
                    )

                    if (combinedHistory.isNotEmpty()) {
                        val stroke = StrokePath(
                            id = UUID.randomUUID().toString(),
                            pointerId = pointerId,
                            toolType = toolType,
                            color = color,
                            points = combinedHistory,
                            isCompleted = true
                        )
                        completedStrokes.add(stroke)
                    }
                    activePointers.remove(pointerId)
                }
            }

            MotionEvent.ACTION_UP -> {
                for (p in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(p)
                    val toolType = mapToolType(event.getToolType(p))
                    val newSamples = extractCoalescedSamples(event, p)
                    val existingInfo = activePointers[pointerId]
                    val combinedHistory = (existingInfo?.history ?: emptyList()) + newSamples

                    val color = existingInfo?.color ?: getPointerColor(
                        pointerId = pointerId,
                        toolType = toolType,
                        stylusPrimaryBtn = stylusPrimary,
                        stylusSecondaryBtn = stylusSecondary,
                        mousePrimaryBtn = mousePrimary,
                        mouseSecondaryBtn = mouseSecondary,
                        mouseMiddleBtn = mouseMiddle
                    )

                    if (combinedHistory.isNotEmpty()) {
                        val stroke = StrokePath(
                            id = UUID.randomUUID().toString(),
                            pointerId = pointerId,
                            toolType = toolType,
                            color = color,
                            points = combinedHistory,
                            isCompleted = true
                        )
                        completedStrokes.add(stroke)
                    }
                }
                activePointers.clear()
            }

            MotionEvent.ACTION_CANCEL -> {
                for ((pointerId, info) in activePointers) {
                    if (info.history.isNotEmpty()) {
                        val stroke = StrokePath(
                            id = UUID.randomUUID().toString(),
                            pointerId = pointerId,
                            toolType = info.toolType,
                            color = info.color,
                            points = info.history,
                            isCompleted = true
                        )
                        completedStrokes.add(stroke)
                    }
                }
                activePointers.clear()
            }

            MotionEvent.ACTION_SCROLL -> {
                for (p in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(p)
                    val toolType = mapToolType(event.getToolType(p))
                    val samples = extractCoalescedSamples(event, p)
                    val latestSample = samples.lastOrNull() ?: CoalescedSample(event.getX(p), event.getY(p))

                    val existingInfo = activePointers[pointerId]
                    val color = existingInfo?.color ?: getPointerColor(
                        pointerId = pointerId,
                        toolType = toolType,
                        stylusPrimaryBtn = stylusPrimary,
                        stylusSecondaryBtn = stylusSecondary,
                        mousePrimaryBtn = mousePrimary,
                        mouseSecondaryBtn = mouseSecondary,
                        mouseMiddleBtn = mouseMiddle
                    )

                    val info = PointerInfo(
                        id = pointerId,
                        toolType = toolType,
                        x = latestSample.x,
                        y = latestSample.y,
                        pressure = latestSample.pressure,
                        tilt = latestSample.tilt,
                        orientation = latestSample.orientation,
                        touchMajor = latestSample.touchMajor,
                        touchMinor = latestSample.touchMinor,
                        stylusPrimaryButton = stylusPrimary,
                        stylusSecondaryButton = stylusSecondary,
                        mousePrimaryButton = mousePrimary,
                        mouseSecondaryButton = mouseSecondary,
                        mouseMiddleButton = mouseMiddle,
                        scrollDeltaX = scrollDeltaX,
                        scrollDeltaY = scrollDeltaY,
                        color = color,
                        history = existingInfo?.history ?: samples,
                        lastAction = pointerAction
                    )
                    activePointers[pointerId] = info
                }
            }

            else -> {
                // Ignore unhandled actions
            }
        }

        // Generate telemetry log entry
        val targetIndex = if (actionIndex in 0 until event.pointerCount) actionIndex else 0
        val targetPointerId = if (event.pointerCount > 0) event.getPointerId(targetIndex) else 0
        val targetToolType = if (event.pointerCount > 0) mapToolType(event.getToolType(targetIndex)) else PointerToolType.UNKNOWN
        val targetX = if (event.pointerCount > 0) event.getX(targetIndex) else 0.0f
        val targetY = if (event.pointerCount > 0) event.getY(targetIndex) else 0.0f
        val targetPressure = if (event.pointerCount > 0) getAxisValueSafe(event, MotionEvent.AXIS_PRESSURE, targetIndex, event.getPressure(targetIndex)) else 0.0f

        val totalSamplesCount = (0 until event.pointerCount).sumOf { p ->
            (if (actionMasked == MotionEvent.ACTION_MOVE || actionMasked == MotionEvent.ACTION_HOVER_MOVE) event.historySize else 0) + 1
        }

        val detailsBuilder = StringBuilder()
        detailsBuilder.append("Pointers: ").append(event.pointerCount)
        detailsBuilder.append(", Samples: ").append(totalSamplesCount)
        detailsBuilder.append(", BtnState: 0x").append(buttonState.toString(16))
        if (scrollDeltaX != 0.0f || scrollDeltaY != 0.0f) {
            detailsBuilder.append(", Scroll: (").append(scrollDeltaX).append(", ").append(scrollDeltaY).append(")")
        }

        val log = TelemetryLog(
            timestamp = event.eventTime,
            action = pointerAction,
            pointerId = targetPointerId,
            toolType = targetToolType,
            x = targetX,
            y = targetY,
            pressure = targetPressure,
            sampleCount = totalSamplesCount,
            details = detailsBuilder.toString()
        )

        return MotionEventProcessResult(
            updatedActivePointers = activePointers,
            completedStrokes = completedStrokes,
            telemetryLog = log
        )
    }

    /**
     * Extracts historical coalesced samples plus the current sample for a pointer index.
     */
    private fun extractCoalescedSamples(event: MotionEvent, pointerIndex: Int): List<CoalescedSample> {
        val samples = mutableListOf<CoalescedSample>()

        val historySize = event.historySize
        if (historySize > 0) {
            for (h in 0 until historySize) {
                val hx = event.getHistoricalX(pointerIndex, h)
                val hy = event.getHistoricalY(pointerIndex, h)
                val hPressure = getHistoricalAxisValueSafe(event, MotionEvent.AXIS_PRESSURE, pointerIndex, h, 1.0f)
                val hTilt = getHistoricalAxisValueSafe(event, MotionEvent.AXIS_TILT, pointerIndex, h, 0.0f)
                val hOrientation = getHistoricalAxisValueSafe(event, MotionEvent.AXIS_ORIENTATION, pointerIndex, h, 0.0f)
                val hTouchMajor = getHistoricalAxisValueSafe(event, MotionEvent.AXIS_TOUCH_MAJOR, pointerIndex, h, 0.0f)
                val hTouchMinor = getHistoricalAxisValueSafe(event, MotionEvent.AXIS_TOUCH_MINOR, pointerIndex, h, 0.0f)
                val hTime = event.getHistoricalEventTime(h)

                samples.add(
                    CoalescedSample(
                        x = hx,
                        y = hy,
                        pressure = hPressure,
                        tilt = hTilt,
                        orientation = hOrientation,
                        touchMajor = hTouchMajor,
                        touchMinor = hTouchMinor,
                        timestamp = hTime
                    )
                )
            }
        }

        val x = event.getX(pointerIndex)
        val y = event.getY(pointerIndex)
        val pressure = getAxisValueSafe(event, MotionEvent.AXIS_PRESSURE, pointerIndex, event.getPressure(pointerIndex))
        val tilt = getAxisValueSafe(event, MotionEvent.AXIS_TILT, pointerIndex, 0.0f)
        val orientation = getAxisValueSafe(event, MotionEvent.AXIS_ORIENTATION, pointerIndex, 0.0f)
        val touchMajor = getAxisValueSafe(event, MotionEvent.AXIS_TOUCH_MAJOR, pointerIndex, 0.0f)
        val touchMinor = getAxisValueSafe(event, MotionEvent.AXIS_TOUCH_MINOR, pointerIndex, 0.0f)
        val time = event.eventTime

        samples.add(
            CoalescedSample(
                x = x,
                y = y,
                pressure = pressure,
                tilt = tilt,
                orientation = orientation,
                touchMajor = touchMajor,
                touchMinor = touchMinor,
                timestamp = time
            )
        )

        return samples
    }

    private fun getAxisValueSafe(event: MotionEvent, axis: Int, pointerIndex: Int, defaultValue: Float): Float {
        return try {
            val value = event.getAxisValue(axis, pointerIndex)
            if (value.isNaN()) defaultValue else value
        } catch (e: Exception) {
            defaultValue
        }
    }

    private fun getHistoricalAxisValueSafe(event: MotionEvent, axis: Int, pointerIndex: Int, pos: Int, defaultValue: Float): Float {
        return try {
            val value = event.getHistoricalAxisValue(axis, pointerIndex, pos)
            if (value.isNaN()) defaultValue else value
        } catch (e: Exception) {
            defaultValue
        }
    }

    private fun mapToolType(toolType: Int): PointerToolType {
        return when (toolType) {
            MotionEvent.TOOL_TYPE_FINGER -> PointerToolType.TOUCH
            MotionEvent.TOOL_TYPE_STYLUS -> PointerToolType.STYLUS
            MotionEvent.TOOL_TYPE_ERASER -> PointerToolType.ERASER
            MotionEvent.TOOL_TYPE_MOUSE -> PointerToolType.MOUSE
            else -> PointerToolType.UNKNOWN
        }
    }

    private fun mapPointerAction(actionMasked: Int): PointerAction {
        return when (actionMasked) {
            MotionEvent.ACTION_DOWN -> PointerAction.DOWN
            MotionEvent.ACTION_POINTER_DOWN -> PointerAction.POINTER_DOWN
            MotionEvent.ACTION_MOVE -> PointerAction.MOVE
            MotionEvent.ACTION_HOVER_MOVE -> PointerAction.HOVER_MOVE
            MotionEvent.ACTION_POINTER_UP -> PointerAction.POINTER_UP
            MotionEvent.ACTION_UP -> PointerAction.UP
            MotionEvent.ACTION_CANCEL -> PointerAction.CANCEL
            MotionEvent.ACTION_SCROLL -> PointerAction.SCROLL
            else -> PointerAction.UNKNOWN
        }
    }
}
