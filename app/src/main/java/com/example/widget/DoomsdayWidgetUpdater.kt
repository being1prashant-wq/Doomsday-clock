package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import com.example.data.CountdownRepository
import com.example.model.CountdownCalculator
import com.example.model.WidgetSizeTier

object DoomsdayWidgetUpdater {

    const val ACTION_COUNTDOWN_EXPIRED = "com.example.action.COUNTDOWN_EXPIRED"
    const val ACTION_PINNED_CALLBACK = "com.example.action.WIDGET_PINNED"

    fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        optionsOverride: Bundle? = null,
    ) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val repository = CountdownRepository.getInstance(context)
        val config = repository.getWidgetConfig(appWidgetId)
        val options = optionsOverride ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
        val sizeTier = resolveSizeTierFromOptions(options)

        val now = System.currentTimeMillis()
        val elapsed = SystemClock.elapsedRealtime()
        val views = DoomsdayWidgetRenderer.render(
            context = context,
            appWidgetId = appWidgetId,
            config = config,
            sizeTier = sizeTier,
            currentTimeMillis = now,
            elapsedRealtimeMillis = elapsed
        )
        appWidgetManager.updateAppWidget(appWidgetId, views)

        scheduleOrCancelExpiryTransition(context, appWidgetId, config.targetTimeMillis, now)
        repository.refreshPlacedWidgets()
    }

    fun updateAllWidgets(
        context: Context,
        reason: String,
    ) {
        val repository = CountdownRepository.getInstance(context)
        val manager = AppWidgetManager.getInstance(context)
        val ids = repository.getActiveAppWidgetIds()
        ids.forEach { appWidgetId ->
            updateWidget(context, manager, appWidgetId)
        }
        repository.recordLastSystemSync(reason)
    }

    fun resolveSizeTierFromOptions(options: Bundle?): WidgetSizeTier {
        if (options == null) return WidgetSizeTier.MEDIUM
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
        return CountdownCalculator.resolveSizeTier(minWidth, minHeight)
    }

    /**
     * Schedules a single one-shot transition broadcast ONLY for the exact expiration instant
     * so an active Chronometer switches to the Expired banner at zero hour.
     * Never used for periodic ticking.
     */
    private fun scheduleOrCancelExpiryTransition(
        context: Context,
        appWidgetId: Int,
        targetTimeMillis: Long,
        currentTimeMillis: Long,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DoomsdayWidgetProvider::class.java).apply {
            action = ACTION_COUNTDOWN_EXPIRED
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            EXPIRE_REQUEST_OFFSET + appWidgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (targetTimeMillis > currentTimeMillis) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                targetTimeMillis,
                pendingIntent
            )
        } else {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun cancelExpiryTransition(context: Context, appWidgetId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DoomsdayWidgetProvider::class.java).apply {
            action = ACTION_COUNTDOWN_EXPIRED
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            EXPIRE_REQUEST_OFFSET + appWidgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private const val EXPIRE_REQUEST_OFFSET = 50_000
}
