package ua.kpi.hydro_practical_3.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_3.R
import ua.kpi.hydro_practical_3.logic.MAX_LEVEL
import ua.kpi.hydro_practical_3.logic.MIN_LEVEL
import ua.kpi.hydro_practical_3.logic.ReservoirController
import ua.kpi.hydro_practical_3.logic.ReservoirState
import ua.kpi.hydro_practical_3.logic.TOTAL_GATES

/** Ширина екрана, з якої використовується двоколонковий (планшетний / альбомний) layout. */
private val WIDE_LAYOUT_MIN_WIDTH = 600.dp

/**
 * Просунутий рівень складності: пульт контролю рівня води.
 * Екран складено з кількох composable-функцій; увесь стан — один об'єкт ReservoirState
 * у remember { mutableStateOf(...) }, а змінює його лише ReservoirController (бізнес-логіка).
 * Layout адаптивний: на вузькому екрані — одна колонка, на широкому — дві.
 */
@Composable
fun AdvancedEnergyApp() {
    // Єдине джерело стану екрана
    var state by remember { mutableStateOf(ReservoirState()) }

    // Дії, які передаються в дочірні composable-функції
    val onOpen = { state = ReservoirController.openGate(state) }
    val onClose = { state = ReservoirController.closeGate(state) }
    val onSimulate = { state = ReservoirController.simulate(state) }
    val onReset = { state = ReservoirState() }

    // BoxWithConstraints дає доступну ширину, за якою обираємо розкладку
    BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp)) {
        if (maxWidth >= WIDE_LAYOUT_MIN_WIDTH) {
            // Широкий екран: зліва — стан водосховища, справа — керування
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    ScreenHeader()
                    ReservoirPanel(state)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    StatusBanner(state)
                    Spacer(Modifier.height(8.dp))
                    GatePanel(state.openGates, onOpen, onClose)
                    Spacer(Modifier.height(8.dp))
                    SimulationPanel(state.hour, onSimulate, onReset)
                }
            }
        } else {
            // Вузький екран: усе в одну колонку з прокруткою
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ScreenHeader()
                ReservoirPanel(state)
                Spacer(Modifier.height(8.dp))
                StatusBanner(state)
                Spacer(Modifier.height(8.dp))
                GatePanel(state.openGates, onOpen, onClose)
                Spacer(Modifier.height(8.dp))
                SimulationPanel(state.hour, onSimulate, onReset)
            }
        }
    }
}

/** Заголовок екрана. */
@Composable
private fun ScreenHeader() {
    Text(
        "Пульт контролю рівня води",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(6.dp))
}

/** Зображення ГЕС, поточний рівень та індикатор у межах [MIN_LEVEL]..[MAX_LEVEL]. */
@Composable
private fun ReservoirPanel(state: ReservoirState) {
    Image(painterResource(R.drawable.img_dam), "Схема ГЕС", Modifier.fillMaxWidth())
    Spacer(Modifier.height(6.dp))
    Text("Рівень води: %.2f м".format(state.level), style = MaterialTheme.typography.titleMedium)
    // Частка рівня між мінімальним рівнем і НПР
    LinearProgressIndicator(
        progress = { ((state.level - MIN_LEVEL) / (MAX_LEVEL - MIN_LEVEL)).toFloat().coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = if (state.isAlarm) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    )
    Text(
        "Приплив %.0f м³/с · скидання %.0f м³/с".format(state.inflow, state.outflow),
        style = MaterialTheme.typography.bodyMedium
    )
}

/** Повідомлення про стан рівня: червона картка при виході за межі норми. */
@Composable
private fun StatusBanner(state: ReservoirState) {
    val colors = if (state.isAlarm)
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    else CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    Card(colors = colors, modifier = Modifier.fillMaxWidth()) {
        Text(state.status, Modifier.padding(12.dp), style = MaterialTheme.typography.titleMedium)
    }
}

/** Панель затворів: інформація та кнопки відкриття/закриття (дії приходять параметрами). */
@Composable
private fun GatePanel(openGates: Int, onOpen: () -> Unit, onClose: () -> Unit) {
    GateInfo(openGates)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ControlButton("− Закрити", Modifier.weight(1f), enabled = openGates > 0, onClick = onClose)
        ControlButton("+ Відкрити", Modifier.weight(1f), enabled = openGates < TOTAL_GATES, onClick = onOpen)
    }
}

/** Моделювання часу: кожне натискання — ще 6 годин роботи станції. */
@Composable
private fun SimulationPanel(hour: Int, onSimulate: () -> Unit, onReset: () -> Unit) {
    Text("Змодельовано: $hour год", style = MaterialTheme.typography.bodyMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ControlButton("Наступні 6 год", Modifier.weight(1f), onClick = onSimulate)
        OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) { Text("Скинути") }
    }
}
