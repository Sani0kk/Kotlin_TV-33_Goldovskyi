package ua.kpi.hydro_practical_2.data

/**
 * Вхідні параметри ГЕС для розрахунку просунутого рівня.
 *
 * @property upstreamLevel рівень води у водосховищі (верхній б'єф), м.
 * @property tailwaterLevel рівень води після греблі (нижній б'єф), м.
 * @property waterFlow витрата води через турбіни, м³/с.
 * @property efficiencyPercent ККД гідроагрегатів, %.
 */
data class HydroParameters(
    val upstreamLevel: Double,
    val tailwaterLevel: Double,
    val waterFlow: Double,
    val efficiencyPercent: Double,
)

/** Стан рівня води у водосховищі відносно допустимих меж. */
enum class LevelStatus(val label: String) {
    LOW("нижче мінімального робочого"),
    NORMAL("у межах норми"),
    CRITICAL("вище НПР — потрібне холосте скидання"),
}

/**
 * Результати розрахунку просунутого рівня.
 *
 * @property head напір, м.
 * @property powerMw потужність, МВт.
 * @property dailyEnergyMwh вироблення електроенергії за добу, МВт·год.
 * @property status стан рівня води у водосховищі.
 */
data class HydroResult(
    val head: Double,
    val powerMw: Double,
    val dailyEnergyMwh: Double,
    val status: LevelStatus,
)

/**
 * Вхідні дані для прогнозу рівня води (домашнє завдання).
 *
 * @property currentLevel поточний рівень води, м.
 * @property inflow приплив води у водосховище, м³/с.
 * @property outflow скидання води (через турбіни та водоскиди), м³/с.
 * @property areaKm2 площа дзеркала водосховища, км².
 * @property hours горизонт прогнозу, год.
 */
data class ReservoirInput(
    val currentLevel: Double,
    val inflow: Double,
    val outflow: Double,
    val areaKm2: Double,
    val hours: Double,
)

/**
 * Результат прогнозу рівня води.
 *
 * @property levelChange зміна рівня за горизонт прогнозу, м (від'ємна — спрацювання).
 * @property forecastLevel прогнозований рівень, м.
 * @property status стан прогнозованого рівня.
 */
data class ReservoirForecast(
    val levelChange: Double,
    val forecastLevel: Double,
    val status: LevelStatus,
)
