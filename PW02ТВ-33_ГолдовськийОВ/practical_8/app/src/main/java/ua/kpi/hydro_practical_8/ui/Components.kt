package ua.kpi.hydro_practical_8.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import ua.kpi.hydro_practical_8.data.local.HydroUnitEntity
import ua.kpi.hydro_practical_8.data.local.MeasurementEntity
import ua.kpi.hydro_practical_8.data.local.MeasurementWithUnit
import ua.kpi.hydro_practical_8.data.local.UnitStats
import ua.kpi.hydro_practical_8.domain.HydroCalculator
import ua.kpi.hydro_practical_8.domain.LevelStatus
import ua.kpi.hydro_practical_8.domain.SortOrder

/*
 * Перевикористовувані composable-компоненти для роботи з даними Room.
 * Вони не звертаються до бази напряму: отримують дані параметрами і повертають події лямбдами.
 */

private val timeFormat = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())

/** Рядок списку замірів: агрегат, час, рівень, витрата, потужність і кнопки дій. */
@Composable
fun MeasurementRow(item: MeasurementWithUnit, onEdit: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    val m = item.measurement
    val status = HydroCalculator.status(m.waterLevel)
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (status == LevelStatus.CRITICAL) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text("${item.unitName} · ${timeFormat.format(Date(m.timestamp))}" + if (m.source == "remote") " · телеметрія" else "",
                style = MaterialTheme.typography.labelMedium)
            Text("%.2f м · %.0f м³/с · %.1f МВт · %s".format(m.waterLevel, m.flow, m.powerMw, status.label),
                style = MaterialTheme.typography.bodyLarge)
            if (m.note.isNotBlank()) Text(m.note, style = MaterialTheme.typography.bodySmall)
            if (onEdit != null || onDelete != null) Row {
                onEdit?.let { TextButton(onClick = it) { Text("Змінити") } }
                onDelete?.let { TextButton(onClick = it) { Text("Видалити", color = MaterialTheme.colorScheme.error) } }
            }
        }
    }
}

/**
 * Форма додавання/редагування заміру з вибором агрегата.
 * @param initial замір для редагування (null — новий).
 * @param onSave отримує значення полів і повертає помилки валідації (порожня мапа — збережено).
 */
@Composable
fun MeasurementEditor(
    units: List<HydroUnitEntity>,
    initial: MeasurementEntity? = null,
    onSave: (unitId: Long, level: String, flow: String, note: String) -> Map<String, String>,
    onCancel: (() -> Unit)? = null,
) {
    var unitId by remember(initial) { mutableStateOf(initial?.unitId ?: units.firstOrNull()?.id ?: 1L) }
    var level by remember(initial) { mutableStateOf(initial?.waterLevel?.toString() ?: "") }
    var flow by remember(initial) { mutableStateOf(initial?.flow?.toString() ?: "") }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }
    var errors by remember(initial) { mutableStateOf(emptyMap<String, String>()) }

    Column {
        Text(if (initial == null) "Новий замір" else "Редагування заміру", style = MaterialTheme.typography.titleMedium)
        // Вибір агрегата чипами (недоступний при редагуванні — замір належить конкретному агрегату)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            units.forEach { u ->
                FilterChip(selected = u.id == unitId, onClick = { if (initial == null) unitId = u.id }, label = { Text(u.name) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(level, { level = it }, label = { Text("Рівень, м") }, singleLine = true,
                isError = "level" in errors, supportingText = errors["level"]?.let { { Text(it) } },
                modifier = Modifier.weight(1f).testTag("level"))
            OutlinedTextField(flow, { flow = it }, label = { Text("Витрата, м³/с") }, singleLine = true,
                isError = "flow" in errors, supportingText = errors["flow"]?.let { { Text(it) } },
                modifier = Modifier.weight(1f).testTag("flow"))
        }
        OutlinedTextField(note, { note = it }, label = { Text("Примітка") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("note"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
            Button(onClick = {
                errors = onSave(unitId, level, flow, note)
                if (errors.isEmpty() && initial == null) { level = ""; flow = ""; note = "" } // очищення після додавання
            }) { Text(if (initial == null) "Додати" else "Зберегти зміни") }
            onCancel?.let { OutlinedButton(onClick = it) { Text("Скасувати") } }
        }
    }
}

/** Панель фільтра за станом рівня та сортування (чипи). */
@Composable
fun FilterBar(status: LevelStatus?, sort: SortOrder, onStatus: (LevelStatus?) -> Unit, onSort: (SortOrder) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = status == null, onClick = { onStatus(null) }, label = { Text("Усі") })
        LevelStatus.entries.forEach { s -> FilterChip(selected = status == s, onClick = { onStatus(s) }, label = { Text(s.label) }) }
    }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SortOrder.entries.forEach { o -> FilterChip(selected = sort == o, onClick = { onSort(o) }, label = { Text(o.label) }) }
    }
}

/** Картка агрегованої статистики агрегата (значення обчислені SQL-запитом). */
@Composable
fun StatsCard(s: UnitStats, modifier: Modifier = Modifier) {
    Card(modifier.padding(vertical = 3.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(10.dp)) {
            Text(s.unitName, style = MaterialTheme.typography.titleSmall)
            Text("Замірів: ${s.count}", style = MaterialTheme.typography.bodySmall)
            Text("Сер. рівень %.2f м · макс. %.2f м".format(s.avgLevel, s.maxLevel), style = MaterialTheme.typography.bodySmall)
            Text("Сер. потужність %.1f МВт".format(s.avgPower), style = MaterialTheme.typography.bodySmall)
        }
    }
}
