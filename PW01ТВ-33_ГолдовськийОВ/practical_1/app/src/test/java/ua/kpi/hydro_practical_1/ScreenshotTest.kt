package ua.kpi.hydro_practical_1

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * JVM-тест (Robolectric + Roborazzi): запускає MainActivity, натискає кнопки
 * і зберігає знімки екрана кожного режиму до/після оновлення даних.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) = rule.onRoot().captureRoboImage("build/shots/$name.png")

    private fun open(mode: String) {
        rule.onNodeWithText(mode).performClick()
        rule.waitForIdle()
    }

    @Test
    fun homework() {
        shot("hw_1")
        rule.onNodeWithText("Оновити значення").performClick(); rule.waitForIdle()
        shot("hw_2")
    }

    @Test
    fun level1() {
        open("Базовий рівень"); shot("l1_1")
        repeat(3) { rule.onNodeWithText("Оновити дані").performClick() }
        rule.waitForIdle(); shot("l1_2")
    }

    @Test
    fun level2() {
        open("Середній рівень"); shot("l2_1")
        rule.onNodeWithText("Оновити показники").performClick(); rule.waitForIdle(); shot("l2_2")
    }

    @Test
    fun level3() {
        open("Просунутий рівень"); shot("l3_1")
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Оновити показники").performClick()
        rule.mainClock.advanceTimeBy(400) // середина анімації
        shot("l3_mid")
        rule.mainClock.autoAdvance = true
        rule.waitForIdle(); shot("l3_2")
    }
}
