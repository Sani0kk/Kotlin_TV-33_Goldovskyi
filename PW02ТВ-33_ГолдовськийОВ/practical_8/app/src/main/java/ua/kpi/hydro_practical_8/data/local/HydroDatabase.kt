package ua.kpi.hydro_practical_8.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Клас бази даних Room: перелік таблиць (entities) і доступ до DAO. */
@Database(
    entities = [BasicReadingEntity::class, HydroUnitEntity::class, MeasurementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HydroDatabase : RoomDatabase() {
    abstract fun basicDao(): BasicDao
    abstract fun hydroDao(): HydroDao

    companion object {
        @Volatile private var instance: HydroDatabase? = null
        @Volatile private var owner: Context? = null // застосунок, для якого створено базу

        /** Єдиний екземпляр бази на застосунок (потокобезпечно). */
        fun get(context: Context): HydroDatabase {
            val app = context.applicationContext
            instance?.takeIf { owner === app }?.let { return it }
            return synchronized(this) {
                instance?.takeIf { owner === app } ?: Room.databaseBuilder(app, HydroDatabase::class.java, "hydro.db")
                    .build().also { instance = it; owner = app }
            }
        }
    }
}
