package ua.kpi.hydro_practical_3.logic

import kotlin.math.ceil

/** Загальна кількість водоскидних затворів греблі. */
const val TOTAL_GATES = 6

/** Пропускна здатність одного відкритого затвора, м³/с. */
const val GATE_CAPACITY = 400.0

/** Витрата через турбіни ГЕС, м³/с (постійна для спрощення). */
const val TURBINE_FLOW = 900.0

/** Площа дзеркала водосховища, м². */
const val RESERVOIR_AREA_M2 = 120_000_000.0

/** Мінімальний робочий рівень і нормальний підпірний рівень (НПР), м. */
const val MIN_LEVEL = 100.0
const val MAX_LEVEL = 105.0

/**
 * Стан водосховища, яким керує оператор.
 *
 * @property level рівень води, м.
 * @property inflow приплив води, м³/с.
 * @property openGates кількість відкритих затворів.
 * @property hour кількість змодельованих годин.
 */
data class ReservoirState(
    val level: Double = 103.6,
    val inflow: Double = 2100.0,
    val openGates: Int = 0,
    val hour: Int = 0,
) {
    /** Сумарне скидання: турбіни + відкриті затвори, м³/с. */
    val outflow: Double get() = TURBINE_FLOW + openGates * GATE_CAPACITY

    /** Стан рівня для відображення. */
    val status: String
        get() = when {
            level > MAX_LEVEL -> "Перевищено НПР"
            level < MIN_LEVEL -> "Нижче мінімального рівня"
            else -> "Рівень у нормі"
        }

    /** Чи потрібна увага оператора (рівень поза нормою). */
    val isAlarm: Boolean get() = level > MAX_LEVEL || level < MIN_LEVEL
}

/**
 * Бізнес-логіка керування водосховищем. Не залежить від UI:
 * кожна функція приймає поточний стан і повертає новий.
 */
object ReservoirController {

    /** Відкрити ще один затвор (не більше TOTAL_GATES). */
    fun openGate(s: ReservoirState) = s.copy(openGates = (s.openGates + 1).coerceAtMost(TOTAL_GATES))

    /** Закрити один затвор (не менше 0). */
    fun closeGate(s: ReservoirState) = s.copy(openGates = (s.openGates - 1).coerceAtLeast(0))

    /**
     * Змоделювати наступні [hours] годин роботи:
     * ΔH = (приплив − скидання)·t / S.
     */
    fun simulate(s: ReservoirState, hours: Int = 6): ReservoirState {
        val delta = (s.inflow - s.outflow) * hours * 3600 / RESERVOIR_AREA_M2
        return s.copy(level = s.level + delta, hour = s.hour + hours)
    }

    /**
     * Рекомендована кількість відкритих затворів, щоб скидання було не меншим за приплив
     * (тобто рівень не зростав). Використовується в домашньому завданні.
     */
    fun recommendedGates(inflow: Double): Int =
        ceil(((inflow - TURBINE_FLOW) / GATE_CAPACITY).coerceAtLeast(0.0)).toInt().coerceAtMost(TOTAL_GATES)
}
