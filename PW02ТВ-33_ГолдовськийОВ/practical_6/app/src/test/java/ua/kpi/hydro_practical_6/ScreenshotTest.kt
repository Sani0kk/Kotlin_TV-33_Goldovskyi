package ua.kpi.hydro_practical_6

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit
import ua.kpi.hydro_practical_6.logic.FormValidator

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private fun shot(n: String) = rule.onRoot().captureRoboImage("build/shots/$n.png")
    private fun click(t: String) { val n = rule.onNodeWithText(t); try { n.performScrollTo() } catch (_: AssertionError) {}; n.performClick(); rule.waitForIdle() }
    private fun type(tag: String, v: String) { val n = rule.onNodeWithTag(tag); try { n.performScrollTo() } catch (_: AssertionError) {}; n.performTextReplacement(v) }
    private fun fillAdvanced(email: String, level: String, inflow: String, outflow: String) {
        type("email", email); type("password", "Hydro2026"); type("level", level); type("inflow", inflow); type("outflow", outflow)
    }

    @Test fun rules() {
        assertEquals("Додайте цифру", FormValidator.passwordStrong("Hydroplant"))
        assertEquals("Рівень вище НПР: скидання має бути ≥ припливу", FormValidator.outflowRule("105.6", "2000", "1500"))
        assertNull(FormValidator.email("op@hpp.ua"))
    }
    @Test fun homework() { click("Підписатися"); shot("hw_err"); type("name", "Олександр"); type("email", "oleksandr@hpp.ua"); click("Підписатися"); shot("hw_ok") }
    @Test fun basic() { click("Базовий рівень"); type("operator", "Олександр"); click("Підтвердити"); shot("l1_err") }
    @Test fun medium() {
        click("Середній рівень"); type("email", "oleksandr@hpp"); type("password", "hydro"); type("level", "112"); type("inflow", "1800"); shot("l2_err")
        type("email", "oleksandr@hpp.ua"); type("password", "hydro2026"); type("level", "103.2"); type("outflow", "1500"); click("Зберегти замір"); shot("l2_ok")
    }
    @Test fun advanced() {
        click("Просунутий рівень"); fillAdvanced("operator@hpp.ua", "105.6", "2000", "1500"); click("Зберегти"); shot("l3_rule")
        type("outflow", "2100"); rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Зберегти").performScrollTo().performClick(); rule.mainClock.advanceTimeBy(200); shot("l3_loading")
        rule.mainClock.advanceTimeBy(2000); ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS); rule.mainClock.autoAdvance = true; rule.waitForIdle(); shot("l3_taken")
        type("email", "oleksandr@hpp.ua"); click("Зберегти"); rule.mainClock.advanceTimeBy(3000); ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS); rule.waitForIdle(); shot("l3_ok")
    }
    @Test @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun advancedWide() { click("Просунутий рівень"); click("Зберегти"); shot("l3_wide") }
}
