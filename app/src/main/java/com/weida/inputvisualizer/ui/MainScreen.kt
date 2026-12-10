package com.weida.inputvisualizer.ui

import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.weida.inputvisualizer.ui.canvas.VisualizerCanvas
import com.weida.inputvisualizer.ui.components.CanvasToolbar
import com.weida.inputvisualizer.ui.components.TelemetryHUD
import com.weida.inputvisualizer.viewmodel.InputVisualizerUiState

@Composable
fun MainScreen(
    uiState: InputVisualizerUiState,
    onMotionEvent: (MotionEvent) -> Unit,
    onClearCanvas: () -> Unit,
    onUndoLastStroke: () -> Unit,
    onToggleSamplePoints: () -> Unit,
    onTogglePrecisionGrid: () -> Unit,
    onToggleTelemetryHUD: () -> Unit,
    onTogglePureCanvasMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 600.dp

        if (isExpandedScreen) {
            // Tablet / Foldable Mode: Side-by-side 2-pane layout
            ExpandedMainScreenLayout(
                uiState = uiState,
                onMotionEvent = onMotionEvent,
                onClearCanvas = onClearCanvas,
                onUndoLastStroke = onUndoLastStroke,
                onToggleSamplePoints = onToggleSamplePoints,
                onTogglePrecisionGrid = onTogglePrecisionGrid,
                onToggleTelemetryHUD = onToggleTelemetryHUD,
                onTogglePureCanvasMode = onTogglePureCanvasMode,
            )
        } else {
            // Phone Mode: Compact full canvas with floating HUD overlay
            CompactMainScreenLayout(
                uiState = uiState,
                onMotionEvent = onMotionEvent,
                onClearCanvas = onClearCanvas,
                onUndoLastStroke = onUndoLastStroke,
                onToggleSamplePoints = onToggleSamplePoints,
                onTogglePrecisionGrid = onTogglePrecisionGrid,
                onToggleTelemetryHUD = onToggleTelemetryHUD,
                onTogglePureCanvasMode = onTogglePureCanvasMode,
            )
        }
    }
}

/**
 * Compact Phone Layout: Canvas fills screen, floating toolbar at top, overlay Telemetry HUD bottom sheet.
 */
