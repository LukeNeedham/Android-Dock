package com.lukeneedham.androiddock

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/**
 * A thin invisible strip along a side edge of the screen that stands in for the system's back
 * gesture, which 3-button navigation does not have: a swipe inward from it calls [onSwipe] once.
 * [fromRight] says which edge it is on, so which way is inward.
 */
@SuppressLint("ViewConstructor")
class EdgeSwipeView(context: Context, private val fromRight: Boolean) : View(context) {

    var onSwipe: (() -> Unit)? = null

    private val threshold = SWIPE_DP * resources.displayMetrics.density
    private var downX = 0f
    private var downY = 0f
    private var fired = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                fired = false
            }
            MotionEvent.ACTION_MOVE -> {
                val inward = if (fromRight) downX - event.rawX else event.rawX - downX
                if (!fired && inward > threshold && inward > abs(event.rawY - downY)) {
                    fired = true
                    Haptics.tap(this)
                    onSwipe?.invoke()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> Unit
            else -> return false
        }
        return true
    }

    companion object {
        /** How wide the strip is, in dp. */
        const val WIDTH_DP = 20

        /** How far the finger must travel inward, in dp. */
        private const val SWIPE_DP = 48
    }
}
