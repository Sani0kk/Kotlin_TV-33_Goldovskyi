package ua.kpi.hydro_practical_6.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * Домашнє завдання: форма підписки чергового оператора ГЕС на сповіщення про рівень води.
 * Два поля (ім'я та email), перевірка на непорожність, помилка під полем,
 * підказки для користувача. Розкладка — Column, взаємодія — через Compose State.
 */
@Composable
fun HydroHomework() {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }

    // Помилка показується лише після натискання кнопки і лише для порожнього поля
    val nameError = submitted && name.isBlank()
    val emailError = submitted && email.isBlank()

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Сповіщення про рівень води", style = MaterialTheme.typography.headlineSmall)
        Text("Вкажіть, кому надсилати попередження", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = name, onValueChange = { name = it; done = false },
            label = { Text("Ім'я оператора") }, singleLine = true, isError = nameError,
            supportingText = { Text(if (nameError) "Введіть ім'я" else "Як до вас звертатися") },
            modifier = Modifier.fillMaxWidth().testTag("name")
        )
        OutlinedTextField(
            value = email, onValueChange = { email = it; done = false },
            label = { Text("Email") }, singleLine = true, isError = emailError,
            supportingText = { Text(if (emailError) "Введіть email" else "Сюди прийде сповіщення") },
            modifier = Modifier.fillMaxWidth().testTag("email")
        )
        Button(onClick = { submitted = true; done = name.isNotBlank() && email.isNotBlank() }, modifier = Modifier.fillMaxWidth()) {
            Text("Підписатися")
        }
        if (done) Text("Дякуємо, $name! Сповіщення надходитимуть на $email", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
    }
}
