package ua.kpi.hydro_practical_3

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
import ua.kpi.hydro_practical_3.logic.ReservoirController
import ua.kpi.hydro_practical_3.logic.ReservoirState

/** Перевірка логіки та знімки екранів (портрет і альбомна орієнтація). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) = rule.onRoot().captureRoboImage("build/shots/$name.png")
    private fun open(mode: String) { rule.onNodeWithText(mode).performClick(); rule.waitForIdle() }
    private fun click(text: String) { rule.onNodeWithText(text).performClick(); rule.waitForIdle() }

    @Test fun logic() {
        assertEquals(4, ReservoirController.recommendedGates(2300.0))   // (2300-900)/400 = 3.5 → 4
        val s = ReservoirController.simulate(ReservoirState(level = 103.6, inflow = 2100.0, openGates = 0), 6)
        assertEquals(103.816, s.level, 0.001)                          // 1200·21600/1.2e8 = 0.216
    }

    @Test fun homework() { shot("hw_1"); click("Отримати пораду"); shot("hw_2") }

    @Test fun basic() { open("Базовий рівень"); shot("l1_1"); click("Відкрити затвори"); shot("l1_2") }

    @Test fun medium() { open("Середній рівень"); repeat(3) { click("+ Відкрити") }; shot("l2") }

    @Test fun advanced() {
        open("Просунутий рівень"); shot("l3_1")
        repeat(8) { click("Наступні 6 год") }; shot("l3_alarm")    // без скидання рівень перевищує НПР
        repeat(4) { click("+ Відкрити") }; repeat(3) { click("Наступні 6 год") }; shot("l3_gates")
    }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun advancedLandscape() { open("Просунутий рівень"); repeat(8) { click("Наступні 6 год") }; shot("l3_land") }
}
