package ua.kpi.hydro_practical_2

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
import ua.kpi.hydro_practical_2.composables.calculatePowerBasic
import ua.kpi.hydro_practical_2.data.ReservoirInput
import ua.kpi.hydro_practical_2.logic.ReservoirCalculator
import ua.kpi.hydro_practical_2.logic.calculatePowerMedium

/** Перевірка розрахунків і знімки екранів кожного режиму після розрахунку. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) = rule.onRoot().captureRoboImage("build/shots/$name.png")
    private fun open(mode: String) { rule.onNodeWithText(mode).performClick(); rule.waitForIdle() }
    private fun click(text: String) { rule.onNodeWithText(text).performClick(); rule.waitForIdle() }

    @Test fun formulas() {
        assertEquals(105.95, calculatePowerBasic(12.0), 0.01)           // 1000·9,81·1000·12·0,9
        assertEquals(96.46, calculatePowerMedium(950.0, 11.5, 0.9), 0.01)
        val f = ReservoirCalculator.forecast(ReservoirInput(103.0, 1800.0, 1200.0, 120.0, 48.0))
        assertEquals(0.864, f.levelChange, 0.001)                        // 600·172800/1.2e8
    }

    @Test fun homework() { shot("hw_1"); click("Спрогнозувати"); shot("hw_2") }

    @Test fun basic() { open("Базовий рівень"); click("Розрахувати"); shot("l1") }

    @Test fun medium() {
        open("Середній рівень"); click("Розрахувати"); shot("l2")
        rule.onNodeWithTag("ККД η (0–1)").performTextReplacement("1.5"); click("Розрахувати"); shot("l2_err")
    }

    @Test fun advanced() {
        open("Просунутий рівень"); click("Розрахувати"); shot("l3")
        rule.onNodeWithTag("Верхній б'єф, м").performTextReplacement("105.8"); click("Розрахувати"); shot("l3_crit")
    }
}
