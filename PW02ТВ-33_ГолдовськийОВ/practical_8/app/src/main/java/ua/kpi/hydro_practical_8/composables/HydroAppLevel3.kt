package ua.kpi.hydro_practical_8.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.hydro_practical_8.ui.FilterBar
import ua.kpi.hydro_practical_8.ui.MeasurementRow
import ua.kpi.hydro_practical_8.ui.StatsCard
import ua.kpi.hydro_practical_8.viewmodel.HydroViewModel
import ua.kpi.hydro_practical_8.viewmodel.SyncState

/**
 * Просунутий рівень складності.
 *  - статистика агрегатів обчислюється SQL-агрегатами (COUNT/AVG/MAX) — StatsCard;
 *  - синхронізація з кешем: свіжі дані беруться з Room без мережі, телеметрія замінюється транзакцією;
 *  - помилка сервера не стирає кеш (кнопка «Імітувати збій»);
 *  - фільтрація за станом рівня і сортування — FilterBar;
 *  - адаптивний layout: на широкому екрані статистика й керування — ліворуч, список — праворуч.
 */
@Composable
fun HydroAppLevel3(vm: HydroViewModel = viewModel(factory = HydroViewModel.Factory)) {
    val stats by vm.stats.collectAsStateWithLifecycle()
    val list by vm.measurements.collectAsStateWithLifecycle()
    val status by vm.statusFilter.collectAsStateWithLifecycle()
    val sort by vm.sort.collectAsStateWithLifecycle()
    val sync by vm.sync.collectAsStateWithLifecycle()
    val remoteDown by vm.remoteDown.collectAsStateWithLifecycle()

    // Панель керування: синхронізація, стан, статистика (один composable для обох розкладок)
    val controlPanel: @Composable () -> Unit = {
        Text("Аналітика замірів", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.syncAll(force = false) }) { Text("Синхронізувати") }
            OutlinedButton(onClick = vm::toggleRemoteFailure) { Text(if (remoteDown) "Відновити сервер" else "Імітувати збій") }
        }
        when (val s = sync) {
            is SyncState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.padding(end = 8.dp)); Text("Синхронізація…")
            }
            is SyncState.Done -> Text(s.message, color = MaterialTheme.colorScheme.primary)
            is SyncState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
            SyncState.Idle -> Text("Синхронізація ще не виконувалась", style = MaterialTheme.typography.bodySmall)
        }
        stats.forEach { StatsCard(it) }
    }
    // Список із фільтром і сортуванням
    val listPanel: @Composable () -> Unit = {
        FilterBar(status, sort, onStatus = { vm.statusFilter.value = it }, onSort = { vm.sort.value = it })
        Text("Показано записів: ${list.size}", style = MaterialTheme.typography.titleSmall)
        list.forEach { MeasurementRow(it) }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 600.dp) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.width(300.dp).verticalScroll(rememberScrollState())) { controlPanel() }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { listPanel() }
            }
        } else {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) { controlPanel(); listPanel() }
        }
    }
}
