package ua.kpi.hydro_practical_8.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import ua.kpi.hydro_practical_8.viewmodel.BasicRoomViewModel

/**
 * Базовий рівень складності: одна таблиця Room (basic_readings) з рівнем води.
 * UI → ViewModel → BasicRepository → BasicDao. Після вставки Flow з DAO
 * сам повідомляє про зміну таблиці, і список оновлюється без ручного перечитування.
 */
@Composable
fun HydroAppLevel1(vm: BasicRoomViewModel = viewModel(factory = BasicRoomViewModel.Factory)) {
    val readings by vm.readings.collectAsStateWithLifecycle()
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Журнал рівня води (Room)", style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(text, { text = it; error = null }, label = { Text("Рівень, м") }, singleLine = true,
                isError = error != null, supportingText = error?.let { { Text(it) } },
                modifier = Modifier.weight(1f).testTag("level"))
            Button(onClick = { error = vm.add(text); if (error == null) text = "" }) { Text("Зберегти") }
        }
        Text("Записів у базі: ${readings.size}", style = MaterialTheme.typography.titleSmall)
        LazyColumn(Modifier.fillMaxWidth()) {
            items(readings, key = { it.id }) { r ->
                Text("#${r.id}  ${fmt.format(Date(r.createdAt))}  —  %.2f м".format(r.waterLevel), Modifier.padding(vertical = 6.dp))
                HorizontalDivider()
            }
        }
    }
}
