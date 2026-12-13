package ua.kpi.hydro_practical_5

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private fun shot(n: String) = rule.onRoot().captureRoboImage("build/shots/$n.png")
    private fun click(t: String) { rule.onNodeWithText(t).performClick(); rule.waitForIdle() }

    @Test fun homework() {
        click("Увійти"); shot("hw_err")
        rule.onNodeWithTag("Логін").performTextReplacement("Олександр")
        rule.onNodeWithTag("Пароль").performTextReplacement("hydro2026"); click("Увійти"); shot("hw_ok")
    }
    @Test fun basic() { click("Базовий рівень"); shot("l1_menu"); click("Моніторинг рівня води"); shot("l1_stub") }
    @Test fun medium() {
        click("Середній рівень"); click("Внести замір")
        rule.onNodeWithTag("level").performTextReplacement("105.4"); shot("l2_form"); click("Зберегти"); shot("l2_menu")
        click("Деталі заміру"); shot("l2_details")
    }
    @Test fun advanced() {
        click("Просунутий рівень"); shot("l3_menu"); click("Моніторинг"); shot("l3_mon")
    }
    @Test @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun advancedWide() { click("Просунутий рівень"); click("Налаштування"); shot("l3_wide") }
}
