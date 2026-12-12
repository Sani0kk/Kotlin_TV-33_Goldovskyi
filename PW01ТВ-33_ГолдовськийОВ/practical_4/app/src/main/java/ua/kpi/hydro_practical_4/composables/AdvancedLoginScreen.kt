package ua.kpi.hydro_practical_4.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ua.kpi.hydro_practical_4.forms.AuthHeader
import ua.kpi.hydro_practical_4.forms.LoginForm
import ua.kpi.hydro_practical_4.forms.RegistrationForm
import ua.kpi.hydro_practical_4.logic.AuthRepository
import ua.kpi.hydro_practical_4.logic.AuthResult
import ua.kpi.hydro_practical_4.logic.AuthValidator
import ua.kpi.hydro_practical_4.logic.FieldErrors

/**
 * Стан екрана авторизації, зібраний в один об'єкт.
 * @property isRegister true — відкрита форма реєстрації.
 * @property isLoading виконується запит до «сервера».
 * @property errors помилки валідації полів.
 * @property serverError помилка від сервера.
 * @property userName ім'я користувача після успішного входу (null — ще не увійшов).
 */
data class AuthUiState(
    val isRegister: Boolean = false,
    val isLoading: Boolean = false,
    val errors: FieldErrors = FieldErrors(),
    val serverError: String? = null,
    val userName: String? = null,
)

/**
 * Просунутий рівень складності.
 * UI розділено на composable-функції (заголовок, поля, кнопки, помилки — у пакеті forms),
 * перевірку виконує AuthValidator, а запит — AuthRepository з імітацією затримки.
 * Під час запиту показується стан завантаження. Layout адаптивний.
 *
 * @param repository джерело даних (можна підмінити в тестах).
 * @param withEmployeeId показувати поле табельного номера (для домашнього завдання).
 */
@Composable
fun AdvancedLoginScreen(
    repository: AuthRepository = remember { AuthRepository() },
    withEmployeeId: Boolean = false,
    hint: String? = null,
) {
    var ui by remember { mutableStateOf(AuthUiState()) }
    val scope = rememberCoroutineScope() // область для запуску «мережевих» запитів

    /** Обробка входу: валідація → завантаження → результат. */
    fun submitLogin(email: String, password: String) {
        val errors = AuthValidator.validateLogin(email, password)
        ui = ui.copy(errors = errors, serverError = null)
        if (!errors.isValid) return
        ui = ui.copy(isLoading = true)
        scope.launch {
            ui = when (val r = repository.login(email, password)) {
                is AuthResult.Success -> ui.copy(isLoading = false, userName = r.userName)
                is AuthResult.Failure -> ui.copy(isLoading = false, serverError = r.message)
            }
        }
    }

    /** Обробка реєстрації. */
    fun submitRegister(name: String, email: String, employeeId: String?, password: String, confirm: String) {
        val errors = AuthValidator.validateRegistration(name, email, password, confirm, employeeId)
        ui = ui.copy(errors = errors, serverError = null)
        if (!errors.isValid) return
        ui = ui.copy(isLoading = true)
        scope.launch {
            ui = when (val r = repository.register(name, email, password)) {
                is AuthResult.Success -> ui.copy(isLoading = false, userName = r.userName)
                is AuthResult.Failure -> ui.copy(isLoading = false, serverError = r.message)
            }
        }
    }

    // Вміст форми (однаковий для обох розкладок)
    val formContent: @Composable () -> Unit = {
        val user = ui.userName
        if (user != null) {
            WelcomeCard(user) { ui = AuthUiState() } // успішний вхід
        } else if (ui.isRegister) {
            RegistrationForm(
                ui.errors, ui.serverError, ui.isLoading, withEmployeeId,
                onRegister = ::submitRegister,
                onSwitchToLogin = { ui = AuthUiState(isRegister = false) }
            )
        } else {
            LoginForm(
                ui.errors, ui.serverError, ui.isLoading,
                onLogin = ::submitLogin,
                onSwitchToRegister = { ui = AuthUiState(isRegister = true) }
            )
        }
        hint?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
    }

    // Адаптивна розкладка: на широкому екрані заголовок ліворуч, форма праворуч
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val title = if (ui.isRegister) "Реєстрація" else "Вхід"
        val subtitle = "Система контролю рівня води ГЕС"
        if (maxWidth >= 600.dp) {
            Row(Modifier.fillMaxSize().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) { AuthHeader(title, subtitle) }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { formContent() }
            }
        } else {
            // Вузький екран: одна колонка, ширина форми обмежена для зручного читання
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = 480.dp).verticalScroll(rememberScrollState()).padding(20.dp)
                ) {
                    AuthHeader(title, subtitle)
                    formContent()
                }
            }
        }
    }
}

/** Картка привітання після успішного входу або реєстрації. */
@Composable
private fun WelcomeCard(userName: String, onLogout: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Вітаємо, $userName!", style = MaterialTheme.typography.titleLarge)
            Text("Доступ до пульта контролю рівня води надано.")
            Spacer(Modifier.height(8.dp))
            Button(onClick = onLogout) { Text("Вийти") }
        }
    }
}
