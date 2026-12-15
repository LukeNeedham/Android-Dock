package com.lukeneedham.androiddock

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.lukeneedham.common.logger.Logger

/**
 * Places a [CornerTouchView] for each trigger over the chosen corner of the screen, on top of the
 * navigation bar. Each one's position, size and colour come from [DockPrefs]. Touching it opens the sheet, and a long press opens the sheet
 * in its actions mode (Home, Back, Recents, Fan settings).
 *
 * Optionally also covers the system's 3-button navigation bar with a [NavBarView] of recent apps,
 * Home and the fan.
 */
class DockAccessibilityService : AccessibilityService() {

    private val triggerViews = mutableListOf<CornerTouchView>()
    private val triggerParams = mutableListOf<WindowManager.LayoutParams>()

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (DockPrefs.isTriggerKey(key)) syncTriggers()
        if (key == DockPrefs.NAV_BAR_KEY) syncNavBar()
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Torch.track(this)
        val navMode = Settings.Secure.getInt(contentResolver, "navigation_mode", -1)
        Logger.i(
            "service connected sdk=${Build.VERSION.SDK_INT} device=${Build.MANUFACTURER} ${Build.MODEL} " +
                "navigationMode=$navMode (0=3-button 1=2-button 2=gesture)",
        )
        syncTriggers()
        syncNavBar()
        val screenEvents = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, screenEvents)
        DockPrefs.prefs(this).registerOnSharedPreferenceChangeListener(prefsListener)
    }

    private fun addTriggerView(index: Int) {
        val params = WindowManager.LayoutParams(
            0,
            0,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        )
        fillLayout(params, index)
        val view = CornerTouchView(this, index).apply {
            onPress = ::onCornerPress
            onLongPress = ::openActions
        }
        getSystemService(WindowManager::class.java).addView(view, params)
        triggerViews.add(view)
        triggerParams.add(params)
    }

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    /** Sets a window's size and offsets, measured from the chosen corner, from the prefs of trigger [index]. */
    private fun fillLayout(params: WindowManager.LayoutParams, index: Int) {
        val corner = DockPrefs.getCorner(this, index)
        params.gravity = (if (corner.bottom) Gravity.BOTTOM else Gravity.TOP) or
            (if (corner.end) Gravity.RIGHT else Gravity.LEFT)
        params.width = dpToPx(DockPrefs.get(this, DockPrefs.Setting.WIDTH, index))
        params.height = dpToPx(DockPrefs.get(this, DockPrefs.Setting.HEIGHT, index))
        params.x = dpToPx(DockPrefs.get(this, DockPrefs.Setting.HORIZONTAL_OFFSET, index))
        params.y = dpToPx(DockPrefs.get(this, DockPrefs.Setting.VERTICAL_OFFSET, index))
    }

    /** Brings the windows in line with the prefs: adds or removes triggers, then lays out and paints each. */
    private fun syncTriggers() {
        val wm = getSystemService(WindowManager::class.java)
        // The navigation bar replaces the triggers while it is on.
        val count = if (navBarWanted()) 0 else DockPrefs.getTriggerCount(this)
        while (triggerViews.size > count) {
            wm.removeView(triggerViews.removeAt(triggerViews.lastIndex))
            triggerParams.removeAt(triggerParams.lastIndex)
        }
        while (triggerViews.size < count) addTriggerView(triggerViews.size)
        if (count == 0) return
        triggerViews.forEachIndexed { i, view ->
            fillLayout(triggerParams[i], i)
            wm.updateViewLayout(view, triggerParams[i])
            view.applyColor()
        }
        Logger.i(
            "triggers set: " + (0 until count).joinToString(" ") { i ->
                "[$i corner=${DockPrefs.getCorner(this, i).name.lowercase()} " + DockPrefs.Setting.entries.joinToString(" ") { "${it.name.lowercase()}=${DockPrefs.get(this, it, i)}dp" } + "]"
            },
        )
    }

    private var lastPressAt = 0L

    /** The trigger whose press is being handled, which the sheet opens in the corner of. */
    private var pressedTrigger = 0

    /**
     * A press opens or closes the sheet. A second press within the double-tap time instead
     * switches to the app used before the current one.
     */
    private fun onCornerPress(view: CornerTouchView) {
        pressedTrigger = view.trigger
        val now = SystemClock.uptimeMillis()
        val isDouble = now - lastPressAt <= ViewConfiguration.getDoubleTapTimeout()
        // The press itself gives the feedback, so the sheet closing from it does not.
        when {
            isDouble -> Haptics.confirm(view)
            DockActivity.isOpen -> Haptics.tick(view)
            else -> Haptics.tap(view)
        }
        // A third press starts a new tap rather than a second double tap.
        lastPressAt = if (isDouble) 0L else now
        if (isDouble) switchToPreviousApp() else openSheet()
    }

    private fun switchToPreviousApp() {
        DockActivity.close(haptic = false)
        Thread {
            val app = RecentApps.load(this, 1).firstOrNull()
            if (app == null) {
                Logger.i("double tap: no previous app")
                return@Thread
            }
            try {
                RecentApps.launch(this, app)
                Logger.i("double tap: switching to ${app.packageName}")
            } catch (e: RuntimeException) {
                Logger.w("could not switch to ${app.packageName}", e)
            }
        }.start()
    }

    /** Every press does the opposite of the one before, so none is dropped. */
    private fun openSheet() {
        if (DockActivity.isOpen) {
            DockActivity.close(haptic = false)
            Logger.i("closing sheet")
            return
        }
        DockActivity.altRequested = false
        DockActivity.requestedTrigger = pressedTrigger
        DockActivity.starting = true
        try {
            startActivity(Intent(this, DockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            Logger.i("opening sheet")
        } catch (e: RuntimeException) {
            DockActivity.starting = false
            Logger.w("could not open sheet", e)
        }
    }

    /**
     * A long press on the button shows the sheet's actions. The press that started it has
     * already opened the sheet, which is switched over; if that press closed an open sheet
     * instead, the sheet is opened again, showing the actions.
     */
    private fun openActions(view: CornerTouchView) {
        Haptics.longPress(view)
        pressedTrigger = view.trigger
        if (DockActivity.isOpen) {
            DockActivity.showActions()
            Logger.i("long press: showing actions")
            return
        }
        DockActivity.altRequested = true
        DockActivity.requestedTrigger = pressedTrigger
        DockActivity.starting = true
        try {
            startActivity(Intent(this, DockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            Logger.i("long press: opening actions")
        } catch (e: RuntimeException) {
            DockActivity.starting = false
            DockActivity.altRequested = false
            Logger.w("could not open actions", e)
        }
    }

    private var navBar: NavBarView? = null

    /** Whether the bar can stand in for the navigation bar: it must be switched on, with 3-button navigation, upright. */
    private fun navBarWanted(): Boolean {
        if (!DockPrefs.getNavBarEnabled(this)) return false
        val navMode = Settings.Secure.getInt(contentResolver, "navigation_mode", -1)
        val upright = resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        // -1: the setting does not exist (before Android 10), where navigation is always by buttons.
        return upright && (navMode == 0 || navMode == -1)
    }

    /** Adds or removes the navigation bar and the edge swipes to match the setting, and hides or restores the triggers. */
    private fun syncNavBar() {
        val wm = getSystemService(WindowManager::class.java)
        val wanted = navBarWanted()
        if (!wanted) {
            navBar?.let { wm.removeView(it) }
            navBar = null
            edgeViews.forEach { wm.removeView(it) }
            edgeViews.clear()
            syncTriggers()
            return
        }
        if (navBar != null) return
        val id = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        val height = if (id != 0) resources.getDimensionPixelSize(id) else dpToPx(48)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.BOTTOM }
        val bar = NavBarView(this).apply {
            onHome = { DockActivity.close(haptic = false); performGlobalAction(GLOBAL_ACTION_HOME) }
            onTaskSwitcher = { DockActivity.close(haptic = false); performGlobalAction(GLOBAL_ACTION_RECENTS) }
            onFan = ::onNavBarFan
            onApp = ::onNavBarApp
        }
        wm.addView(bar, params)
        navBar = bar
        Logger.i("navigation bar added, height=${height}px")
        addEdgeSwipes(wm, height)
        updateNavBarVisibility()
        syncTriggers()
        refreshNavBarApps()
    }

    private val edgeViews = mutableListOf<EdgeSwipeView>()

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = updateNavBarVisibility()
    }

    /** The bar and its edge swipes are hidden on the lock screen, where the system's own navigation bar is not Fan's to replace. */
    private fun updateNavBarVisibility() {
        val locked = getSystemService(KeyguardManager::class.java).isKeyguardLocked
        val visibility = if (locked) View.GONE else View.VISIBLE
        navBar?.visibility = visibility
        edgeViews.forEach { it.visibility = visibility }
    }

    /** Strips down both side edges, above the bar, whose inward swipe goes Back, as the system's gesture would. */
    private fun addEdgeSwipes(wm: WindowManager, barHeight: Int) {
        val screenHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            wm.maximumWindowMetrics.bounds.height()
        } else {
            @Suppress("DEPRECATION")
            android.util.DisplayMetrics().also { wm.defaultDisplay.getRealMetrics(it) }.heightPixels
        }
        listOf(false, true).forEach { fromRight ->
            val params = WindowManager.LayoutParams(
                dpToPx(EdgeSwipeView.WIDTH_DP),
                screenHeight - barHeight,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT,
            ).apply { gravity = Gravity.TOP or (if (fromRight) Gravity.RIGHT else Gravity.LEFT) }
            val view = EdgeSwipeView(this, fromRight).apply {
                onSwipe = {
                    DockActivity.close(haptic = false)
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }
            wm.addView(view, params)
            edgeViews.add(view)
        }
    }

    private fun onNavBarFan() {
        pressedTrigger = 0
        openSheet()
    }

    private fun onNavBarApp(app: RecentApps.App) {
        DockActivity.close(haptic = false)
        try {
            RecentApps.launch(this, app)
            Logger.i("navigation bar: switching to ${app.packageName}")
        } catch (e: RuntimeException) {
            Logger.w("navigation bar: could not switch to ${app.packageName}", e)
        }
    }

    private var refreshQueued = false

    /** Reloads the apps on the bar a moment after the last change on screen. */
    private fun scheduleNavBarRefresh() {
        if (navBar == null || refreshQueued) return
        refreshQueued = true
        handler.postDelayed({
            refreshQueued = false
            refreshNavBarApps()
        }, NAV_BAR_REFRESH_MS)
    }

    private fun refreshNavBarApps() {
        if (navBar == null) return
        Thread {
            val recents = try {
                RecentApps.loadRecents(this, NAV_BAR_APPS_MAX, DockPrefs.getSortType(this))
            } catch (e: RuntimeException) {
                Logger.w("navigation bar: could not load recent apps", e)
                return@Thread
            }
            val apps = listOfNotNull(recents.current) + recents.others
            handler.post { navBar?.setApps(apps, recents.current?.packageName) }
        }.start()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (instance === this) syncNavBar()
    }

    private fun removeTriggerViews() {
        triggerViews.forEach { getSystemService(WindowManager::class.java).removeView(it) }
        triggerViews.clear()
        triggerParams.clear()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Something new came to the front, so the apps on the bar are out of date.
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            updateNavBarVisibility()
            // The keyguard's state can lag behind the window that announces it.
            handler.postDelayed(::updateNavBarVisibility, KEYGUARD_RECHECK_MS)
            scheduleNavBarRefresh()
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        Logger.i("service unbound")
        try { unregisterReceiver(screenReceiver) } catch (e: IllegalArgumentException) { Logger.w("screen receiver was not registered", e) }
        if (instance === this) instance = null
        DockPrefs.prefs(this).unregisterOnSharedPreferenceChangeListener(prefsListener)
        removeTriggerViews()
        navBar?.let { getSystemService(WindowManager::class.java).removeView(it) }
        navBar = null
        edgeViews.forEach { getSystemService(WindowManager::class.java).removeView(it) }
        edgeViews.clear()
        return super.onUnbind(intent)
    }

    companion object {
        @Volatile
        private var instance: DockAccessibilityService? = null

        /**
         * Performs a global action (Home, Back, Recents) as the user would. It waits a moment
         * first, so the sheet that asked has gone and the action acts on what was under it.
         * Returns false if the service is not running.
         */
        fun perform(action: Int): Boolean {
            val service = instance ?: return false
            service.handler.postDelayed({ service.performGlobalAction(action) }, ACTION_DELAY_MS)
            return true
        }

        private const val ACTION_DELAY_MS = 350L
        private const val NAV_BAR_REFRESH_MS = 400L
        private const val KEYGUARD_RECHECK_MS = 300L
        private const val NAV_BAR_APPS_MAX = 12
    }
}
