package ua.kpi.hydro_practical_8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.kpi.hydro_practical_8.data.BasicRepository
import ua.kpi.hydro_practical_8.data.HydroRepository
import ua.kpi.hydro_practical_8.data.ServiceLocator
import ua.kpi.hydro_practical_8.data.SyncResult
import ua.kpi.hydro_practical_8.data.local.MeasurementEntity
import ua.kpi.hydro_practical_8.domain.LevelStatus
import ua.kpi.hydro_practical_8.domain.MeasurementValidator
import ua.kpi.hydro_practical_8.domain.SortOrder

/** Базовий рівень: ViewModel → Repository → Room. Список — StateFlow, оновлюється сам. */
class BasicRoomViewModel(private val repo: BasicRepository) : ViewModel() {
    val readings = repo.readings.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Повертає текст помилки або null, якщо замір збережено. */
    fun add(text: String): String? {
        val level = text.replace(',', '.').toDoubleOrNull() ?: return "Введіть число"
        viewModelScope.launch { repo.add(level) } // запис у базу — у корутині, не блокує UI
        return null
    }

    companion object {
        val Factory = viewModelFactory { initializer { BasicRoomViewModel(ServiceLocator.basicRepository(this[APPLICATION_KEY]!!)) } }
    }
}

/** Стан синхронізації для UI. */
sealed interface SyncState {
    data object Idle : SyncState
    data object Loading : SyncState
    data class Done(val message: String) : SyncState
    data class Error(val message: String) : SyncState
}

/**
 * ViewModel середнього, просунутого рівнів і домашнього завдання.
 * Параметри відбору (пошук, фільтр, сортування) — StateFlow; при їх зміні flatMapLatest
 * перепідписується на новий запит до репозиторію, тому список оновлюється «реактивно».
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HydroViewModel(private val repo: HydroRepository) : ViewModel() {
    val query = MutableStateFlow("")
    val statusFilter = MutableStateFlow<LevelStatus?>(null)
    val sort = MutableStateFlow(SortOrder.NEWEST)

    val units = repo.units.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val stats = repo.stats.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val measurements = combine(query, statusFilter, sort) { q, f, s -> Triple(q, f, s) }
        .flatMapLatest { (q, f, s) -> repo.measurements(q, f, s) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _sync = MutableStateFlow<SyncState>(SyncState.Idle)
    val sync: StateFlow<SyncState> = _sync.asStateFlow()

    private val _remoteDown = MutableStateFlow(false)
    val remoteDown = _remoteDown.asStateFlow()

    init { viewModelScope.launch { repo.seedIfEmpty() } }

    /** Додає замір після валідації; повертає помилки полів (порожня мапа — успіх). */
    fun add(unitId: Long, level: String, flow: String, note: String): Map<String, String> {
        val errors = MeasurementValidator.validate(level, flow)
        if (errors.isEmpty()) viewModelScope.launch { repo.add(unitId, level.num(), flow.num(), note.trim()) }
        return errors
    }

    /** Оновлює існуючий замір після валідації. */
    fun update(m: MeasurementEntity, level: String, flow: String, note: String): Map<String, String> {
        val errors = MeasurementValidator.validate(level, flow)
        if (errors.isEmpty()) viewModelScope.launch { repo.update(m, level.num(), flow.num(), note.trim()) }
        return errors
    }

    fun delete(m: MeasurementEntity) = viewModelScope.launch { repo.delete(m) }

    /** Синхронізує всі агрегати; force = true ігнорує кеш. */
    fun syncAll(force: Boolean) = viewModelScope.launch {
        _sync.value = SyncState.Loading
        val results = units.value.map { repo.sync(it.id, force) }
        val failed = results.filterIsInstance<SyncResult.Failed>()
        _sync.value = when {
            failed.isNotEmpty() -> SyncState.Error("${failed.first().message}. Показано дані з кешу")
            results.all { it is SyncResult.FromCache } -> SyncState.Done("Дані свіжі — взято з кешу (Room)")
            else -> SyncState.Done("Отримано ${results.sumOf { (it as? SyncResult.FromRemote)?.count ?: 0 }} записів із сервера")
        }
    }

    fun toggleRemoteFailure() { _remoteDown.value = !_remoteDown.value; repo.setRemoteFailure(_remoteDown.value) }

    private fun String.num() = replace(',', '.').toDouble()

    companion object {
        val Factory = viewModelFactory { initializer { HydroViewModel(ServiceLocator.hydroRepository(this[APPLICATION_KEY]!!)) } }
    }
}
