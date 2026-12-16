package com.example

import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.WidgetSizeTier
import com.example.model.WidgetTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `mandatory default target matches 17 Dec 2026 12_45 PM IST`() {
        // 2026-12-17T12:45:00+05:30 == 2026-12-17T07:15:00Z == 1797491700000L
        assertEquals(1797491700000L, CountdownCalculator.DEFAULT_TARGET_MILLIS)

        val defaultConfig = CountdownConfig()
        assertEquals("Doomsday", defaultConfig.title)
        assertEquals("Asia/Kolkata", defaultConfig.timezoneId)
        assertEquals(WidgetTheme.GLASSMORPHISM, defaultConfig.theme)
    }

    @Test
    fun `chronometer base uses elapsedRealtime plus remaining delta`() {
        val target = 1797491700000L
        val now = target - 125_000L // 2m 5s remaining
        val elapsed = 4_500_000L

        val base = CountdownCalculator.computeChronometerBase(
            targetTimeMillis = target,
            currentTimeMillis = now,
            elapsedRealtimeMillis = elapsed
        )
        assertEquals(4_625_000L, base)
    }

    @Test
    fun `snapshot breaks down days hours minutes seconds accurately`() {
        val target = 1797491700000L
        // 2 days, 3 hours, 4 minutes, 5 seconds before target
        val delta = ((2L * 86_400L) + (3L * 3_600L) + (4L * 60L) + 5L) * 1_000L
        val now = target - delta
        val snapshot = CountdownCalculator.calculateSnapshot(
            config = CountdownConfig(targetTimeMillis = target),
            currentTimeMillis = now,
            elapsedRealtimeMillis = 10_000L
        )

        assertFalse(snapshot.isExpired)
        assertEquals(2L, snapshot.days)
        assertEquals(3L, snapshot.hoursOfDay)
        assertEquals(4L, snapshot.minutesOfHour)
        assertEquals(5L, snapshot.secondsOfMinute)
        assertEquals(51L, snapshot.totalHours)
        assertEquals(10_000L + delta, snapshot.chronometerBaseElapsedRealtime)
    }

    @Test
    fun `expired snapshot clamps remaining to zero and flags expired`() {
        val target = 1797491700000L
        val now = target + 60_000L
        val snapshot = CountdownCalculator.calculateSnapshot(
            config = CountdownConfig(targetTimeMillis = target),
            currentTimeMillis = now,
            elapsedRealtimeMillis = 50_000L
        )

        assertTrue(snapshot.isExpired)
        assertEquals(0L, snapshot.remainingMillis)
        assertEquals(0L, snapshot.days)
    }

    @Test
    fun `size tier resolves compact medium and expanded accurately`() {
        assertEquals(WidgetSizeTier.COMPACT, CountdownCalculator.resolveSizeTier(140, 110))
        assertEquals(WidgetSizeTier.MEDIUM, CountdownCalculator.resolveSizeTier(260, 115))
        assertEquals(WidgetSizeTier.EXPANDED, CountdownCalculator.resolveSizeTier(280, 190))
    }

    @Test
    fun `time unit animation resolves storage keys and defaults to quick drum roll down`() {
        assertEquals(
            com.example.model.TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN,
            CountdownConfig().animation
        )
        com.example.model.TimeUnitAnimation.entries.forEach { option ->
            assertEquals(
                option,
                com.example.model.TimeUnitAnimation.fromStorageKey(option.storageKey)
            )
        }
        assertEquals(
            com.example.model.TimeUnitAnimation.QUICK_DRUM_ROLL_DOWN,
            com.example.model.TimeUnitAnimation.fromStorageKey("unknown_key")
        )
    }
}
