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
    banner = AppThemeValues.Colors.Banner(
        background = Color(0xFF4A4458),
        text = Color(0xFFE8DEF8),
    ),
    bottomSheet = Color(0xFF211F26),
    menu = Color(0xFF2B2930),
    scrim = Color.Black.copy(alpha = 0.32f),
    field = AppThemeValues.Colors.Field(
        border = Color(0xFF938F99),
        focusedBorder = Color.White,
        label = Color(0xFFCAC4D0),
    ),
    slider = AppThemeValues.Colors.Slider(
        thumb = Color.White,
        activeTrack = Color.White,
        inactiveTrack = Color.White.copy(alpha = 0.3f),
        activeTick = Color.Black.copy(alpha = 0.4f),
        inactiveTick = Color.White.copy(alpha = 0.5f),
    ),
    checkbox = AppThemeValues.Colors.Checkbox(
        checked = Color.White,
        checkmark = Color.Black,
        unchecked = Color(0xFF938F99),
    ),
    previewBackground = Color(0xFF49454F),
    accent = Color.White,
    button = AppThemeValues.Colors.Button(
        primary = AppThemeValues.Colors.Button.Style(
            background = Color.White,
            content = Color.Black,
            disabledBackground = Color.White.copy(alpha = 0.3f),
            disabledContent = Color.Black.copy(alpha = 0.5f),
        ),
        secondary = AppThemeValues.Colors.Button.Style(
            background = Color(0xFF49454F),
            content = Paper,
            disabledBackground = Color(0xFF49454F).copy(alpha = 0.3f),
            disabledContent = Paper.copy(alpha = 0.38f),
        ),
        text = AppThemeValues.Colors.Button.Style(
            background = Color.Transparent,
            content = Paper,
            disabledBackground = Color.Transparent,
            disabledContent = Paper.copy(alpha = 0.38f),
        ),
    ),
)
