package ua.kpi.hydro_practical_8.domain

/** Розрахунки та правила предметної області (без залежностей від Android). */
object HydroCalculator {
    const val TAILWATER = 92.0
    const val NORMAL_MAX = 105.0
    const val MIN_WORKING = 100.0

    /** Потужність агрегата за рівнем водосховища і витратою, МВт (ККД 0,9). */
    fun power(flow: Double, waterLevel: Double): Double = 1000 * 9.81 * flow * (waterLevel - TAILWATER) * 0.9 / 1e6

    fun status(level: Double): LevelStatus = when {
        level > NORMAL_MAX -> LevelStatus.CRITICAL
        level < MIN_WORKING -> LevelStatus.LOW
        else -> LevelStatus.NORMAL
    }
}

/** Стан рівня; використовується і для фільтрації списку. */
enum class LevelStatus(val label: String) { LOW("Нижче норми"), NORMAL("Норма"), CRITICAL("Вище НПР") }

/** Варіанти сортування списку замірів. */
enum class SortOrder(val label: String) { NEWEST("Новіші"), LEVEL_DESC("Рівень ↓"), POWER_DESC("Потужність ↓") }

/** Перевірка введених даних заміру. Повертає мапу «поле → помилка». */
object MeasurementValidator {
    fun validate(level: String, flow: String): Map<String, String> = buildMap {
        val l = level.replace(',', '.').toDoubleOrNull()
        val q = flow.replace(',', '.').toDoubleOrNull()
        when {
            l == null -> put("level", "Введіть рівень числом")
            l !in 92.5..110.0 -> put("level", "Рівень має бути в межах 92,5–110 м")
        }
        when {
            q == null -> put("flow", "Введіть витрату числом")
            q <= 0 || q > 1000 -> put("flow", "Витрата агрегата: 1–1000 м³/с")
        }
    }
}
