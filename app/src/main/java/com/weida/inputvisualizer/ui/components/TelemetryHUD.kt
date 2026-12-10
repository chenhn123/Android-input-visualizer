package com.weida.inputvisualizer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weida.inputvisualizer.BuildConfig
import com.weida.inputvisualizer.model.CoalescedSample
import com.weida.inputvisualizer.model.PointerAction
import com.weida.inputvisualizer.model.PointerInfo
import com.weida.inputvisualizer.model.PointerToolType
import com.weida.inputvisualizer.model.StrokePath
import com.weida.inputvisualizer.model.TelemetryLog
import com.weida.inputvisualizer.model.getPointerColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TelemetryHUD(
    activePointers: Map<Int, PointerInfo>,
    completedStrokes: List<StrokePath>,
    telemetryLogs: List<TelemetryLog>,
    modifier: Modifier = Modifier,
    onCloseHUD: (() -> Unit)? = null,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            // HUD Header with Close button if provided
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Analytics,
                        contentDescription = "Telemetry HUD",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Telemetry HUD",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val buildTypeLabel = if (BuildConfig.DEBUG) "Build: Debug" else "Build: Release"
                        Text(
                            text = "$buildTypeLabel (${BuildConfig.VERSION_NAME})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (onCloseHUD != null) {
                    IconButton(onClick = onCloseHUD) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close HUD",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 1. Canvas Statistics Header
            CanvasStatisticsHeader(
                activePointersCount = activePointers.size,
                completedStrokesCount = completedStrokes.size,
                telemetryLogs = telemetryLogs,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Tabs: Active Pointers & MotionEvent Log
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RadioButtonChecked,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text("Pointers (${activePointers.size})")
                        }
                    },
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.List,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text("Event Log (${telemetryLogs.size})")
                        }
                    },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when (selectedTabIndex) {
                    0 -> ActivePointersSection(activePointers = activePointers)
                    1 -> MotionEventLogSection(telemetryLogs = telemetryLogs)
                }
            }
        }
    }
}

/**
 * Header showing active pointers count, completed strokes count, and estimated sample rate / FPS summary.
 */
