package ua.kpi.hydro_practical_1.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.kpi.hydro_practical_1.data.HydroReadings
import ua.kpi.hydro_practical_1.data.HydroSimulator

/**
 * Середній рівень складності.
 * Відображає змінні дані ГЕС, які при натисканні кнопки змінюються випадковим чином
 * (симуляція динаміки). Елементи скомпоновано за допомогою Column і Row.
 */
@Composable
fun HydroAppLevel2() {
    // Стан із поточними показниками станції; null — даних ще немає
    var readings by remember { mutableStateOf<HydroReadings?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE0F2F1)) // м'який бірюзовий фон
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Гідроелектростанція", fontSize = 24.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))

        // Row: два показники поруч в один рядок
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Форматуємо значення до 2 знаків після коми для читабельності
            ValueColumn(
                label = "Рівень води",
                value = readings?.let { "%.2f м".format(it.waterLevel) } ?: "—"
            )
            ValueColumn(
                label = "Витрата води",
                value = readings?.let { "%.0f м³/с".format(it.waterFlow) } ?: "—"
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Потужність — окремим рядком під показниками
        Text(
            text = "Потужність: " + (readings?.let { "%.1f МВт".format(it.power) } ?: "—"),
            fontSize = 20.sp,
            color = Color.DarkGray
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Кнопка оновлення: генеруємо нові випадкові показники
        Button(onClick = { readings = HydroSimulator.nextReadings() }) {
            Text("Оновити показники")
        }
    }
}

/** Допоміжний composable: підпис показника і його значення одне під одним. */
@Composable
private fun ValueColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = value, fontSize = 20.sp, color = Color(0xFF00695C))
    }
}
