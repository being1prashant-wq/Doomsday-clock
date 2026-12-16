package com.example.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Recalculates Chronometer base timestamps across all placed widgets whenever the device reboots,
 * updates, or experiences manual/network clock, date, or timezone changes.
 */
class SystemSyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reason = when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> "Device Rebooted"
            Intent.ACTION_MY_PACKAGE_REPLACED -> "App Updated"
            Intent.ACTION_TIME_CHANGED -> "System Time Changed"
            Intent.ACTION_TIMEZONE_CHANGED -> "Timezone Changed"
            Intent.ACTION_DATE_CHANGED -> "Date Changed"
            else -> return
        }
        DoomsdayWidgetUpdater.updateAllWidgets(context, reason)
    }
}
