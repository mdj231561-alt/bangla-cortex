package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val PackPackDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = GoldDark,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldPrimary,
    secondary = BullishGreen,
    onSecondary = BullishGreenContainer,
    secondaryContainer = BullishGreenContainer,
    onSecondaryContainer = BullishGreen,
    tertiary = CyanAccent,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavySurfaceElevated,
    surfaceContainerHigh = NavySurfaceBright,
    outline = OutlineSubtle,
    error = BearishRed,
    onError = BearishRedContainer,
    errorContainer = BearishRedContainer,
    onErrorContainer = BearishRed
)

@Composable
fun PackPackTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = PackPackDarkColorScheme,
        typography = PackPackTypography,
        content = content
    )
}
