package ua.kpi.hydro_practical_7.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.hydro_practical_7.data.TelemetryRepository
import ua.kpi.hydro_practical_7.domain.HydroCalculator
import ua.kpi.hydro_practical_7.domain.LevelStatus
import ua.kpi.hydro_practical_7.domain.ReservoirState
import ua.kpi.hydro_practical_7.domain.StationReport
import ua.kpi.hydro_practical_7.domain.UiState

/*
 * Шар ViewModel у MVVM: зберігає стан екрана, переживає поворот екрана
 * (на відміну від Activity) і нічого не знає про конкретні composable-функції.
 * View (UI) лише підписується на стан і викликає методи ViewModel.
 */

/**
 * Базовий рівень: ViewModel з двома значеннями через LiveData —
 * рівень води та ім'я оператора, який його вніс.
 */
class BasicLevelViewModel : ViewModel() {
    private val _level = MutableLiveData<Double?>(null)
    val level: LiveData<Double?> = _level            // назовні — лише для читання

    private val _operator = MutableLiveData("")
    val operator: LiveData<String> = _operator

    /** Зберігає замір; повертає false, якщо текст не є числом. */
    fun save(levelText: String, operatorName: String): Boolean {
        val value = levelText.replace(',', '.').toDoubleOrNull() ?: return false
        _level.value = value
        _operator.value = operatorName.trim()
        return true
    }
}

/** Похідні величини середнього рівня. */
data class HydroSummary(val head: Double, val powerMw: Double, val status: LevelStatus)

/**
 * Середній рівень: кілька StateFlow (введений текст) та похідні потоки,
 * які автоматично перераховуються через combine при зміні будь-якого з них.
 */
class HydroCalcViewModel : ViewModel() {
    val levelText = MutableStateFlow("103.5")
    val flowText = MutableStateFlow("1200")

    /** Помилка валідації (null — дані коректні). */
    val error: StateFlow<String?> = combine(levelText, flowText) { l, q ->
        val level = l.toDoubleOrNull(); val flow = q.toDoubleOrNull()
        when {
            level == null -> "Рівень має бути числом"
            level !in 92.5..110.0 -> "Рівень поза діапазоном 92,5–110 м"
            flow == null || flow <= 0 -> "Витрата має бути додатним числом"
            else -> null
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Напір, потужність і стан — лише для коректних даних. */
    val summary: StateFlow<HydroSummary?> = combine(levelText, flowText, error) { l, q, e ->
        if (e != null) null else {
            val head = l.toDouble() - 92.0
            HydroSummary(head, HydroCalculator.power(q.toDouble(), head), HydroCalculator.status(l.toDouble()))
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Кількість переглядів екрана підсумку — стан, спільний для двох екранів. */
    private val _summaryViews = MutableStateFlow(0)
    val summaryViews = _summaryViews.asStateFlow()
    fun onSummaryOpened() = _summaryViews.update { it + 1 }
}

/**
 * Просунутий рівень: асинхронне завантаження телеметрії через корутини.
 * Стан екрана — один StateFlow<UiState<...>>: Loading → Success або Error.
 */
class StationViewModel(private val repository: TelemetryRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<StationReport>>>(UiState.Loading)
    val state: StateFlow<UiState<List<StationReport>>> = _state.asStateFlow()

    /** Сумарна потужність каскаду — похідний потік від state. */
    val totalPower: StateFlow<Double?> = _state.map { s -> (s as? UiState.Success)?.data?.sumOf { it.powerMw } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init { refresh() }

    /** Перезавантаження даних; помилки перехоплюються і перетворюються на UiState.Error. */
    fun refresh() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(repository.fetchReports())
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Невідома помилка")
            }
        }
    }

    /** Вмикає/вимикає імітацію збою зв'язку й одразу оновлює дані. */
    fun toggleFailure() { repository.simulateFailure = !repository.simulateFailure; refresh() }
    val isFailureSimulated: Boolean get() = repository.simulateFailure

    /** Фабрика: передає репозиторій у конструктор ViewModel (проста ручна інжекція залежностей). */
    companion object {
        fun factory(repository: TelemetryRepository = TelemetryRepository()) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = StationViewModel(repository) as T
        }
    }
}

/** Домашнє завдання: керування водосховищем; стан — StateFlow<ReservoirState>. */
class ReservoirViewModel : ViewModel() {
    private val _state = MutableStateFlow(ReservoirState())
    val state = _state.asStateFlow()

    fun openGate() = _state.update { it.copy(openGates = (it.openGates + 1).coerceAtMost(6)) }
    fun closeGate() = _state.update { it.copy(openGates = (it.openGates - 1).coerceAtLeast(0)) }

    /** Моделює 6 годин: ΔH = (приплив − скидання)·t / S, S = 120 км². */
    fun simulate() = _state.update {
        it.copy(level = it.level + (it.inflow - it.outflow) * 6 * 3600 / 120_000_000.0, hour = it.hour + 6)
    }
}
