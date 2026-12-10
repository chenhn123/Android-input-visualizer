package com.weida.inputvisualizer

import com.weida.inputvisualizer.model.PointerToolType
import com.weida.inputvisualizer.model.TOUCH_COLOR_PALETTE
import com.weida.inputvisualizer.model.getPointerColor
import com.weida.inputvisualizer.viewmodel.InputVisualizerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InputVisualizerUnitTest {

    @Test
    fun testPointerColorGenerator() {
        val color0 = getPointerColor(0, PointerToolType.TOUCH)
        val color1 = getPointerColor(1, PointerToolType.TOUCH)
        assertEquals(TOUCH_COLOR_PALETTE[0], color0)
        assertEquals(TOUCH_COLOR_PALETTE[1], color1)

        val stylusNib = getPointerColor(0, PointerToolType.STYLUS)
        val stylusBarrel = getPointerColor(0, PointerToolType.STYLUS, stylusPrimaryBtn = true)
        val stylusSecondary = getPointerColor(0, PointerToolType.STYLUS, stylusSecondaryBtn = true)
        assertNotEquals(stylusNib, stylusBarrel)
        assertNotEquals(stylusNib, stylusSecondary)

        val eraserColor = getPointerColor(0, PointerToolType.ERASER)
        assertEquals(com.weida.inputvisualizer.model.STYLUS_ERASER_COLOR, eraserColor)

        val mousePrimary = getPointerColor(0, PointerToolType.MOUSE, mousePrimaryBtn = true)
        assertEquals(com.weida.inputvisualizer.model.MOUSE_PRIMARY_COLOR, mousePrimary)
    }

    @Test
    fun testViewModelStateTogglesAndClear() {
        val viewModel = InputVisualizerViewModel()

        assertTrue(viewModel.uiState.value.showSamplePoints)
        viewModel.toggleSamplePoints()
        assertFalse(viewModel.uiState.value.showSamplePoints)

        assertTrue(viewModel.uiState.value.showPrecisionGrid)
        viewModel.togglePrecisionGrid()
        assertFalse(viewModel.uiState.value.showPrecisionGrid)

        assertTrue(viewModel.uiState.value.showTelemetryHUD)
        viewModel.toggleTelemetryHUD()
        assertFalse(viewModel.uiState.value.showTelemetryHUD)

        assertFalse(viewModel.uiState.value.pureCanvasMode)
        viewModel.togglePureCanvasMode()
        assertTrue(viewModel.uiState.value.pureCanvasMode)

        viewModel.clearCanvas()
        assertTrue(viewModel.uiState.value.activePointers.isEmpty())
        assertTrue(viewModel.uiState.value.completedStrokes.isEmpty())
    }
}
