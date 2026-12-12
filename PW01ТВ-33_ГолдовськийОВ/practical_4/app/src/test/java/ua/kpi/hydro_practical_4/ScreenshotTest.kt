package ua.kpi.hydro_practical_4

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import ua.kpi.hydro_practical_4.logic.AuthValidator

/** Перевірка валідації та знімки екранів авторизації і реєстрації. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) = rule.onRoot().captureRoboImage("build/shots/$name.png")
    private fun open(mode: String) { rule.onNodeWithText(mode).performClick(); rule.waitForIdle() }
    private fun click(text: String) {
        val node = rule.onNodeWithText(text)
        try { node.performScrollTo() } catch (_: AssertionError) { } // прокручуємо, якщо екран прокручуваний
        node.performClick(); rule.waitForIdle()
    }
    private fun type(tag: String, text: String) = rule.onNodeWithTag(tag).performTextReplacement(text)

    @Test fun validator() {
        assertTrue(AuthValidator.isEmail("operator@hpp.ua"))
        assertFalse(AuthValidator.isEmail("operator@hpp"))
        assertEquals("Пароль має містити цифру", AuthValidator.passwordError("Hydroooo"))
        val e = AuthValidator.validateRegistration("Олександр", "a@b.ua", "Hydro2026", "Hydro2027", "12345")
        assertEquals("Паролі не співпадають", e.confirm)
        assertEquals("Табельний номер — 6 цифр", e.employeeId)
    }

    @Test fun basic() {
        open("Базовий рівень"); click("Увійти"); shot("l1_empty")
        type("Логін", "operator"); type("Пароль", "secret"); click("Увійти"); shot("l1_ok")
    }

    @Test fun medium() {
        open("Середній рівень"); type("Логін", "operator"); shot("l2_login")
        click("Реєстрація")
        type("Ім'я", "Олександр"); type("Email", "oleksandr@hpp.ua")
        type("Пароль", "Hydro2026"); type("Підтвердження пароля", "Hydro2025")
        click("Зареєструватися"); shot("l2_reg_err")
    }

    @Test fun advanced() {
        open("Просунутий рівень")
        type("Email", "operator@hpp"); type("Пароль", ""); click("Увійти"); shot("l3_errors")
        type("Email", "operator@hpp.ua"); type("Пароль", "Hydro2026")
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Увійти").performClick()
        rule.mainClock.advanceTimeBy(300); shot("l3_loading")
        rule.mainClock.advanceTimeBy(2000)
        org.robolectric.shadows.ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS)
        rule.mainClock.autoAdvance = true; rule.waitForIdle(); shot("l3_success")
    }

    @Test fun homework() {
        click("Немає облікового запису? Зареєструватися")
        type("Ім'я", "Олександр"); type("Email", "oleksandr@hpp.ua"); type("Табельний номер", "12345")
        type("Пароль", "hydro"); type("Підтвердження пароля", "hydro")
        click("Зареєструватися"); shot("hw_errors")
    }

    @Test fun homeworkLogin() { shot("hw_login") }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun advancedLandscape() { open("Просунутий рівень"); shot("l3_land") }
}
