package com.example

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.CountdownRepository
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.WidgetFont
import com.example.model.WidgetSizeTier
import com.example.model.WidgetTheme
import com.example.widget.DoomsdayWidgetRenderer
import com.example.widget.SystemSyncReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Doomsday Widget", appName)
    }

    @Test
    fun `remote views configures native chronometer countdown mode accurately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val target = CountdownCalculator.DEFAULT_TARGET_MILLIS
        val now = target - 90_000L
        val elapsed = 12_345L

        val config = CountdownConfig(
            title = "Doomsday",
            targetTimeMillis = target,
            theme = WidgetTheme.GLASSMORPHISM,
            font = WidgetFont.JETBRAINS_MONO
        )
        val remoteViews = DoomsdayWidgetRenderer.render(
            context = context,
            appWidgetId = 42,
            config = config,
            sizeTier = WidgetSizeTier.MEDIUM,
            currentTimeMillis = now,
            elapsedRealtimeMillis = elapsed
        )

        val container = FrameLayout(context)
        val inflated = remoteViews.apply(context, container)

        val chronometer = inflated.findViewById<Chronometer>(R.id.widget_chronometer)
        assertTrue(chronometer.isCountDown)
        assertEquals(elapsed + 90_000L, chronometer.base)

        val titleView = inflated.findViewById<TextView>(R.id.widget_title)
        assertEquals("Doomsday", titleView.text.toString())

        val activeContainer = inflated.findViewById<View>(R.id.widget_active_container)
        val expiredContainer = inflated.findViewById<View>(R.id.widget_expired_container)
        assertEquals(View.VISIBLE, activeContainer.visibility)
        assertEquals(View.GONE, expiredContainer.visibility)
    }

    @Test
    fun `remote views shows bold expired banner when countdown target passed`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val target = 1_700_000_000_000L
        val now = target + 5_000L

        val remoteViews = DoomsdayWidgetRenderer.render(
            context = context,
            appWidgetId = 77,
            config = CountdownConfig(title = "Zero Hour", targetTimeMillis = target, theme = WidgetTheme.AMOLED_BLACK),
            sizeTier = WidgetSizeTier.EXPANDED,
            currentTimeMillis = now,
            elapsedRealtimeMillis = 99_000L
        )

        val inflated = remoteViews.apply(context, FrameLayout(context))
        val activeContainer = inflated.findViewById<View>(R.id.widget_active_container)
        val expiredContainer = inflated.findViewById<View>(R.id.widget_expired_container)
        val expiredBadge = inflated.findViewById<TextView>(R.id.widget_expired_badge)

        assertEquals(View.GONE, activeContainer.visibility)
        assertEquals(View.VISIBLE, expiredContainer.visibility)
        assertEquals("ZERO HOUR REACHED", expiredBadge.text.toString())
    }

    @Test
    fun `repository persists per widget config and system sync updates timestamp`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CountdownRepository.getInstance(context)
        val customConfig = CountdownConfig(
            title = "Mission Alpha",
            targetTimeMillis = 1_800_000_000_000L,
            timezoneId = "UTC",
            theme = WidgetTheme.NEON_DIGITAL,
            font = WidgetFont.SPACE_GROTESK
        )
        repo.saveWidgetConfig(101, customConfig)
        val loaded = repo.getWidgetConfig(101)
        assertEquals("Mission Alpha", loaded.title)
        assertEquals(WidgetTheme.NEON_DIGITAL, loaded.theme)
        assertEquals(WidgetFont.SPACE_GROTESK, loaded.font)

        val receiver = SystemSyncReceiver()
        receiver.onReceive(context, Intent(Intent.ACTION_TIME_CHANGED))
        assertEquals("System Time Changed", repo.state.value.lastSyncReason)
    }

    @Test
    fun `main activity displays live preview and toggles expired banner preview`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_live_preview_card").assertIsDisplayed()
        composeRule.onNodeWithTag("live_dhms_strip").assertIsDisplayed()

        composeRule.onNodeWithTag("simulate_expired_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expired_banner_preview").assertIsDisplayed()
    }
}
