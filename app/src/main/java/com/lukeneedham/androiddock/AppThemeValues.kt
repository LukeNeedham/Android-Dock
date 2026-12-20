package com.lukeneedham.androiddock

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * What the theme holds, in groups: the [colors] and the [typefaces]. Read with `AppTheme.current`, so a colour is
 * `AppTheme.current.colors.background` and a typeface `AppTheme.current.typefaces.body`. No text styles: each composable sets its own size.
 */
@Immutable
class AppThemeValues(
    val colors: Colors,
    val typefaces: Typefaces,
) {
    /**
     * Every colour the app uses, named for where it is used. Nothing reads a generic slot such as "primary" or "surface variant": a new use
     * gets a new name here.
     */
    @Immutable
    class Colors(
        /** The page behind everything, and the text on it. */
        val background: Color,
        val text: Text,
        /** Borders and dividers. */
        val border: Color,
        val status: Status,
        /** The panels that hold the fan layout controls. */
        val card: Color,
        val banner: Banner,
        val bottomSheet: Color,
        val menu: Color,
        /** Dims the page behind a bottom sheet. */
        val scrim: Color,
        val field: Field,
        val slider: Slider,
        val checkbox: Checkbox,
        /** Behind the fan in the layout preview and its thumbnail. */
        val previewBackground: Color,
        /** The handles and spinner that mark what is selected or loading. */
        val accent: Color,
        val button: Button,
    ) {
        @Immutable
        data class Button(
            /** The main action on a page, and a selected choice. */
            val primary: Style,
            /** Everything else that can be pressed, and an unselected choice. */
            val secondary: Style,
            /** A quiet action with no fill. */
            val text: Style,
        ) {
            fun of(style: AppButtonStyle): Style = when (style) {
                AppButtonStyle.Primary -> primary
                AppButtonStyle.Secondary -> secondary
                AppButtonStyle.Text -> text
            }

            /** The colours of one button style; the same four apply to every button of that style. */
            @Immutable
            data class Style(
                val background: Color,
                val content: Color,
                val disabledBackground: Color,
                val disabledContent: Color,
            ) {
                companion object {
                    /** A style from its [background] and [content]; the disabled colours follow from them and the given alphas. */
                    fun from(background: Color, content: Color, disabledContentAlpha: Float, disabledBackgroundAlpha: Float = 0.3f) = Style(
                        background = background,
                        content = content,
                        disabledBackground = background.copy(alpha = background.alpha * disabledBackgroundAlpha),
                        disabledContent = content.copy(alpha = disabledContentAlpha),
                    )
                }
            }
        }

        @Immutable
        data class Banner(
            /** The onboarding banner, and its text. */
            val background: Color,
            val text: Color,
        )

        @Immutable
        data class Field(
            val border: Color,
            val focusedBorder: Color,
            val label: Color,
        )

        @Immutable
        data class Slider(
            val thumb: Color,
            val activeTrack: Color,
            val inactiveTrack: Color,
            val activeTick: Color,
            val inactiveTick: Color,
        )

        @Immutable
        data class Checkbox(
            val checked: Color,
            val checkmark: Color,
            val unchecked: Color,
        )

        @Immutable
        data class Text(
            val primary: Color,
            /** Descriptions and hints. */
            val secondary: Color,
        )

        @Immutable
        data class Status(
            val ok: Color,
            val failed: Color,
            val warning: Color,
        )
    }

    /** Every typeface the app uses, read as `AppTheme.current.typefaces`. A typeface is named for what it is used for, without `font` or `family`. */
    @Immutable
    class Typefaces(
        /** All text. */
        val body: FontFamily,
    )
}
