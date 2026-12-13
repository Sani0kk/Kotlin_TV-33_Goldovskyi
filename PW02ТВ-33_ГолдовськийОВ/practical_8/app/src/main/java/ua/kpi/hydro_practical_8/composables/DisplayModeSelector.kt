package ua.kpi.hydro_practical_8.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.hydro_practical_8.DisplayFor

/**
 * Composable-функція для вибору режиму відображення.
 *
 * @param selected поточний обраний режим.
 * @param onSelectedChange callback, який викликається при виборі іншого режиму.
 */
@Composable
fun DisplayModeSelector(
    selected: DisplayFor,
    onSelectedChange: (DisplayFor) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Заголовок перемикача
        Text(
            text = "Вибір режиму відображення",
            style = MaterialTheme.typography.bodyLarge
        )
        // Розбиваємо всі режими на пари, щоб кнопки стояли сіткою 2×2
        DisplayFor.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { mode ->
                    Button(
                        onClick = { onSelectedChange(mode) }, // обробник натискання
                        enabled = mode != selected,           // обраний режим — неактивна кнопка
                        modifier = Modifier.weight(1f)         // кнопки однакової ширини
                    ) {
                        Text(text = mode.title, maxLines = 1)
                    }
                }
            }
        }
    }
}
