package com.yida.bear.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── 亮色主题 ──
private val LightColorScheme = lightColorScheme(
    primary = Brown,
    onPrimary = White,
    primaryContainer = BrownLight,
    onPrimaryContainer = DarkBrown,
    secondary = Honey,
    onSecondary = DarkBrown,
    secondaryContainer = HoneyLight,
    onSecondaryContainer = DarkBrown,
    tertiary = SkyBlue,
    onTertiary = White,
    tertiaryContainer = SkyBlueLight,
    onTertiaryContainer = DarkBrown,
    error = Warning,
    onError = White,
    errorContainer = WarningLight,
    onErrorContainer = DarkBrown,
    background = CreamWhite,
    onBackground = DarkBrown,
    surface = White,
    onSurface = DarkBrown,
    surfaceVariant = WarmGray,
    onSurfaceVariant = MediumBrown,
    outline = LightBrown,
    outlineVariant = WarmGray
)

// ── 暗色主题 ──
private val DarkColorScheme = darkColorScheme(
    primary = DarkBrownPrimary,
    onPrimary = DarkBackground,
    primaryContainer = BrownDark,
    onPrimaryContainer = White,
    secondary = DarkHoney,
    onSecondary = DarkBackground,
    secondaryContainer = HoneyDark,
    onSecondaryContainer = White,
    tertiary = DarkSkyBlue,
    onTertiary = DarkBackground,
    error = WarningLight,
    onError = DarkBackground,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkTextHint,
    outlineVariant = DarkCard
)

/**
 * 易达熊主题
 * @param darkTheme 是否暗色模式
 * @param content 内容
 */
@Composable
fun YidaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // 状态栏颜色跟随主题
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = YidaTypography,
        shapes = YidaShapes,
        content = content
    )
}
