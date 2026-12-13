package ua.kpi.hydro_practical_7.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ua.kpi.hydro_practical_7.domain.LevelStatus
import ua.kpi.hydro_practical_7.ui.widgets.LabeledField
import ua.kpi.hydro_practical_7.ui.widgets.MetricCard
import ua.kpi.hydro_practical_7.viewmodel.HydroCalcViewModel

/**
 * Середній рівень складності: MVVM з кількома StateFlow.
 * Екран введення змінює вхідні потоки, а похідні (помилка, напір, потужність, стан)
 * ViewModel перераховує сама. Екран підсумку читає ті самі потоки.
 */
@Composable
fun HydroAppLevel2() {
    val vm: HydroCalcViewModel = viewModel(key = "medium")
    val nav = rememberNavController()
    NavHost(nav, startDestination = "input") {
        composable("input") { InputScreen(vm) { nav.navigate("summary") } }
        composable("summary") { SummaryScreen(vm) { nav.popBackStack() } }
    }
}

/** Екран введення: поля прив'язані до StateFlow ViewModel. */
@Composable
private fun InputScreen(vm: HydroCalcViewModel, onShowSummary: () -> Unit) {
    // collectAsStateWithLifecycle підписується на StateFlow лише коли екран активний
    val level by vm.levelText.collectAsStateWithLifecycle()
    val flow by vm.flowText.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val summary by vm.summary.collectAsStateWithLifecycle()
    val views by vm.summaryViews.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Параметри ГЕС", style = MaterialTheme.typography.headlineSmall)
        LabeledField("Рівень водосховища, м", level, tag = "level") { vm.levelText.value = it }
        LabeledField("Витрата Q, м³/с", flow, error, tag = "flow") { vm.flowText.value = it }
        // Попередній перегляд похідної величини оновлюється на кожен символ
        Text(summary?.let { "Потужність: %.1f МВт".format(it.powerMw) } ?: "Потужність: —", style = MaterialTheme.typography.titleMedium)
        Button(onClick = onShowSummary, enabled = error == null, modifier = Modifier.fillMaxWidth()) { Text("Підсумок") }
        Text("Підсумок переглянуто: $views раз(и)", style = MaterialTheme.typography.bodySmall)
    }
}

/** Екран підсумку: картки похідних величин. */
@Composable
private fun SummaryScreen(vm: HydroCalcViewModel, onBack: () -> Unit) {
    val summary by vm.summary.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.onSummaryOpened() } // подія для ViewModel при відкритті екрана
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Підсумок", style = MaterialTheme.typography.headlineSmall)
        summary?.let { s ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Напір", "%.2f м".format(s.head), modifier = Modifier.weight(1f))
                MetricCard("Потужність", "%.1f МВт".format(s.powerMw), modifier = Modifier.weight(1f))
            }
            MetricCard(
                "Стан рівня", s.status.label,
                accent = if (s.status == LevelStatus.NORMAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
        OutlinedButton(onClick = onBack) { Text("Змінити параметри") }
    }
}
