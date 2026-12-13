package ua.kpi.hydro_practical_7.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_7.domain.UiState

/*
 * Перевикористовувані віджети шару View. Вони не мають власної логіки:
 * отримують дані параметрами і повідомляють про дії через лямбди.
 */

/** Універсальне поле введення з підписом і текстом помилки. */
@Composable
fun LabeledField(label: String, value: String, error: String? = null, tag: String = label, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        isError = error != null, supportingText = error?.let { { Text(it) } },
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}

/** Картка показника: назва, велике значення та необов'язковий підпис. */
@Composable
fun MetricCard(title: String, value: String, caption: String? = null, accent: Color = Color.Unspecified, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent)
            caption?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = accent) }
        }
    }
}

/**
 * Обгортка для UiState: показує індикатор завантаження, повідомлення про помилку з кнопкою
 * повтору або вміст при успіху. Одна реалізація для будь-якого типу даних T.
 */
@Composable
fun <T> StateContainer(state: UiState<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    when (state) {
        is UiState.Loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Text("Завантаження телеметрії…", Modifier.padding(top = 8.dp))
            }
        }
        is UiState.Error -> Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Помилка: ${state.message}", color = MaterialTheme.colorScheme.onErrorContainer)
                Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) { Text("Повторити") }
            }
        }
        is UiState.Success -> content(state.data)
    }
}
