package ua.kpi.hydro_practical_8.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Базовий рівень: таблиця з одним енергетичним параметром — рівнем води. */
@Entity(tableName = "basic_readings")
data class BasicReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "water_level") val waterLevel: Double,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
)

/** Гідроагрегат ГЕС (таблиця-«довідник»). */
@Entity(tableName = "hydro_units")
data class HydroUnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "capacity_mw") val capacityMw: Double,
    /** Час останньої синхронізації з сервером телеметрії (для кешування), мс. */
    @ColumnInfo(name = "last_sync") val lastSync: Long = 0,
)

/**
 * Замір параметрів гідроагрегата. Зв'язок «один агрегат — багато замірів» задається зовнішнім
 * ключем unit_id; при видаленні агрегата його заміри видаляються каскадно.
 */
@Entity(
    tableName = "measurements",
    foreignKeys = [ForeignKey(
        entity = HydroUnitEntity::class, parentColumns = ["id"], childColumns = ["unit_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("unit_id")] // індекс прискорює вибірку замірів агрегата
)
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "unit_id") val unitId: Long,
    val timestamp: Long,
    @ColumnInfo(name = "water_level") val waterLevel: Double,
    val flow: Double,
    /** Обчислюване при збереженні поле: потужність за P = ρ·g·Q·H·η, МВт. */
    @ColumnInfo(name = "power_mw") val powerMw: Double,
    val note: String = "",
    /** Джерело запису: "local" — введено оператором, "remote" — отримано з телеметрії. */
    val source: String = "local",
)

/** Агрегат разом з усіма його замірами (результат запиту з @Relation). */
data class UnitWithMeasurements(
    @Embedded val unit: HydroUnitEntity,
    @Relation(parentColumn = "id", entityColumn = "unit_id") val measurements: List<MeasurementEntity>,
)

/** Замір разом з назвою агрегата (JOIN двох таблиць). */
data class MeasurementWithUnit(
    @Embedded val measurement: MeasurementEntity,
    @ColumnInfo(name = "unit_name") val unitName: String,
)

/** Агреговані показники агрегата — обчислювані поля SQL (COUNT, AVG, MAX, SUM). */
data class UnitStats(
    @ColumnInfo(name = "unit_id") val unitId: Long,
    @ColumnInfo(name = "unit_name") val unitName: String,
    val count: Int,
    @ColumnInfo(name = "avg_level") val avgLevel: Double,
    @ColumnInfo(name = "max_level") val maxLevel: Double,
    @ColumnInfo(name = "avg_power") val avgPower: Double,
)
