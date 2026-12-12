package ua.kpi.hydro_practical_4.logic

/** Мінімальна довжина пароля. */
const val MIN_PASSWORD_LENGTH = 8

/** Регулярний вираз для простої перевірки формату електронної пошти. */
private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/**
 * Помилки валідації форм, прив'язані до конкретних полів.
 * Якщо поле коректне — відповідне значення null.
 */
data class FieldErrors(
    val name: String? = null,
    val email: String? = null,
    val employeeId: String? = null,
    val password: String? = null,
    val confirm: String? = null,
) {
    /** true, якщо помилок немає. */
    val isValid: Boolean get() = listOf(name, email, employeeId, password, confirm).all { it == null }
}

/**
 * Бізнес-логіка перевірки введених даних (без UI, тому легко тестується).
 */
object AuthValidator {

    /** Перевірка на непорожність — базовий рівень. */
    fun isNotBlank(vararg values: String): Boolean = values.all { it.isNotBlank() }

    /** Чи відповідає рядок формату email. */
    fun isEmail(value: String): Boolean = EMAIL_REGEX.matches(value.trim())

    /** Перевірка пароля: довжина, наявність літери та цифри. Повертає текст помилки або null. */
    fun passwordError(password: String): String? = when {
        password.isBlank() -> "Введіть пароль"
        password.length < MIN_PASSWORD_LENGTH -> "Мінімум $MIN_PASSWORD_LENGTH символів"
        password.none { it.isDigit() } -> "Пароль має містити цифру"
        password.none { it.isLetter() } -> "Пароль має містити літеру"
        else -> null
    }

    /** Валідація форми входу. */
    fun validateLogin(email: String, password: String) = FieldErrors(
        email = when {
            email.isBlank() -> "Введіть email"
            !isEmail(email) -> "Некоректний формат email"
            else -> null
        },
        password = if (password.isBlank()) "Введіть пароль" else null
    )

    /**
     * Валідація форми реєстрації.
     * @param employeeId табельний номер оператора (6 цифр); null — поле не використовується.
     */
    fun validateRegistration(
        name: String,
        email: String,
        password: String,
        confirm: String,
        employeeId: String? = null,
    ) = FieldErrors(
        name = if (name.trim().length < 2) "Введіть ім'я (від 2 символів)" else null,
        email = when {
            email.isBlank() -> "Введіть email"
            !isEmail(email) -> "Некоректний формат email"
            else -> null
        },
        employeeId = employeeId?.let {
            if (it.length == 6 && it.all(Char::isDigit)) null else "Табельний номер — 6 цифр"
        },
        password = passwordError(password),
        confirm = if (confirm != password) "Паролі не співпадають" else null
    )
}
