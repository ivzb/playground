package com.ivzb.aaos.dashboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ivzb.aaos.dashboard.data.drivemode.DriveMode

private fun colorSchemeFor(palette: DriveModePalette, telltales: TelltaleColors) = darkColorScheme(
    primary = palette.accent,
    onPrimary = palette.onAccent,
    background = palette.backgroundEnd,
    onBackground = palette.textPrimary,
    surface = palette.surface,
    onSurface = palette.textPrimary,
    surfaceVariant = palette.surfaceElevated,
    onSurfaceVariant = palette.textSecondary,
    outline = palette.divider,
    outlineVariant = palette.gaugeTrack,
    error = telltales.critical,
    onError = telltales.onTelltale,
    tertiary = telltales.ok,
)

val SpeedTextStyle = TextStyle(
    fontSize = 160.sp,
    lineHeight = 160.sp,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum",
)

val GearTextStyle = TextStyle(
    fontSize = 96.sp,
    lineHeight = 96.sp,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = "tnum",
)

val SeatTemperatureTextStyle = TextStyle(
    fontSize = 40.sp,
    lineHeight = 44.sp,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum",
)

private val DashboardTypography = Typography().run {
    copy(
        titleLarge = titleLarge.copy(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontSize = 26.sp, lineHeight = 32.sp),
        bodyMedium = bodyMedium.copy(fontSize = 22.sp, lineHeight = 28.sp),
        labelLarge = labelLarge.copy(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    )
}

@Composable
fun DashboardTheme(driveMode: DriveMode = DriveMode.NORMAL, content: @Composable () -> Unit) {
    val palette = driveModePalette(driveMode)
    val telltales = telltaleColors()
    val colorScheme = remember(palette, telltales) { colorSchemeFor(palette, telltales) }

    CompositionLocalProvider(LocalDriveModePalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, typography = DashboardTypography, content = content)
    }
}
