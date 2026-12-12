package ua.kpi.hydro_practical_3.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Типографіка застосунку: перевизначаємо стиль основного тексту,
// решта стилів береться зі стандартної Material-типографіки
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default, // стандартна родина шрифтів
        fontWeight = FontWeight.Normal,  // звичайна товщина
        fontSize = 16.sp,                // розмір шрифту
        lineHeight = 24.sp,              // висота рядка
        letterSpacing = 0.5.sp           // відстань між літерами
    )
)
