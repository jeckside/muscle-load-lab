package com.muscleloadlab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class WorkoutSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun canOpenWorkoutEntrySurface() {
        composeRule.onNodeWithText("Muscle Load Lab").assertIsDisplayed()
        composeRule.onNodeWithText("Сегодня").performClick()

        if (composeRule.onAllNodesWithText("Начать").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Начать").performClick()
        }

        composeRule.onNodeWithText("Упражнение").assertIsDisplayed()
        composeRule.onNodeWithText("Бег/ходьба").assertIsDisplayed()
    }
}
