package com.weida.inputvisualizer.viewmodel

import android.view.MotionEvent
import androidx.lifecycle.ViewModel
import com.weida.inputvisualizer.input.MotionEventProcessor
import com.weida.inputvisualizer.model.PointerInfo
import com.weida.inputvisualizer.model.StrokePath
import com.weida.inputvisualizer.model.TelemetryLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class InputVisualizerUiState(
    val activePointers: Map<Int, PointerInfo> = emptyMap(),
    val completedStrokes: List<StrokePath> = emptyList(),
    val telemetryLogs: List<TelemetryLog> = emptyList(),
    val showSamplePoints: Boolean = true,
    val showPrecisionGrid: Boolean = true,
    val showTelemetryHUD: Boolean = true,
    val pureCanvasMode: Boolean = false
)

class InputVisualizerViewModel(
    private val processor: MotionEventProcessor = MotionEventProcessor()
) : ViewModel() {

    private val _uiState = MutableStateFlow(InputVisualizerUiState())
    val uiState: StateFlow<InputVisualizerUiState> = _uiState.asStateFlow()

    val activePointers: Map<Int, PointerInfo>
        get() = _uiState.value.activePointers

    val completedStrokes: List<StrokePath>
        get() = _uiState.value.completedStrokes

    val telemetryLogs: List<TelemetryLog>
        get() = _uiState.value.telemetryLogs

    val showSamplePoints: Boolean
        get() = _uiState.value.showSamplePoints

    val showPrecisionGrid: Boolean
        get() = _uiState.value.showPrecisionGrid

    val showTelemetryHUD: Boolean
        get() = _uiState.value.showTelemetryHUD

    val pureCanvasMode: Boolean
        get() = _uiState.value.pureCanvasMode

    fun onMotionEvent(event: MotionEvent) {
        _uiState.update { currentState ->
            val result = processor.process(
                event = event,
                currentActivePointers = currentState.activePointers,
                currentCompletedStrokes = currentState.completedStrokes
            )

            // Keep recent 100 event logs
            val updatedLogs = (currentState.telemetryLogs + result.telemetryLog).takeLast(100)

            currentState.copy(
                activePointers = result.updatedActivePointers,
                completedStrokes = result.completedStrokes,
                telemetryLogs = updatedLogs
            )
        }
    }

    fun clearCanvas() {
        _uiState.update { currentState ->
            currentState.copy(
                activePointers = emptyMap(),
                completedStrokes = emptyList()
            )
        }
    }

    fun undoLastStroke() {
        _uiState.update { currentState ->
            if (currentState.completedStrokes.isNotEmpty()) {
                currentState.copy(
                    completedStrokes = currentState.completedStrokes.dropLast(1)
                )
            } else {
                currentState
            }
        }
    }

    fun toggleSamplePoints() {
        _uiState.update { currentState ->
            currentState.copy(showSamplePoints = !currentState.showSamplePoints)
        }
    }

    fun togglePrecisionGrid() {
        _uiState.update { currentState ->
            currentState.copy(showPrecisionGrid = !currentState.showPrecisionGrid)
        }
    }

    fun toggleTelemetryHUD() {
        _uiState.update { currentState ->
            currentState.copy(showTelemetryHUD = !currentState.showTelemetryHUD)
        }
    }

    fun togglePureCanvasMode() {
        _uiState.update { currentState ->
            currentState.copy(pureCanvasMode = !currentState.pureCanvasMode)
        }
    }
}
