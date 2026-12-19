package com.lukeneedham.androiddock

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Immutable

/** The colours of one button style; the same four apply to every button of that style. */
@Immutable
class AppButtonColors(
    val background: Color,
    val content: Color,
    val disabledBackground: Color,
    val disabledContent: Color,
)

internal fun buttonColors(background: Color, content: Color, disabledContentAlpha: Float, disabledBackgroundAlpha: Float = 0.3f) =
    AppButtonColors(
        background = background,
        content = content,
        disabledBackground = background.copy(alpha = background.alpha * disabledBackgroundAlpha),
        disabledContent = content.copy(alpha = disabledContentAlpha),
    )
