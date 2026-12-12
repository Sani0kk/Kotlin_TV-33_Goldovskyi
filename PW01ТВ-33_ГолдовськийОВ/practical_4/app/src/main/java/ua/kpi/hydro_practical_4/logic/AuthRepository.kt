package ua.kpi.hydro_practical_4.logic

import kotlinx.coroutines.delay

/** Затримка, яка імітує звернення до сервера, мс. */
const val NETWORK_DELAY_MS = 1500L

/** Результат операції авторизації або реєстрації. */
sealed class AuthResult {
    /** Успіх: ім'я користувача для привітання. */
    data class Success(val userName: String) : AuthResult()

    /** Помилка з поясненням для користувача. */
    data class Failure(val message: String) : AuthResult()
}

/**
 * Імітація сервера авторизації ГЕС (дані зберігаються в пам'яті).
 * Функції suspend, бо в реальному застосунку тут був би мережевий запит.
 */
class AuthRepository {
    // Обліковий запис для демонстрації: email → (ім'я, пароль)
    private val users = mutableMapOf("operator@hpp.ua" to ("Черговий оператор" to "Hydro2026"))

    /** Вхід: перевіряє пару email/пароль. */
    suspend fun login(email: String, password: String): AuthResult {
        delay(NETWORK_DELAY_MS) // імітація мережевої затримки
        val user = users[email.trim().lowercase()]
        return when {
            user == null -> AuthResult.Failure("Користувача з таким email не знайдено")
            user.second != password -> AuthResult.Failure("Невірний пароль")
            else -> AuthResult.Success(user.first)
        }
    }

    /** Реєстрація нового оператора. */
    suspend fun register(name: String, email: String, password: String): AuthResult {
        delay(NETWORK_DELAY_MS)
        val key = email.trim().lowercase()
        if (key in users) return AuthResult.Failure("Цей email уже зареєстровано")
        users[key] = name.trim() to password
        return AuthResult.Success(name.trim())
    }
}
