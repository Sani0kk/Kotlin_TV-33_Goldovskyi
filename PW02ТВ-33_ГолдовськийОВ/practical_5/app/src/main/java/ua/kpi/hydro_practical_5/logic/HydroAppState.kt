package ua.kpi.hydro_practical_5.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Дані оператора, який зараз на зміні. */
data class OperatorSession(val name: String, val shift: Int)

/**
 * Налаштування, які зберігає застосунок.
 * @property criticalLevel рівень, вище якого вмикається тривога (НПР), м.
 * @property lowLevel мінімальний робочий рівень, м.
 * @property notifications чи надсилати сповіщення оператору.
 */
data class HydroSettings(
    val criticalLevel: Double = 105.0,
    val lowLevel: Double = 100.0,
    val notifications: Boolean = true,
)

/** Стан рівня води з урахуванням налаштованих порогів. */
enum class LevelState(val label: String) { LOW("Нижче мінімального"), NORMAL("Норма"), CRITICAL("Перевищено поріг") }

/**
 * Бізнес-логіка застосунку: сесія оператора, налаштування та поточний рівень води.
 * Поля — Compose State, тому будь-який екран, що їх читає, оновиться автоматично.
 */
class HydroAppState {
    var session by mutableStateOf(OperatorSession(name = "Черговий оператор", shift = 1))
        private set
    var settings by mutableStateOf(HydroSettings())
        private set
    var currentLevel by mutableStateOf(104.6)
        private set

    /** Стан рівня відносно порогів з налаштувань. */
    val levelState: LevelState
        get() = when {
            currentLevel > settings.criticalLevel -> LevelState.CRITICAL
            currentLevel < settings.lowLevel -> LevelState.LOW
            else -> LevelState.NORMAL
        }

    /** Змінює поріг тривоги (обмежений діапазоном водосховища). */
    fun updateCriticalLevel(value: Double) {
        settings = settings.copy(criticalLevel = value.coerceIn(settings.lowLevel + 1, 107.0))
    }

    /** Вмикає/вимикає сповіщення. */
    fun toggleNotifications() { settings = settings.copy(notifications = !settings.notifications) }

    /** Передача зміни наступному оператору. */
    fun nextShift() { session = session.copy(shift = session.shift % 3 + 1) }
}
