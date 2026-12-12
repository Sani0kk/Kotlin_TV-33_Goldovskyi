package ua.kpi.hydro_practical_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ua.kpi.hydro_practical_2.composables.DisplayModeSelector
import ua.kpi.hydro_practical_2.composables.BasicEnergyApp
import ua.kpi.hydro_practical_2.composables.MediumEnergyApp
import ua.kpi.hydro_practical_2.composables.AdvancedEnergyApp
import ua.kpi.hydro_practical_2.composables.HomeworkReservoirApp
import ua.kpi.hydro_practical_2.ui.theme.HydroPracticalTheme

/**
 * Головна (і єдина) Activity застосунку — точка входу.
 * Через setContent запускає інтерфейс, побудований на Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Обгортаємо весь інтерфейс у тему застосунку (кольори, шрифти)
            HydroPracticalTheme {
                HydroApp()
            }
        }
    }
}

/**
 * Кореневий composable: перемикач режимів угорі та екран обраного режиму під ним.
 */
@Composable
fun HydroApp() {
    // Стан обраного режиму; rememberSaveable зберігає його і при повороті екрана
    var displayFor by rememberSaveable { mutableStateOf(DisplayFor.HOMEWORK) }

    // Surface задає фон усього екрана відповідно до теми
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.safeDrawingPadding()) {
            // Перемикач режимів: при натисканні змінюємо стан displayFor
            DisplayModeSelector(
                selected = displayFor,
                onSelectedChange = { displayFor = it }
            )
            HorizontalDivider()
            // Залежно від обраного режиму відображаємо відповідний екран
            when (displayFor) {
                DisplayFor.HOMEWORK -> HomeworkReservoirApp()
                DisplayFor.BASIC_LEVEL -> BasicEnergyApp()
                DisplayFor.MIDDLE_LEVEL -> MediumEnergyApp()
                DisplayFor.ADVANCED_LEVEL -> AdvancedEnergyApp()
            }
        }
    }
}

/** Попередній перегляд головного екрана в Android Studio. */
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HydroAppPreview() {
    HydroPracticalTheme { HydroApp() }
}
