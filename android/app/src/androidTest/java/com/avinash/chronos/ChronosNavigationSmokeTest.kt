package com.avinash.chronos

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.fetchSemanticsNodes
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs on a real Android runtime (CI emulator or physical device), not a Compose preview.
 * The test deliberately checks the user-facing primary navigation rather than implementation details.
 */
@RunWith(AndroidJUnit4::class)
class ChronosNavigationSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun allSixPrimaryDestinationsRemainReachable() {
        // The startup video may complete before this test is scheduled; accept either state.
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            composeRule.onAllNodesWithContentDescription("Calendar", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Skip", substring = true, useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
        }

        val skip = composeRule.onAllNodesWithText(
            "Skip",
            substring = true,
            useUnmergedTree = true
        )
        if (skip.fetchSemanticsNodes().isNotEmpty()) {
            skip.onFirst().performClick()
        }

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithContentDescription("Calendar", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        listOf("Clock", "Calendar", "Health", "Habits", "Widgets", "Settings").forEach { destination ->
            val nodes = composeRule.onAllNodesWithContentDescription(
                destination,
                useUnmergedTree = true
            )
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                nodes.fetchSemanticsNodes().isNotEmpty()
            }
            if (destination == "Settings") nodes.onLast().performClick()
            else nodes.onFirst().performClick()
            composeRule.waitForIdle()
        }
    }
}