@Composable
private fun CanvasStatisticsHeader(
    activePointersCount: Int,
    completedStrokesCount: Int,
    telemetryLogs: List<TelemetryLog>,
) {
    val estimatedHz = remember(telemetryLogs) {
        val now = System.currentTimeMillis()
        val logsInLastSec = telemetryLogs.takeLast(50).filter { now - it.timestamp <= 1000 }
        if (logsInLastSec.size >= 2) {
            val totalSamples = logsInLastSec.sumOf { it.sampleCount }
            val timeSpanMs = (now - logsInLastSec.first().timestamp).coerceAtLeast(1)
            (totalSamples * 1000f / timeSpanMs).toInt()
        } else {
            0
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatCard(
            title = "Active",
            value = activePointersCount.toString(),
            icon = Icons.Rounded.TouchApp,
            color = MaterialTheme.colorScheme.primaryContainer,
            textColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            title = "Strokes",
            value = completedStrokesCount.toString(),
            icon = Icons.Rounded.Gesture,
            color = MaterialTheme.colorScheme.secondaryContainer,
            textColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            title = "Sample Rate",
            value = if (estimatedHz > 0) "$estimatedHz Hz" else "-- Hz",
            icon = Icons.Rounded.Speed,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            textColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.weight(1.2f),
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * List of active pointer telemetry badges showing full detail for each active pointer.
 */
@Composable
private fun ActivePointersSection(
    activePointers: Map<Int, PointerInfo>,
) {
    if (activePointers.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = "No Active Pointers",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Touch screen, write with stylus, or connect mouse to view live telemetry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(
                items = activePointers.values.toList(),
                key = { it.id },
            ) { pointer ->
                PointerBadgeCard(pointer = pointer)
            }
        }
    }
}

/**
 * Telemetry badge card for an individual active pointer.
 */
@Composable
private fun PointerBadgeCard(pointer: PointerInfo) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Header Row: Pointer ID Badge + Tool Type + Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // ID Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(pointer.color)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "ID: #${pointer.id}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                            ),
                            color = Color.Black,
                        )
                    }

                    // Tool Type Icon + Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = getToolTypeIcon(pointer.toolType),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = pointer.toolType.name,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Action Tag
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = pointer.lastAction.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            // Coordinates Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "X: ${String.format(Locale.US, "%.1f", pointer.x)} px",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Y: ${String.format(Locale.US, "%.1f", pointer.y)} px",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Samples: ${pointer.history.size}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Pressure Meter Bar
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Pressure",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${(pointer.pressure * 100).toInt()}% (${String.format(Locale.US, "%.2f", pointer.pressure)})",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = pointer.color,
                    )
                }
                LinearProgressIndicator(
                    progress = { pointer.pressure.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = pointer.color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )
            }

            // Tilt & Orientation + Contact Dimensions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val tiltDegrees = Math.toDegrees(pointer.tilt.toDouble()).toFloat()
                val orientationDegrees = Math.toDegrees(pointer.orientation.toDouble()).toFloat()

                Column {
                    Text(
                        text = "Tilt: ${String.format(Locale.US, "%.1f", tiltDegrees)}°",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Orient: ${String.format(Locale.US, "%.1f", orientationDegrees)}°",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Touch Major: ${String.format(Locale.US, "%.1f", pointer.touchMajor)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Touch Minor: ${String.format(Locale.US, "%.1f", pointer.touchMinor)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Button State Badges & Scroll Deltas (if applicable)
            val hasStylusButtons = pointer.stylusPrimaryButton || pointer.stylusSecondaryButton
            val hasMouseButtons = pointer.mousePrimaryButton || pointer.mouseSecondaryButton || pointer.mouseMiddleButton
            val hasScrollDelta = pointer.scrollDeltaX != 0f || pointer.scrollDeltaY != 0f

            if (hasStylusButtons || hasMouseButtons || hasScrollDelta) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (pointer.stylusPrimaryButton) {
                        ButtonBadge(text = "Stylus Barrel 1", color = Color(0xFFAB47BC))
                    }
                    if (pointer.stylusSecondaryButton) {
                        ButtonBadge(text = "Stylus Barrel 2", color = Color(0xFFE040FB))
                    }
                    if (pointer.mousePrimaryButton) {
                        ButtonBadge(text = "Mouse Left", color = Color(0xFF3F51B5))
                    }
                    if (pointer.mouseSecondaryButton) {
                        ButtonBadge(text = "Mouse Right", color = Color(0xFFFF9800))
                    }
                    if (pointer.mouseMiddleButton) {
                        ButtonBadge(text = "Mouse Middle", color = Color(0xFF4CAF50))
                    }
                    if (hasScrollDelta) {
                        ButtonBadge(
                            text = "Scroll ΔX:${String.format(Locale.US, "%.1f", pointer.scrollDeltaX)} ΔY:${String.format(Locale.US, "%.1f", pointer.scrollDeltaY)}",
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ButtonBadge(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.2f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
            ),
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

/**
 * Scrollable list of recent MotionEvent logs.
 */
@Composable
private fun MotionEventLogSection(
    telemetryLogs: List<TelemetryLog>,
) {
    if (telemetryLogs.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No MotionEvents recorded yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        val dateFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize(),
            reverseLayout = true,
        ) {
            items(
                items = telemetryLogs.asReversed(),
                key = { it.id },
            ) { log ->
                LogItemCard(log = log, timeString = dateFormat.format(Date(log.timestamp)))
            }
        }
    }
}

@Composable
private fun LogItemCard(log: TelemetryLog, timeString: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Action chip
                    Text(
                        text = log.action.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = getActionColor(log.action),
                    )

                    Text(
                        text = "ID:#${log.pointerId}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Icon(
                        imageVector = getToolTypeIcon(log.toolType),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${log.details} | (${String.format(Locale.US, "%.0f", log.x)}, ${String.format(Locale.US, "%.0f", log.y)})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (log.sampleCount > 1) {
                    Text(
                        text = "${log.sampleCount} samples",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

private fun getToolTypeIcon(toolType: PointerToolType): ImageVector {
    return when (toolType) {
        PointerToolType.TOUCH -> Icons.Rounded.TouchApp
        PointerToolType.STYLUS -> Icons.Rounded.Edit
        PointerToolType.ERASER -> Icons.Rounded.AutoFixHigh
        PointerToolType.MOUSE -> Icons.Rounded.Mouse
        PointerToolType.UNKNOWN -> Icons.AutoMirrored.Rounded.Help
    }
}

private fun getActionColor(action: PointerAction): Color {
    return when (action) {
        PointerAction.DOWN, PointerAction.POINTER_DOWN -> Color(0xFF00E676) // Bright Green
        PointerAction.MOVE -> Color(0xFF29B6F6) // Light Blue
        PointerAction.HOVER_MOVE -> Color(0xFFE040FB) // Purple
        PointerAction.POINTER_UP, PointerAction.UP -> Color(0xFFFF9800) // Orange
        PointerAction.CANCEL -> Color(0xFFFF5252) // Red
        PointerAction.SCROLL -> Color(0xFFFFEB3B) // Yellow
        PointerAction.UNKNOWN -> Color.Gray
    }
}

@Preview
@Composable
fun TelemetryHUDPreview() {
    MaterialTheme {
        val sampleColor = getPointerColor(0, PointerToolType.TOUCH)
        val activePointers = mapOf(
            0 to PointerInfo(
                id = 0,
                toolType = PointerToolType.STYLUS,
                x = 420.5f,
                y = 850.2f,
                pressure = 0.75f,
                tilt = 0.5f,
                orientation = 1.2f,
                touchMajor = 45f,
                touchMinor = 30f,
                stylusPrimaryButton = true,
                color = sampleColor,
                history = listOf(
                    CoalescedSample(400f, 800f, 0.5f),
                    CoalescedSample(420.5f, 850.2f, 0.75f),
                ),
                lastAction = PointerAction.MOVE,
            ),
        )

        val telemetryLogs = listOf(
            TelemetryLog(
                timestamp = System.currentTimeMillis(),
                action = PointerAction.MOVE,
                pointerId = 0,
                toolType = PointerToolType.STYLUS,
                x = 420.5f,
                y = 850.2f,
                pressure = 0.75f,
                sampleCount = 4,
                details = "Stylus Move",
            ),
        )

        TelemetryHUD(
            activePointers = activePointers,
            completedStrokes = emptyList(),
            telemetryLogs = telemetryLogs,
            modifier = Modifier
                .width(360.dp)
                .height(600.dp),
        )
    }
}
