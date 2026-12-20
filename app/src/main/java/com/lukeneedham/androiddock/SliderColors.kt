package com.lukeneedham.androiddock

import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable

/** The slider colours of the app theme. Every slider passes these, so none falls back to Material's. */
@Composable
internal fun appSliderColors(): SliderColors {
    val colors = AppTheme.current.colors
    return SliderDefaults.colors(
        thumbColor = colors.slider.thumb,
        activeTrackColor = colors.slider.activeTrack,
        inactiveTrackColor = colors.slider.inactiveTrack,
        activeTickColor = colors.slider.activeTick,
        inactiveTickColor = colors.slider.inactiveTick,
    )
}
