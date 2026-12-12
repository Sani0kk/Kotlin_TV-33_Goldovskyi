package ua.kpi.hydro_practical_4.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import ua.kpi.hydro_practical_4.logic.AuthValidator

/**
 * Середній рівень складності: дві форми (вхід і реєстрація) з кнопками перемикання.
 * Row і Column групують елементи, Compose State керує активністю кнопок
 * і показом повідомлень про помилки.
 */
@Composable
fun MediumLoginScreen() {
    // State: яка форма відкрита і повідомлення про результат
    var isRegister by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    // State полів обох форм
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        // Row з кнопками-перемикачами форм: активна форма — неактивна кнопка
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { isRegister = false; message = null }, enabled = isRegister, modifier = Modifier.weight(1f)) {
                Text("Вхід")
            }
            OutlinedButton(onClick = { isRegister = true; message = null }, enabled = !isRegister, modifier = Modifier.weight(1f)) {
                Text("Реєстрація")
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            if (isRegister) "Реєстрація оператора" else "Вхід оператора",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(8.dp))

        if (!isRegister) {
            Field("Логін", login) { login = it }
            Field("Пароль", password, isPassword = true) { password = it }
            Spacer(Modifier.height(12.dp))
            // Кнопка активна лише коли обидва поля заповнені (State керує станом кнопки)
            Button(
                onClick = { message = "Вхід виконано: $login" },
                enabled = AuthValidator.isNotBlank(login, password),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Увійти") }
        } else {
            Field("Ім'я", name) { name = it }
            Field("Email", email) { email = it }
            Field("Пароль", password, isPassword = true) { password = it }
            Field("Підтвердження пароля", confirm, isPassword = true) { confirm = it }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    // Перевірки: формат email і збіг паролів
                    message = when {
                        !AuthValidator.isEmail(email) -> "Помилка: некоректний email"
                        password != confirm -> "Помилка: паролі не співпадають"
                        else -> "Реєстрацію виконано: $name"
                    }
                },
                enabled = AuthValidator.isNotBlank(name, email, password, confirm),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Зареєструватися") }
        }

        message?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                it,
                color = if (it.startsWith("Помилка")) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Просте текстове поле форми; для пароля символи приховуються. */
@Composable
private fun Field(label: String, value: String, isPassword: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().testTag(label)
    )
}
