package ua.kpi.hydro_practical_5.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.kpi.hydro_practical_5.navigation.Routes

/**
 * Середній рівень складності.
 * Три екрани з меню; третій містить форму введення заміру рівня води.
 * Дані передаються:
 *  - назад у меню через savedStateHandle попереднього запису стека (результат форми);
 *  - вперед на екран деталей через аргумент маршруту details/{level}.
 */
@Composable
fun HydroAppLevel2() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.MENU) {
        composable(Routes.MENU) { entry ->
            // Читаємо результат, який повернув екран заміру; StateFlow оновлює UI при поверненні
            val lastLevel by entry.savedStateHandle
                .getStateFlow<String?>(Routes.RESULT_LEVEL, null)
                .collectAsState()

            Column(Modifier.fillMaxSize().padding(24.dp)) {
                Text("Головне меню ГЕС", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                // Row: підпис і значення останнього заміру в одному рядку
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Останній замір:")
                    Text(lastLevel?.let { "$it м" } ?: "немає", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.navigate(Routes.MONITORING) }, Modifier.fillMaxWidth()) { Text("Моніторинг") }
                Button(onClick = { navController.navigate(Routes.GATES) }, Modifier.fillMaxWidth()) { Text("Затвори") }
                Button(onClick = { navController.navigate(Routes.MEASUREMENT) }, Modifier.fillMaxWidth()) { Text("Внести замір") }
                // Кнопка деталей доступна лише після першого заміру
                OutlinedButton(
                    onClick = { lastLevel?.let { navController.navigate(Routes.details(it)) } },
                    enabled = lastLevel != null,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Деталі заміру") }
            }
        }
        composable(Routes.MONITORING) { StubScreen("Моніторинг", "Поточні показники станції") { navController.popBackStack() } }
        composable(Routes.GATES) { StubScreen("Затвори", "Стан водоскидних затворів") { navController.popBackStack() } }

        // Третій екран: форма
        composable(Routes.MEASUREMENT) {
            MeasurementForm(
                onSave = { level ->
                    // Кладемо результат у savedStateHandle попереднього екрана (меню) і повертаємось
                    navController.previousBackStackEntry?.savedStateHandle?.set(Routes.RESULT_LEVEL, level)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }

        // Екран деталей отримує рівень як аргумент маршруту
        composable(
            route = Routes.DETAILS,
            arguments = listOf(navArgument(Routes.ARG_LEVEL) { type = NavType.StringType })
        ) { entry ->
            val level = entry.arguments?.getString(Routes.ARG_LEVEL).orEmpty()
            val status = level.toDoubleOrNull()?.let { if (it > 105.0) "вище НПР" else "у межах норми" } ?: "—"
            StubScreen("Деталі заміру", "Рівень води: $level м\nСтан: $status") { navController.popBackStack() }
        }
    }
}

/** Форма введення рівня води (Row з двома кнопками внизу). */
@Composable
private fun MeasurementForm(onSave: (String) -> Unit, onCancel: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val value = text.replace(',', '.').toDoubleOrNull()
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Новий замір", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            label = { Text("Рівень води, м") }, singleLine = true,
            isError = text.isNotEmpty() && value == null,
            modifier = Modifier.fillMaxWidth().testTag("level")
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCancel) { Text("Скасувати") }
            Button(onClick = { onSave("%.2f".format(java.util.Locale.US, value)) }, enabled = value != null) { Text("Зберегти") }
        }
    }
}
