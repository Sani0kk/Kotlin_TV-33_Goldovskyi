package ua.kpi.hydro_practical_7.data

import kotlinx.coroutines.delay
import ua.kpi.hydro_practical_7.domain.StationReport
import kotlin.random.Random

/**
 * Джерело даних (шар data): імітація сервера телеметрії каскаду ГЕС.
 * Запит асинхронний (suspend + затримка), може завершитися помилкою.
 */
class TelemetryRepository(private val random: Random = Random(7)) {
    /** Якщо true — наступний запит завершиться збоєм зв'язку (для демонстрації стану помилки). */
    var simulateFailure: Boolean = false

    private val stations = listOf("Київська ГЕС", "Канівська ГЕС", "Кременчуцька ГЕС", "Середньодніпровська ГЕС")

    /** Отримує звіти всіх станцій або кидає виняток при збої. */
    suspend fun fetchReports(): List<StationReport> {
        delay(1200) // мережева затримка
        if (simulateFailure) throw IllegalStateException("Немає зв'язку з сервером телеметрії")
        return stations.map {
            StationReport(
                name = it,
                waterLevel = random.nextDouble(99.0, 106.0),
                tailwater = 92.0,
                flow = random.nextDouble(600.0, 1600.0),
            )
        }
    }
}
