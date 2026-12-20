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
    banner = AppThemeValues.Colors.Banner(
        background = Color(0xFFE8DEF8),
        text = Color(0xFF1D192B),
    ),
    bottomSheet = Color(0xFFF3EDF7),
    menu = Color(0xFFF3EDF7),
    scrim = Color.Black.copy(alpha = 0.32f),
    field = AppThemeValues.Colors.Field(
        border = Color(0xFF79747E),
        focusedBorder = Ink,
        label = Color(0xFF49454F),
    ),
    slider = AppThemeValues.Colors.Slider(
        thumb = Ink,
        activeTrack = Ink,
        inactiveTrack = Ink.copy(alpha = 0.3f),
        activeTick = Color.White.copy(alpha = 0.4f),
        inactiveTick = Ink.copy(alpha = 0.5f),
    ),
    checkbox = AppThemeValues.Colors.Checkbox(
        checked = Ink,
        checkmark = Color.White,
        unchecked = Color(0xFF79747E),
    ),
    previewBackground = Color(0xFFE7E0EC),
    accent = Ink,
    button = AppThemeValues.Colors.Button(
        primary = AppThemeValues.Colors.Button.Style(
            background = Ink,
            content = Color.White,
            disabledBackground = Ink.copy(alpha = 0.3f),
            disabledContent = Color.White.copy(alpha = 0.5f),
        ),
        secondary = AppThemeValues.Colors.Button.Style(
            background = Color(0xFFE7E0EC),
            content = Ink,
            disabledBackground = Color(0xFFE7E0EC).copy(alpha = 0.3f),
            disabledContent = Ink.copy(alpha = 0.38f),
        ),
        text = AppThemeValues.Colors.Button.Style(
            background = Color.Transparent,
            content = Ink,
            disabledBackground = Color.Transparent,
            disabledContent = Ink.copy(alpha = 0.38f),
        ),
    ),
)
