package ua.kpi.hydro_practical_2.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Фіксована витрата води для базового рівня, м³/с. */
private const val BASIC_FLOW = 1000.0

/** Фіксований ККД для базового рівня. */
private const val BASIC_EFFICIENCY = 0.9

/**
 * Базовий рівень складності: розрахунок потужності ГЕС за одним параметром — напором.
 * Витрата води та ККД зафіксовані, формула P = 1000·9,81·Q·H·η / 10⁶ (МВт).
 */
fun calculatePowerBasic(head: Double): Double =
    1000.0 * 9.81 * BASIC_FLOW * head * BASIC_EFFICIENCY / 1_000_000.0

/**
 * Екран базового рівня: одне поле введення, кнопка розрахунку і результат.
 */
@Composable
fun BasicEnergyApp() {
    // State: текст у полі введення та результат розрахунку
    var headText by remember { mutableStateOf("12") }
    var result by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Потужність ГЕС за напором", style = MaterialTheme.typography.titleLarge)
        Text(
            "Q = 1000 м³/с, η = 0,9 (фіксовані)",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))

        // Єдиний параметр, який вводить користувач
        ParameterField("Напір H, м", headText) { headText = it }
        Spacer(Modifier.height(12.dp))

        Button(onClick = {
            // Перетворюємо текст на число; якщо не вдалося — показуємо помилку
            val head = headText.toNumberOrNull()
            result = if (head == null || head <= 0) "Введіть додатне число"
            else "Потужність: %.2f МВт".format(calculatePowerBasic(head))
        }) { Text("Розрахувати") }
        Spacer(Modifier.height(12.dp))

        // Результат показується лише після натискання кнопки
        result?.let { Text(it, style = MaterialTheme.typography.headlineSmall) }
    }
}
