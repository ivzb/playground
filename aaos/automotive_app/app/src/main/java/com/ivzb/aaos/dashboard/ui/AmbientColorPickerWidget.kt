package com.ivzb.aaos.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivzb.aaos.dashboard.data.binder.BinderConnectionState
import com.ivzb.aaos.dashboard.ui.theme.DashboardTheme

enum class AmbientPreset(val label: String, val color: Color) {
    RED("Red", Color.Red),
    GREEN("Green", Color.Green),
    BLUE("Blue", Color.Blue),
    CYAN("Cyan", Color.Cyan),
    MAGENTA("Magenta", Color.Magenta),
    YELLOW("Yellow", Color.Yellow),
}

private val SwatchTouchTarget = 56.dp
private val SelectionRingWidth = 4.dp
private val SelectionRingGap = 3.dp
private val PickerShape = RoundedCornerShape(32.dp)
private const val DISABLED_ALPHA = 0.38f

@Composable
fun AmbientColorPickerWidget(
    selectedColor: Color?,
    connection: BinderConnectionState,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = connection != BinderConnectionState.UNAVAILABLE &&
        connection != BinderConnectionState.DISCONNECTED
    val selectedPreset = AmbientPreset.entries.firstOrNull { it.color == selectedColor }

    Surface(modifier = modifier, shape = PickerShape, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Ambient lighting",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ConnectionBadge(connection)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AmbientPreset.entries.forEach { preset ->
                    key(preset) {
                        AmbientSwatch(
                            preset = preset,
                            selected = preset == selectedPreset,
                            enabled = enabled,
                            onSelected = onColorSelected,
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = when {
                        connection == BinderConnectionState.UNAVAILABLE -> "Lighting controller not available"
                        selectedPreset == null -> "Tap a colour to set the cabin lighting"
                        connection != BinderConnectionState.CONNECTED -> "${selectedPreset.label} · applies when controller connects"
                        else -> "${selectedPreset.label} cabin lighting"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AmbientSwatch(
    preset: AmbientPreset,
    selected: Boolean,
    enabled: Boolean,
    onSelected: (Color) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(SwatchTouchTarget)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .clip(CircleShape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = { onSelected(preset.color) },
            )
            .semantics { contentDescription = "${preset.label} ambient lighting" }
            .border(
                width = SelectionRingWidth,
                color = if (selected) Color.White else Color.Transparent,
                shape = CircleShape,
            )
            .padding(SelectionRingWidth + SelectionRingGap)
            .clip(CircleShape)
            .background(preset.color)
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.28f), shape = CircleShape),
    )
}

@Preview(widthDp = 480)
@Composable
private fun AmbientColorPickerWidgetPreview() {
    DashboardTheme {
        AmbientColorPickerWidget(
            selectedColor = AmbientPreset.CYAN.color,
            connection = BinderConnectionState.CONNECTED,
            onColorSelected = {},
        )
    }
}
