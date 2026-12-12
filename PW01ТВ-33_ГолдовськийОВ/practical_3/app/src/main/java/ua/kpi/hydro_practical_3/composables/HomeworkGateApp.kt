package ua.kpi.hydro_practical_3.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_3.R
import ua.kpi.hydro_practical_3.logic.GATE_CAPACITY
import ua.kpi.hydro_practical_3.logic.ReservoirController
import ua.kpi.hydro_practical_3.logic.TOTAL_GATES
import ua.kpi.hydro_practical_3.logic.TURBINE_FLOW

/**
 * Домашнє завдання: оператор вводить прогнозований приплив води,
 * а застосунок радить, скільки затворів відкрити, щоб рівень не зростав.
 * Розрахунок — у ReservoirController.recommendedGates (окрема функція бізнес-логіки).
 */
@Composable
fun HomeworkGateApp() {
    // State: введений текст і рекомендація (null — ще не розраховано)
    var inflowText by remember { mutableStateOf("2300") }
    var advice by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Порада оператору ГЕС", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Image(painterResource(R.drawable.img_dam), "Схема ГЕС", Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        // Текстове поле для введення припливу
        OutlinedTextField(
            value = inflowText,
            onValueChange = { inflowText = it },
            label = { Text("Прогнозований приплив, м³/с") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().testTag("inflow")
        )
        Spacer(Modifier.height(8.dp))

        Button(onClick = { advice = buildAdvice(inflowText) }, modifier = Modifier.fillMaxWidth()) {
            Text("Отримати пораду")
        }

        advice?.let {
            Spacer(Modifier.height(12.dp))
            ElevatedCard(Modifier.fillMaxWidth()) { Text(it, Modifier.padding(12.dp)) }
        }
    }
}

/**
 * Формує текст поради за введеним припливом (окрема функція, без UI).
 * Повертає повідомлення про помилку, якщо введено не число.
 */
fun buildAdvice(inflowText: String): String {
    val inflow = inflowText.replace(',', '.').toDoubleOrNull()
        ?: return "Введіть приплив числом"
    if (inflow < 0) return "Приплив не може бути від'ємним"
    val gates = ReservoirController.recommendedGates(inflow)
    val outflow = TURBINE_FLOW + gates * GATE_CAPACITY
    val tail = if (outflow < inflow) "\nУвага: навіть усіх $TOTAL_GATES затворів не вистачає, рівень зростатиме!" else ""
    return "Відкрити затворів: $gates з $TOTAL_GATES\nСкидання: %.0f м³/с (турбіни + затвори)".format(outflow) + tail
}
