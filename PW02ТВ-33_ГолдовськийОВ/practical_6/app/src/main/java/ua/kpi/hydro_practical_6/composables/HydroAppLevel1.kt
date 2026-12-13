package ua.kpi.hydro_practical_6.composables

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_6.logic.FormValidator

/**
 * Базовий рівень складності: форма з двох полів (рівень води та оператор)
 * і кнопка підтвердження. Порожнє поле — повідомлення про помилку під ним.
 */
@Composable
fun HydroAppLevel1() {
    // State полів і помилок; помилки з'являються після натискання кнопки
    var level by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf("") }
    var levelError by remember { mutableStateOf<String?>(null) }
    var operatorError by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Замір рівня води", style = MaterialTheme.typography.headlineSmall) // заголовок форми
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = level, onValueChange = { level = it; levelError = null },
            label = { Text("Рівень води, м") }, singleLine = true,
            isError = levelError != null,
            supportingText = { levelError?.let { Text(it) } }, // помилка під полем
            modifier = Modifier.fillMaxWidth().testTag("level")
        )
        OutlinedTextField(
            value = operator, onValueChange = { operator = it; operatorError = null },
            label = { Text("Оператор") }, singleLine = true,
            isError = operatorError != null,
            supportingText = { operatorError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth().testTag("operator")
        )
        Button(
            onClick = {
                // Базова перевірка на непорожність
                levelError = FormValidator.required(level, "Рівень води")
                operatorError = FormValidator.required(operator, "Оператор")
                result = if (levelError == null && operatorError == null) "Замір прийнято: $level м ($operator)" else null
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Підтвердити") }
        result?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp)) }
    }
}