@Composable
private fun CompactMainScreenLayout(
    uiState: InputVisualizerUiState,
    onMotionEvent: (MotionEvent) -> Unit,
    onClearCanvas: () -> Unit,
    onUndoLastStroke: () -> Unit,
    onToggleSamplePoints: () -> Unit,
    onTogglePrecisionGrid: () -> Unit,
    onToggleTelemetryHUD: () -> Unit,
    onTogglePureCanvasMode: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)),
    ) {
        // 1. Visualizer Canvas
        VisualizerCanvas(
            activePointers = uiState.activePointers,
            completedStrokes = uiState.completedStrokes,
            showSamplePoints = uiState.showSamplePoints,
            showPrecisionGrid = uiState.showPrecisionGrid,
            onMotionEvent = onMotionEvent,
            modifier = Modifier.fillMaxSize(),
        )

        // 2. Floating Toolbar (Top Center)
        CanvasToolbar(
            showSamplePoints = uiState.showSamplePoints,
            showPrecisionGrid = uiState.showPrecisionGrid,
            showTelemetryHUD = uiState.showTelemetryHUD,
            pureCanvasMode = uiState.pureCanvasMode,
            onClear = onClearCanvas,
            onUndo = onUndoLastStroke,
            onToggleSamplePoints = onToggleSamplePoints,
            onTogglePrecisionGrid = onTogglePrecisionGrid,
            onToggleTelemetryHUD = onToggleTelemetryHUD,
            onTogglePureCanvasMode = onTogglePureCanvasMode,
            modifier = Modifier
                .align(if (uiState.pureCanvasMode) Alignment.TopEnd else Alignment.TopCenter)
                .then(if (!uiState.pureCanvasMode) Modifier.statusBarsPadding() else Modifier)
                .padding(top = 8.dp),
        )

        // 3. Overlay Telemetry HUD (Bottom Card / Sheet for Phone)
        AnimatedVisibility(
            visible = uiState.showTelemetryHUD && !uiState.pureCanvasMode,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            TelemetryHUD(
                activePointers = uiState.activePointers,
                completedStrokes = uiState.completedStrokes,
                telemetryLogs = uiState.telemetryLogs,
                onCloseHUD = onToggleTelemetryHUD,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Expanded Tablet / Foldable Layout: Side-by-side 2-pane adaptive layout.
 */
@Composable
private fun ExpandedMainScreenLayout(
    uiState: InputVisualizerUiState,
    onMotionEvent: (MotionEvent) -> Unit,
    onClearCanvas: () -> Unit,
    onUndoLastStroke: () -> Unit,
    onToggleSamplePoints: () -> Unit,
    onTogglePrecisionGrid: () -> Unit,
    onToggleTelemetryHUD: () -> Unit,
    onTogglePureCanvasMode: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)),
    ) {
        // Main Pane: Visualizer Canvas + Canvas Toolbar
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            VisualizerCanvas(
                activePointers = uiState.activePointers,
                completedStrokes = uiState.completedStrokes,
                showSamplePoints = uiState.showSamplePoints,
                showPrecisionGrid = uiState.showPrecisionGrid,
                onMotionEvent = onMotionEvent,
                modifier = Modifier.fillMaxSize(),
            )

            CanvasToolbar(
                showSamplePoints = uiState.showSamplePoints,
                showPrecisionGrid = uiState.showPrecisionGrid,
                showTelemetryHUD = uiState.showTelemetryHUD,
                pureCanvasMode = uiState.pureCanvasMode,
                onClear = onClearCanvas,
                onUndo = onUndoLastStroke,
                onToggleSamplePoints = onToggleSamplePoints,
                onTogglePrecisionGrid = onTogglePrecisionGrid,
                onToggleTelemetryHUD = onToggleTelemetryHUD,
                onTogglePureCanvasMode = onTogglePureCanvasMode,
                modifier = Modifier
                    .align(if (uiState.pureCanvasMode) Alignment.TopEnd else Alignment.TopCenter)
                    .then(if (!uiState.pureCanvasMode) Modifier.statusBarsPadding() else Modifier)
                    .padding(top = 12.dp),
            )
        }

        // Side Pane: Persistent Telemetry HUD (360dp width)
        AnimatedVisibility(
            visible = uiState.showTelemetryHUD && !uiState.pureCanvasMode,
            enter = slideInHorizontally { it } + fadeIn(),
            exit = slideOutHorizontally { it } + fadeOut(),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .width(360.dp)
                    .fillMaxHeight()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
            ) {
                TelemetryHUD(
                    activePointers = uiState.activePointers,
                    completedStrokes = uiState.completedStrokes,
                    telemetryLogs = uiState.telemetryLogs,
                    onCloseHUD = onToggleTelemetryHUD,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Preview(name = "Phone Mode", widthDp = 360, heightDp = 780)
@Composable
fun MainScreenPhonePreview() {
    MaterialTheme {
        MainScreen(
            uiState = InputVisualizerUiState(),
            onMotionEvent = {},
            onClearCanvas = {},
            onUndoLastStroke = {},
            onToggleSamplePoints = {},
            onTogglePrecisionGrid = {},
            onToggleTelemetryHUD = {},
            onTogglePureCanvasMode = {},
        )
    }
}

@Preview(name = "Tablet Mode", widthDp = 1280, heightDp = 800)
@Composable
fun MainScreenTabletPreview() {
    MaterialTheme {
        MainScreen(
            uiState = InputVisualizerUiState(showTelemetryHUD = true),
            onMotionEvent = {},
            onClearCanvas = {},
            onUndoLastStroke = {},
            onToggleSamplePoints = {},
            onTogglePrecisionGrid = {},
            onToggleTelemetryHUD = {},
            onTogglePureCanvasMode = {},
        )
    }
}
