package ua.kpi.hydro_practical_4.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_4.logic.AuthValidator

/**
 * Базовий рівень складності: заголовок, поля логіна і пароля та одна кнопка.
 * Перевіряється лише те, що обидва поля непорожні. Розкладка — Column.
 */
@Composable
fun BasicLoginScreen() {
    // State: введені значення та повідомлення після натискання кнопки
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок екрана
        Text("Вхід до системи ГЕС", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = login, onValueChange = { login = it },
            label = { Text("Логін") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("Логін")
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Пароль") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), // приховуємо символи пароля
            modifier = Modifier.fillMaxWidth().testTag("Пароль")
        )
        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            // Базова перевірка: поля не повинні бути порожніми
            message = if (AuthValidator.isNotBlank(login, password)) "Вхід виконано: $login"
            else "Заповніть логін і пароль"
        }, modifier = Modifier.fillMaxWidth()) { Text("Увійти") }

        message?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                it,
                color = if (it.startsWith("Вхід")) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}
