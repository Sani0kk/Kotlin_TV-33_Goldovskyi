package ua.kpi.hydro_practical_1.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_1.data.HydroSimulator
import ua.kpi.hydro_practical_1.data.LevelStatus

/** Тривалість анімації зміни значень, мс. */
private const val ANIMATION_MS = 900

/**
 * Просунутий рівень складності.
 * Дані зберігаються у Compose State, а зміни показників анімуються.
 * Кольори, шрифти та форма кнопок і карток беруться з MaterialTheme.
 */
@Composable
fun HydroAppLevel3() {
    // State: поточні показники ГЕС; початкове значення — перший замір
    var readings by remember { mutableStateOf(HydroSimulator.nextReadings()) }

    // Анімовані значення: при зміні readings вони плавно «доїжджають» до нових чисел
    val animatedLevel by animateFloatAsState(
        targetValue = readings.waterLevel.toFloat(),
        animationSpec = tween(ANIMATION_MS),
        label = "WaterLevelAnimation"
    )
    val animatedPower by animateFloatAsState(
        targetValue = readings.power.toFloat(),
        animationSpec = tween(ANIMATION_MS),
        label = "PowerAnimation"
    )
    // Анімована наповненість водосховища для індикатора
    val animatedFill by animateFloatAsState(
        targetValue = HydroSimulator.fillFraction(readings.waterLevel),
        animationSpec = tween(ANIMATION_MS),
        label = "FillAnimation"
    )

    // Стан рівня (за поточним анімованим значенням) та колір з теми (червоний для критичного)
    val status = HydroSimulator.statusOf(animatedLevel.toDouble())
    val statusColor by animateColorAsState(
        targetValue = when (status) {
            LevelStatus.CRITICAL -> MaterialTheme.colorScheme.error
            LevelStatus.LOW -> MaterialTheme.colorScheme.tertiary
            LevelStatus.NORMAL -> MaterialTheme.colorScheme.primary
        },
        label = "StatusColorAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок у стилі теми
        Text(
            text = "Гідроелектростанція",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Картка з основними показниками
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                MetricRow("Рівень води", "%.2f м".format(animatedLevel))
                MetricRow("Витрата води", "%.0f м³/с".format(readings.waterFlow))
                MetricRow("Потужність", "%.1f МВт".format(animatedPower))
                Spacer(modifier = Modifier.height(12.dp))

                // Індикатор наповненості водосховища
                Text(
                    text = "Наповненість водосховища: %.0f %%".format(animatedFill * 100),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { animatedFill },
                    modifier = Modifier.fillMaxWidth(),
                    color = statusColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Текстовий стан рівня води
                Text(
                    text = "Стан: ${status.label}",
                    style = MaterialTheme.typography.titleMedium,
                    color = statusColor
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Кнопка у стилі Material: оновлює State, а UI перемальовується автоматично
        Button(onClick = { readings = HydroSimulator.nextReadings() }) {
            Text("Оновити показники", style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Рядок «назва — значення» всередині картки показників. */
@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
