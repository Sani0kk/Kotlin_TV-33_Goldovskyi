package ua.kpi.hydro_practical_6.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_6.logic.FormValidator
import ua.kpi.hydro_practical_6.logic.LEVEL_RANGE

/**
 * Середній рівень складності: розширена форма (email, пароль, числові показники).
 * Перевірка виконується під час введення (State оновлює UI на кожен символ),
 * під кожним полем — helper text з підказкою або помилкою.
 */
@Composable
fun HydroAppLevel2() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("") }
    var inflow by remember { mutableStateOf("") }
    var outflow by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    // Помилки рахуються з поточних значень; для порожнього поля не показуємо помилку одразу
    val emailErr = email.takeIf { it.isNotEmpty() }?.let(FormValidator::email)
    val passErr = password.takeIf { it.isNotEmpty() }?.let { FormValidator.passwordLength(it) }
    val levelErr = level.takeIf { it.isNotEmpty() }?.let { FormValidator.numberInRange(it, LEVEL_RANGE, "м") }
    val inflowErr = inflow.takeIf { it.isNotEmpty() }?.let { FormValidator.numberInRange(it, 0.0..10000.0, "м³/с") }
    val outflowErr = outflow.takeIf { it.isNotEmpty() }?.let { FormValidator.numberInRange(it, 0.0..10000.0, "м³/с") }
    val allFilled = listOf(email, password, level, inflow, outflow).all { it.isNotBlank() }
    val valid = allFilled && listOf(emailErr, passErr, levelErr, inflowErr, outflowErr).all { it == null }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Реєстрація заміру", style = MaterialTheme.typography.headlineSmall)
        HelperField("Email для сповіщень", email, emailErr, "Наприклад: name@hpp.ua", "email") { email = it }
        HelperField("Пароль для підпису", password, passErr, "Мінімум 8 символів", "password", isPassword = true) { password = it }
        HelperField("Рівень води, м", level, levelErr, "Діапазон ${LEVEL_RANGE.start}–${LEVEL_RANGE.endInclusive} м", "level") { level = it }
        // Row: приплив і скидання поруч — логічно пов'язані величини
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { HelperField("Приплив, м³/с", inflow, inflowErr, "0–10000", "inflow") { inflow = it } }
            Column(Modifier.weight(1f)) { HelperField("Скидання, м³/с", outflow, outflowErr, "0–10000", "outflow") { outflow = it } }
        }
        // Кнопка активна лише тоді, коли всі поля коректні
        Button(onClick = { message = "Замір збережено, сповіщення надійдуть на $email" }, enabled = valid, modifier = Modifier.fillMaxWidth()) {
            Text("Зберегти замір")
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }
    }
}

/** Поле з helper text: якщо є помилка — показуємо її, інакше — підказку. */
@Composable
private fun HelperField(
    label: String, value: String, error: String?, hint: String, tag: String,
    isPassword: Boolean = false, onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        isError = error != null,
        supportingText = { Text(error ?: hint) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}
