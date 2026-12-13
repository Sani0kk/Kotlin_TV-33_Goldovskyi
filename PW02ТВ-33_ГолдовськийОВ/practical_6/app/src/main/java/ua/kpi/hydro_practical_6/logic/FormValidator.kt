package ua.kpi.hydro_practical_6.logic

/** Регулярний вираз формату email. */
private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/** Допустимий діапазон рівня води у водосховищі, м. */
val LEVEL_RANGE = 90.0..110.0

/** Нормальний підпірний рівень (НПР), м. */
const val NORMAL_MAX_LEVEL = 105.0

/** Максимальна пропускна здатність станції (турбіни + затвори), м³/с. */
const val MAX_OUTFLOW = 3300.0

/**
 * Правила перевірки полів форми заміру. Кожна функція повертає текст помилки або null.
 * Логіка не залежить від UI, тому її легко перевірити тестами.
 */
object FormValidator {

    /** Обов'язкове поле. */
    fun required(value: String, name: String): String? =
        if (value.isBlank()) "Поле «$name» не може бути порожнім" else null

    /** Формат email. */
    fun email(value: String): String? = when {
        value.isBlank() -> "Введіть email"
        !EMAIL.matches(value.trim()) -> "Некоректний формат email (приклад: name@hpp.ua)"
        else -> null
    }

    /** Простий пароль: мінімальна довжина. */
    fun passwordLength(value: String, min: Int = 8): String? =
        if (value.length < min) "Мінімум $min символів (зараз ${value.length})" else null

    /** Складний пароль: довжина, велика й мала літера, цифра. */
    fun passwordStrong(value: String): String? = passwordLength(value) ?: when {
        value.none { it.isUpperCase() } -> "Додайте велику літеру"
        value.none { it.isLowerCase() } -> "Додайте малу літеру"
        value.none { it.isDigit() } -> "Додайте цифру"
        else -> null
    }

    /** Число у вказаному діапазоні. */
    fun numberInRange(value: String, range: ClosedFloatingPointRange<Double>, unit: String): String? {
        val number = value.replace(',', '.').toDoubleOrNull() ?: return "Введіть число"
        return if (number !in range) "Допустимо ${range.start}–${range.endInclusive} $unit" else null
    }

    /**
     * Перехресне правило (бізнес-логіка ГЕС): якщо рівень вище НПР,
     * скидання має бути не меншим за приплив, інакше водосховище переповнюватиметься.
     */
    fun outflowRule(level: String, inflow: String, outflow: String): String? {
        val l = level.toDoubleOrNullComma() ?: return null
        val i = inflow.toDoubleOrNullComma() ?: return null
        val o = outflow.toDoubleOrNullComma() ?: return null
        return when {
            o > MAX_OUTFLOW -> "Скидання перевищує пропускну здатність станції ($MAX_OUTFLOW м³/с)"
            l > NORMAL_MAX_LEVEL && o < i -> "Рівень вище НПР: скидання має бути ≥ припливу"
            else -> null
        }
    }

    private fun String.toDoubleOrNullComma() = replace(',', '.').toDoubleOrNull()
}
