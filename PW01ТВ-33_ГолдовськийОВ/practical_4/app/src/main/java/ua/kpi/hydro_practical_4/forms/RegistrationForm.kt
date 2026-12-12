package ua.kpi.hydro_practical_4.forms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_4.logic.FieldErrors

/**
 * Форма реєстрації оператора ГЕС.
 *
 * @param withEmployeeId чи показувати поле табельного номера (використовується в домашньому завданні).
 * @param onRegister викликається з усіма введеними значеннями; employeeId = null, якщо поле приховане.
 */
@Composable
fun RegistrationForm(
    errors: FieldErrors,
    serverError: String?,
    isLoading: Boolean,
    withEmployeeId: Boolean = false,
    onRegister: (name: String, email: String, employeeId: String?, password: String, confirm: String) -> Unit,
    onSwitchToLogin: () -> Unit,
) {
    // Стан кожного поля форми
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var employeeId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    Column {
        AuthTextField("Ім'я", name, { name = it }, Icons.Filled.Person, errors.name)
        AuthTextField("Email", email, { email = it }, Icons.Filled.Email, errors.email, KeyboardType.Email)
        if (withEmployeeId) {
            AuthTextField(
                "Табельний номер", employeeId, { employeeId = it }, Icons.Filled.Badge,
                errors.employeeId, KeyboardType.Number
            )
        }
        PasswordField("Пароль", password, { password = it }, Icons.Filled.Lock, errors.password)
        PasswordField("Підтвердження пароля", confirm, { confirm = it }, Icons.Filled.LockReset, errors.confirm)
        serverError?.let { ErrorMessage(it) }
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Зареєструватися", isLoading) {
            onRegister(name, email, if (withEmployeeId) employeeId else null, password, confirm)
        }
        TextButton(onClick = onSwitchToLogin, enabled = !isLoading) {
            Text("Вже є обліковий запис? Увійти")
        }
    }
}
