package ua.kpi.hydro_practical_1.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_1.R
import ua.kpi.hydro_practical_1.data.HydroSimulator

/**
 * Домашнє завдання.
 * Початковий екран моніторингу ГЕС: заголовок з іконкою, основний показник
 * (рівень води), другий показник (потужність) і кнопка оновлення.
 * Значення зберігаються у State і оновлюються динамічно.
 */
@Composable
fun HydroHomework() {
    // State з поточними показниками; зміна значення викликає перемалювання UI
    var readings by remember { mutableStateOf(HydroSimulator.nextReadings()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Row: іконка краплі води поруч із заголовком
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_water_drop),
                contentDescription = "Іконка ГЕС",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Моніторинг ГЕС",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        // Основна інформація: рівень води у водосховищі
        InfoCard(title = "Рівень води у водосховищі", value = "%.2f м".format(readings.waterLevel))
        Spacer(modifier = Modifier.height(12.dp))
        // Другий показник: потужність станції
        InfoCard(title = "Потужність станції", value = "%.1f МВт".format(readings.power))
        Spacer(modifier = Modifier.height(24.dp))

        // Кнопка оновлення значень
        Button(onClick = { readings = HydroSimulator.nextReadings() }) {
            Text("Оновити значення")
        }
    }
}

/** Картка з назвою показника та його значенням (Material ElevatedCard). */
@Composable
private fun InfoCard(title: String, value: String) {
    ElevatedCard {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
