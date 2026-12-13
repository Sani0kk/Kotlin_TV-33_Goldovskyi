package ua.kpi.hydro_practical_8.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import ua.kpi.hydro_practical_8.data.local.BasicDao
import ua.kpi.hydro_practical_8.data.local.BasicReadingEntity
import ua.kpi.hydro_practical_8.data.local.HydroDao
import ua.kpi.hydro_practical_8.data.local.HydroUnitEntity
import ua.kpi.hydro_practical_8.data.local.MeasurementEntity
import ua.kpi.hydro_practical_8.data.local.MeasurementWithUnit
import ua.kpi.hydro_practical_8.data.local.UnitStats
import ua.kpi.hydro_practical_8.data.remote.TelemetryApi
import ua.kpi.hydro_practical_8.domain.HydroCalculator
import ua.kpi.hydro_practical_8.domain.LevelStatus
import ua.kpi.hydro_practical_8.domain.SortOrder

/** Базовий рівень: репозиторій над однією таблицею. */
class BasicRepository(private val dao: BasicDao) {
    val readings: Flow<List<BasicReadingEntity>> = dao.observeAll()
    suspend fun add(level: Double) = dao.insert(BasicReadingEntity(waterLevel = level))
}

/** Результат синхронізації з сервером: звідки взято дані або текст помилки. */
sealed interface SyncResult {
    data object FromCache : SyncResult
    data class FromRemote(val count: Int) : SyncResult
    data class Failed(val message: String) : SyncResult
}

/**
 * Репозиторій ГЕС: єдина точка доступу до даних для ViewModel.
 * Об'єднує два джерела — локальну базу Room і віддалений сервер телеметрії — та містить
 * бізнес-логіку: розрахунок потужності, кешування, фільтрацію і сортування.
 *
 * @param cacheTtlMs скільки часу дані телеметрії вважаються свіжими (кеш), мс.
 */
class HydroRepository(
    private val dao: HydroDao,
    private val api: TelemetryApi,
    private val cacheTtlMs: Long = 5 * 60_000L,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    val units: Flow<List<HydroUnitEntity>> = dao.observeUnits()
    val stats: Flow<List<UnitStats>> = dao.observeStats()

    /** Початкові дані: три гідроагрегати та кілька замірів (лише при першому запуску). */
    suspend fun seedIfEmpty() {
        if (dao.unitCount() > 0) return
        dao.insertUnits(listOf(
            HydroUnitEntity(name = "Агрегат №1", capacityMw = 50.0),
            HydroUnitEntity(name = "Агрегат №2", capacityMw = 50.0),
            HydroUnitEntity(name = "Агрегат №3", capacityMw = 60.0),
        ))
        val now = clock()
        listOf(Triple(1L, 103.4, 420.0), Triple(2L, 105.8, 450.0), Triple(3L, 99.6, 380.0))
            .forEachIndexed { i, (unit, level, flow) -> add(unit, level, flow, "ранковий обхід", now - (i + 1) * 600_000L) }
    }

    /** Пошук (SQL) + фільтр за станом і сортування (бізнес-логіка репозиторію). */
    fun measurements(query: String, status: LevelStatus?, sort: SortOrder): Flow<List<MeasurementWithUnit>> =
        combine(dao.search(query.trim()), units) { list, _ ->
            list.filter { status == null || HydroCalculator.status(it.measurement.waterLevel) == status }
                .let { filtered ->
                    when (sort) {
                        SortOrder.NEWEST -> filtered
                        SortOrder.LEVEL_DESC -> filtered.sortedByDescending { it.measurement.waterLevel }
                        SortOrder.POWER_DESC -> filtered.sortedByDescending { it.measurement.powerMw }
                    }
                }
        }

    /** Додає замір; потужність обчислюється тут, а не в UI. */
    suspend fun add(unitId: Long, level: Double, flow: Double, note: String = "", time: Long = clock()) =
        dao.insert(MeasurementEntity(unitId = unitId, timestamp = time, waterLevel = level, flow = flow,
            powerMw = HydroCalculator.power(flow, level), note = note))

    /** Оновлює замір і перераховує потужність. */
    suspend fun update(m: MeasurementEntity, level: Double, flow: Double, note: String) =
        dao.update(m.copy(waterLevel = level, flow = flow, note = note, powerMw = HydroCalculator.power(flow, level)))

    suspend fun delete(m: MeasurementEntity) = dao.delete(m)

    /**
     * Синхронізація агрегата з вибором оптимального джерела:
     * якщо дані свіжіші за cacheTtlMs і force = false — беремо кеш (Room) без мережі;
     * інакше запитуємо сервер і атомарно (транзакцією) замінюємо дані телеметрії.
     * Помилка мережі не стирає кеш — повертається Failed із поясненням.
     */
    suspend fun sync(unitId: Long, force: Boolean = false): SyncResult {
        val unit = dao.getUnit(unitId) ?: return SyncResult.Failed("Агрегат не знайдено")
        val now = clock()
        if (!force && now - unit.lastSync < cacheTtlMs) return SyncResult.FromCache
        return try {
            val remote = api.fetch(unitId, now)
            dao.replaceRemote(unitId, remote, now)
            SyncResult.FromRemote(remote.size)
        } catch (e: Exception) {
            SyncResult.Failed(e.message ?: "Помилка мережі")
        }
    }

    /** Вмикає/вимикає імітацію недоступності сервера. */
    fun setRemoteFailure(fail: Boolean) { api.failNextRequests = fail }
}
