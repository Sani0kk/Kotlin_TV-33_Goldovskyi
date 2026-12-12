package ua.kpi.hydro_practical_2.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_2.data.LevelStatus
import ua.kpi.hydro_practical_2.data.ReservoirForecast
import ua.kpi.hydro_practical_2.data.ReservoirInput
import ua.kpi.hydro_practical_2.logic.ReservoirCalculator

/**
 * Домашнє завдання: контроль рівня води — прогноз рівня водосховища
 * за припливом і скиданням води. Бізнес-логіка — у logic/HydroCalculator.kt (ReservoirCalculator).
 */
@Composable
fun HomeworkReservoirApp() {
    // State полів введення
    var level by remember { mutableStateOf("103.0") }
    var inflow by remember { mutableStateOf("1800") }
    var outflow by remember { mutableStateOf("1200") }
    var area by remember { mutableStateOf("120") }
    var hours by remember { mutableStateOf("48") }
    // State результату та помилки
    var forecast by remember { mutableStateOf<ReservoirForecast?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Прогноз рівня води у водосховищі", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        ParameterField("Поточний рівень, м", level) { level = it }
        ParameterField("Приплив, м³/с", inflow) { inflow = it }
        ParameterField("Скидання, м³/с", outflow) { outflow = it }
        ParameterField("Площа водосховища, км²", area) { area = it }
        ParameterField("Горизонт прогнозу, год", hours) { hours = it }
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                val v = listOf(level, inflow, outflow, area, hours).map { it.toNumberOrNull() }
                if (v.any { it == null }) {
                    error = "Усі поля мають містити числа"; forecast = null; return@Button
                }
                val input = ReservoirInput(v[0]!!, v[1]!!, v[2]!!, v[3]!!, v[4]!!)
                error = ReservoirCalculator.validate(input)
                forecast = if (error == null) ReservoirCalculator.forecast(input) else null
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Спрогнозувати") }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        forecast?.let { f ->
            Spacer(Modifier.height(12.dp))
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    // Знак «+» показуємо явно, щоб було видно наповнення чи спрацювання
                    Text("Зміна рівня: %+.2f м".format(f.levelChange))
                    Text(
                        "Прогнозований рівень: %.2f м".format(f.forecastLevel),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Стан: ${f.status.label}",
                        color = if (f.status == LevelStatus.NORMAL) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
