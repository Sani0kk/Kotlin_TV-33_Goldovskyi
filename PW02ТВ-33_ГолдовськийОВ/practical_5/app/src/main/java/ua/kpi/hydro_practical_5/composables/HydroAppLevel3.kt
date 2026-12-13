package ua.kpi.hydro_practical_5.composables

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ua.kpi.hydro_practical_5.components.InfoBlock
import ua.kpi.hydro_practical_5.components.MenuCard
import ua.kpi.hydro_practical_5.components.ScreenScaffold
import ua.kpi.hydro_practical_5.logic.HydroAppState
import ua.kpi.hydro_practical_5.logic.LevelState
import ua.kpi.hydro_practical_5.navigation.Routes

/** Опис пункту меню: маршрут, іконка, назва та підпис. */
private data class MenuItem(val route: String, val icon: ImageVector, val title: String, val subtitle: String)

/** Пункти головного меню (одне джерело для вузької та широкої розкладки). */
private val menuItems = listOf(
    MenuItem(Routes.MONITORING, Icons.Filled.WaterDrop, "Моніторинг", "Рівень води та стан"),
    MenuItem(Routes.GATES, Icons.Filled.Tune, "Затвори", "Керування скиданням"),
    MenuItem(Routes.SETTINGS, Icons.Filled.Settings, "Налаштування", "Пороги та сповіщення"),
    MenuItem(Routes.HOME, Icons.Filled.Person, "Оператор", "Профіль і зміна"),
)

/** Ширина, з якої меню показується збоку, а не окремим екраном. */
private val WIDE_WIDTH = 600.dp

/**
 * Просунутий рівень складності.
 * UI поділено на composable-функції (меню, екрани, перевикористовувані компоненти з пакета components),
 * стан оператора і налаштування зберігає HydroAppState (бізнес-логіка),
 * а layout адаптивний: на вузькому екрані меню — стартовий екран, на широкому — бічна панель.
 */
@Composable
fun HydroAppLevel3() {
    val appState = remember { HydroAppState() }   // спільний стан для всіх екранів
    val navController = rememberNavController()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= WIDE_WIDTH
        if (wide) {
            // Широкий екран: меню ліворуч постійно видно, праворуч — обраний екран
            val current by navController.currentBackStackEntryAsState()
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.width(280.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(12.dp)) {
                    MainMenu(appState, current?.destination?.route) { navController.navigateSingle(it) }
                }
                VerticalDivider()
                HydroNavHost(navController, appState, startRoute = Routes.MONITORING, showBack = false)
            }
        } else {
            // Вузький екран: меню — окремий стартовий екран
            HydroNavHost(navController, appState, startRoute = Routes.MENU, showBack = true)
        }
    }
}

/** Перехід без накопичення однакових екранів у стеку (для бічного меню). */
private fun NavHostController.navigateSingle(route: String) = navigate(route) {
    popUpTo(graph.startDestinationId)
    launchSingleTop = true
}

/** Граф навігації просунутого рівня. */
@Composable
private fun HydroNavHost(nav: NavHostController, state: HydroAppState, startRoute: String, showBack: Boolean) {
    val back: (() -> Unit)? = if (showBack) ({ nav.popBackStack() }) else null
    NavHost(nav, startDestination = startRoute) {
        composable(Routes.MENU) {
            Column(Modifier.padding(16.dp)) { MainMenu(state, null) { nav.navigate(it) } }
        }
        composable(Routes.MONITORING) { MonitoringScreen(state, back) }
        composable(Routes.GATES) { GatesScreen(back) }
        composable(Routes.SETTINGS) { SettingsScreen(state, back) }
        composable(Routes.HOME) { OperatorScreen(state, back) }
    }
}

/**
 * Головне меню: привітання оператора та картки пунктів.
 * @param selectedRoute маршрут поточного екрана для підсвічування (широкий layout).
 */
@Composable
private fun MainMenu(state: HydroAppState, selectedRoute: String?, onOpen: (String) -> Unit) {
    Text("Головне меню ГЕС", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
    Text("${state.session.name} · зміна №${state.session.shift}", style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(12.dp))
    menuItems.forEach { item ->
        MenuCard(item.icon, item.title, item.subtitle, selected = item.route == selectedRoute) { onOpen(item.route) }
    }
}

/** Екран моніторингу: рівень води і стан згідно з налаштованими порогами. */
@Composable
private fun MonitoringScreen(state: HydroAppState, onBack: (() -> Unit)?) = ScreenScaffold("Моніторинг", onBack) {
    InfoBlock("Рівень води", "%.2f м".format(state.currentLevel))
    InfoBlock("Поріг тривоги", "%.1f м".format(state.settings.criticalLevel))
    InfoBlock(
        "Стан", state.levelState.label,
        if (state.levelState == LevelState.NORMAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    )
    InfoBlock("Сповіщення", if (state.settings.notifications) "увімкнені" else "вимкнені")
}

/** Екран затворів (у цьому занятті — інформаційний). */
@Composable
private fun GatesScreen(onBack: (() -> Unit)?) = ScreenScaffold("Затвори", onBack) {
    InfoBlock("Відкрито затворів", "2 з 6")
    InfoBlock("Скидання", "800 м³/с")
}

/** Налаштування: поріг тривоги (Slider) і сповіщення (Switch). Зміни одразу видно на інших екранах. */
@Composable
private fun SettingsScreen(state: HydroAppState, onBack: (() -> Unit)?) = ScreenScaffold("Налаштування", onBack) {
    Text("Поріг тривоги: %.1f м".format(state.settings.criticalLevel))
    Slider(
        value = state.settings.criticalLevel.toFloat(),
        onValueChange = { state.updateCriticalLevel(it.toDouble()) },
        valueRange = 101f..107f
    )
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text("Сповіщення оператору", Modifier.weight(1f))
        Switch(checked = state.settings.notifications, onCheckedChange = { state.toggleNotifications() })
    }
}

/** Профіль оператора: ім'я, номер зміни та передача зміни. */
@Composable
private fun OperatorScreen(state: HydroAppState, onBack: (() -> Unit)?) = ScreenScaffold("Оператор", onBack) {
    InfoBlock("Ім'я", state.session.name)
    InfoBlock("Зміна", "№${state.session.shift}")
    Spacer(Modifier.height(8.dp))
    Button(onClick = { state.nextShift() }) { Text("Передати зміну") }
}
