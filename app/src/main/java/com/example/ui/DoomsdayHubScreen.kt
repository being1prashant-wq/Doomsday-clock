package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlacedWidgetInfo
import com.example.model.WidgetSizeTier
import com.example.ui.components.CountdownEditorSection
import com.example.ui.components.DiagnosticsSheet
import com.example.ui.components.LiveBreakdownStrip
import com.example.ui.components.LiveWidgetPreviewCard
import com.example.ui.components.SectionCard
import kotlinx.coroutines.delay

@Composable
fun DoomsdayHubScreen(
    uiState: DoomsdayUiState,
    isWidgetConfigMode: Boolean,
    configWidgetId: Int?,
    onSelectWidgetToEdit: (Int?) -> Unit,
    onTitleChanged: (String) -> Unit,
    onDateSelected: (Int, Int, Int) -> Unit,
    onTimeSelected: (Int, Int) -> Unit,
    onTimezoneSelected: (String) -> Unit,
    onThemeSelected: (com.example.model.WidgetTheme) -> Unit,
    onFontSelected: (com.example.model.WidgetFont) -> Unit,
    onAccentSelected: (Int?) -> Unit,
    onAnimationSelected: (com.example.model.TimeUnitAnimation) -> Unit,
    onSizeTierSelected: (WidgetSizeTier) -> Unit,
    onSimulateExpiredToggle: (Boolean) -> Unit,
    onResetDefault: () -> Unit,
    onApplyAndSave: () -> Unit,
    onPinWidget: () -> Unit,
    onForceSync: () -> Unit,
    onShowDiagnostics: (Boolean) -> Unit,
    onSnackbarConsumed: () -> Unit,
    onCancelConfig: (() -> Unit)? = null,
    computeSnapshot: (Long) -> com.example.model.CountdownSnapshot,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onSnackbarConsumed()
        }
    }

    val snapshot = computeSnapshot(nowMillis)
    val glowPrimary = MaterialTheme.colorScheme.primary
    val glowSecondary = MaterialTheme.colorScheme.tertiary

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isWidgetConfigMode) {
                            OutlinedButton(
                                onClick = { onCancelConfig?.invoke() },
                                modifier = Modifier
                                    .weight(0.4f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("cancel_config_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = onApplyAndSave,
                                modifier = Modifier
                                    .weight(0.6f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("apply_widget_config_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Apply to Widget")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onApplyAndSave,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("save_sync_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (uiState.editingWidgetId != null) "Update #${uiState.editingWidgetId}"
                                    else "Save & Sync"
                                )
                            }
                            Button(
                                onClick = onPinWidget,
                                modifier = Modifier
                                    .weight(1.1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("pin_widget_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddToHomeScreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pin Widget")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowPrimary.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.12f),
                            radius = size.width * 0.85f
                        ),
                        radius = size.width * 0.85f,
                        center = Offset(size.width * 0.2f, size.height * 0.12f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowSecondary.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.35f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.85f, size.height * 0.35f)
                    )
                }
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isWidgetConfigMode) {
                                "Configure Widget #${configWidgetId ?: ""}"
                            } else {
                                "Doomsday Widget"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (uiState.editingWidgetId != null && !isWidgetConfigMode) {
                                "Editing placed widget #${uiState.editingWidgetId} · Native Chronometer"
                            } else {
                                "Native Chronometer · Live Preview Hub"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { onShowDiagnostics(true) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("diagnostics_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Chronometer diagnostics and HyperOS guide",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Live Preview Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WidgetSizeTier.entries.forEach { tier ->
                        FilterChip(
                            selected = uiState.previewSizeTier == tier,
                            onClick = { onSizeTierSelected(tier) },
                            label = { Text("${tier.displayName} ${tier.gridLabel}") },
                            modifier = Modifier.testTag("size_tier_${tier.name.lowercase()}")
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = "Test Expired",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = uiState.simulateExpired,
                            onCheckedChange = onSimulateExpiredToggle,
                            modifier = Modifier.testTag("simulate_expired_switch")
                        )
                    }
                }

                // Live Interactive Widget Preview
                LiveWidgetPreviewCard(
                    config = uiState.draftConfig,
                    snapshot = snapshot,
                    sizeTier = uiState.previewSizeTier
                )

                // Live DHMS Precision Strip
                LiveBreakdownStrip(
                    snapshot = snapshot,
                    accentArgb = uiState.draftConfig.effectiveAccentArgb(),
                    animation = uiState.draftConfig.animation
                )

                // Placed Widgets Manager (Hub Mode)
                if (!isWidgetConfigMode) {
                    PlacedWidgetsManagerCard(
                        placedWidgets = uiState.placedWidgets,
                        editingWidgetId = uiState.editingWidgetId,
                        onSelectWidgetToEdit = onSelectWidgetToEdit,
                        onForceSync = onForceSync
                    )
                }

                // Target, Theme, Typography & Accent Editor
                CountdownEditorSection(
                    config = uiState.draftConfig,
                    onTitleChanged = onTitleChanged,
                    onDateSelected = onDateSelected,
                    onTimeSelected = onTimeSelected,
                    onTimezoneSelected = onTimezoneSelected,
                    onThemeSelected = onThemeSelected,
                    onFontSelected = onFontSelected,
                    onAccentSelected = onAccentSelected,
                    onAnimationSelected = onAnimationSelected,
                    onResetDefault = onResetDefault
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (uiState.showDiagnosticsSheet) {
        DiagnosticsSheet(
            config = uiState.draftConfig,
            lastSyncReason = uiState.lastSyncReason,
            lastSyncTimestampMillis = uiState.lastSyncTimestampMillis,
            onForceSync = onForceSync,
            onDismiss = { onShowDiagnostics(false) }
        )
    }
}

@Composable
private fun PlacedWidgetsManagerCard(
    placedWidgets: List<PlacedWidgetInfo>,
    editingWidgetId: Int?,
    onSelectWidgetToEdit: (Int?) -> Unit,
    onForceSync: () -> Unit,
) {
    SectionCard(title = "Active Home Screen Widgets (${placedWidgets.size})") {
        if (placedWidgets.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "No widgets placed yet. Tap 'Pin Widget' below or add Doomsday Widget from your launcher widget picker to start counting down to 17 Dec 2026 12:45 PM IST.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = editingWidgetId == null,
                        onClick = { onSelectWidgetToEdit(null) },
                        label = { Text("Default Profile") },
                        modifier = Modifier.testTag("select_default_profile_chip")
                    )
                    placedWidgets.forEach { widget ->
                        val selected = editingWidgetId == widget.appWidgetId
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectWidgetToEdit(widget.appWidgetId) },
                            label = { Text("#${widget.appWidgetId} · ${widget.config.title}") },
                            modifier = Modifier.testTag("select_widget_chip_${widget.appWidgetId}")
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onForceSync() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tap to recalculate Chronometer base on all placed widgets",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
