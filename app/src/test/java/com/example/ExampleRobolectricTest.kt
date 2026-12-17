package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.lunar.model.SimpleDate
import com.example.lunar.ui.AppLanguage
import com.example.lunar.ui.LunarCalendarApp
import com.example.lunar.ui.LunarCalendarViewModel
import com.example.lunar.wallpaper.WallpaperTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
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
    assertEquals("Lunar Calendar", appName)
  }

  @Test
  fun `navigate across calendar moon converter and wallpaper tabs`() {
    val vm = LunarCalendarViewModel(
      initialToday = SimpleDate(2026, 12, 16),
      initialLanguage = AppLanguage.ENGLISH
    )
    composeTestRule.setContent {
      LunarCalendarApp(providedViewModel = vm)
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("December 2026").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_moon").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Upcoming Major Phases").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_converter").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Date Converter").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_wallpaper").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("apply_wallpaper_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("auto_holiday_wallpaper_switch").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `switch language to Vietnamese updates app UI`() {
    val vm = LunarCalendarViewModel(
      initialToday = SimpleDate(2026, 12, 16),
      initialLanguage = AppLanguage.ENGLISH
    )
    composeTestRule.setContent {
      LunarCalendarApp(providedViewModel = vm)
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("language_mode_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Lịch Âm").assertIsDisplayed()
    composeTestRule.onNodeWithText("Tháng 12 2026").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_wallpaper").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Tự Động Đổi Theo Ngày Lễ").performScrollTo().assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `set app wallpaper applies immediately and can be cleared`() {
    val vm = LunarCalendarViewModel(
      initialToday = SimpleDate(2026, 12, 16),
      initialLanguage = AppLanguage.ENGLISH
    )
    composeTestRule.setContent {
      LunarCalendarApp(providedViewModel = vm)
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_tab_wallpaper").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("wallpaper_theme_tet").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("apply_wallpaper_button").performScrollTo().performClick()
    shadowOf(Looper.getMainLooper()).idle()
    composeTestRule.waitForIdle()

    assertEquals(WallpaperTheme.LUNAR_NEW_YEAR, vm.uiState.value.wallpaperSettings.activeAppTheme)
    composeTestRule.onNodeWithTag("wallpaper_apply_feedback_banner").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("clear_wallpaper_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertNull(vm.uiState.value.wallpaperSettings.activeAppTheme)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w320dp-h540dp")
  fun `adaptive layouts render cleanly on narrow Flip cover and unfolded Fold screens`() {
    val vm = LunarCalendarViewModel(
      initialToday = SimpleDate(2026, 12, 16),
      initialLanguage = AppLanguage.ENGLISH
    )
    composeTestRule.setContent {
      LunarCalendarApp(providedViewModel = vm)
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("December 2026").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_wallpaper").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("apply_wallpaper_button").performScrollTo().assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w880dp-h740dp")
  fun `adaptive two-pane layout shows navigation rail on unfolded Fold width`() {
    val vm = LunarCalendarViewModel(
      initialToday = SimpleDate(2026, 12, 16),
      initialLanguage = AppLanguage.ENGLISH
    )
    composeTestRule.setContent {
      LunarCalendarApp(providedViewModel = vm)
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("rail_tab_wallpaper").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("apply_wallpaper_button").performScrollTo().assertIsDisplayed()
  }
}
