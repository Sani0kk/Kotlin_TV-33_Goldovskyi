package ua.kpi.hydro_practical_1.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Базовий рівень складності.
 * Екран із заголовком, коротким текстом, кнопкою оновлення та простим кольором фону.
 */
@Composable
fun HydroAppLevel1() {
    // Лічильник натискань кнопки: найпростіша «інформація», яку оновлює кнопка
    var updates by remember { mutableIntStateOf(0) }

    // Column розташовує елементи вертикально по центру екрана
    Column(
        modifier = Modifier
            .fillMaxSize()                   // займаємо весь доступний простір
            .background(Color(0xFFE1F5FE))   // світло-блакитний фон («вода»)
            .padding(16.dp),                 // внутрішній відступ від країв
        horizontalAlignment = Alignment.CenterHorizontally, // по центру горизонтально
        verticalArrangement = Arrangement.Center            // по центру вертикально
    ) {
        // Заголовок застосунку
        Text(
            text = "Hello, Hydro Power!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF01579B)        // темно-синій колір тексту
        )
        Spacer(modifier = Modifier.height(8.dp)) // відступ між елементами
        // Підзаголовок з назвою системи
        Text(
            text = "Гідроелектростанція з контролем рівня води",
            fontSize = 16.sp,
            color = Color(0xFF0277BD)
        )
        Spacer(modifier = Modifier.height(8.dp))
        // Інформація, яку змінює кнопка
        Text(
            text = "Кількість оновлень даних: $updates",
            fontSize = 16.sp,
            color = Color.DarkGray
        )
        Spacer(modifier = Modifier.height(24.dp))
        // Кнопка оновлення: при натисканні збільшуємо лічильник
        Button(onClick = { updates++ }) {
            Text("Оновити дані")
        }
    }
}
