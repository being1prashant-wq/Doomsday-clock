package com.example.model

import android.os.SystemClock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.max

enum class WidgetTheme(
    val storageKey: String,
    val displayName: String,
    val description: String,
    val defaultAccentArgb: Int,
    val primaryTextArgb: Int,
    val secondaryTextArgb: Int,
    val badgeBgArgb: Int,
    val badgeTextArgb: Int,
    val expiredBannerBgArgb: Int,
    val expiredBannerTextArgb: Int,
) {
    GLASSMORPHISM(
        storageKey = "glassmorphism",
        displayName = "Premium Glassmorphism",
        description = "Frosted slate glass with luminous cyan rim",
        defaultAccentArgb = 0xFF67E8F9.toInt(),
        primaryTextArgb = 0xFFF8FAFC.toInt(),
        secondaryTextArgb = 0xFFCBD5E1.toInt(),
        badgeBgArgb = 0x3367E8F9,
        badgeTextArgb = 0xFF67E8F9.toInt(),
        expiredBannerBgArgb = 0xE69F1239.toInt(),
        expiredBannerTextArgb = 0xFFFFE4E6.toInt()
    ),
    AMOLED_BLACK(
        storageKey = "amoled_black",
        displayName = "AMOLED Black",
        description = "Pure #000000 OLED canvas with crimson alert accent",
        defaultAccentArgb = 0xFFFF453A.toInt(),
        primaryTextArgb = 0xFFFFFFFF.toInt(),
        secondaryTextArgb = 0xFF9CA3AF.toInt(),
        badgeBgArgb = 0x2EFF453A,
        badgeTextArgb = 0xFFFF6961.toInt(),
        expiredBannerBgArgb = 0xFF7F1D1D.toInt(),
        expiredBannerTextArgb = 0xFFFEE2E2.toInt()
    ),
    NEON_DIGITAL(
        storageKey = "neon_digital",
        displayName = "Neon Digital",
        description = "Cyber obsidian surface with electric phosphor cyan",
        defaultAccentArgb = 0xFF00F5D4.toInt(),
        primaryTextArgb = 0xFFE0FFFA.toInt(),
        secondaryTextArgb = 0xFF7DD3FC.toInt(),
        badgeBgArgb = 0x3300F5D4,
        badgeTextArgb = 0xFF00F5D4.toInt(),
        expiredBannerBgArgb = 0xFF831843.toInt(),
        expiredBannerTextArgb = 0xFFFCE7F3.toInt()
    ),
    MINIMAL_WHITE(
        storageKey = "minimal_white",
        displayName = "Minimal White",
        description = "Crisp alabaster card with high-contrast slate ink",
        defaultAccentArgb = 0xFFEA580C.toInt(),
        primaryTextArgb = 0xFF0F172A.toInt(),
        secondaryTextArgb = 0xFF475569.toInt(),
        badgeBgArgb = 0x1FEA580C,
        badgeTextArgb = 0xFFC2410C.toInt(),
        expiredBannerBgArgb = 0xFFDC2626.toInt(),
        expiredBannerTextArgb = 0xFFFFFFFF.toInt()
    );

    companion object {
        fun fromStorageKey(key: String?): WidgetTheme =
            entries.firstOrNull { it.storageKey == key } ?: GLASSMORPHISM
    }
}

enum class WidgetFont(
    val storageKey: String,
    val displayName: String,
    val subtitle: String,
) {
    JETBRAINS_MONO(
        storageKey = "jetbrains_mono",
        displayName = "JetBrains Mono",
        subtitle = "Tabular precision digits"
    ),
    SPACE_GROTESK(
        storageKey = "space_grotesk",
        displayName = "Space Grotesk",
        subtitle = "Geometric display neo-grotesque"
    ),
    PLUS_JAKARTA(
        storageKey = "plus_jakarta",
        displayName = "Plus Jakarta Sans",
        subtitle = "Clean modern architectural sans"
    );

    companion object {
        fun fromStorageKey(key: String?): WidgetFont =
            entries.firstOrNull { it.storageKey == key } ?: JETBRAINS_MONO
    }
}

enum class WidgetSizeTier(
    val displayName: String,
    val gridLabel: String,
) {
    COMPACT("Compact", "2×2"),
    MEDIUM("Medium", "4×2"),
    EXPANDED("Expanded", "4×3+");
}

enum class TimeUnitAnimation(
    val storageKey: String,
    val displayName: String,
    val description: String,
) {
    QUICK_DRUM_ROLL_DOWN(
        storageKey = "quick_drum_roll_down",
        displayName = "Quick Drum Roll Down",
        description = "Fast downward mechanical drum roll"
    ),
    VERTICAL_ROLL(
        storageKey = "vertical_roll",
        displayName = "Drum Roll Up",
        description = "Digits slide upward like a mechanical drum"
    ),
    FLIP_DOWN(
        storageKey = "flip_down",
        displayName = "Flip Card",
        description = "Split-flap downward drop with crisp bounce"
    ),
    PULSE_SCALE(
        storageKey = "pulse_scale",
        displayName = "Pulse Pop",
        description = "Elastic zoom-in pop on every tick"
    ),
    GLIDE_CROSSFADE(
        storageKey = "glide_crossfade",
        displayName = "Smooth Fade",
        description = "Minimalist optical dissolve"
    ),
    NONE(
        storageKey = "none",
        displayName = "Instant",
        description = "Direct digit swap with zero motion"
    );

    companion object {
        fun fromStorageKey(key: String?): TimeUnitAnimation =
            entries.firstOrNull { it.storageKey == key } ?: QUICK_DRUM_ROLL_DOWN
    }
}

data class AccentPreset(
    val label: String,
    val argb: Int?,
)

