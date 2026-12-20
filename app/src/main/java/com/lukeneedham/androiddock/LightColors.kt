package com.lukeneedham.androiddock

import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF1D1B20)

internal val LightColors = AppThemeValues.Colors(
    background = Color(0xFFFEF7FF),
    text = AppThemeValues.Colors.Text(
        primary = Ink,
        secondary = Color(0xFF49454F),
    ),
    border = Color(0xFF79747E),
    status = AppThemeValues.Colors.Status(
        ok = Color(0xFF2E7D32),
        failed = Color(0xFFB3261C),
        warning = Color(0xFF8D6E00),
    ),
    card = Color(0xFFF3EDF7),
    banner = Color(0xFFE8DEF8),
    bannerText = Color(0xFF1D192B),
    bottomSheet = Color(0xFFF3EDF7),
    menu = Color(0xFFF3EDF7),
    scrim = Color.Black.copy(alpha = 0.32f),
    fieldBorder = Color(0xFF79747E),
    fieldFocusedBorder = Ink,
    fieldLabel = Color(0xFF49454F),
    sliderThumb = Ink,
    sliderActiveTrack = Ink,
    sliderInactiveTrack = Ink.copy(alpha = 0.3f),
    sliderActiveTick = Color.White.copy(alpha = 0.4f),
    sliderInactiveTick = Ink.copy(alpha = 0.5f),
    checkboxChecked = Ink,
    checkboxCheckmark = Color.White,
    checkboxUnchecked = Color(0xFF79747E),
    previewBackground = Color(0xFFE7E0EC),
    accent = Ink,
    primaryButton = buttonColors(Ink, Color.White, disabledContentAlpha = 0.5f),
    secondaryButton = buttonColors(Color(0xFFE7E0EC), Ink, disabledContentAlpha = 0.38f),
    textButton = buttonColors(Color.Transparent, Ink, disabledContentAlpha = 0.38f),
)
