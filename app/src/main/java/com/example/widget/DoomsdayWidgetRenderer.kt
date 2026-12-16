package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.example.R
import com.example.WidgetConfigActivity
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.CountdownSnapshot
import com.example.model.WidgetFont
import com.example.model.WidgetSizeTier
import com.example.model.WidgetTheme

object DoomsdayWidgetRenderer {

    fun render(
        context: Context,
        appWidgetId: Int,
        config: CountdownConfig,
        sizeTier: WidgetSizeTier,
        currentTimeMillis: Long = System.currentTimeMillis(),
        elapsedRealtimeMillis: Long = SystemClock.elapsedRealtime(),
    ): RemoteViews {
        val snapshot = CountdownCalculator.calculateSnapshot(
            config = config,
            currentTimeMillis = currentTimeMillis,
            elapsedRealtimeMillis = elapsedRealtimeMillis
        )
        val layoutRes = resolveLayoutRes(sizeTier, config.font)
        val views = RemoteViews(context.packageName, layoutRes)

        applyThemeStyling(views, config, sizeTier)
        bindContent(context, views, appWidgetId, config, snapshot, sizeTier, elapsedRealtimeMillis)
        bindClickActions(context, views, appWidgetId)

        return views
    }

    fun resolveLayoutRes(sizeTier: WidgetSizeTier, font: WidgetFont): Int {
        return when (sizeTier) {
            WidgetSizeTier.COMPACT -> when (font) {
                WidgetFont.JETBRAINS_MONO -> R.layout.widget_compact_mono
                WidgetFont.SPACE_GROTESK -> R.layout.widget_compact_grotesk
                WidgetFont.PLUS_JAKARTA -> R.layout.widget_compact_jakarta
            }
            WidgetSizeTier.MEDIUM -> when (font) {
                WidgetFont.JETBRAINS_MONO -> R.layout.widget_medium_mono
                WidgetFont.SPACE_GROTESK -> R.layout.widget_medium_grotesk
                WidgetFont.PLUS_JAKARTA -> R.layout.widget_medium_jakarta
            }
            WidgetSizeTier.EXPANDED -> when (font) {
                WidgetFont.JETBRAINS_MONO -> R.layout.widget_expanded_mono
                WidgetFont.SPACE_GROTESK -> R.layout.widget_expanded_grotesk
                WidgetFont.PLUS_JAKARTA -> R.layout.widget_expanded_jakarta
            }
        }
    }

    private fun applyThemeStyling(
        views: RemoteViews,
        config: CountdownConfig,
        sizeTier: WidgetSizeTier,
    ) {
        val theme = config.theme
        val accentArgb = config.effectiveAccentArgb()

        val rootBackgroundRes = when (theme) {
            WidgetTheme.GLASSMORPHISM -> R.drawable.bg_widget_glassmorphism
            WidgetTheme.AMOLED_BLACK -> R.drawable.bg_widget_amoled
            WidgetTheme.NEON_DIGITAL -> R.drawable.bg_widget_neon
            WidgetTheme.MINIMAL_WHITE -> R.drawable.bg_widget_minimal
        }
        views.setInt(R.id.widget_root, "setBackgroundResource", rootBackgroundRes)

        views.setTextColor(R.id.widget_title, theme.primaryTextArgb)
        views.setTextColor(R.id.widget_chronometer, theme.primaryTextArgb)
        views.setTextColor(R.id.widget_target_datetime, theme.secondaryTextArgb)

        if (sizeTier == WidgetSizeTier.COMPACT) {
            views.setTextColor(R.id.widget_days_pill_compact, accentArgb)
        } else {
            val daysCardRes = when (theme) {
                WidgetTheme.GLASSMORPHISM -> R.drawable.bg_days_glass
                WidgetTheme.AMOLED_BLACK -> R.drawable.bg_days_amoled
                WidgetTheme.NEON_DIGITAL -> R.drawable.bg_days_neon
                WidgetTheme.MINIMAL_WHITE -> R.drawable.bg_days_minimal
            }
            views.setInt(R.id.widget_days_container, "setBackgroundResource", daysCardRes)
            views.setTextColor(R.id.widget_days_value, accentArgb)
            views.setTextColor(R.id.widget_days_label, theme.secondaryTextArgb)
            views.setTextColor(R.id.widget_chrono_caption, theme.secondaryTextArgb)
            views.setTextColor(R.id.widget_status_badge, accentArgb)
            views.setInt(R.id.widget_tune_button, "setColorFilter", theme.secondaryTextArgb)
        }
    }

    private fun bindContent(
        context: Context,
        views: RemoteViews,
        @Suppress("UNUSED_PARAMETER") appWidgetId: Int,
        config: CountdownConfig,
        snapshot: CountdownSnapshot,
        sizeTier: WidgetSizeTier,
        elapsedRealtimeMillis: Long,
    ) {
        views.setTextViewText(R.id.widget_title, config.title)
        val formattedTarget = CountdownCalculator.formatTargetShort(
            config.targetTimeMillis,
            config.timezoneId
        )
        views.setTextViewText(R.id.widget_target_datetime, formattedTarget)

        if (snapshot.isExpired) {
            views.setViewVisibility(R.id.widget_active_container, View.GONE)
            views.setViewVisibility(R.id.widget_expired_container, View.VISIBLE)
            // Explicitly halt native Chronometer so it never ticks past zero into negative time
            views.setChronometerCountDown(R.id.widget_chronometer, true)
            views.setChronometer(R.id.widget_chronometer, elapsedRealtimeMillis, null, false)

            views.setTextViewText(R.id.widget_expired_badge, context.getString(R.string.expired_badge_label))
            views.setTextViewText(R.id.widget_expired_zero, "00:00:00")

            if (sizeTier == WidgetSizeTier.COMPACT) {
                views.setTextViewText(R.id.widget_days_pill_compact, "EXP")
                views.setTextColor(R.id.widget_days_pill_compact, 0xFFFDA4AF.toInt())
            } else {
                views.setTextViewText(R.id.widget_status_badge, "EXPIRED")
                views.setTextColor(R.id.widget_status_badge, 0xFFFDA4AF.toInt())
                views.setTextViewText(R.id.widget_expired_subtitle, context.getString(R.string.expired_subtitle))
            }
        } else {
            views.setViewVisibility(R.id.widget_active_container, View.VISIBLE)
            views.setViewVisibility(R.id.widget_expired_container, View.GONE)

            // Native Chronometer countdown mode using exact specification formula:
            // SystemClock.elapsedRealtime() + (targetTimeMillis - System.currentTimeMillis())
            views.setChronometerCountDown(R.id.widget_chronometer, true)
            views.setChronometer(
                R.id.widget_chronometer,
                snapshot.chronometerBaseElapsedRealtime,
                null,
                true
            )

            val daysFormatted = snapshot.days.toString().padStart(2, '0')
            if (sizeTier == WidgetSizeTier.COMPACT) {
                views.setTextViewText(R.id.widget_days_pill_compact, "${daysFormatted}D")
            } else {
                views.setTextViewText(R.id.widget_days_value, daysFormatted)
                val daysLabel = if (snapshot.days == 1L) {
                    context.getString(R.string.days_label_singular)
                } else {
                    context.getString(R.string.days_label_plural)
                }
                views.setTextViewText(R.id.widget_days_label, daysLabel)
                views.setTextViewText(R.id.widget_status_badge, "LIVE")
            }
        }
    }

    private fun bindClickActions(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
    ) {
        val configIntent = Intent(context, WidgetConfigActivity::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            configIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
    }
}
