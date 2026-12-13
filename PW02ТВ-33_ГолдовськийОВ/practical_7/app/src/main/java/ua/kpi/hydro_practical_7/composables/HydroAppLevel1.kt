package ua.kpi.hydro_practical_7.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ua.kpi.hydro_practical_7.ui.widgets.LabeledField
import ua.kpi.hydro_practical_7.viewmodel.BasicLevelViewModel

/**
 * Базовий рівень складності: ViewModel зберігає рівень води та оператора (LiveData),
 * два екрани (введення і перегляд) отримують один і той самий екземпляр ViewModel.
 */
@Composable
fun HydroAppLevel1() {
    // viewModel() створює ViewModel один раз і віддає той самий об'єкт при перемальовуванні
    val vm: BasicLevelViewModel = viewModel(key = "basic")
    val nav = rememberNavController()

    NavHost(nav, startDestination = "input") {
        composable("input") {
            // Локальний текст поля — це стан UI; збережене значення — стан ViewModel
            var levelText by remember { mutableStateOf("") }
            var operator by remember { mutableStateOf("") }
            var error by remember { mutableStateOf<String?>(null) }
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text("Введення заміру", style = MaterialTheme.typography.headlineSmall)
                LabeledField("Рівень води, м", levelText, error, "level") { levelText = it; error = null }
                LabeledField("Оператор", operator, tag = "operator") { operator = it }
                Button(onClick = {
                    if (vm.save(levelText, operator)) nav.navigate("view") else error = "Введіть число"
                }, modifier = Modifier.fillMaxWidth()) { Text("Зберегти у ViewModel") }
            }
        }
        composable("view") {
            // observeAsState перетворює LiveData на Compose State: UI оновиться при зміні значення
            val level by vm.level.observeAsState()
            val operator by vm.operator.observeAsState("")
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
                Text("Дані з ViewModel", style = MaterialTheme.typography.headlineSmall)
                Text("Рівень води: ${level?.let { "%.2f м".format(it) } ?: "—"}", style = MaterialTheme.typography.titleLarge)
                Text("Оператор: ${operator.ifBlank { "не вказано" }}")
                OutlinedButton(onClick = { nav.popBackStack() }) { Text("Назад") }
            }
        }
    }
}
