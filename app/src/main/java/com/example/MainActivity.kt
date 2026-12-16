package com.example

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

class MainActivity : ComponentActivity() {

    private val viewModel: DoomsdayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            DoomsdayTheme(darkTheme = true) {
                DoomsdayHubScreen(
                    uiState = uiState,
                    isWidgetConfigMode = false,
                    configWidgetId = null,
                    onSelectWidgetToEdit = viewModel::loadConfigForWidget,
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
                    onApplyAndSave = { viewModel.applyDraftToTarget() },
                    onPinWidget = viewModel::requestPinWidget,
                    onForceSync = viewModel::forceRefreshWidgets,
                    onShowDiagnostics = viewModel::setDiagnosticsVisible,
                    onSnackbarConsumed = viewModel::consumeSnackbar,
                    computeSnapshot = viewModel::currentSnapshot
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.syncRepositoryState()
    }
}
