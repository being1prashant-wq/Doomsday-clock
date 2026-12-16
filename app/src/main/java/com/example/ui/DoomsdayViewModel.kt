package com.example.ui

import android.app.Application
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import com.example.data.CountdownRepository
import com.example.data.PlacedWidgetInfo
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.CountdownSnapshot
import com.example.model.TimeUnitAnimation
import com.example.model.WidgetFont
import com.example.model.WidgetSizeTier
import com.example.model.WidgetTheme
import com.example.widget.DoomsdayWidgetProvider
import com.example.widget.DoomsdayWidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.TimeZone

data class DoomsdayUiState(
    val editingWidgetId: Int? = null,
    val draftConfig: CountdownConfig = CountdownConfig(),
    val previewSizeTier: WidgetSizeTier = WidgetSizeTier.MEDIUM,
    val simulateExpired: Boolean = false,
    val placedWidgets: List<PlacedWidgetInfo> = emptyList(),
    val lastSyncReason: String = "Initialized",
    val lastSyncTimestampMillis: Long = System.currentTimeMillis(),
    val showDiagnosticsSheet: Boolean = false,
    val snackbarMessage: String? = null,
    val hasUnsavedChanges: Boolean = false,
)

class DoomsdayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CountdownRepository.getInstance(application)

    private val _uiState = MutableStateFlow(
        DoomsdayUiState(
            draftConfig = repository.getDefaultConfig(),
            placedWidgets = repository.state.value.placedWidgets,
            lastSyncReason = repository.state.value.lastSyncReason,
            lastSyncTimestampMillis = repository.state.value.lastSyncTimestampMillis
        )
    )
    val uiState: StateFlow<DoomsdayUiState> = _uiState.asStateFlow()

    fun syncRepositoryState() {
        repository.refreshPlacedWidgets()
        val repoState = repository.state.value
        _uiState.update { current ->
            val currentEditingId = current.editingWidgetId
            val stillExists = currentEditingId != null &&
                repoState.placedWidgets.any { it.appWidgetId == currentEditingId }
            current.copy(
                editingWidgetId = if (stillExists) currentEditingId else null,
                placedWidgets = repoState.placedWidgets,
                lastSyncReason = repoState.lastSyncReason,
                lastSyncTimestampMillis = repoState.lastSyncTimestampMillis
            )
        }
    }

    fun loadConfigForWidget(appWidgetId: Int?) {
        val loaded = if (appWidgetId != null && appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            repository.getWidgetConfig(appWidgetId)
        } else {
            repository.getDefaultConfig()
        }
        _uiState.update {
            it.copy(
                editingWidgetId = appWidgetId?.takeIf { id -> id != AppWidgetManager.INVALID_APPWIDGET_ID },
                draftConfig = loaded,
                hasUnsavedChanges = false
            )
        }
    }

    fun updateTitle(newTitle: String) {
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(title = newTitle.take(40)),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateTheme(theme: WidgetTheme) {
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(theme = theme),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateFont(font: WidgetFont) {
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(font = font),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateAccentOverride(argb: Int?) {
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(accentColorOverride = argb),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateAnimation(animation: TimeUnitAnimation) {
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(animation = animation),
                hasUnsavedChanges = true
            )
        }
    }

    fun updatePreviewSizeTier(tier: WidgetSizeTier) {
        _uiState.update { it.copy(previewSizeTier = tier) }
    }

    fun toggleSimulateExpired(enabled: Boolean) {
        _uiState.update { it.copy(simulateExpired = enabled) }
    }

    fun setDiagnosticsVisible(visible: Boolean) {
        _uiState.update { it.copy(showDiagnosticsSheet = visible) }
    }

    fun updateTargetDate(year: Int, monthZeroBased: Int, dayOfMonth: Int) {
        val tz = TimeZone.getTimeZone(_uiState.value.draftConfig.timezoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = _uiState.value.draftConfig.targetTimeMillis
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(targetTimeMillis = cal.timeInMillis),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateTargetTime(hourOfDay: Int, minute: Int, second: Int = 0) {
        val tz = TimeZone.getTimeZone(_uiState.value.draftConfig.timezoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = _uiState.value.draftConfig.targetTimeMillis
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
        _uiState.update {
            it.copy(
                draftConfig = it.draftConfig.copy(targetTimeMillis = cal.timeInMillis),
                hasUnsavedChanges = true
            )
        }
    }

    fun updateTimezone(timezoneId: String) {
        val currentConfig = _uiState.value.draftConfig
        val oldCal = Calendar.getInstance(TimeZone.getTimeZone(currentConfig.timezoneId)).apply {
            timeInMillis = currentConfig.targetTimeMillis
        }
        val newCal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
            set(
                oldCal.get(Calendar.YEAR),
                oldCal.get(Calendar.MONTH),
                oldCal.get(Calendar.DAY_OF_MONTH),
                oldCal.get(Calendar.HOUR_OF_DAY),
                oldCal.get(Calendar.MINUTE),
                oldCal.get(Calendar.SECOND)
            )
            set(Calendar.MILLISECOND, 0)
        }
        _uiState.update {
            it.copy(
                draftConfig = currentConfig.copy(
                    timezoneId = timezoneId,
                    targetTimeMillis = newCal.timeInMillis
                ),
                hasUnsavedChanges = true
            )
        }
    }

    fun applyDraftToTarget(overrideWidgetId: Int? = _uiState.value.editingWidgetId): Boolean {
        val context = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(context)
        val cleanConfig = _uiState.value.draftConfig.copy(
            title = _uiState.value.draftConfig.title.trim().ifEmpty { CountdownCalculator.DEFAULT_TITLE }
        )

        if (overrideWidgetId != null && overrideWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            repository.saveWidgetConfig(overrideWidgetId, cleanConfig)
            DoomsdayWidgetUpdater.updateWidget(context, manager, overrideWidgetId)
            repository.recordLastSystemSync("Configured Widget #$overrideWidgetId")
            _uiState.update {
                it.copy(
                    draftConfig = cleanConfig,
                    hasUnsavedChanges = false,
                    placedWidgets = repository.state.value.placedWidgets,
                    lastSyncReason = repository.state.value.lastSyncReason,
                    lastSyncTimestampMillis = repository.state.value.lastSyncTimestampMillis,
                    snackbarMessage = "Updated widget #$overrideWidgetId and recalculated Chronometer base"
                )
            }
        } else {
            repository.saveDefaultConfig(cleanConfig)
            DoomsdayWidgetUpdater.updateAllWidgets(context, "Default Profile Updated")
            _uiState.update {
                it.copy(
                    draftConfig = cleanConfig,
                    hasUnsavedChanges = false,
                    placedWidgets = repository.state.value.placedWidgets,
                    lastSyncReason = repository.state.value.lastSyncReason,
                    lastSyncTimestampMillis = repository.state.value.lastSyncTimestampMillis,
                    snackbarMessage = "Saved configuration and synced active widgets"
                )
            }
        }
        return true
    }

    fun resetToMandatoryDefault() {
        val context = getApplication<Application>()
        val targetWidgetId = _uiState.value.editingWidgetId
        val mandatory = if (targetWidgetId != null) {
            repository.resetWidgetToMandatoryTarget(targetWidgetId)
        } else {
            repository.resetDefaultToMandatoryTarget()
        }
        DoomsdayWidgetUpdater.updateAllWidgets(context, "Reset to 17 Dec 2026 IST")
        _uiState.update {
            it.copy(
                draftConfig = mandatory,
                hasUnsavedChanges = false,
                simulateExpired = false,
                placedWidgets = repository.state.value.placedWidgets,
                lastSyncReason = repository.state.value.lastSyncReason,
                lastSyncTimestampMillis = repository.state.value.lastSyncTimestampMillis,
                snackbarMessage = "Reset to 17 Dec 2026, 12:45 PM IST"
            )
        }
    }

    fun forceRefreshWidgets() {
        val context = getApplication<Application>()
        DoomsdayWidgetUpdater.updateAllWidgets(context, "Manual Chronometer Sync")
        _uiState.update {
            it.copy(
                placedWidgets = repository.state.value.placedWidgets,
                lastSyncReason = repository.state.value.lastSyncReason,
                lastSyncTimestampMillis = repository.state.value.lastSyncTimestampMillis,
                snackbarMessage = "Recalculated Chronometer base for all placed widgets"
            )
        }
    }

    fun requestPinWidget() {
        val context = getApplication<Application>()
        // Persist draft as default so the newly pinned widget inherits it immediately
        val cleanConfig = _uiState.value.draftConfig.copy(
            title = _uiState.value.draftConfig.title.trim().ifEmpty { CountdownCalculator.DEFAULT_TITLE }
        )
        repository.saveDefaultConfig(cleanConfig)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, DoomsdayWidgetProvider::class.java)
            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                val callbackIntent = Intent(context, DoomsdayWidgetProvider::class.java).apply {
                    action = DoomsdayWidgetUpdater.ACTION_PINNED_CALLBACK
                }
                val successCallback = PendingIntent.getBroadcast(
                    context,
                    9012,
                    callbackIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val requested = appWidgetManager.requestPinAppWidget(provider, null, successCallback)
                _uiState.update {
                    it.copy(
                        hasUnsavedChanges = false,
                        snackbarMessage = if (requested) {
                            "Confirm the launcher prompt to place Doomsday Widget on your home screen."
                        } else {
                            "Launcher declined pinning. Long-press your home screen and add Doomsday Widget manually."
                        }
                    )
                }
                return
            }
        }
        _uiState.update {
            it.copy(
                snackbarMessage = "Long-press your home screen -> Widgets -> Doomsday Widget to place."
            )
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun currentSnapshot(nowMillis: Long = System.currentTimeMillis()): CountdownSnapshot {
        val state = _uiState.value
        val effectiveConfig = if (state.simulateExpired) {
            state.draftConfig.copy(targetTimeMillis = nowMillis - 1_000L)
        } else {
            state.draftConfig
        }
        return CountdownCalculator.calculateSnapshot(
            config = effectiveConfig,
            currentTimeMillis = nowMillis,
            elapsedRealtimeMillis = SystemClock.elapsedRealtime()
        )
    }
}
