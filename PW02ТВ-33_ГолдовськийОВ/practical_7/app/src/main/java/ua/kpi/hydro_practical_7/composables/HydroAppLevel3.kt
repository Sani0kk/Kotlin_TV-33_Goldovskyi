package ua.kpi.hydro_practical_7.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import ua.kpi.hydro_practical_7.domain.StationReport
import ua.kpi.hydro_practical_7.ui.widgets.MetricCard
import ua.kpi.hydro_practical_7.ui.widgets.StateContainer
import ua.kpi.hydro_practical_7.viewmodel.StationViewModel

/**
 * Просунутий рівень складності — повний ланцюжок MVVM:
 * data (TelemetryRepository) → domain (StationReport, UiState) → viewmodel (StationViewModel)
 * → ui (цей екран і віджети). Екран лише відображає StateFlow і викликає refresh()/toggleFailure().
 * Сітка карток адаптивна: GridCells.Adaptive сам обирає кількість колонок під ширину екрана.
 */
@Composable
fun HydroAppLevel3(vm: StationViewModel = viewModel(key = "advanced", factory = StationViewModel.factory())) {
    val state by vm.state.collectAsStateWithLifecycle()
    val total by vm.totalPower.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Каскад ГЕС: телеметрія", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = vm::refresh) { Text("Оновити") }
            OutlinedButton(onClick = vm::toggleFailure) {
                Text(if (vm.isFailureSimulated) "Відновити зв'язок" else "Імітувати збій")
            }
        }
        total?.let { Text("Сумарна потужність: %.1f МВт".format(it), style = MaterialTheme.typography.titleMedium) }

        // Один компонент обробляє всі три стани: завантаження, помилку й успіх
        StateContainer(state, onRetry = vm::refresh) { reports -> StationGrid(reports) }
    }
}

/** Адаптивна сітка карток станцій (мінімальна ширина картки — 170 dp). */
@Composable
private fun StationGrid(reports: List<StationReport>) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 170.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(reports) { r ->
            MetricCard(
                title = r.name,
                value = "%.2f м".format(r.waterLevel),
                caption = "%.0f МВт · %s".format(r.powerMw, r.status.label),
                accent = if (r.status == LevelStatus.NORMAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}