val AccentPresets = listOf(
    AccentPreset("Theme Default", null),
    AccentPreset("Ice Cyan", 0xFF38BDF8.toInt()),
    AccentPreset("Neon Mint", 0xFF00F5D4.toInt()),
    AccentPreset("Crimson", 0xFFFF453A.toInt()),
    AccentPreset("Solar Amber", 0xFFFBBF24.toInt()),
    AccentPreset("Electric Violet", 0xFFA78BFA.toInt()),
    AccentPreset("Burnt Orange", 0xFFEA580C.toInt()),
)

data class CountdownConfig(
    val title: String = CountdownCalculator.DEFAULT_TITLE,
    val targetTimeMillis: Long = CountdownCalculator.DEFAULT_TARGET_MILLIS,
    val timezoneId: String = CountdownCalculator.DEFAULT_TIMEZONE_ID,
    val theme: WidgetTheme = WidgetTheme.GLASSMORPHISM,
    val font: WidgetFont = WidgetFont.JETBRAINS_MONO,
    val accentColorOverride: Int? = null,
    val animation: TimeUnitAnimation = TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN,
) {
    fun effectiveAccentArgb(): Int = accentColorOverride ?: theme.defaultAccentArgb
}

data class CountdownSnapshot(
    val remainingMillis: Long,
    val isExpired: Boolean,
    val days: Long,
    val hoursOfDay: Long,
    val minutesOfHour: Long,
    val secondsOfMinute: Long,
    val totalHours: Long,
    val chronometerBaseElapsedRealtime: Long,
    val formattedTargetInZone: String,
    val formattedTargetInLocal: String,
)

object CountdownCalculator {
    const val DEFAULT_TITLE = "Doomsday"
    const val DEFAULT_TIMEZONE_ID = "Asia/Kolkata"

    /**
     * Mandatory preconfigured countdown target:
     * 17 December 2026 at 12:45:00 PM Asia/Kolkata (IST, UTC+05:30)
     * ISO-8601: 2026-12-17T12:45:00+05:30
     */
    val DEFAULT_TARGET_MILLIS: Long = Calendar.getInstance(TimeZone.getTimeZone(DEFAULT_TIMEZONE_ID)).apply {
        set(2026, Calendar.DECEMBER, 17, 12, 45, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val POPULAR_TIMEZONES: List<String> = listOf(
        "Asia/Kolkata",
        "UTC",
        "America/New_York",
        "America/Los_Angeles",
        "Europe/London",
        "Europe/Berlin",
        "Asia/Tokyo",
        "Australia/Sydney"
    )

    /**
     * Required Chronometer base calculation:
     * SystemClock.elapsedRealtime() + (targetTimeMillis - System.currentTimeMillis())
     */
    fun computeChronometerBase(
        targetTimeMillis: Long,
        currentTimeMillis: Long = System.currentTimeMillis(),
        elapsedRealtimeMillis: Long = SystemClock.elapsedRealtime(),
    ): Long {
        val deltaMillis = targetTimeMillis - currentTimeMillis
        return elapsedRealtimeMillis + deltaMillis
    }

    fun calculateSnapshot(
        config: CountdownConfig,
        currentTimeMillis: Long = System.currentTimeMillis(),
        elapsedRealtimeMillis: Long = SystemClock.elapsedRealtime(),
    ): CountdownSnapshot {
        val rawRemaining = config.targetTimeMillis - currentTimeMillis
        val isExpired = rawRemaining <= 0L
        val safeRemaining = max(0L, rawRemaining)

        val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(safeRemaining)
        val days = totalSeconds / 86_400L
        val hoursOfDay = (totalSeconds % 86_400L) / 3_600L
        val minutesOfHour = (totalSeconds % 3_600L) / 60L
        val secondsOfMinute = totalSeconds % 60L
        val totalHours = totalSeconds / 3_600L

        val base = computeChronometerBase(
            targetTimeMillis = config.targetTimeMillis,
            currentTimeMillis = currentTimeMillis,
            elapsedRealtimeMillis = elapsedRealtimeMillis
        )

        return CountdownSnapshot(
            remainingMillis = safeRemaining,
            isExpired = isExpired,
            days = days,
            hoursOfDay = hoursOfDay,
            minutesOfHour = minutesOfHour,
            secondsOfMinute = secondsOfMinute,
            totalHours = totalHours,
            chronometerBaseElapsedRealtime = base,
            formattedTargetInZone = formatTargetDateTime(config.targetTimeMillis, config.timezoneId),
            formattedTargetInLocal = formatTargetDateTime(config.targetTimeMillis, TimeZone.getDefault().id)
        )
    }

    fun formatTargetDateTime(targetTimeMillis: Long, timezoneId: String): String {
        val tz = TimeZone.getTimeZone(timezoneId)
        val formatter = SimpleDateFormat("dd MMM yyyy · hh:mm:ss a z", Locale.ENGLISH).apply {
            timeZone = tz
        }
        return formatter.format(Date(targetTimeMillis))
    }

    fun formatTargetShort(targetTimeMillis: Long, timezoneId: String): String {
        val tz = TimeZone.getTimeZone(timezoneId)
        val formatter = SimpleDateFormat("dd MMM yyyy · hh:mm a z", Locale.ENGLISH).apply {
            timeZone = tz
        }
        return formatter.format(Date(targetTimeMillis))
    }

    fun resolveSizeTier(minWidthDp: Int, minHeightDp: Int): WidgetSizeTier {
        return when {
            minWidthDp >= 240 && minHeightDp >= 165 -> WidgetSizeTier.EXPANDED
            minWidthDp >= 190 && minHeightDp >= 85 -> WidgetSizeTier.MEDIUM
            else -> WidgetSizeTier.COMPACT
        }
    }
}
