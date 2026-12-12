package ua.kpi.hydro_practical_2.composables

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType

/**
 * Поле для введення числового параметра (з цифровою клавіатурою).
 * Перевикористовується на всіх екранах заняття.
 *
 * @param label підпис поля (назва параметра та одиниці виміру).
 * @param value поточний текст у полі (зберігається у State батьківського composable).
 * @param onValueChange callback, який отримує новий текст при введенні.
 */
@Composable
fun ParameterField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(label) // тег для автоматичних тестів
    )
}

/** Перетворює введений текст на число; кома теж приймається як роздільник. */
fun String.toNumberOrNull(): Double? = replace(',', '.').trim().toDoubleOrNull()
