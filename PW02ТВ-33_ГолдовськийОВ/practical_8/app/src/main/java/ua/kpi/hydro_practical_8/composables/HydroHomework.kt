package ua.kpi.hydro_practical_8.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.hydro_practical_8.data.local.MeasurementEntity
import ua.kpi.hydro_practical_8.ui.MeasurementEditor
import ua.kpi.hydro_practical_8.ui.MeasurementRow
import ua.kpi.hydro_practical_8.viewmodel.HydroViewModel

/**
 * Домашнє завдання: журнал замірів ГЕС з повним циклом CRUD у Room
 * (додавання, перегляд, редагування, видалення) і валідацією введених значень.
 * Архітектура MVVM: UI → HydroViewModel (StateFlow) → HydroRepository → HydroDao.
 */
@Composable
fun HydroHomework(vm: HydroViewModel = viewModel(factory = HydroViewModel.Factory)) {
    val units by vm.units.collectAsStateWithLifecycle()
    val list by vm.measurements.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<MeasurementEntity?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Журнал замірів ГЕС", style = MaterialTheme.typography.headlineSmall)
        MeasurementEditor(
            units, editing,
            onSave = { u, l, f, n -> val e = editing; (if (e == null) vm.add(u, l, f, n) else vm.update(e, l, f, n)).also { if (it.isEmpty()) editing = null } },
            onCancel = editing?.let { { editing = null } }
        )
        Text("Записів: ${list.size}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
        list.forEach { MeasurementRow(it, onEdit = { editing = it.measurement }, onDelete = { vm.delete(it.measurement) }) }
    }
}
