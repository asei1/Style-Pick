package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.database.SavedStyleEntity
import com.example.ui.screens.LocalStyleRecommendationItem
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val dummyStyle = SavedStyleEntity(
        name = "포근한 가을 데이트 룩",
        gender = "공용",
        ageGroup = "전체",
        tempMin = 12f,
        tempMax = 19f,
        top = "오버핏 베이지 니트",
        bottom = "크림색 팬츠",
        outer = "트렌치 코트",
        footwear = "화이트 스니커즈",
        accessory = "가죽 토트백",
        description = "선선하고 분위기 있는 봄, 가을에 어울리는 추천 코디입니다.",
        isCustom = false
    )

    composeTestRule.setContent { 
        MyApplicationTheme { 
            LocalStyleRecommendationItem(style = dummyStyle) 
        } 
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
