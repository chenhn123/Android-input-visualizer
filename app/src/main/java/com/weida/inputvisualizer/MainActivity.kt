package com.weida.inputvisualizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weida.inputvisualizer.ui.MainScreen
import com.weida.inputvisualizer.ui.theme.InputvisualizerTheme
import com.weida.inputvisualizer.viewmodel.InputVisualizerViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: InputVisualizerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            InputvisualizerTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // System bar visibility handling when pureCanvasMode is toggled
                val windowInsetsController = remember(window) {
                    WindowCompat.getInsetsController(window, window.decorView)
                }

                LaunchedEffect(uiState.pureCanvasMode) {
                    if (uiState.pureCanvasMode) {
                        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
                        windowInsetsController.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    } else {
                        windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MainScreen(
                        uiState = uiState,
                        onMotionEvent = viewModel::onMotionEvent,
                        onClearCanvas = viewModel::clearCanvas,
                        onUndoLastStroke = viewModel::undoLastStroke,
                        onToggleSamplePoints = viewModel::toggleSamplePoints,
                        onTogglePrecisionGrid = viewModel::togglePrecisionGrid,
                        onToggleTelemetryHUD = viewModel::toggleTelemetryHUD,
                        onTogglePureCanvasMode = viewModel::togglePureCanvasMode,
                    )
                }
            }
        }
    }
}
