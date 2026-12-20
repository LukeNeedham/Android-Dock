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
        /** The onboarding banner, and its text. */
        val banner: Color,
        val bannerText: Color,
        val bottomSheet: Color,
        val menu: Color,
        /** Dims the page behind a bottom sheet. */
        val scrim: Color,
        val fieldBorder: Color,
        val fieldFocusedBorder: Color,
        val fieldLabel: Color,
        val sliderThumb: Color,
        val sliderActiveTrack: Color,
        val sliderInactiveTrack: Color,
        val sliderActiveTick: Color,
        val sliderInactiveTick: Color,
        val checkboxChecked: Color,
        val checkboxCheckmark: Color,
        val checkboxUnchecked: Color,
        /** Behind the fan in the layout preview and its thumbnail. */
        val previewBackground: Color,
        /** The handles and spinner that mark what is selected or loading. */
        val accent: Color,
        /** The main action on a page, and a selected choice. */
        val primaryButton: AppButtonColors,
        /** Everything else that can be pressed, and an unselected choice. */
        val secondaryButton: AppButtonColors,
        /** A quiet action with no fill. */
        val textButton: AppButtonColors,
    ) {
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

        fun button(style: AppButtonStyle): AppButtonColors = when (style) {
            AppButtonStyle.Primary -> primaryButton
            AppButtonStyle.Secondary -> secondaryButton
            AppButtonStyle.Text -> textButton
        }
    }

    /** Every typeface the app uses, read as `AppTheme.current.typefaces`. A typeface is named for what it is used for, without `font` or `family`. */
    @Immutable
    class Typefaces(
        /** All text. */
        val body: FontFamily,
    )
}
