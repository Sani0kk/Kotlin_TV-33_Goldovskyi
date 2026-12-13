package ua.kpi.hydro_practical_8

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit
import ua.kpi.hydro_practical_8.domain.MeasurementValidator

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private fun shot(n: String) = rule.onRoot().captureRoboImage("build/shots/$n.png")
    private fun settle() { repeat(15) { ShadowLooper.idleMainLooper(200, TimeUnit.MILLISECONDS); Thread.sleep(60); rule.mainClock.advanceTimeBy(200) }; rule.waitForIdle() }
    private fun waitText(t: String) = rule.waitUntil(8000) { ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS); rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun click(t: String) { val n = rule.onAllNodesWithText(t).onFirst(); try { n.performScrollTo() } catch (_: AssertionError) {}; n.performClick(); settle() }
    private fun type(tag: String, v: String) { val n = rule.onNodeWithTag(tag); try { n.performScrollTo() } catch (_: AssertionError) {}; n.performTextReplacement(v) }

    @Test fun validator() {
        assertEquals("Рівень має бути в межах 92,5–110 м", MeasurementValidator.validate("120", "400")["level"])
        assertTrue(MeasurementValidator.validate("103.2", "400").isEmpty())
    }
    @Test fun basic() {
        click("Базовий рівень"); type("level", "103.4"); click("Зберегти"); type("level", "104.1"); click("Зберегти"); waitText("Записів у базі: 2"); shot("l1")
    }
    @Test fun homework() {
        waitText("Агрегат №3"); type("level", "120"); type("flow", "400"); click("Додати"); shot("hw_err")
        type("level", "104.2"); type("note", "нічний обхід"); click("Додати"); waitText("нічний обхід"); shot("hw_added")
        click("Змінити"); type("level", "104.9"); click("Зберегти зміни"); waitText("104.90 м"); shot("hw_edited")
    }
    @Test fun medium() {
        click("Середній рівень"); waitText("Агрегат №3"); click("Завантажити телеметрію"); waitText("із сервера"); shot("l2_sync")
        type("search", "ранковий"); settle(); shot("l2_search")
    }
    @Test fun advanced() {
        click("Просунутий рівень"); waitText("Агрегат №3"); click("Синхронізувати"); waitText("із сервера"); shot("l3_sync")
        click("Вище НПР"); click("Рівень ↓"); shot("l3_filter")
        click("Синхронізувати"); waitText("з кешу"); shot("l3_cache")
    }
    @Test fun advancedError() { click("Просунутий рівень"); waitText("Агрегат №3"); click("Імітувати збій"); click("Синхронізувати"); waitText("недоступний"); shot("l3_error") }
    @Test @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun advancedWide() { click("Просунутий рівень"); waitText("Агрегат №3"); click("Синхронізувати"); waitText("із сервера"); shot("l3_wide") }
}
