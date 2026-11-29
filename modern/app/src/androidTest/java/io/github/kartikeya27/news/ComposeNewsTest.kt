package io.github.kartikeya27.news

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ComposeNewsTest {
    @get:Rule val compose = createAndroidComposeRule<ComposeNewsActivity>()
    @Test fun articleNavigation() {
        compose.onNodeWithTag("headline-0").performClick()
        compose.onNodeWithTag("article").assertTextEquals("Article: Technology news")
        compose.onNodeWithTag("back").performClick()
        compose.onNodeWithTag("headline-0").assertIsDisplayed()
    }
    @Test fun offlineRecovery() {
        compose.onNodeWithTag("connection").performClick()
        compose.onNodeWithTag("error").assertIsDisplayed()
        compose.onNodeWithTag("headline-0").assertDoesNotExist()
        compose.onNodeWithTag("connection").performClick()
        compose.onNodeWithTag("headline-0").assertIsDisplayed()
    }
    @Test fun controlsExposeAccessibleActions() {
        compose.onNodeWithTag("connection").assertHasClickAction().assertIsEnabled()
        compose.onNodeWithTag("headline-0").assertHasClickAction().assertTextEquals("Technology news")
    }
}
