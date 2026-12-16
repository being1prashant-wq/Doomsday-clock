package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.data.CountdownRepository

class DoomsdayWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        CountdownRepository.getInstance(context).recordLastSystemSync("Widget Enabled")
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { appWidgetId ->
            DoomsdayWidgetUpdater.updateWidget(context, appWidgetManager, appWidgetId)
        }
        CountdownRepository.getInstance(context).recordLastSystemSync("Widget Updated")
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        DoomsdayWidgetUpdater.updateWidget(
            context = context,
            appWidgetManager = appWidgetManager,
            appWidgetId = appWidgetId,
            optionsOverride = newOptions
        )
        CountdownRepository.getInstance(context).recordLastSystemSync("Widget Resized")
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val repository = CountdownRepository.getInstance(context)
        appWidgetIds.forEach { appWidgetId ->
            DoomsdayWidgetUpdater.cancelExpiryTransition(context, appWidgetId)
            repository.deleteWidgetConfig(appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            DoomsdayWidgetUpdater.ACTION_COUNTDOWN_EXPIRED -> {
                val appWidgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val manager = AppWidgetManager.getInstance(context)
                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    DoomsdayWidgetUpdater.updateWidget(context, manager, appWidgetId)
                    CountdownRepository.getInstance(context)
                        .recordLastSystemSync("Countdown Expired (#$appWidgetId)")
                } else {
                    DoomsdayWidgetUpdater.updateAllWidgets(context, "Countdown Expired")
                }
            }
            DoomsdayWidgetUpdater.ACTION_PINNED_CALLBACK -> {
                val appWidgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val repo = CountdownRepository.getInstance(context)
                    repo.saveWidgetConfig(appWidgetId, repo.getDefaultConfig())
                    DoomsdayWidgetUpdater.updateWidget(
                        context,
                        AppWidgetManager.getInstance(context),
                        appWidgetId
                    )
                    repo.recordLastSystemSync("Widget Pinned (#$appWidgetId)")
                }
            }
        }
    }
}
