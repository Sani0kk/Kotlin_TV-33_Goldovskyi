package ua.kpi.hydro_practical_8.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.hydro_practical_8.data.local.MeasurementEntity
import ua.kpi.hydro_practical_8.ui.MeasurementEditor
import ua.kpi.hydro_practical_8.ui.MeasurementRow
import ua.kpi.hydro_practical_8.viewmodel.HydroViewModel
import ua.kpi.hydro_practical_8.viewmodel.SyncState

/**
 * Середній рівень складності: дві пов'язані таблиці (агрегати → заміри), пошук,
 * оновлення, видалення та друге джерело даних — сервер телеметрії, з якого
 * репозиторій підтягує заміри. Список оновлюється реактивно через StateFlow.
 */
@Composable
fun HydroAppLevel2(vm: HydroViewModel = viewModel(factory = HydroViewModel.Factory)) {
    val units by vm.units.collectAsStateWithLifecycle()
    val list by vm.measurements.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val sync by vm.sync.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<MeasurementEntity?>(null) } // замір, що редагується

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Заміри гідроагрегатів", style = MaterialTheme.typography.headlineSmall)
        MeasurementEditor(
            units, editing,
            onSave = { u, l, f, n -> val e = editing; (if (e == null) vm.add(u, l, f, n) else vm.update(e, l, f, n)).also { if (it.isEmpty()) editing = null } },
            onCancel = editing?.let { { editing = null } }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
            OutlinedButton(onClick = { vm.syncAll(force = true) }) { Text("Завантажити телеметрію") }
        }
        when (val s = sync) {
            is SyncState.Loading -> Text("Синхронізація…")
            is SyncState.Done -> Text(s.message, color = MaterialTheme.colorScheme.primary)
            is SyncState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
            SyncState.Idle -> {}
        }
        // Пошук виконується SQL-запитом LIKE по примітці та назві агрегата
        OutlinedTextField(query, { vm.query.value = it }, label = { Text("Пошук (примітка або агрегат)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("search"))
        Text("Знайдено: ${list.size}", style = MaterialTheme.typography.titleSmall)
        list.forEach { item ->
            MeasurementRow(item, onEdit = { editing = item.measurement }, onDelete = { vm.delete(item.measurement) })
        }
    }
}
