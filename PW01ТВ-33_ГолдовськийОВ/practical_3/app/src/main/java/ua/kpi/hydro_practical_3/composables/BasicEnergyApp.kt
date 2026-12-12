package ua.kpi.hydro_practical_3.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import ua.kpi.hydro_practical_3.R

/**
 * Базовий рівень складності: проста форма із заголовком, зображенням ГЕС
 * та однією кнопкою, яка змінює текст при натисканні.
 */
@Composable
fun BasicEnergyApp() {
    // State: чи відкриті затвори греблі (від нього залежить текст)
    var gatesOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Текстовий заголовок
        Text("Гідроелектростанція", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        // Зображення з ресурсів (векторний drawable)
        Image(
            painter = painterResource(R.drawable.img_dam),
            contentDescription = "Схема ГЕС",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        // Текст, який змінюється після натискання кнопки
        Text(
            text = if (gatesOpen) "Затвори відкрито: йде скидання води" else "Затвори закрито",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(12.dp))
        // Кнопка перемикає стан, Compose перемальовує текст автоматично
        Button(onClick = { gatesOpen = !gatesOpen }) {
            Text(if (gatesOpen) "Закрити затвори" else "Відкрити затвори")
        }
    }
}
