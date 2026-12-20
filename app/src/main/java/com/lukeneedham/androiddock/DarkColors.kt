package com.lukeneedham.androiddock

import androidx.compose.ui.graphics.Color

private val Paper = Color(0xFFE6E0E9)

internal val DarkColors = AppThemeValues.Colors(
    background = Color(0xFF141218),
    text = AppThemeValues.Colors.Text(
        primary = Paper,
        secondary = Color(0xFFCAC4D0),
    ),
    border = Color(0xFF938F99),
    status = AppThemeValues.Colors.Status(
        ok = Color(0xFF81C784),
        failed = Color(0xFFF2B8B5),
        warning = Color(0xFFFFB74D),
    ),
    card = Color(0xFF211F26),
    banner = Color(0xFF4A4458),
    bannerText = Color(0xFFE8DEF8),
    bottomSheet = Color(0xFF211F26),
    menu = Color(0xFF2B2930),
    scrim = Color.Black.copy(alpha = 0.32f),
    fieldBorder = Color(0xFF938F99),
    fieldFocusedBorder = Color.White,
    fieldLabel = Color(0xFFCAC4D0),
    sliderThumb = Color.White,
    sliderActiveTrack = Color.White,
    sliderInactiveTrack = Color.White.copy(alpha = 0.3f),
    sliderActiveTick = Color.Black.copy(alpha = 0.4f),
    sliderInactiveTick = Color.White.copy(alpha = 0.5f),
    checkboxChecked = Color.White,
    checkboxCheckmark = Color.Black,
    checkboxUnchecked = Color(0xFF938F99),
    previewBackground = Color(0xFF49454F),
    accent = Color.White,
    primaryButton = buttonColors(Color.White, Color.Black, disabledContentAlpha = 0.5f),
    secondaryButton = buttonColors(Color(0xFF49454F), Paper, disabledContentAlpha = 0.38f),
    textButton = buttonColors(Color.Transparent, Paper, disabledContentAlpha = 0.38f),
)
