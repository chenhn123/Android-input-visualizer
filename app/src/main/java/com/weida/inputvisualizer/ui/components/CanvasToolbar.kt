package com.weida.inputvisualizer.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridOff
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun CanvasToolbar(
    showSamplePoints: Boolean,
    showPrecisionGrid: Boolean,
    showTelemetryHUD: Boolean,
    pureCanvasMode: Boolean,
    onClear: () -> Unit,
    onUndo: () -> Unit,
    onToggleSamplePoints: () -> Unit,
    onTogglePrecisionGrid: () -> Unit,
    onToggleTelemetryHUD: () -> Unit,
    onTogglePureCanvasMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        // Main Floating Toolbar (Visible when NOT in Pure Canvas Mode)
        AnimatedVisibility(
            visible = !pureCanvasMode,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.padding(8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    // Clear Canvas Button
                    ToolbarIconButton(
                        onClick = onClear,
                        tooltipText = "Clear Canvas",
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Clear Canvas",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }

                    // Undo Last Stroke
                    ToolbarIconButton(
                        onClick = onUndo,
                        tooltipText = "Undo Stroke",
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo Stroke",
                        )
                    }

                    // Toggle Sample Nodes
                    ToolbarToggleButton(
                        checked = showSamplePoints,
                        onCheckedChange = { onToggleSamplePoints() },
                        tooltipText = if (showSamplePoints) "Hide Sample Nodes" else "Show Sample Nodes",
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Grain,
                            contentDescription = "Toggle Sample Nodes",
                        )
                    }

                    // Toggle Precision Grid
                    ToolbarToggleButton(
                        checked = showPrecisionGrid,
                        onCheckedChange = { onTogglePrecisionGrid() },
                        tooltipText = if (showPrecisionGrid) "Hide Edge Grid" else "Show Edge Grid",
                    ) {
                        Icon(
                            imageVector = if (showPrecisionGrid) Icons.Rounded.GridOn else Icons.Rounded.GridOff,
                            contentDescription = "Toggle Edge Grid",
                        )
                    }

                    // Toggle Telemetry HUD
                    ToolbarToggleButton(
                        checked = showTelemetryHUD,
                        onCheckedChange = { onToggleTelemetryHUD() },
                        tooltipText = if (showTelemetryHUD) "Hide Telemetry HUD" else "Show Telemetry HUD",
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Analytics,
                            contentDescription = "Toggle Telemetry HUD",
                        )
                    }

                    // Toggle Pure Canvas Mode
                    ToolbarIconButton(
                        onClick = onTogglePureCanvasMode,
                        tooltipText = "Enter Pure Canvas Mode",
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Enter Pure Canvas Mode",
                        )
                    }
                }
            }
        }

        // Minimal Exit Button (Visible ONLY in Pure Canvas Mode)
        AnimatedVisibility(
            visible = pureCanvasMode,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
        ) {
            FloatingActionButton(
                onClick = onTogglePureCanvasMode,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FullscreenExit,
                    contentDescription = "Exit Pure Canvas Mode",
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolbarIconButton(
    onClick: () -> Unit,
    tooltipText: String,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            PlainTooltip {
                Text(text = tooltipText)
            }
        },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onClick) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolbarToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tooltipText: String,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            PlainTooltip {
                Text(text = tooltipText)
            }
        },
        state = rememberTooltipState(),
    ) {
        FilledIconToggleButton(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = IconButtonDefaults.filledIconToggleButtonColors(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            content()
        }
    }
}

@Preview
@Composable
fun CanvasToolbarPreview() {
    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            CanvasToolbar(
                showSamplePoints = true,
                showPrecisionGrid = true,
                showTelemetryHUD = true,
                pureCanvasMode = false,
                onClear = {},
                onUndo = {},
                onToggleSamplePoints = {},
                onTogglePrecisionGrid = {},
                onToggleTelemetryHUD = {},
                onTogglePureCanvasMode = {},
            )
        }
    }
}
