package com.jaydevtrivedi.navigation3example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.jaydevtrivedi.navigation3example", appContext.packageName)
    }

    @Test
    fun switchingBetweenInboxStudioExploreAndLabTabs_doesNotCrashOnMultiPaneTablets() {
        composeTestRule.waitForIdle()

        // Navigate Inbox (ListDetailScene) -> Studio (SupportingPaneScene)
        composeTestRule.onNodeWithContentDescription("Studio (Ctrl+2)").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Studio • MAIN PANE", substring = true).assertIsDisplayed()

        // Open Studio's Supporting Chapters Pane
        composeTestRule.onNodeWithContentDescription("Open Chapters Supporting Pane").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Chapters • SUPPORTING PANE").assertIsDisplayed()

        // Switch back to Inbox (ListDetailScene) and back to Studio (SupportingPaneScene)
        composeTestRule.onNodeWithContentDescription("Inbox (Ctrl+1)").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Studio (Ctrl+2)").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Studio • MAIN PANE", substring = true).assertIsDisplayed()

        // Switch through Explore and State Lab as well
        composeTestRule.onNodeWithContentDescription("Explore (Ctrl+3)").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("State Lab (Ctrl+4)").performClick()
        composeTestRule.waitForIdle()
    }
}
