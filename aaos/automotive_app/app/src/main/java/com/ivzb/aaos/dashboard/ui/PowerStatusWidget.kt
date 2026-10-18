package com.ivzb.aaos.dashboard.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ivzb.aaos.dashboard.data.power.VehiclePowerMode
import com.ivzb.aaos.dashboard.ui.theme.DashboardTheme

private val WidgetHeight = 96.dp
private val WidgetShape = RoundedCornerShape(24.dp)
private const val COLOR_ANIMATION_MS = 400

private val EcoYellow = Color(0xFFFFD600)
private val EcoBackground = Color(0xFF2B2600)

@Immutable
private data class PowerStatusStyle(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val background: Color,
    val border: Color,
    val titleColor: Color,
    val batteryFill: Float,
)

private fun hz(sampleIntervalMs: Long): Long = 1_000L / sampleIntervalMs

@Composable
private fun VehiclePowerMode.style(): PowerStatusStyle = when (this) {
    VehiclePowerMode.Normal -> PowerStatusStyle(
        title = "Power normal",
        subtitle = "Full-rate telemetry · ${hz(SPEED_SAMPLE_NORMAL_MS)} Hz",
        accent = MaterialTheme.colorScheme.primary,
        background = MaterialTheme.colorScheme.surface,
        border = Color.Transparent,
        titleColor = MaterialTheme.colorScheme.onSurface,
        batteryFill = 1f,
    )

    VehiclePowerMode.BatterySaver -> PowerStatusStyle(
        title = "Eco Throttle Enabled",
        subtitle = "Low 12V battery · telemetry limited to ${hz(SPEED_SAMPLE_BATTERY_SAVER_MS)} Hz",
        accent = EcoYellow,
        background = EcoBackground,
        border = EcoYellow,
        titleColor = EcoYellow,
        batteryFill = 0.2f,
    )

    VehiclePowerMode.GarageMode -> PowerStatusStyle(
        title = "Garage Mode",
        subtitle = "Ignition off · telemetry suspended",
        accent = MaterialTheme.colorScheme.onSurfaceVariant,
        background = MaterialTheme.colorScheme.background,
        border = MaterialTheme.colorScheme.outline,
        titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
        batteryFill = 0f,
    )
}

@Composable
fun PowerStatusWidget(mode: VehiclePowerMode, modifier: Modifier = Modifier) {
    val style = mode.style()
    val background by animateColorAsState(style.background, tween(COLOR_ANIMATION_MS), label = "powerBackground")
    val accent by animateColorAsState(style.accent, tween(COLOR_ANIMATION_MS), label = "powerAccent")
    val border by animateColorAsState(style.border, tween(COLOR_ANIMATION_MS), label = "powerBorder")
    val titleColor by animateColorAsState(style.titleColor, tween(COLOR_ANIMATION_MS), label = "powerTitle")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(WidgetHeight)
            .clip(WidgetShape)
            .background(background)
            .border(width = 2.dp, color = border, shape = WidgetShape)
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "${style.title}. ${style.subtitle}"
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(12.dp)
                .fillMaxHeight()
                .background(accent),
        )
        BatteryGlyph(
            fill = style.batteryFill,
            color = accent,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .size(width = 44.dp, height = 24.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = style.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = style.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BatteryGlyph(fill: Float, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 3.dp.toPx()
        val tipWidth = 4.dp.toPx()
        val bodyWidth = size.width - tipWidth
        val corner = CornerRadius(4.dp.toPx())

        drawRoundRect(color = color, size = Size(bodyWidth, size.height), cornerRadius = corner, style = Stroke(stroke))
        drawRoundRect(
            color = color,
            topLeft = Offset(bodyWidth, size.height * 0.3f),
            size = Size(tipWidth, size.height * 0.4f),
            cornerRadius = CornerRadius(2.dp.toPx()),
        )
        val inset = stroke * 1.5f
        if (fill > 0f) {
            drawRoundRect(
                color = color,
                topLeft = Offset(inset, inset),
                size = Size((bodyWidth - inset * 2) * fill.coerceIn(0f, 1f), size.height - inset * 2),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
    }
}

@Preview(widthDp = 640)
@Composable
private fun PowerStatusWidgetPreview() {
    DashboardTheme {
        Column(
            Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PowerStatusWidget(VehiclePowerMode.Normal)
            PowerStatusWidget(VehiclePowerMode.BatterySaver)
            PowerStatusWidget(VehiclePowerMode.GarageMode)
        }
    }
}
