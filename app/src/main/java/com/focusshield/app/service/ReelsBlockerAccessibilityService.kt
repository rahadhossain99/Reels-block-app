package com.focusshield.app.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import com.focusshield.app.data.FocusPreferencesRepository
import com.focusshield.app.data.FocusShieldSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class ReelsBlockerAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var repository: FocusPreferencesRepository
    @Volatile
    private var currentSettings: FocusShieldSettings = FocusShieldSettings()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastActionTimeMs: Long = 0L
    private val cooldownMs = 700L

    override fun onServiceConnected() {
        super.onServiceConnected()
        repository = FocusPreferencesRepository(applicationContext)
        serviceScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                currentSettings = settings
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val settings = currentSettings
        if (!settings.masterEnabled) return
        if (settings.scheduleEnabled && !isWithinSchedule(settings)) return

        val pkg = event.packageName?.toString() ?: return
        val target = PlatformTarget.fromPackage(pkg) ?: return
        if (!settings.isPlatformEnabled(target)) return

        val now = System.currentTimeMillis()
        if (now - lastActionTimeMs < cooldownMs) return

        val dm = resources.displayMetrics
        val detected = ReelsDetectorEngine.isShortFormFeedActive(
            root = rootInActiveWindow,
            target = target,
            screenWidth = dm.widthPixels,
            screenHeight = dm.heightPixels
        )

        if (detected) {
            lastActionTimeMs = now
            val action = if (target == PlatformTarget.TIKTOK) {
                GLOBAL_ACTION_HOME
            } else {
                GLOBAL_ACTION_BACK
            }
            performGlobalAction(action)

            serviceScope.launch {
                repository.recordBlockedEvent(target)
            }

            mainHandler.post {
                Toast.makeText(
                    applicationContext,
                    "ফোকাস শিল্ড: ${target.displayNameBn} ব্লক করা হয়েছে",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun isWithinSchedule(settings: FocusShieldSettings): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (settings.scheduleStartHour <= settings.scheduleEndHour) {
            hour in settings.scheduleStartHour until settings.scheduleEndHour
        } else {
            hour >= settings.scheduleStartHour || hour < settings.scheduleEndHour
        }
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
