package ua.kpi.hydro_practical_7.domain

/**
 * Шар бізнес-логіки (Model у MVVM): моделі та розрахунки, які не знають нічого про UI.
 */

/** Звіт телеметрії однієї ГЕС. */
data class StationReport(
    val name: String,
    val waterLevel: Double,   // рівень водосховища, м
    val tailwater: Double,    // рівень нижнього б'єфу, м
    val flow: Double,         // витрата через турбіни, м³/с
) {
    /** Напір, м. */
    val head: Double get() = waterLevel - tailwater
    /** Потужність, МВт (ККД 0,9). */
    val powerMw: Double get() = HydroCalculator.power(flow, head)
    /** Стан рівня. */
    val status: LevelStatus get() = HydroCalculator.status(waterLevel)
}

/** Стан рівня води. */
enum class LevelStatus(val label: String) { LOW("Нижче норми"), NORMAL("Норма"), CRITICAL("Вище НПР") }

/** Розрахунки ГЕС. */
object HydroCalculator {
    const val NORMAL_MAX = 105.0
    const val MIN_WORKING = 100.0

    /** P = ρ·g·Q·H·η, МВт. */
    fun power(flow: Double, head: Double, efficiency: Double = 0.9) = 1000 * 9.81 * flow * head * efficiency / 1e6

    fun status(level: Double) = when {
        level > NORMAL_MAX -> LevelStatus.CRITICAL
        level < MIN_WORKING -> LevelStatus.LOW
        else -> LevelStatus.NORMAL
    }
}

/**
 * Універсальний стан завантаження даних для UI.
 * sealed-клас гарантує, що екран обробить усі три варіанти.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

/**
 * Стан водосховища для домашнього завдання.
 * @property level рівень, м; @property inflow приплив, м³/с; @property openGates відкриті затвори; @property hour модельний час, год.
 */
data class ReservoirState(val level: Double = 103.6, val inflow: Double = 2100.0, val openGates: Int = 0, val hour: Int = 0) {
    val outflow: Double get() = 900.0 + openGates * 400.0
    val status: LevelStatus get() = HydroCalculator.status(level)
}
