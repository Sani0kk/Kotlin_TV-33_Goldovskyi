package ua.kpi.hydro_practical_7

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit
import ua.kpi.hydro_practical_7.domain.HydroCalculator

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private fun shot(n: String) = rule.onRoot().captureRoboImage("build/shots/$n.png")
    private fun click(t: String) { rule.onNodeWithText(t).performClick(); rule.waitForIdle() }
    private fun idle() { rule.mainClock.advanceTimeBy(2000); ShadowLooper.idleMainLooper(2, TimeUnit.SECONDS); rule.waitForIdle() }

    @Test fun calc() = assertEquals(121.84, HydroCalculator.power(1200.0, 11.5), 0.01) // 1000·9,81·1200·11,5·0,9
    @Test fun homework() { repeat(2) { click("+ Затвор") }; repeat(4) { click("+6 год") }; shot("hw") }
    @Test fun basic() {
        click("Базовий рівень"); rule.onNodeWithTag("level").performTextReplacement("104.1")
        rule.onNodeWithTag("operator").performTextReplacement("Олександр"); shot("l1_input"); click("Зберегти у ViewModel"); shot("l1_view")
    }
    @Test fun medium() {
        click("Середній рівень"); rule.onNodeWithTag("flow").performTextReplacement("-5"); shot("l2_err")
        rule.onNodeWithTag("flow").performTextReplacement("1400"); rule.onNodeWithTag("level").performTextReplacement("105.6")
        click("Підсумок"); shot("l2_summary")
    }
    @Test fun advanced() {
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Просунутий рівень").performClick(); rule.mainClock.advanceTimeBy(200); shot("l3_loading")
        rule.mainClock.autoAdvance = true; idle(); shot("l3_ok")
        click("Імітувати збій"); idle(); shot("l3_error")
    }
    @Test @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun advancedWide() { click("Просунутий рівень"); idle(); shot("l3_wide") }
}
