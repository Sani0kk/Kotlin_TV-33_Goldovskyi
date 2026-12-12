package ua.kpi.hydro_practical_1.data

import kotlin.random.Random

/**
 * Показники гідроелектростанції в один момент часу.
 *
 * @property waterLevel рівень води у водосховищі, м (над рівнем моря).
 * @property waterFlow витрата води через турбіни, м³/с.
 * @property power потужність, яку видає станція, МВт.
 */
data class HydroReadings(
    val waterLevel: Double,
    val waterFlow: Double,
    val power: Double,
)

/** Стан рівня води відносно допустимих меж. */
enum class LevelStatus(val label: String) {
    LOW("Нижче норми"),
    NORMAL("Норма"),
    CRITICAL("Критичний рівень"),
}

/**
 * Простий симулятор ГЕС: генерує випадкові, але фізично узгоджені показники.
 * Бізнес-логіка винесена окремо від UI, щоб її можна було тестувати й розширювати.
 */
object HydroSimulator {
    /** Мінімальний робочий рівень води (рівень мертвого об'єму), м. */
    const val MIN_LEVEL = 95.0

    /** Нормальний підпірний рівень (НПР) — верхня межа норми, м. */
    const val NORMAL_MAX_LEVEL = 105.0

    /** Абсолютний максимум шкали (форсований рівень), м. */
    const val MAX_LEVEL = 106.5

    /** Рівень води в нижньому б'єфі (після греблі), м. */
    private const val TAILWATER_LEVEL = 92.0

    /** Коефіцієнт корисної дії гідроагрегатів. */
    private const val EFFICIENCY = 0.9

    /**
     * Потужність ГЕС за формулою P = ρ·g·Q·H·η.
     * Напір H — різниця між рівнем води у водосховищі та в нижньому б'єфі.
     *
     * @return потужність у МВт.
     */
    fun calculatePower(waterLevel: Double, waterFlow: Double): Double {
        val head = waterLevel - TAILWATER_LEVEL                  // напір, м
        val watts = 1000.0 * 9.81 * waterFlow * head * EFFICIENCY // Вт
        return watts / 1_000_000.0                                // переводимо у МВт
    }

    /** Генерує нові показники для симуляції роботи станції. */
    fun nextReadings(random: Random = Random.Default): HydroReadings {
        val level = random.nextDouble(98.0, MAX_LEVEL)  // рівень води, м
        val flow = random.nextDouble(400.0, 1500.0)     // витрата води, м³/с
        return HydroReadings(level, flow, calculatePower(level, flow))
    }

    /** Визначає стан рівня води відносно допустимих меж. */
    fun statusOf(waterLevel: Double): LevelStatus = when {
        waterLevel < 100.0 -> LevelStatus.LOW
        waterLevel > NORMAL_MAX_LEVEL -> LevelStatus.CRITICAL
        else -> LevelStatus.NORMAL
    }

    /** Наповненість водосховища у частках від 0 до 1 (для індикатора). */
    fun fillFraction(waterLevel: Double): Float =
        ((waterLevel - MIN_LEVEL) / (MAX_LEVEL - MIN_LEVEL)).coerceIn(0.0, 1.0).toFloat()
}
