package ua.kpi.hydro_practical_8.data.remote

import kotlinx.coroutines.delay
import ua.kpi.hydro_practical_8.data.local.MeasurementEntity
import ua.kpi.hydro_practical_8.domain.HydroCalculator

/**
 * Віддалене джерело даних — імітація сервера телеметрії ГЕС.
 * Відповідь приходить із затримкою; можна увімкнути збій для перевірки обробки помилок.
 */
class TelemetryApi {
    var failNextRequests: Boolean = false
    var requestCount: Int = 0
        private set

    /** Останні 3 заміри агрегата з «датчиків». */
    suspend fun fetch(unitId: Long, now: Long): List<MeasurementEntity> {
        requestCount++
        delay(1000)
        if (failNextRequests) throw java.io.IOException("Сервер телеметрії недоступний")
        return (0 until 3).map { i ->
            val level = 102.0 + unitId * 0.7 + i * 0.4
            val flow = 380.0 + unitId * 40 + i * 15
            MeasurementEntity(
                unitId = unitId, timestamp = now - i * 3_600_000L, waterLevel = level, flow = flow,
                powerMw = HydroCalculator.power(flow, level), note = "телеметрія", source = "remote"
            )
        }
    }
}
