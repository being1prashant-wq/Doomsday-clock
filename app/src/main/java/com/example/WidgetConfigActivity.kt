package com.example

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.DoomsdayHubScreen
import com.example.ui.DoomsdayViewModel
import com.example.ui.theme.DoomsdayTheme

class WidgetConfigActivity : ComponentActivity() {

    private val viewModel: DoomsdayViewModel by viewModels()
    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Default to CANCELED so pressing Back aborts new widget placement cleanly
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        if (savedInstanceState == null) {
            viewModel.loadConfigForWidget(appWidgetId)
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            DoomsdayTheme(darkTheme = true) {
                DoomsdayHubScreen(
                    uiState = uiState,
                    isWidgetConfigMode = true,
                    configWidgetId = appWidgetId,
                    onSelectWidgetToEdit = {},
                    onTitleChanged = viewModel::updateTitle,
                    onDateSelected = viewModel::updateTargetDate,
                    onTimeSelected = { hour, minute -> viewModel.updateTargetTime(hour, minute, 0) },
                    onTimezoneSelected = viewModel::updateTimezone,
                    onThemeSelected = viewModel::updateTheme,
                    onFontSelected = viewModel::updateFont,
                    onAccentSelected = viewModel::updateAccentOverride,
                    onAnimationSelected = viewModel::updateAnimation,
                    onSizeTierSelected = viewModel::updatePreviewSizeTier,
                    onSimulateExpiredToggle = viewModel::toggleSimulateExpired,
                    onResetDefault = viewModel::resetToMandatoryDefault,
                    onApplyAndSave = {
                        viewModel.applyDraftToTarget(appWidgetId)
                        val resultValue = Intent().putExtra(
                            AppWidgetManager.EXTRA_APPWIDGET_ID,
                            appWidgetId
                        )
                        setResult(RESULT_OK, resultValue)
                        finish()
                    },
                    onPinWidget = {},
                    onForceSync = viewModel::forceRefreshWidgets,
                    onShowDiagnostics = viewModel::setDiagnosticsVisible,
                    onSnackbarConsumed = viewModel::consumeSnackbar,
                    onCancelConfig = {
                        setResult(RESULT_CANCELED)
                        finish()
                    },
                    computeSnapshot = viewModel::currentSnapshot
                )
            }
        }
    }
}
