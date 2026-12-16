package com.example.data

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.TimeUnitAnimation
import com.example.model.WidgetFont
import com.example.model.WidgetTheme
import com.example.widget.DoomsdayWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlacedWidgetInfo(
    val appWidgetId: Int,
    val config: CountdownConfig,
    val hasCustomConfig: Boolean,
)

data class RepositoryState(
    val defaultConfig: CountdownConfig = CountdownConfig(),
    val placedWidgets: List<PlacedWidgetInfo> = emptyList(),
    val lastSyncReason: String = "Initial Launch",
    val lastSyncTimestampMillis: Long = System.currentTimeMillis(),
)

class CountdownRepository private constructor(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(buildRepositoryState())
    val state: StateFlow<RepositoryState> = _state.asStateFlow()

    init {
        ensureMandatoryDefaultPersisted()
    }

    private fun ensureMandatoryDefaultPersisted() {
        if (!prefs.contains(KEY_DEFAULT_INITIALIZED)) {
            prefs.edit()
                .putString(KEY_DEFAULT_TITLE, CountdownCalculator.DEFAULT_TITLE)
                .putLong(KEY_DEFAULT_TARGET_MILLIS, CountdownCalculator.DEFAULT_TARGET_MILLIS)
                .putString(KEY_DEFAULT_TIMEZONE, CountdownCalculator.DEFAULT_TIMEZONE_ID)
                .putString(KEY_DEFAULT_THEME, WidgetTheme.GLASSMORPHISM.storageKey)
                .putString(KEY_DEFAULT_FONT, WidgetFont.JETBRAINS_MONO.storageKey)
                .putString(KEY_DEFAULT_ANIMATION, TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN.storageKey)
                .remove(KEY_DEFAULT_ACCENT)
                .putBoolean(KEY_DEFAULT_INITIALIZED, true)
                .apply()
            emitState()
        }
    }

    fun getDefaultConfig(): CountdownConfig {
        val title = prefs.getString(KEY_DEFAULT_TITLE, CountdownCalculator.DEFAULT_TITLE)
            ?.takeIf { it.isNotBlank() } ?: CountdownCalculator.DEFAULT_TITLE
        val targetMillis = if (prefs.contains(KEY_DEFAULT_TARGET_MILLIS)) {
            prefs.getLong(KEY_DEFAULT_TARGET_MILLIS, CountdownCalculator.DEFAULT_TARGET_MILLIS)
        } else {
            CountdownCalculator.DEFAULT_TARGET_MILLIS
        }
        val timezoneId = prefs.getString(KEY_DEFAULT_TIMEZONE, CountdownCalculator.DEFAULT_TIMEZONE_ID)
            ?.takeIf { it.isNotBlank() } ?: CountdownCalculator.DEFAULT_TIMEZONE_ID
        val theme = WidgetTheme.fromStorageKey(prefs.getString(KEY_DEFAULT_THEME, null))
        val font = WidgetFont.fromStorageKey(prefs.getString(KEY_DEFAULT_FONT, null))
        val accentOverride = if (prefs.contains(KEY_DEFAULT_ACCENT)) {
            prefs.getInt(KEY_DEFAULT_ACCENT, 0)
        } else {
            null
        }
        val animation = TimeUnitAnimation.fromStorageKey(prefs.getString(KEY_DEFAULT_ANIMATION, null))
        return CountdownConfig(
            title = title,
            targetTimeMillis = targetMillis,
            timezoneId = timezoneId,
            theme = theme,
            font = font,
            accentColorOverride = accentOverride,
            animation = animation
        )
    }

    fun saveDefaultConfig(config: CountdownConfig) {
        val cleanTitle = config.title.trim().ifEmpty { CountdownCalculator.DEFAULT_TITLE }
        prefs.edit().apply {
            putBoolean(KEY_DEFAULT_INITIALIZED, true)
            putString(KEY_DEFAULT_TITLE, cleanTitle)
            putLong(KEY_DEFAULT_TARGET_MILLIS, config.targetTimeMillis)
            putString(KEY_DEFAULT_TIMEZONE, config.timezoneId)
            putString(KEY_DEFAULT_THEME, config.theme.storageKey)
            putString(KEY_DEFAULT_FONT, config.font.storageKey)
            putString(KEY_DEFAULT_ANIMATION, config.animation.storageKey)
            if (config.accentColorOverride != null) {
                putInt(KEY_DEFAULT_ACCENT, config.accentColorOverride)
            } else {
                remove(KEY_DEFAULT_ACCENT)
            }
        }.apply()
        emitState()
    }

    fun hasWidgetConfig(appWidgetId: Int): Boolean {
        return prefs.contains(widgetKey(appWidgetId, SUFFIX_TARGET_MILLIS))
    }

    fun getWidgetConfig(appWidgetId: Int): CountdownConfig {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || !hasWidgetConfig(appWidgetId)) {
            return getDefaultConfig()
        }
        val fallback = getDefaultConfig()
        val title = prefs.getString(widgetKey(appWidgetId, SUFFIX_TITLE), fallback.title)
            ?.takeIf { it.isNotBlank() } ?: fallback.title
        val targetMillis = prefs.getLong(
            widgetKey(appWidgetId, SUFFIX_TARGET_MILLIS),
            fallback.targetTimeMillis
        )
        val timezoneId = prefs.getString(widgetKey(appWidgetId, SUFFIX_TIMEZONE), fallback.timezoneId)
            ?.takeIf { it.isNotBlank() } ?: fallback.timezoneId
        val theme = WidgetTheme.fromStorageKey(
            prefs.getString(widgetKey(appWidgetId, SUFFIX_THEME), fallback.theme.storageKey)
        )
        val font = WidgetFont.fromStorageKey(
            prefs.getString(widgetKey(appWidgetId, SUFFIX_FONT), fallback.font.storageKey)
        )
        val accentKey = widgetKey(appWidgetId, SUFFIX_ACCENT)
        val accentOverride = if (prefs.contains(accentKey)) {
            prefs.getInt(accentKey, 0)
        } else {
            null
        }
        val animation = TimeUnitAnimation.fromStorageKey(
            prefs.getString(widgetKey(appWidgetId, SUFFIX_ANIMATION), fallback.animation.storageKey)
        )
        return CountdownConfig(
            title = title,
            targetTimeMillis = targetMillis,
            timezoneId = timezoneId,
            theme = theme,
            font = font,
            accentColorOverride = accentOverride,
            animation = animation
        )
    }

    fun saveWidgetConfig(appWidgetId: Int, config: CountdownConfig) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val cleanTitle = config.title.trim().ifEmpty { CountdownCalculator.DEFAULT_TITLE }
        prefs.edit().apply {
            putString(widgetKey(appWidgetId, SUFFIX_TITLE), cleanTitle)
            putLong(widgetKey(appWidgetId, SUFFIX_TARGET_MILLIS), config.targetTimeMillis)
            putString(widgetKey(appWidgetId, SUFFIX_TIMEZONE), config.timezoneId)
            putString(widgetKey(appWidgetId, SUFFIX_THEME), config.theme.storageKey)
            putString(widgetKey(appWidgetId, SUFFIX_FONT), config.font.storageKey)
            putString(widgetKey(appWidgetId, SUFFIX_ANIMATION), config.animation.storageKey)
            val accentKey = widgetKey(appWidgetId, SUFFIX_ACCENT)
            if (config.accentColorOverride != null) {
                putInt(accentKey, config.accentColorOverride)
            } else {
                remove(accentKey)
            }
        }.apply()
        emitState()
    }

    fun deleteWidgetConfig(appWidgetId: Int) {
        prefs.edit().apply {
            remove(widgetKey(appWidgetId, SUFFIX_TITLE))
            remove(widgetKey(appWidgetId, SUFFIX_TARGET_MILLIS))
            remove(widgetKey(appWidgetId, SUFFIX_TIMEZONE))
            remove(widgetKey(appWidgetId, SUFFIX_THEME))
            remove(widgetKey(appWidgetId, SUFFIX_FONT))
            remove(widgetKey(appWidgetId, SUFFIX_ACCENT))
            remove(widgetKey(appWidgetId, SUFFIX_ANIMATION))
        }.apply()
        emitState()
    }

    fun resetDefaultToMandatoryTarget(): CountdownConfig {
        val mandatory = CountdownConfig()
        saveDefaultConfig(mandatory)
        return mandatory
    }

    fun resetWidgetToMandatoryTarget(appWidgetId: Int): CountdownConfig {
        val mandatory = CountdownConfig()
        saveWidgetConfig(appWidgetId, mandatory)
        return mandatory
    }

    fun recordLastSystemSync(reason: String, timestampMillis: Long = System.currentTimeMillis()) {
        prefs.edit()
            .putString(KEY_LAST_SYNC_REASON, reason)
            .putLong(KEY_LAST_SYNC_TIME, timestampMillis)
            .apply()
        emitState()
    }

    fun refreshPlacedWidgets() {
        emitState()
    }

    fun getActiveAppWidgetIds(): IntArray {
        return try {
            val manager = AppWidgetManager.getInstance(appContext)
            manager.getAppWidgetIds(ComponentName(appContext, DoomsdayWidgetProvider::class.java))
        } catch (_: Exception) {
            IntArray(0)
        }
    }

    private fun buildRepositoryState(): RepositoryState {
        val defaultConfig = getDefaultConfig()
        val ids = getActiveAppWidgetIds()
        val placed = ids.map { id ->
            PlacedWidgetInfo(
                appWidgetId = id,
                config = getWidgetConfig(id),
                hasCustomConfig = hasWidgetConfig(id)
            )
        }
        val reason = prefs.getString(KEY_LAST_SYNC_REASON, "Initialized") ?: "Initialized"
        val syncTime = prefs.getLong(KEY_LAST_SYNC_TIME, System.currentTimeMillis())
        return RepositoryState(
            defaultConfig = defaultConfig,
            placedWidgets = placed,
            lastSyncReason = reason,
            lastSyncTimestampMillis = syncTime
        )
    }

    private fun emitState() {
        _state.value = buildRepositoryState()
    }

    private fun widgetKey(appWidgetId: Int, suffix: String): String = "widget_${appWidgetId}_$suffix"

    companion object {
        private const val PREFS_NAME = "doomsday_widget_prefs"
        private const val KEY_DEFAULT_INITIALIZED = "default_initialized"
        private const val KEY_DEFAULT_TITLE = "default_title"
        private const val KEY_DEFAULT_TARGET_MILLIS = "default_target_millis"
        private const val KEY_DEFAULT_TIMEZONE = "default_timezone"
        private const val KEY_DEFAULT_THEME = "default_theme"
        private const val KEY_DEFAULT_FONT = "default_font"
        private const val KEY_DEFAULT_ACCENT = "default_accent"
        private const val KEY_DEFAULT_ANIMATION = "default_animation"
        private const val KEY_LAST_SYNC_REASON = "last_sync_reason"
        private const val KEY_LAST_SYNC_TIME = "last_sync_time"

        private const val SUFFIX_TITLE = "title"
        private const val SUFFIX_TARGET_MILLIS = "target_millis"
        private const val SUFFIX_TIMEZONE = "timezone"
        private const val SUFFIX_THEME = "theme"
        private const val SUFFIX_FONT = "font"
        private const val SUFFIX_ACCENT = "accent"
        private const val SUFFIX_ANIMATION = "animation"

        @Volatile
        private var instance: CountdownRepository? = null

        fun getInstance(context: Context): CountdownRepository {
            return instance ?: synchronized(this) {
                instance ?: CountdownRepository(context).also { instance = it }
            }
        }
    }
}
