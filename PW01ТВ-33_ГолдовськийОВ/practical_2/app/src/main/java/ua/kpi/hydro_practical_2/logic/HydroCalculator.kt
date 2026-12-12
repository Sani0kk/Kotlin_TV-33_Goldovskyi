package ua.kpi.hydro_practical_2.logic

import ua.kpi.hydro_practical_2.data.HydroParameters
import ua.kpi.hydro_practical_2.data.HydroResult
import ua.kpi.hydro_practical_2.data.LevelStatus
import ua.kpi.hydro_practical_2.data.ReservoirForecast
import ua.kpi.hydro_practical_2.data.ReservoirInput

/** Густина води, кг/м³. */
const val WATER_DENSITY = 1000.0

/** Прискорення вільного падіння, м/с². */
const val GRAVITY = 9.81

/** Мінімальний робочий рівень водосховища (рівень мертвого об'єму), м. */
const val MIN_WORKING_LEVEL = 100.0

/** Нормальний підпірний рівень (НПР), м. */
const val NORMAL_MAX_LEVEL = 105.0

/**
 * Середній рівень складності: потужність ГЕС за кількома параметрами.
 * Формула P = ρ·g·Q·H·η, результат переводиться у МВт.
 *
 * @param waterFlow витрата води Q, м³/с.
 * @param head напір H, м.
 * @param efficiency ККД η у частках одиниці (0..1).
 */
fun calculatePowerMedium(waterFlow: Double, head: Double, efficiency: Double): Double =
    WATER_DENSITY * GRAVITY * waterFlow * head * efficiency / 1_000_000.0

/** Визначає стан рівня води відносно мінімального робочого рівня та НПР. */
fun levelStatus(level: Double): LevelStatus = when {
    level < MIN_WORKING_LEVEL -> LevelStatus.LOW
    level > NORMAL_MAX_LEVEL -> LevelStatus.CRITICAL
    else -> LevelStatus.NORMAL
}

/**
 * Просунутий рівень складності: калькулятор з перевіркою вхідних даних.
 * Уся бізнес-логіка зібрана в одному об'єкті, тому UI лише викликає його функції.
 */
object HydroCalculator {

    /**
     * Перевіряє параметри. Повертає текст помилки або null, якщо все коректно.
     */
    fun validate(p: HydroParameters): String? = when {
        p.waterFlow <= 0 -> "Витрата води має бути більшою за 0"
        p.efficiencyPercent !in 1.0..100.0 -> "ККД має бути в межах 1–100 %"
        p.upstreamLevel <= p.tailwaterLevel -> "Рівень водосховища має бути вищим за нижній б'єф"
        else -> null
    }

    /** Повний розрахунок: напір, потужність, добове вироблення та стан рівня. */
    fun calculate(p: HydroParameters): HydroResult {
        val head = p.upstreamLevel - p.tailwaterLevel                              // напір, м
        val power = calculatePowerMedium(p.waterFlow, head, p.efficiencyPercent / 100) // МВт
        return HydroResult(
            head = head,
            powerMw = power,
            dailyEnergyMwh = power * 24,                                         // МВт·год за добу
            status = levelStatus(p.upstreamLevel)
        )
    }

    /**
     * Дані для графіка: як змінюється потужність при різному рівні води у водосховищі
     * (інші параметри фіксовані). Повертає пари (рівень, м; потужність, МВт).
     */
    fun powerByLevel(p: HydroParameters, step: Double = 0.5): List<Pair<Double, Double>> {
        val levels = generateSequence(p.tailwaterLevel + 6.0) { it + step }
            .takeWhile { it <= NORMAL_MAX_LEVEL + 1.5 }
        return levels.map { level -> level to calculate(p.copy(upstreamLevel = level)).powerMw }.toList()
    }
}

/**
 * Домашнє завдання: прогноз рівня води у водосховищі.
 * Зміна рівня ΔH = (Qприплив − Qскидання)·t / S,
 * де t — час у секундах, S — площа дзеркала водосховища у м².
 */
object ReservoirCalculator {

    /** Перевіряє вхідні дані прогнозу. Повертає текст помилки або null. */
    fun validate(input: ReservoirInput): String? = when {
        input.inflow < 0 || input.outflow < 0 -> "Приплив і скидання не можуть бути від'ємними"
        input.areaKm2 <= 0 -> "Площа водосховища має бути більшою за 0"
        input.hours <= 0 -> "Горизонт прогнозу має бути більшим за 0"
        else -> null
    }

    /** Розраховує прогнозований рівень води та його стан. */
    fun forecast(input: ReservoirInput): ReservoirForecast {
        val seconds = input.hours * 3600                        // год → с
        val areaM2 = input.areaKm2 * 1_000_000                  // км² → м²
        val change = (input.inflow - input.outflow) * seconds / areaM2 // м
        val newLevel = input.currentLevel + change
        return ReservoirForecast(change, newLevel, levelStatus(newLevel))
    }
}
