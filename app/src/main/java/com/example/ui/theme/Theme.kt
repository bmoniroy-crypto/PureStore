package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class PureStoreExtendedColors(
    val hairlineBorder: Color,
    val badgeBg: Color,
    val badgeBorder: Color,
    val badgeText: Color,
    val ochreBg: Color,
    val ochreBorder: Color,
    val ochreText: Color,
    val subtleInk: Color,
    val clayBg: Color
)

private val LightExtendedColors = PureStoreExtendedColors(
    hairlineBorder = WarmLinen,
    badgeBg = SageMist,
    badgeBorder = SageBorder,
    badgeText = ForestGreen,
    ochreBg = OchreTint,
    ochreBorder = OchreBorder,
    ochreText = MutedOchre,
    subtleInk = SubtleInk,
    clayBg = ClayTint
)

private val DarkExtendedColors = PureStoreExtendedColors(
    hairlineBorder = NightBorder,
    badgeBg = Color(0xFF1F382B),
    badgeBorder = Color(0xFF335946),
    badgeText = NightMintPrimary,
    ochreBg = Color(0xFF332919),
    ochreBorder = Color(0xFF594526),
    ochreText = NightOchre,
    subtleInk = Color(0xFF8B9991),
    clayBg = Color(0xFF3B211E)
)

val LocalPureStoreColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmCream,
    primaryContainer = SageMist,
    onPrimaryContainer = ForestGreenDark,
    secondary = MutedOchre,
    onSecondary = SoftIvory,
    secondaryContainer = OchreTint,
    onSecondaryContainer = Color(0xFF5C3A12),
    tertiary = ForestGreenSoft,
    onTertiary = SoftIvory,
    background = WarmCream,
    onBackground = RichCharcoal,
    surface = SoftIvory,
    onSurface = RichCharcoal,
    surfaceVariant = Parchment,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = SoftIvory,
    surfaceContainerLow = Color(0xFFF6F2EA),
    surfaceContainer = Parchment,
    surfaceContainerHigh = ParchmentDeep,
    surfaceContainerHighest = Color(0xFFDFD6C5),
    outline = WarmLinen,
    outlineVariant = Color(0xFFECE6DA),
    error = BrickClay,
    onError = SoftIvory,
    errorContainer = ClayTint,
    onErrorContainer = Color(0xFF641F17)
)

private val DarkColorScheme = darkColorScheme(
    primary = NightMintPrimary,
    onPrimary = Color(0xFF0E2B1C),
    primaryContainer = Color(0xFF1F3B2D),
    onPrimaryContainer = Color(0xFFC5E8D3),
    secondary = NightOchre,
    onSecondary = Color(0xFF3A250A),
    secondaryContainer = Color(0xFF473317),
    onSecondaryContainer = Color(0xFFF7DFBE),
    background = NightForest,
    onBackground = NightCreamInk,
    surface = NightCanopy,
    onSurface = NightCreamInk,
    surfaceVariant = NightMoss,
    onSurfaceVariant = NightSageInk,
    surfaceContainerLowest = Color(0xFF0F1512),
    surfaceContainerLow = Color(0xFF161E1A),
    surfaceContainer = NightCanopy,
    surfaceContainerHigh = NightMoss,
    surfaceContainerHighest = Color(0xFF2E3B34),
    outline = NightBorder,
    outlineVariant = Color(0xFF26322C),
    error = Color(0xFFE58C80),
    onError = Color(0xFF4A130D),
    errorContainer = Color(0xFF54201A),
    onErrorContainer = Color(0xFFF9D1CB)
)

/**
 * PureStore editorial theme. Dynamic Color is intentionally disabled so the
 * forest-green and warm-cream brand identity stays consistent on every device.
 */
@Composable
fun PureStoreTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Dynamic color disabled per design specification; editorial cream & forest palette is default.
    val useDark = darkTheme && isSystemInDarkTheme()
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(LocalPureStoreColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PureStoreTypography,
            shapes = PureStoreShapes,
            content = content
        )
    }
}

object PureStoreExtras {
    val colors: PureStoreExtendedColors
        @Composable get() = LocalPureStoreColors.current
}
