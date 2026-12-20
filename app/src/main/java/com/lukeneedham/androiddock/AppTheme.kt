package com.lukeneedham.androiddock

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import com.lukeneedham.common.ui.DebugTheme

val LocalAppTheme = staticCompositionLocalOf<AppThemeValues> { error("No AppTheme provided") }

/** Provides the app's colours and typeface, light or dark as the system is. Nothing in the app uses `MaterialTheme`. */
@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // Only the colours differ between light and dark: the typefaces are the same
    val values = AppThemeValues(
        colors = if (darkTheme) DarkColors else LightColors,
        typefaces = AppThemeValues.Typefaces(body = FontFamily.Default),
    )
    CompositionLocalProvider(LocalAppTheme provides values, content = content)
}

object AppTheme {
    val current: AppThemeValues @Composable get() = LocalAppTheme.current
}

/** What the shared library's debug pages are drawn with, taken from the app's theme. */
fun AppThemeValues.toDebugTheme() = DebugTheme(
    background = colors.background,
    onBackground = colors.text.primary,
    surface = colors.card,
    onSurface = colors.text.primary,
    primary = colors.button.primary.background,
    onPrimary = colors.button.primary.content,
    outline = colors.border,
    error = colors.status.failed,
    warning = colors.status.warning,
    fontFamily = typefaces.body,
)
