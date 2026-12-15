package com.focusshield.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.focusshield.app.service.PlatformTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.focusDataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_shield_prefs")

data class FocusShieldSettings(
    val masterEnabled: Boolean = true,
    val blockYouTubeShorts: Boolean = true,
    val blockInstagramReels: Boolean = true,
    val blockFacebookReels: Boolean = true,
    val blockTikTok: Boolean = true,
    val scheduleEnabled: Boolean = false,
    val scheduleStartHour: Int = 8,
    val scheduleEndHour: Int = 23,
    val totalBlockedCount: Int = 0,
    val todayBlockedCount: Int = 0,
    val estimatedMinutesSaved: Int = 0,
    val lastBlockedPlatform: String = "",
    val lastBlockedAt: Long = 0L
) {
    fun isPlatformEnabled(target: PlatformTarget): Boolean = when (target) {
        PlatformTarget.YOUTUBE_SHORTS -> blockYouTubeShorts
        PlatformTarget.INSTAGRAM_REELS -> blockInstagramReels
        PlatformTarget.FACEBOOK_REELS -> blockFacebookReels
        PlatformTarget.TIKTOK -> blockTikTok
    }
}

class FocusPreferencesRepository(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val BLOCK_YT = booleanPreferencesKey("block_yt")
        val BLOCK_IG = booleanPreferencesKey("block_ig")
        val BLOCK_FB = booleanPreferencesKey("block_fb")
        val BLOCK_TT = booleanPreferencesKey("block_tt")
        val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        val SCHEDULE_START = intPreferencesKey("schedule_start")
        val SCHEDULE_END = intPreferencesKey("schedule_end")
        val TOTAL_BLOCKED = intPreferencesKey("total_blocked")
        val TODAY_BLOCKED = intPreferencesKey("today_blocked")
        val MINUTES_SAVED = intPreferencesKey("minutes_saved")
        val LAST_PLATFORM = stringPreferencesKey("last_platform")
        val LAST_BLOCKED_AT = longPreferencesKey("last_blocked_at")
    }

    val settingsFlow: Flow<FocusShieldSettings> = context.focusDataStore.data.map { p ->
        FocusShieldSettings(
            masterEnabled = p[Keys.MASTER_ENABLED] ?: true,
            blockYouTubeShorts = p[Keys.BLOCK_YT] ?: true,
            blockInstagramReels = p[Keys.BLOCK_IG] ?: true,
            blockFacebookReels = p[Keys.BLOCK_FB] ?: true,
            blockTikTok = p[Keys.BLOCK_TT] ?: true,
            scheduleEnabled = p[Keys.SCHEDULE_ENABLED] ?: false,
            scheduleStartHour = p[Keys.SCHEDULE_START] ?: 8,
            scheduleEndHour = p[Keys.SCHEDULE_END] ?: 23,
            totalBlockedCount = p[Keys.TOTAL_BLOCKED] ?: 0,
            todayBlockedCount = p[Keys.TODAY_BLOCKED] ?: 0,
            estimatedMinutesSaved = p[Keys.MINUTES_SAVED] ?: 0,
            lastBlockedPlatform = p[Keys.LAST_PLATFORM] ?: "",
            lastBlockedAt = p[Keys.LAST_BLOCKED_AT] ?: 0L
        )
    }

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
    }

    suspend fun setPlatformEnabled(target: PlatformTarget, enabled: Boolean) {
        context.focusDataStore.edit { prefs ->
            when (target) {
                PlatformTarget.YOUTUBE_SHORTS -> prefs[Keys.BLOCK_YT] = enabled
                PlatformTarget.INSTAGRAM_REELS -> prefs[Keys.BLOCK_IG] = enabled
                PlatformTarget.FACEBOOK_REELS -> prefs[Keys.BLOCK_FB] = enabled
                PlatformTarget.TIKTOK -> prefs[Keys.BLOCK_TT] = enabled
            }
        }
    }

    suspend fun setScheduleEnabled(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.SCHEDULE_ENABLED] = enabled }
    }

    suspend fun recordBlockedEvent(target: PlatformTarget) {
        context.focusDataStore.edit { prefs ->
            prefs[Keys.TOTAL_BLOCKED] = (prefs[Keys.TOTAL_BLOCKED] ?: 0) + 1
            prefs[Keys.TODAY_BLOCKED] = (prefs[Keys.TODAY_BLOCKED] ?: 0) + 1
            // Average short-form session avoided ~4 minutes per prevented scroll entry
            prefs[Keys.MINUTES_SAVED] = (prefs[Keys.MINUTES_SAVED] ?: 0) + 4
            prefs[Keys.LAST_PLATFORM] = target.displayNameBn
            prefs[Keys.LAST_BLOCKED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun resetStats() {
        context.focusDataStore.edit { prefs ->
            prefs[Keys.TOTAL_BLOCKED] = 0
            prefs[Keys.TODAY_BLOCKED] = 0
            prefs[Keys.MINUTES_SAVED] = 0
            prefs[Keys.LAST_PLATFORM] = ""
        }
    }
}
