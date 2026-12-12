package ua.kpi.hydro_practical_2.composables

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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_2.data.HydroParameters
import ua.kpi.hydro_practical_2.data.HydroResult
import ua.kpi.hydro_practical_2.data.LevelStatus
import ua.kpi.hydro_practical_2.logic.HydroCalculator

/**
 * Просунутий рівень складності.
 * UI лише збирає введені значення в HydroParameters і передає їх у HydroCalculator
 * (окремий файл logic/HydroCalculator.kt). Результат і дані для графіка зберігаються у State;
 * після їх зміни Compose автоматично перемальовує картку результатів і графік (бібліотека Vico).
 */
@Composable
fun AdvancedEnergyApp() {
    // State полів введення (значення за замовчуванням — типовий режим роботи ГЕС)
    var upstream by remember { mutableStateOf("103.5") }
    var tailwater by remember { mutableStateOf("92.0") }
    var flow by remember { mutableStateOf("1200") }
    var efficiency by remember { mutableStateOf("91") }

    // State результатів: розрахунок, точки графіка та повідомлення про помилку
    var result by remember { mutableStateOf<HydroResult?>(null) }
    var chartPoints by remember { mutableStateOf<List<Pair<Double, Double>>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // екран прокручується на малих дисплеях
            .padding(16.dp)
    ) {
        Text("Калькулятор потужності ГЕС", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        // Row: два рівні води поруч, щоб зекономити місце
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { ParameterField("Верхній б'єф, м", upstream) { upstream = it } }
            Column(Modifier.weight(1f)) { ParameterField("Нижній б'єф, м", tailwater) { tailwater = it } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) { ParameterField("Витрата Q, м³/с", flow) { flow = it } }
            Column(Modifier.weight(1f)) { ParameterField("ККД, %", efficiency) { efficiency = it } }
        }
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                // 1. Перетворюємо текст на числа
                val values = listOf(upstream, tailwater, flow, efficiency).map { it.toNumberOrNull() }
                if (values.any { it == null }) {
                    error = "Усі поля мають містити числа"; result = null; chartPoints = emptyList()
                    return@Button
                }
                val params = HydroParameters(values[0]!!, values[1]!!, values[2]!!, values[3]!!)
                // 2. Перевірка бізнес-правил у калькуляторі
                error = HydroCalculator.validate(params)
                // 3. Якщо помилок немає — розрахунок і дані для графіка
                if (error == null) {
                    result = HydroCalculator.calculate(params)
                    chartPoints = HydroCalculator.powerByLevel(params)
                } else {
                    result = null; chartPoints = emptyList()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Розрахувати") }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        result?.let { r ->
            Spacer(Modifier.height(12.dp))
            ResultCard(r)
            Spacer(Modifier.height(12.dp))
            Text("Потужність (МВт) залежно від рівня водосховища (м)", style = MaterialTheme.typography.bodyMedium)
            PowerChart(chartPoints) // графік зі сторонньої бібліотеки
        }
    }
}

/** Картка з результатами розрахунку. */
@Composable
private fun ResultCard(r: HydroResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Напір: %.2f м".format(r.head))
            Text("Потужність: %.2f МВт".format(r.powerMw), style = MaterialTheme.typography.titleMedium)
            Text("Вироблення за добу: %.0f МВт·год".format(r.dailyEnergyMwh))
            Text(
                "Рівень водосховища: ${r.status.label}",
                // Колір залежить від стану: червоний — критичний рівень
                color = if (r.status == LevelStatus.NORMAL) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}
