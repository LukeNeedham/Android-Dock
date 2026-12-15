package com.lukeneedham.androiddock

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout

/**
 * The bar drawn over the system's navigation bar: a Home button (long press: the system task
 * switcher), a button for the fan, and a scrolling row of recent apps, the app on screen first.
 * Plain views, since it lives in a window of the accessibility service, which has no Compose host.
 */
@SuppressLint("ViewConstructor")
class NavBarView(context: Context) : FrameLayout(context) {

    var onHome: (() -> Unit)? = null
    var onTaskSwitcher: (() -> Unit)? = null
    var onFan: (() -> Unit)? = null
    var onApp: ((RecentApps.App) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val appRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }

    init {
        setBackgroundColor(context.getColor(R.color.nav_bar_background))
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(
            button(R.drawable.ic_action_home, R.string.nav_home).apply {
                setOnClickListener { Haptics.tap(it); onHome?.invoke() }
                setOnLongClickListener { Haptics.longPress(it); onTaskSwitcher?.invoke(); true }
            },
        )
        row.addView(
            button(R.drawable.ic_action_fan_settings, R.string.nav_fan).apply {
                setOnClickListener { Haptics.tap(it); onFan?.invoke() }
            },
        )
        row.addView(
            HorizontalScrollView(context).apply {
                isHorizontalScrollBarEnabled = false
                overScrollMode = OVER_SCROLL_NEVER
                addView(appRow, ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
            },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f),
        )
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    /** Shows [apps], marking [currentPackage] (the app on screen) if it is among them. */
    fun setApps(apps: List<RecentApps.App>, currentPackage: String?) {
        appRow.removeAllViews()
        apps.forEach { app ->
            appRow.addView(
                button(null, null).apply {
                    setImageDrawable(app.icon)
                    contentDescription = app.label
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    if (app.packageName == currentPackage) background = currentBackground()
                    setOnClickListener { Haptics.tap(it); onApp?.invoke(app) }
                },
            )
        }
    }

    private fun button(icon: Int?, description: Int?) = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(BUTTON_DP), ViewGroup.LayoutParams.MATCH_PARENT)
        scaleType = ImageView.ScaleType.FIT_CENTER
        setPadding(dp(10), dp(10), dp(10), dp(10))
        icon?.let { setImageResource(it) }
        description?.let { contentDescription = context.getString(it) }
        background = ripple(null)
    }

    /** The app on screen sits on a faint rounded plate. */
    private fun currentBackground() = ripple(
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(12).toFloat()
            setColor(Color.argb(40, 255, 255, 255))
        },
    )

    private fun ripple(content: GradientDrawable?) = RippleDrawable(
        ColorStateList.valueOf(Color.argb(64, 255, 255, 255)),
        content,
        GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.WHITE) },
    )

    private fun dp(value: Int) = (value * density).toInt()

    private companion object {
        /** Wide enough to be a touch target: 48dp. */
        const val BUTTON_DP = 48
    }
}
