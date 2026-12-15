package com.focusshield.app

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.focusshield.app.data.FocusPreferencesRepository
import com.focusshield.app.data.FocusShieldSettings
import com.focusshield.app.service.ReelsBlockerAccessibilityService
import com.focusshield.app.ui.screens.FocusDashboardScreen
import com.focusshield.app.ui.theme.FocusShieldTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = FocusPreferencesRepository(applicationContext)

        setContent {
            FocusShieldTheme {
                val settings by repo.settingsFlow.collectAsStateWithLifecycle(initialValue = FocusShieldSettings())
                val scope = rememberCoroutineScope()
                val lifecycleOwner = LocalLifecycleOwner.current
                var isServiceActive by remember { mutableStateOf(isAccessibilityEnabled()) }

                LaunchedEffect(lifecycleOwner) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        isServiceActive = isAccessibilityEnabled()
                    }
                }

                FocusDashboardScreen(
                    settings = settings,
                    isServiceActive = isServiceActive,
                    onOpenAccessibilitySettings = {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    onToggleMaster = { enabled ->
                        scope.launch { repo.setMasterEnabled(enabled) }
                    },
                    onTogglePlatform = { target, enabled ->
                        scope.launch { repo.setPlatformEnabled(target, enabled) }
                    },
                    onToggleSchedule = { enabled ->
                        scope.launch { repo.setScheduleEnabled(enabled) }
                    }
                )
            }
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = ComponentName(this, ReelsBlockerAccessibilityService::class.java).flattenToString()
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expected, ignoreCase = true)) return true
        }
        return false
    }
}
