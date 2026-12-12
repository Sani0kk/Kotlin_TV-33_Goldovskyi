package ua.kpi.hydro_practical_3.composables

import androidx.compose.foundation.Image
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_3.R
import ua.kpi.hydro_practical_3.logic.GATE_CAPACITY
import ua.kpi.hydro_practical_3.logic.TOTAL_GATES

/**
 * Середній рівень складності: кілька кнопок, компонування Row і Column,
 * а взаємодія передається в composable-функції через параметри.
 */
@Composable
fun MediumEnergyApp() {
    // State: кількість відкритих затворів
    var openGates by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Керування затворами", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Image(painterResource(R.drawable.img_dam), "Схема ГЕС", Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        // Інформаційний рядок: стан отримує дані через параметри
        GateInfo(openGates = openGates)
        Spacer(Modifier.height(12.dp))

        // Row з трьома кнопками; кожна отримує свою дію через параметр onClick
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ControlButton("− Закрити", Modifier.weight(1f), enabled = openGates > 0) { openGates-- }
            ControlButton("+ Відкрити", Modifier.weight(1f), enabled = openGates < TOTAL_GATES) { openGates++ }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = { openGates = 0 }, modifier = Modifier.fillMaxWidth()) {
            Text("Закрити всі затвори")
        }
    }
}

/**
 * Показує кількість відкритих затворів і скидання води.
 * @param openGates значення приходить ззовні (параметр), сама функція стану не має.
 */
@Composable
fun GateInfo(openGates: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Відкрито затворів", style = MaterialTheme.typography.bodyMedium)
            Text("$openGates з $TOTAL_GATES", style = MaterialTheme.typography.titleLarge)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Скидання через затвори", style = MaterialTheme.typography.bodyMedium)
            Text("%.0f м³/с".format(openGates * GATE_CAPACITY), style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Кнопка керування: текст, модифікатор, доступність і дію передаємо параметрами. */
@Composable
fun ControlButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier, enabled = enabled) { Text(text) }
}
