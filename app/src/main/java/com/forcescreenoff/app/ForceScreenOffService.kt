package com.forcescreenoff.app

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import java.util.Calendar

class ForceScreenOffService : AccessibilityService() {

    private lateinit var prefs: AppPrefs
    private val handler = Handler(Looper.getMainLooper())
    private var receiverRegistered = false

    private val lockRunnable = Runnable {
        attemptLockScreen()
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> cancelTimer()
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> resetTimer()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = AppPrefs(this)
        activeInstance = this

        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            registerReceiver(screenReceiver, filter)
            receiverRegistered = true
        }
        resetTimer()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        // 仅响应真实用户交互与窗口切换，忽略视频播放进度条等自动内容刷新
        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_CLICKED,
            AccessibilityEvent.TYPE_VIEW_LONG_CLICKED,
            AccessibilityEvent.TYPE_VIEW_SCROLLED,
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START,
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_END,
            AccessibilityEvent.TYPE_GESTURE_DETECTION_START,
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> resetTimer()
        }
    }

    override fun onInterrupt() {
        cancelTimer()
    }

    override fun onDestroy() {
        cancelTimer()
        if (receiverRegistered) {
            unregisterReceiver(screenReceiver)
            receiverRegistered = false
        }
        if (activeInstance === this) {
            activeInstance = null
        }
        super.onDestroy()
    }

    fun onConfigChanged() {
        resetTimer()
    }

    private fun resetTimer() {
        cancelTimer()
        if (prefs.guardMode == AppPrefs.MODE_OFF) return

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isInteractive) return

        val delayMs = prefs.idleTimeoutMinutes * 60_000L
        handler.postDelayed(lockRunnable, delayMs)
    }

    private fun cancelTimer() {
        handler.removeCallbacks(lockRunnable)
    }

    private fun attemptLockScreen() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        if (!pm.isInteractive) return

        if (prefs.guardMode == AppPrefs.MODE_RANGE && isInQuietPeriod()) {
            // 处于区间免息屏时段，1 分钟后再检查
            handler.postDelayed(lockRunnable, 60_000L)
            return
        }

        performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
    }

    private fun isInQuietPeriod(): Boolean {
        if (prefs.guardMode != AppPrefs.MODE_RANGE) return false
        val cal = Calendar.getInstance()
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return nowMinutes in prefs.quietStartMinutes until prefs.quietEndMinutes
    }

    companion object {
        @Volatile
        private var activeInstance: ForceScreenOffService? = null

        fun notifyConfigChanged() {
            activeInstance?.onConfigChanged()
        }
    }
}
