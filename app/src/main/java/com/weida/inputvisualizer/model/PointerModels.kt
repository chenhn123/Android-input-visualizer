package com.weida.inputvisualizer.model

import androidx.compose.ui.graphics.Color

enum class PointerToolType {
    TOUCH,
    STYLUS,
    ERASER,
    MOUSE,
    UNKNOWN
}

enum class PointerAction {
    DOWN,
    POINTER_DOWN,
    MOVE,
    HOVER_MOVE,
    POINTER_UP,
    UP,
    CANCEL,
    SCROLL,
    UNKNOWN
}

data class CoalescedSample(
    val x: Float,
    val y: Float,
    val pressure: Float = 1.0f,
    val tilt: Float = 0.0f,
    val orientation: Float = 0.0f,
    val touchMajor: Float = 0.0f,
    val touchMinor: Float = 0.0f,
    val timestamp: Long = System.currentTimeMillis()
)

data class PointerInfo(
    val id: Int,
    val toolType: PointerToolType,
    val x: Float,
    val y: Float,
    val pressure: Float = 1.0f,
    val tilt: Float = 0.0f,
    val orientation: Float = 0.0f,
    val touchMajor: Float = 0.0f,
    val touchMinor: Float = 0.0f,
    val stylusPrimaryButton: Boolean = false,
    val stylusSecondaryButton: Boolean = false,
    val mousePrimaryButton: Boolean = false,
    val mouseSecondaryButton: Boolean = false,
    val mouseMiddleButton: Boolean = false,
    val scrollDeltaX: Float = 0.0f,
    val scrollDeltaY: Float = 0.0f,
    val color: Color,
    val history: List<CoalescedSample> = emptyList(),
    val lastAction: PointerAction = PointerAction.UNKNOWN
)

data class StrokePath(
    val id: String,
    val pointerId: Int,
    val toolType: PointerToolType,
    val color: Color,
    val points: List<CoalescedSample>,
    val isCompleted: Boolean = false
)

data class TelemetryLog(
    val id: Long = System.nanoTime(),
    val timestamp: Long,
    val action: PointerAction,
    val pointerId: Int,
    val toolType: PointerToolType,
    val x: Float,
    val y: Float,
    val pressure: Float,
    val sampleCount: Int,
    val details: String
)

// Palette of vibrant colors for Touch IDs
val TOUCH_COLOR_PALETTE = listOf(
    Color(0xFF00E5FF), // Cyan
    Color(0xFFFF4081), // Pink / Magenta
    Color(0xFF7C4DFF), // Deep Purple / Violet
    Color(0xFF76FF03), // Lime Green
    Color(0xFFFFAB00), // Amber / Gold
    Color(0xFFFF6D00), // Orange
    Color(0xFF00E676), // Bright Teal
    Color(0xFFE040FB), // Electric Purple
    Color(0xFFFF1744), // Crimson
    Color(0xFF1DE9B6)  // Turquoise
)

// Stylus colors
val STYLUS_NIB_COLOR = Color(0xFF29B6F6) // Bright Cyan Blue
val STYLUS_BARREL_COLOR = Color(0xFFAB47BC) // Purple
val STYLUS_ERASER_COLOR = Color(0xFFFF5252) // Soft Coral Red

// Mouse colors
val MOUSE_PRIMARY_COLOR = Color(0xFF3F51B5) // Indigo
val MOUSE_SECONDARY_COLOR = Color(0xFFFF9800) // Orange
val MOUSE_MIDDLE_COLOR = Color(0xFF4CAF50) // Green
val MOUSE_DEFAULT_COLOR = Color(0xFF607D8B) // Blue Grey

/**
 * Returns a distinct color based on pointer ID, tool type, and button states.
 */
fun getPointerColor(
    pointerId: Int,
    toolType: PointerToolType,
    stylusPrimaryBtn: Boolean = false,
    stylusSecondaryBtn: Boolean = false,
    mousePrimaryBtn: Boolean = false,
    mouseSecondaryBtn: Boolean = false,
    mouseMiddleBtn: Boolean = false
): Color {
    return when (toolType) {
        PointerToolType.TOUCH -> {
            val index = (pointerId % TOUCH_COLOR_PALETTE.size + TOUCH_COLOR_PALETTE.size) % TOUCH_COLOR_PALETTE.size
            TOUCH_COLOR_PALETTE[index]
        }
        PointerToolType.STYLUS -> {
            when {
                stylusSecondaryBtn -> Color(0xFFE040FB)
                stylusPrimaryBtn -> STYLUS_BARREL_COLOR
                else -> STYLUS_NIB_COLOR
            }
        }
        PointerToolType.ERASER -> STYLUS_ERASER_COLOR
        PointerToolType.MOUSE -> {
            when {
                mousePrimaryBtn -> MOUSE_PRIMARY_COLOR
                mouseSecondaryBtn -> MOUSE_SECONDARY_COLOR
                mouseMiddleBtn -> MOUSE_MIDDLE_COLOR
                else -> MOUSE_DEFAULT_COLOR
            }
        }
        PointerToolType.UNKNOWN -> {
            val index = (pointerId % TOUCH_COLOR_PALETTE.size + TOUCH_COLOR_PALETTE.size) % TOUCH_COLOR_PALETTE.size
            TOUCH_COLOR_PALETTE[index]
        }
    }
}
