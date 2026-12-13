package ua.kpi.hydro_practical_8.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** DAO базового рівня: вставка та отримання. Flow повідомляє UI про кожну зміну таблиці. */
@Dao
interface BasicDao {
    @Insert
    suspend fun insert(reading: BasicReadingEntity): Long

    @Query("SELECT * FROM basic_readings ORDER BY created_at DESC, id DESC")
    fun observeAll(): Flow<List<BasicReadingEntity>>
}

/** DAO гідроагрегатів і замірів. */
@Dao
interface HydroDao {
    // ---------- агрегати ----------
    @Insert
    suspend fun insertUnits(units: List<HydroUnitEntity>)

    @Query("SELECT COUNT(*) FROM hydro_units")
    suspend fun unitCount(): Int

    @Query("SELECT * FROM hydro_units ORDER BY id")
    fun observeUnits(): Flow<List<HydroUnitEntity>>

    @Query("SELECT * FROM hydro_units WHERE id = :id")
    suspend fun getUnit(id: Long): HydroUnitEntity?

    @Query("UPDATE hydro_units SET last_sync = :time WHERE id = :id")
    suspend fun setLastSync(id: Long, time: Long)

    /** Агрегати з усіма замірами (два запити, тому @Transaction). */
    @Transaction
    @Query("SELECT * FROM hydro_units ORDER BY id")
    fun observeUnitsWithMeasurements(): Flow<List<UnitWithMeasurements>>

    // ---------- заміри: CRUD ----------
    @Insert
    suspend fun insert(m: MeasurementEntity): Long

    @Insert
    suspend fun insertAll(list: List<MeasurementEntity>)

    @Update
    suspend fun update(m: MeasurementEntity)

    @Delete
    suspend fun delete(m: MeasurementEntity)

    /** Пошук за приміткою або назвою агрегата (JOIN). Порожній запит повертає все. */
    @Query(
        """SELECT m.*, u.name AS unit_name FROM measurements m
           JOIN hydro_units u ON u.id = m.unit_id
           WHERE :query = '' OR m.note LIKE '%' || :query || '%' OR u.name LIKE '%' || :query || '%'
           ORDER BY m.timestamp DESC, m.id DESC"""
    )
    fun search(query: String): Flow<List<MeasurementWithUnit>>

    /** Агрегати по кожному агрегату — обчислювані поля на стороні SQLite. */
    @Query(
        """SELECT u.id AS unit_id, u.name AS unit_name, COUNT(m.id) AS count,
                  IFNULL(AVG(m.water_level), 0) AS avg_level, IFNULL(MAX(m.water_level), 0) AS max_level,
                  IFNULL(AVG(m.power_mw), 0) AS avg_power
           FROM hydro_units u LEFT JOIN measurements m ON m.unit_id = u.id
           GROUP BY u.id ORDER BY u.id"""
    )
    fun observeStats(): Flow<List<UnitStats>>

    @Query("DELETE FROM measurements WHERE unit_id = :unitId AND source = 'remote'")
    suspend fun deleteRemote(unitId: Long)

    /**
     * Атомарна заміна даних телеметрії агрегата: старі «remote»-записи видаляються,
     * нові вставляються, час синхронізації оновлюється. Або все, або нічого.
     */
    @Transaction
    suspend fun replaceRemote(unitId: Long, list: List<MeasurementEntity>, time: Long) {
        deleteRemote(unitId)
        insertAll(list)
        setLastSync(unitId, time)
    }
}
