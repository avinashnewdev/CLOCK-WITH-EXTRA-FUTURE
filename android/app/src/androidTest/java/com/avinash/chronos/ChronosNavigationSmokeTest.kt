package com.avinash.chronos

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs on an Android emulator/device, not a Compose preview.
 * Covers the 6 primary tabs and all nested clock/health destinations without creating user data.
 */
@RunWith(AndroidJUnit4::class)
class ChronosNavigationSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>().apply {
        // Set before ActivityScenarioRule launches MainActivity, which runs a perpetual one-second refresh.
        mainClock.autoAdvance = false
    }

    private fun advanceUiFrame() {
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun checkpoint(message: String) {
        android.util.Log.i("ChronosNavigationSmoke", message)
    }

    private fun clickTab(description: String) {
        checkpoint("Opening primary tab: $description")
        val nodes = composeRule.onAllNodesWithContentDescription(description)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            nodes.fetchSemanticsNodes().isNotEmpty()
        }
        if (description == "Settings") nodes.onLast().performClick()
        else nodes.onFirst().performClick()
        advanceUiFrame()
    }

    private fun clickSegment(label: String) {
        checkpoint("Opening nested destination: $label")
        // The prototype-compatible segmented row is horizontally scrollable; scroll its
        // container to the tagged destination before querying/clicking the off-screen tab.
        composeRule.onNodeWithTag("chronos-segmented-tabs")
            .performScrollToNode(hasTestTag("chronos-segment-$label"))
        checkpoint("Nested destination is visible: $label")
        composeRule.onNodeWithTag("chronos-segment-$label").performClick()
        advanceUiFrame()
    }

    @Test
    fun primaryTabsAndNestedClockHealthScreensRemainReachable() {
        checkpoint("Smoke test started with manual Compose clock")
        // Manual mode requires explicit frames for the initial composition before reading semantics.
        advanceUiFrame()
        advanceUiFrame()
        // The app may finish the splash before this test starts. If it is still visible, skip it.
        composeRule.waitUntil(timeoutMillis = 20_000L) {
            composeRule.onAllNodesWithContentDescription("Calendar").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Skip", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        val skip = composeRule.onAllNodesWithText("Skip", substring = true)
        if (skip.fetchSemanticsNodes().isNotEmpty()) {
            checkpoint("Skipping startup splash")
            skip.onFirst().performClick()
            advanceUiFrame()
        }
        checkpoint("Startup splash cleared")

        clickTab("Clock")
        listOf("Alarm", "Timer", "Stopwatch", "World").forEach(::clickSegment)

        clickTab("Calendar")
        clickTab("Health")
        listOf("Fitness", "Breathing", "Sleep", "Reminders").forEach(::clickSegment)

        clickTab("Habits")
        clickTab("Widgets")
        clickTab("Settings")
        checkpoint("Smoke test completed")
    }
}
