package com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.notes

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.plcoding.cleanarchitecturenoteapp.core.util.TestTag
import com.plcoding.cleanarchitecturenoteapp.di.AppModule
import com.plcoding.cleanarchitecturenoteapp.feature_note.presentation.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
@UninstallModules(AppModule::class)
@ExperimentalAnimationApi
class NotesScreenKtTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun checkAllComponentsOfNotesPage() {
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your note").assertExists()
        composeRule.onNodeWithTag(TestTag.ADD_NOTE).assertExists()
        composeRule.onNodeWithContentDescription(label = "Sort").assertExists()
    }

    @Test
    fun createNote() {
        val currentText = "Test Note"
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your note").assertExists()
        composeRule.onNodeWithContentDescription("Add note").performClick()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithTag(TestTag.INPUT_TITLE_NOTE)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTag.INPUT_TITLE_NOTE).performTextInput(currentText)
        composeRule.onNodeWithTag(TestTag.INPUT_BODY_NOTE).performTextInput("Test Content")
        composeRule.onNodeWithContentDescription("Save note").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(currentText).assertExists(errorMessageOnFail = "failed to create note")
    }


}