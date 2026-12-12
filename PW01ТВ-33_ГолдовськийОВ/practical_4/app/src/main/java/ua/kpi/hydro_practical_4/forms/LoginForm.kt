package ua.kpi.hydro_practical_4.forms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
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
 * Форма входу. Сама зберігає введений текст, а результат перевірки
 * (помилки, завантаження) отримує від батьківського екрана через параметри.
 *
 * @param errors помилки полів після валідації.
 * @param serverError помилка від «сервера» (невірний пароль тощо).
 * @param isLoading чи виконується запит.
 * @param onLogin викликається з email і паролем при натисканні «Увійти».
 * @param onSwitchToRegister перехід до форми реєстрації.
 */
@Composable
fun LoginForm(
    errors: FieldErrors,
    serverError: String?,
    isLoading: Boolean,
    onLogin: (email: String, password: String) -> Unit,
    onSwitchToRegister: () -> Unit,
) {
    // rememberSaveable — введені дані не зникають при повороті екрана
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column {
        AuthTextField("Email", email, { email = it }, Icons.Filled.Email, errors.email, KeyboardType.Email)
        PasswordField("Пароль", password, { password = it }, Icons.Filled.Lock, errors.password)
        serverError?.let { ErrorMessage(it) }
        Spacer(Modifier.height(8.dp))
        PrimaryButton("Увійти", isLoading) { onLogin(email, password) }
        TextButton(onClick = onSwitchToRegister, enabled = !isLoading) {
            Text("Немає облікового запису? Зареєструватися")
        }
    }
}
