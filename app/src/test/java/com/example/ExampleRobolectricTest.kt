package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.StudentEntity
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StudentOnboardingScreen
import com.example.ui.theme.MateMagicaTheme
import com.example.ui.viewmodel.MateMagicaUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MateMagica", appName)
  }

  @Test
  fun `startup onboarding does not display google sign in`() {
    composeTestRule.setContent {
      MateMagicaTheme {
        StudentOnboardingScreen(onCreateStudent = { _, _, _ -> })
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("student_onboarding_name_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("google_sign_in_button").assertDoesNotExist()
  }

  @Test
  fun `home screen shows schede button and does not show google sign in`() {
    val student = StudentEntity(
      id = "stud_1",
      userId = "local_offline_user",
      name = "Sofia",
      grade = 3,
      avatarId = "gufetto",
      stars = 10,
      xp = 0,
      streakDays = 1,
      lastStudyDate = "2026-12-06",
      unlockedStickersCsv = "",
      createdAtMillis = 0L,
      updatedAtMillis = 0L,
      pendingSync = false
    )
    composeTestRule.setContent {
      MateMagicaTheme {
        HomeScreen(
          uiState = MateMagicaUiState(
            students = listOf(student),
            activeStudent = student,
            isInitialReady = true,
            isCloudLinked = false
          ),
          columnsCount = 1,
          onTopicClick = {},
          onOpenWorksheets = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_worksheets_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("google_sign_in_button").assertDoesNotExist()
  }
}
