package ua.kpi.hydro_practical_5.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ua.kpi.hydro_practical_5.navigation.Routes

/**
 * Базовий рівень складності: головне меню із заголовком і двома кнопками,
 * які ведуть на прості екрани-заглушки. Навігація — NavController + NavHost.
 */
@Composable
fun HydroAppLevel1() {
    // NavController керує стеком екранів; remember — щоб він не створювався заново
    val navController = rememberNavController()

    // NavHost описує граф навігації: який composable відповідає якому маршруту
    NavHost(navController = navController, startDestination = Routes.MENU) {
        composable(Routes.MENU) {
            // Головне меню: заголовок і дві кнопки в Column
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Головне меню ГЕС", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { navController.navigate(Routes.MONITORING) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Моніторинг рівня води")
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { navController.navigate(Routes.GATES) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Керування затворами")
                }
            }
        }
        // Екрани-заглушки
        composable(Routes.MONITORING) {
            StubScreen("Моніторинг рівня води", "Тут буде графік рівня водосховища") { navController.popBackStack() }
        }
        composable(Routes.GATES) {
            StubScreen("Керування затворами", "Тут буде пульт затворів греблі") { navController.popBackStack() }
        }
    }
}

/** Простий екран-заглушка: заголовок, опис і кнопка «Назад». */
@Composable
fun StubScreen(title: String, text: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onBack) { Text("Назад до меню") } // повернення по стеку навігації
    }
}
