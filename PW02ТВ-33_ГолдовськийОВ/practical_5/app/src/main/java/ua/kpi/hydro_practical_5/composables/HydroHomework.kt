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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.kpi.hydro_practical_5.navigation.Routes

/** Перевірка логіна: не порожній, від 3 символів. Повертає текст помилки або null. */
fun loginError(login: String): String? = when {
    login.isBlank() -> "Введіть логін"
    login.trim().length < 3 -> "Логін — щонайменше 3 символи"
    else -> null
}

/** Перевірка пароля: не порожній, від 6 символів. */
fun passwordError(password: String): String? = when {
    password.isEmpty() -> "Введіть пароль"
    password.length < 6 -> "Пароль — щонайменше 6 символів"
    else -> null
}

/**
 * Домашнє завдання: вхід оператора ГЕС, після якого NavController
 * переводить на головне меню та передає ім'я через аргумент маршруту.
 * Логін-екран прибирається зі стека (popUpTo), тому «назад» не повертає до форми входу.
 */
@Composable
fun HydroHomework() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onSuccess = { name ->
                nav.navigate("${Routes.HOME}/$name") { popUpTo(Routes.LOGIN) { inclusive = true } }
            })
        }
        composable(
            "${Routes.HOME}/{name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { entry ->
            HomeMenu(
                name = entry.arguments?.getString("name").orEmpty(),
                onLogout = { nav.navigate(Routes.LOGIN) { popUpTo(0) } }
            )
        }
    }
}

/** Заголовок екрана входу. */
@Composable
private fun LoginHeader() {
    Text("Вхід оператора ГЕС", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
    Text("Система контролю рівня води", style = MaterialTheme.typography.bodyMedium)
}

/** Поле введення з повідомленням про помилку під ним. */
@Composable
private fun LoginField(label: String, value: String, error: String?, isPassword: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        isError = error != null, supportingText = { error?.let { Text(it) } },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().testTag(label)
    )
}

/** Екран входу: поля, кнопка «Увійти» та підказка. */
@Composable
private fun LoginScreen(onSuccess: (String) -> Unit) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) } // помилки показуємо лише після першої спроби
    val loginErr = if (submitted) loginError(login) else null
    val passErr = if (submitted) passwordError(password) else null

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        LoginHeader()
        Spacer(Modifier.height(16.dp))
        LoginField("Логін", login, loginErr) { login = it }
        LoginField("Пароль", password, passErr, isPassword = true) { password = it }
        Button(
            onClick = {
                submitted = true
                if (loginError(login) == null && passwordError(password) == null) onSuccess(login.trim())
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Увійти") }
        Text("Підказка: логін від 3 символів, пароль від 6", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
    }
}

/** Головне меню після входу: привітання та кнопка виходу. */
@Composable
private fun HomeMenu(name: String, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Вітаємо, $name!", style = MaterialTheme.typography.headlineSmall)
        Text("Головне меню ГЕС доступне", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onLogout) { Text("Вийти") }
    }
}
