package com.avinash.chronos

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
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
        val nodes = composeRule.onAllNodesWithTag(
            "chronos-primary-tab-$description",
            useUnmergedTree = true
        )
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            nodes.fetchSemanticsNodes().isNotEmpty()
        }
        nodes.onFirst().performClick()
        advanceUiFrame()
        waitForPrimaryContent(description)

        when (description) {
            "Clock" -> waitForSegment("Clock")
            "Health" -> waitForSegment("Steps")
        }
    }

    private fun waitForPrimaryContent(tab: String) {
        checkpoint("Waiting for primary content: $tab")
        val content = composeRule.onAllNodesWithTag(
            "chronos-primary-content-$tab",
            useUnmergedTree = true
        )
        composeRule.waitUntil(timeoutMillis = 60_000L) {
            advanceUiFrame()
            content.fetchSemanticsNodes().isNotEmpty()
        }
        checkpoint("Primary screen content rendered: $tab")
    }

    private fun waitForSegment(label: String) {
        val nodes = composeRule.onAllNodesWithTag(
            "chronos-segment-$label",
            useUnmergedTree = true
        )
        // This test deliberately disables automatic clock advancement so the app's
        // one-second refresh cannot starve gestures. Drive frames while waiting for
        // state changes to reach the semantics tree after a segment click.
        // HealthTab is a large Compose destination on software-rendered CI emulators.
        // Cold JIT/layout work can take longer than the normal 15 s UI assertion window.
        composeRule.waitUntil(timeoutMillis = 45_000L) {
            advanceUiFrame()
            nodes.fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun swipeFromVisibleSegment() {
        // The scrolling Row's own semantics node is not stable on every Compose frame.
        // Start the swipe on a visible tagged child; the horizontalScroll parent receives
        // the same drag gesture through normal pointer hit-testing.
        val candidates = listOf(
            "Clock", "Alarm", "Timer", "Stopwatch", "World",
            "Steps", "Fitness", "Breathing", "Sleep", "Reminders"
        )
        val source = candidates.firstOrNull { label ->
            runCatching {
                composeRule.onNodeWithTag(
                    "chronos-segment-$label",
                    useUnmergedTree = true
                ).assertIsDisplayed()
                true
            }.getOrDefault(false)
        } ?: error("No visible segmented tab is available for horizontal swipe input.")
        checkpoint("Swiping from visible segment: $source")
        composeRule.onNodeWithTag(
            "chronos-segment-$source",
            useUnmergedTree = true
        ).performTouchInput { swipeLeft() }
        advanceUiFrame()
    }

    private fun clickSegment(label: String) {
        checkpoint("Opening nested destination: $label")
        waitForSegment(label)
        // Use the merged selectable node for the click. The unmerged node
        // carrying only the test tag is a semantics child and may not dispatch
        // the parent's selectable onClick action on every Compose version.
        val target = composeRule.onNodeWithTag(
            "chronos-segment-$label",
            useUnmergedTree = false
        )
        var visible = runCatching { target.assertIsDisplayed(); true }.getOrDefault(false)
        for (attempt in 0 until 12) {
            if (visible) break
            checkpoint("Swiping segmented tabs to reveal $label (attempt ${attempt + 1})")
            swipeFromVisibleSegment()
            visible = runCatching { target.assertIsDisplayed(); true }.getOrDefault(false)
        }
        check(visible) { "Nested destination '$label' did not become visible after horizontal scrolling." }
        checkpoint("Nested destination is visible: $label")
        // Record actual touch target and scroll viewport bounds. This makes
        // clipped/off-screen tap targets diagnosable from failure-only CI logs.
        val targetBounds = target.fetchSemanticsNode().boundsInRoot
        val viewportBounds = composeRule.onNodeWithTag(
            "chronos-segmented-tabs",
            useUnmergedTree = true
        ).fetchSemanticsNode().boundsInRoot
        checkpoint("Nested destination touch bounds: $label target=$targetBounds viewport=$viewportBounds")

        // Dispatch through the selectable node's semantics action. This avoids
        // coordinate-based pointer taps being lost by the horizontally scrolling
        // parent on slow software-rendered CI emulators.
        target.performClick()
        composeRule.waitUntil(timeoutMillis = 45_000L) {
            advanceUiFrame()
            runCatching { target.assertIsSelected(); true }.getOrDefault(false)
        }
        checkpoint("Nested destination selected after tap: $label=true")
        waitForDestinationContent(label)
    }

    private fun waitForDestinationContent(label: String) {
        // Match stable destination tags instead of localized visible strings.
        // ChronosText intentionally renders Hinglish by default, so English text
        // assertions can fail even when the requested screen is already visible.
        val content = composeRule.onAllNodesWithTag(
            "chronos-destination-content-$label",
            useUnmergedTree = true
        )
        checkpoint("Waiting for destination semantics tag: chronos-destination-content-$label")
        composeRule.waitUntil(timeoutMillis = 45_000L) {
            advanceUiFrame()
            content.fetchSemanticsNodes().isNotEmpty()
        }
        checkpoint("Nested destination content rendered: $label")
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

        // The Activity starts on Clock; assert the default nested tab without reselecting it.
        waitForSegment("Clock")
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
