package ua.kpi.hydro_practical_2.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import ua.kpi.hydro_practical_2.logic.calculatePowerMedium

/**
 * Середній рівень складності: кілька параметрів (витрата, напір, ККД).
 * Розрахунок винесено в окрему функцію calculatePowerMedium у файлі logic/HydroCalculator.kt.
 */
@Composable
fun MediumEnergyApp() {
    // State для кожного поля введення та для результату
    var flowText by remember { mutableStateOf("950") }
    var headText by remember { mutableStateOf("11.5") }
    var efficiencyText by remember { mutableStateOf("0.9") }
    var power by remember { mutableStateOf<Double?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Розрахунок потужності ГЕС", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        ParameterField("Витрата води Q, м³/с", flowText) { flowText = it }
        ParameterField("Напір H, м", headText) { headText = it }
        ParameterField("ККД η (0–1)", efficiencyText) { efficiencyText = it }
        Spacer(Modifier.height(12.dp))

        Button(onClick = {
            val q = flowText.toNumberOrNull()
            val h = headText.toNumberOrNull()
            val eta = efficiencyText.toNumberOrNull()
            // Перевіряємо, що всі поля заповнені коректно
            if (q == null || h == null || eta == null || eta !in 0.0..1.0) {
                error = "Перевірте введені значення"
                power = null
            } else {
                error = null
                power = calculatePowerMedium(q, h, eta) // виклик винесеної логіки
            }
        }) { Text("Розрахувати") }
        Spacer(Modifier.height(12.dp))

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        power?.let { p ->
            // Row: результат у МВт і в кВт поруч
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ResultValue("Потужність", "%.2f МВт".format(p))
                ResultValue("У кіловатах", "%,.0f кВт".format(p * 1000))
            }
        }
    }
}

/** Підпис і значення результату одне під одним. */
@Composable
private fun ResultValue(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    }
}
