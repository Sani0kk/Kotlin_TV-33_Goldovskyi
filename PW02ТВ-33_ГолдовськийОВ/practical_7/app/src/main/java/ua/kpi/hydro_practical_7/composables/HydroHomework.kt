package ua.kpi.hydro_practical_7.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.hydro_practical_7.domain.LevelStatus
import ua.kpi.hydro_practical_7.ui.widgets.MetricCard
import ua.kpi.hydro_practical_7.viewmodel.ReservoirViewModel

/**
 * Домашнє завдання: контроль рівня води у MVVM.
 * Model — ReservoirState (domain), ViewModel — ReservoirViewModel зі StateFlow,
 * View — цей екран: показує стан і передає натискання кнопок у ViewModel.
 */
@Composable
fun HydroHomework(vm: ReservoirViewModel = viewModel(key = "homework")) {
    val s by vm.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Контроль рівня водосховища", style = MaterialTheme.typography.headlineSmall)
        MetricCard(
            "Рівень води", "%.2f м".format(s.level), "Стан: ${s.status.label}",
            accent = if (s.status == LevelStatus.NORMAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Приплив", "%.0f м³/с".format(s.inflow), modifier = Modifier.weight(1f))
            MetricCard("Скидання", "%.0f м³/с".format(s.outflow), modifier = Modifier.weight(1f))
        }
        Text("Відкрито затворів: ${s.openGates} з 6 · модельний час: ${s.hour} год")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = vm::closeGate) { Text("− Затвор") }
            OutlinedButton(onClick = vm::openGate) { Text("+ Затвор") }
            Button(onClick = vm::simulate) { Text("+6 год") }
        }
    }
}
