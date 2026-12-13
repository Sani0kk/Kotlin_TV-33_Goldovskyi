package ua.kpi.hydro_practical_8.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Кольорова схема для темної теми
private val DarkColorScheme = darkColorScheme(
    primary = HydroBlue80,
    secondary = HydroTeal80,
    tertiary = HydroAmber80
)

// Кольорова схема для світлої теми
private val LightColorScheme = lightColorScheme(
    primary = HydroBlue40,
    secondary = HydroTeal40,
    tertiary = HydroAmber40,
    primaryContainer = HydroBlueContainer
)

/**
 * Тема застосунку на основі Material Design 3.
 * Динамічні кольори (Android 12+) не використовуємо, щоб застосунок
 * мав однакову «водну» палітру на всіх пристроях.
 *
 * @param darkTheme чи використовувати темну схему (за замовчуванням — як у системі).
 */
@Composable
fun HydroPracticalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme, // кольори
        typography = Typography,   // шрифти з Type.kt
        content = content
    )
}
