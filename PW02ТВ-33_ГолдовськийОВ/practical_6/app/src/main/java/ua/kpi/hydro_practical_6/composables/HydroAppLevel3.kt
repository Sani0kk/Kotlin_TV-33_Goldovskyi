package ua.kpi.hydro_practical_6.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ua.kpi.hydro_practical_6.components.FormHeader
import ua.kpi.hydro_practical_6.components.ResultBanner
import ua.kpi.hydro_practical_6.components.SubmitButton
import ua.kpi.hydro_practical_6.components.ValidatedField
import ua.kpi.hydro_practical_6.logic.FormValidator
import ua.kpi.hydro_practical_6.logic.LEVEL_RANGE
import ua.kpi.hydro_practical_6.logic.SubscriberRepository

/** Усі значення форми просунутого рівня в одному об'єкті. */
data class MeasurementForm(
    val email: String = "", val password: String = "",
    val level: String = "", val inflow: String = "", val outflow: String = "",
)

/**
 * Просунутий рівень складності.
 * UI розбито на composable-компоненти (заголовок, поля, підказки, кнопка, повідомлення),
 * перевірка комплексна: формат + складність пароля + діапазони + перехресне правило ГЕС
 * + асинхронна перевірка унікальності email. Під час обробки показується стан завантаження.
 * Layout адаптивний: на широкому екрані поля стоять у дві колонки.
 */
@Composable
fun HydroAppLevel3(repository: SubscriberRepository = remember { SubscriberRepository() }) {
    var form by remember { mutableStateOf(MeasurementForm()) }
    var showErrors by remember { mutableStateOf(false) }      // помилки після першої спроби
    var loading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // текст і ознака помилки
    val scope = rememberCoroutineScope()

    // Синхронні перевірки кожного поля (бізнес-логіка з FormValidator)
    val errors = mapOf(
        "email" to FormValidator.email(form.email),
        "password" to FormValidator.passwordStrong(form.password),
        "level" to FormValidator.numberInRange(form.level, LEVEL_RANGE, "м"),
        "inflow" to FormValidator.numberInRange(form.inflow, 0.0..10000.0, "м³/с"),
        "outflow" to (FormValidator.numberInRange(form.outflow, 0.0..10000.0, "м³/с")
            ?: FormValidator.outflowRule(form.level, form.inflow, form.outflow)),
    )
    fun err(key: String) = if (showErrors) errors[key] else null

    /** Надсилання: локальна перевірка → асинхронна перевірка email → збереження. */
    fun submit() {
        showErrors = true
        if (errors.values.any { it != null }) { result = "Виправте помилки у формі" to true; return }
        loading = true; result = null
        scope.launch {
            result = if (repository.isEmailTaken(form.email)) {
                "Email ${form.email} уже підписаний на сповіщення" to true
            } else {
                repository.save(form.email)
                "Замір %.2f м збережено, підписку оформлено".format(form.level.replace(',', '.').toDouble()) to false
            }
            loading = false
        }
    }

    // Блоки полів: акаунт і показники (окремо, щоб на широкому екрані поставити їх поруч)
    val accountFields: @Composable () -> Unit = {
        ValidatedField("Email для сповіщень", form.email, err("email"), "Має бути унікальним", "email", enabled = !loading) { form = form.copy(email = it) }
        ValidatedField("Пароль для підпису", form.password, err("password"), "8+ символів, A-z, цифра", "password", isPassword = true, enabled = !loading) { form = form.copy(password = it) }
    }
    val measurementFields: @Composable () -> Unit = {
        ValidatedField("Рівень води, м", form.level, err("level"), "НПР — 105 м", "level", enabled = !loading) { form = form.copy(level = it) }
        ValidatedField("Приплив, м³/с", form.inflow, err("inflow"), "Середній приплив ~1500", "inflow", enabled = !loading) { form = form.copy(inflow = it) }
        ValidatedField("Скидання, м³/с", form.outflow, err("outflow"), "Не більше 3300 м³/с", "outflow", enabled = !loading) { form = form.copy(outflow = it) }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp // ширина екрана визначає розкладку
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
            FormHeader("Замір і підписка", "Дані перевіряються перед збереженням")
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f)) { accountFields() }
                    Column(Modifier.weight(1f)) { measurementFields() }
                }
            } else {
                accountFields(); measurementFields()
            }
            SubmitButton("Зберегти", loading, enabled = true) { submit() }
            result?.let { (text, isError) -> ResultBanner(text, isError) }
        }
    }
}
