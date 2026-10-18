package com.ivzb.aaos.dashboard.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.ivzb.aaos.dashboard.R
import com.ivzb.aaos.dashboard.data.drivemode.DriveMode

@Immutable
data class DriveModePalette(
    val backgroundStart: Color,
    val backgroundEnd: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val accent: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val gaugeTrack: Color,
    val divider: Color,
) {
    val backgroundBrush: Brush get() = Brush.linearGradient(listOf(backgroundStart, backgroundEnd))
}

@Immutable
data class TelltaleColors(val ok: Color, val critical: Color, val onTelltale: Color)

val LocalDriveModePalette = staticCompositionLocalOf<DriveModePalette> {
    error("DriveModePalette not provided; wrap content in DashboardTheme")
}

@Composable
fun telltaleColors(): TelltaleColors = TelltaleColors(
    ok = colorResource(R.color.drive_telltale_ok),
    critical = colorResource(R.color.drive_telltale_critical),
    onTelltale = colorResource(R.color.drive_on_telltale),
)

@Composable
fun driveModePalette(mode: DriveMode): DriveModePalette = when (mode) {
    DriveMode.ECO -> DriveModePalette(
        backgroundStart = colorResource(R.color.drive_eco_background_start),
        backgroundEnd = colorResource(R.color.drive_eco_background_end),
        surface = colorResource(R.color.drive_eco_surface),
        surfaceElevated = colorResource(R.color.drive_eco_surface_elevated),
        accent = colorResource(R.color.drive_eco_accent),
        onAccent = colorResource(R.color.drive_eco_on_accent),
        textPrimary = colorResource(R.color.drive_eco_text_primary),
        textSecondary = colorResource(R.color.drive_eco_text_secondary),
        gaugeTrack = colorResource(R.color.drive_eco_gauge_track),
        divider = colorResource(R.color.drive_eco_divider),
    )

    DriveMode.NORMAL -> DriveModePalette(
        backgroundStart = colorResource(R.color.drive_normal_background_start),
        backgroundEnd = colorResource(R.color.drive_normal_background_end),
        surface = colorResource(R.color.drive_normal_surface),
        surfaceElevated = colorResource(R.color.drive_normal_surface_elevated),
        accent = colorResource(R.color.drive_normal_accent),
        onAccent = colorResource(R.color.drive_normal_on_accent),
        textPrimary = colorResource(R.color.drive_normal_text_primary),
        textSecondary = colorResource(R.color.drive_normal_text_secondary),
        gaugeTrack = colorResource(R.color.drive_normal_gauge_track),
        divider = colorResource(R.color.drive_normal_divider),
    )

    DriveMode.SPORT -> DriveModePalette(
        backgroundStart = colorResource(R.color.drive_sport_background_start),
        backgroundEnd = colorResource(R.color.drive_sport_background_end),
        surface = colorResource(R.color.drive_sport_surface),
        surfaceElevated = colorResource(R.color.drive_sport_surface_elevated),
        accent = colorResource(R.color.drive_sport_accent),
        onAccent = colorResource(R.color.drive_sport_on_accent),
        textPrimary = colorResource(R.color.drive_sport_text_primary),
        textSecondary = colorResource(R.color.drive_sport_text_secondary),
        gaugeTrack = colorResource(R.color.drive_sport_gauge_track),
        divider = colorResource(R.color.drive_sport_divider),
    )
}
