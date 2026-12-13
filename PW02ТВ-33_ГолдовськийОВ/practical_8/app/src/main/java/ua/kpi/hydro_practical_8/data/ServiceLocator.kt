package ua.kpi.hydro_practical_8.data

import android.content.Context
import ua.kpi.hydro_practical_8.data.local.HydroDatabase
import ua.kpi.hydro_practical_8.data.remote.TelemetryApi

/** Простий локатор залежностей: створює репозиторії один раз на застосунок. */
object ServiceLocator {
    @Volatile private var hydro: HydroRepository? = null
    @Volatile private var hydroDb: HydroDatabase? = null

    fun basicRepository(context: Context) = BasicRepository(HydroDatabase.get(context).basicDao())

    /** Репозиторій створюється заново, лише якщо змінився екземпляр бази. */
    fun hydroRepository(context: Context): HydroRepository = synchronized(this) {
        val db = HydroDatabase.get(context)
        hydro?.takeIf { hydroDb === db } ?: HydroRepository(db.hydroDao(), TelemetryApi()).also { hydro = it; hydroDb = db }
    }
}
