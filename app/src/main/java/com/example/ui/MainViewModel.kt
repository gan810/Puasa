package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalendarDayInfo
import com.example.data.DefaultData
import com.example.data.HijriCalendar
import com.example.data.IslamicEventType
import com.example.data.UpcomingIslamicEvent
import com.example.data.ai.FoodAiRepository
import com.example.data.ai.SampleFoodAiRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.SehatSunnahDatabase
import com.example.data.model.AppPreferences
import com.example.data.model.ExerciseItem
import com.example.data.model.FoodAnalysisResult
import com.example.data.model.FoodItem
import com.example.data.model.MealLogEntry
import com.example.data.model.MealSlot
import com.example.data.model.ScanHistoryItem
import com.example.data.repository.SehatSunnahRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab(val label: String) {
    BERANDA("Beranda"),
    MAKANAN("Makanan"),
    SCAN("Scan"),
    OLAHRAGA("Olahraga"),
    JADWAL("Jadwal")
}

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data class PhotoSelected(val uriString: String) : ScanUiState
    data class Analyzing(val uriString: String) : ScanUiState
    data class ResultReady(val uriString: String, val result: FoodAnalysisResult) : ScanUiState
    data class Error(val uriString: String?, val message: String) : ScanUiState
}

data class CountdownInfo(
    val label: String,
    val timerText: String
)

data class MainUiState(
    val currentDateKey: String = DefaultData.todayKey(),
    val todayDayName: String = DefaultData.todayDayName(),
    val formattedDate: String = DefaultData.todayFormattedDate(),
    val preferences: AppPreferences = AppPreferences(),
    val isFastingMode: Boolean = DefaultData.isAutoFastingToday(),
    val isSimulatedMode: Boolean = false,
    val activeSlots: List<MealSlot> = if (DefaultData.isAutoFastingToday()) DefaultData.FASTING_SLOTS else DefaultData.NORMAL_SLOTS,
    val allFoods: List<FoodItem> = DefaultData.DEFAULT_FOODS,
    val todayLogs: List<MealLogEntry> = emptyList(),
    val waterCount: Int = 0,
    val recommendedExercises: List<ExerciseItem> = emptyList(),
    val customExercises: List<ExerciseItem> = emptyList(),
    val scanHistory: List<ScanHistoryItem> = emptyList(),
    val weeklyChecks: Map<String, Boolean> = emptyMap(),
    val totalCaloriesIn: Int = 0,
    val totalCaloriesBurned: Int = 0,
    val netCalories: Int = 0,
    val remainingCalories: Int = 1800,
    val progressPercent: Int = 0,
    val countdown: CountdownInfo = CountdownInfo("Menuju Berbuka (18:00)", "00:00:00"),
    val todayIslamicInfo: CalendarDayInfo = HijriCalendar.getTodayInfo(),
    val upcomingIslamicEvents: List<UpcomingIslamicEvent> = HijriCalendar.upcomingMajorEvents()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SehatSunnahRepository
    private val foodAiRepository: FoodAiRepository = SampleFoodAiRepository()

    private val _selectedTab = MutableStateFlow(AppTab.BERANDA)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeCategory = MutableStateFlow("Semua")
    val activeCategory: StateFlow<String> = _activeCategory.asStateFlow()

    private val _selectedFoodSlotKey = MutableStateFlow<String?>(null)
    val selectedFoodSlotKey: StateFlow<String?> = _selectedFoodSlotKey.asStateFlow()

    private val _selectedScanSlotKey = MutableStateFlow<String?>(null)
    val selectedScanSlotKey: StateFlow<String?> = _selectedScanSlotKey.asStateFlow()

    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<Pair<String, Boolean>>() // message to isWarning
    val toastEvents: SharedFlow<Pair<String, Boolean>> = _toastEvents.asSharedFlow()

    private val _tickMillis = MutableStateFlow(System.currentTimeMillis())

    private val dateKey = DefaultData.todayKey()
    private val upcomingEventsCache: List<UpcomingIslamicEvent> = HijriCalendar.upcomingMajorEvents()

    init {
        val db = SehatSunnahDatabase.getInstance(application)
        val prefs = PreferencesManager(application)
        repository = SehatSunnahRepository(db.dao(), prefs)

        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _tickMillis.value = System.currentTimeMillis()
            }
        }
    }

    private data class CoreSnapshot(
        val prefs: AppPreferences,
        val foods: List<FoodItem>,
        val logs: List<MealLogEntry>,
        val water: Int
    )

    private data class ActivitySnapshot(
        val exChecks: Map<String, Boolean>,
        val customEx: List<ExerciseItem>,
        val scans: List<ScanHistoryItem>,
        val weekly: Map<String, Boolean>
    )

    private val coreFlow = combine(
        repository.preferences,
        repository.allFoods,
        repository.observeMealLogs(dateKey),
        repository.observeWaterCount(dateKey)
    ) { prefs, foods, logs, water ->
        CoreSnapshot(prefs, foods, logs, water)
    }

    private val activityFlow = combine(
        repository.observeExerciseChecks(dateKey),
        repository.observeCustomExercises(dateKey),
        repository.scanHistory,
        repository.weeklyChecks
    ) { exChecks, customEx, scans, weekly ->
        ActivitySnapshot(exChecks, customEx, scans, weekly)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreFlow,
        activityFlow,
        _tickMillis
    ) { core, activity, nowMillis ->
        val dayName = DefaultData.todayDayName()
        val todayIslamic = HijriCalendar.getTodayInfo()
        val isRamadhanToday = todayIslamic.hijriDate.month == 9
        val isForbiddenToday = todayIslamic.events.any { it.type == IslamicEventType.HARAM }
        val autoFasting = (isRamadhanToday || DefaultData.isAutoFastingToday()) && !isForbiddenToday
        val isFasting = core.prefs.manualModeOverride ?: autoFasting
        val isSim = core.prefs.manualModeOverride != null
        val slots = if (isFasting) DefaultData.FASTING_SLOTS else DefaultData.NORMAL_SLOTS

        val baseRecommended = if (isFasting) {
            DefaultData.FASTING_EXERCISES
        } else {
            DefaultData.NORMAL_EXERCISES[dayName] ?: DefaultData.NORMAL_EXERCISES["Senin"].orEmpty()
        }
        val recommended = baseRecommended.map { ex ->
            ex.copy(isCompleted = activity.exChecks[ex.id] == true)
        }

        val totalIn = core.logs.sumOf { it.calories }
        val burnedRec = recommended.filter { it.isCompleted }.sumOf { it.calories }
        val burnedCustom = activity.customEx.filter { it.isCompleted }.sumOf { it.calories }
        val totalBurned = burnedRec + burnedCustom
        val net = (totalIn - totalBurned).coerceAtLeast(0)
        val target = core.prefs.targetCalories.coerceAtLeast(1)
        val remaining = target - net
        val pct = ((net.toDouble() / target.toDouble()) * 100.0).toInt().coerceIn(0, 100)

        MainUiState(
            currentDateKey = dateKey,
            todayDayName = dayName,
            formattedDate = "${DefaultData.todayFormattedDate()} • ${todayIslamic.hijriDate.formatLong()}",
            preferences = core.prefs,
            isFastingMode = isFasting,
            isSimulatedMode = isSim,
            activeSlots = slots,
            allFoods = core.foods,
            todayLogs = core.logs,
            waterCount = core.water,
            recommendedExercises = recommended,
            customExercises = activity.customEx,
            scanHistory = activity.scans,
            weeklyChecks = activity.weekly,
            totalCaloriesIn = totalIn,
            totalCaloriesBurned = totalBurned,
            netCalories = net,
            remainingCalories = remaining,
            progressPercent = pct,
            countdown = computeCountdown(isFasting, core.prefs.sahurTime, core.prefs.bukaTime, nowMillis),
            todayIslamicInfo = todayIslamic,
            upcomingIslamicEvents = upcomingEventsCache
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private fun parseTimeMinutes(timeText: String, fallbackHour: Int, fallbackMin: Int): Pair<Int, Int> {
        val parts = timeText.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: fallbackHour
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: fallbackMin
        return h to m
    }

    private fun computeCountdown(
        isFasting: Boolean,
        sahurTime: String,
        bukaTime: String,
        nowMillis: Long
    ): CountdownInfo {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val (sahurH, sahurM) = parseTimeMinutes(sahurTime, 4, 0)
        val (bukaH, bukaM) = parseTimeMinutes(bukaTime, 18, 0)

        if (isFasting) {
            val sahurToday = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, sahurH)
                set(Calendar.MINUTE, sahurM)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val bukaToday = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, bukaH)
                set(Calendar.MINUTE, bukaM)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val (label, targetMillis) = when {
                now.before(sahurToday) -> "Menuju Sahur ($sahurTime)" to sahurToday.timeInMillis
                now.before(bukaToday) -> "Menuju Berbuka ($bukaTime)" to bukaToday.timeInMillis
                else -> {
                    sahurToday.add(Calendar.DAY_OF_YEAR, 1)
                    "Menuju Sahur Besok ($sahurTime)" to sahurToday.timeInMillis
                }
            }
            val diffSec = ((targetMillis - nowMillis) / 1000L).coerceAtLeast(0L)
            val hrs = diffSec / 3600L
            val mins = (diffSec % 3600L) / 60L
            val secs = diffSec % 60L
            return CountdownInfo(label, "%02d:%02d:%02d".format(hrs, mins, secs))
        } else {
            // Find next Monday or Thursday sahur
            val target = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, sahurH)
                set(Calendar.MINUTE, sahurM)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            var daysAdded = 0
            while (daysAdded < 8) {
                val dow = target.get(Calendar.DAY_OF_WEEK)
                val isFastingDay = dow == Calendar.MONDAY || dow == Calendar.THURSDAY
                if (isFastingDay && target.after(now)) {
                    break
                }
                target.add(Calendar.DAY_OF_YEAR, 1)
                daysAdded++
            }
            val nextDayName = DefaultData.DAYS_INDO[target.get(Calendar.DAY_OF_WEEK) - 1]
            val diffSec = ((target.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
            val days = diffSec / 86400L
            val hrs = (diffSec % 86400L) / 3600L
            val mins = (diffSec % 3600L) / 60L
            val secs = diffSec % 60L
            val text = if (days > 0) {
                "${days}h %02d:%02d:%02d".format(hrs, mins, secs)
            } else {
                "%02d:%02d:%02d".format(hrs, mins, secs)
            }
            return CountdownInfo("Puasa $nextDayName ($sahurTime)", text)
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveCategory(category: String) {
        _activeCategory.value = category
    }

    fun setSelectedFoodSlot(slotKey: String) {
        _selectedFoodSlotKey.value = slotKey
    }

    fun setSelectedScanSlot(slotKey: String) {
        _selectedScanSlotKey.value = slotKey
    }

    private fun emitToast(message: String, isWarning: Boolean = false) {
        viewModelScope.launch {
            _toastEvents.emit(message to isWarning)
        }
    }

    fun toggleDayMode() {
        val nextFasting = !uiState.value.isFastingMode
        viewModelScope.launch {
            repository.setManualModeOverride(nextFasting)
            _selectedFoodSlotKey.value = null
            _selectedScanSlotKey.value = null
            emitToast(
                if (nextFasting) "Beralih ke Mode Puasa Senin-Kamis" else "Beralih ke Mode Hari Biasa",
                isWarning = nextFasting
            )
        }
    }

    fun logFood(food: FoodItem, slotKey: String? = null) {
        val targetSlot = slotKey
            ?: _selectedFoodSlotKey.value?.takeIf { key -> uiState.value.activeSlots.any { it.key == key } }
            ?: uiState.value.activeSlots.first().key
        val slotLabel = uiState.value.activeSlots.find { it.key == targetSlot }?.label ?: targetSlot
        viewModelScope.launch {
            repository.logFood(dateKey, food, targetSlot)
            emitToast("${food.name} ditambahkan ke $slotLabel!")
        }
    }

    fun deleteMealLog(entry: MealLogEntry) {
        viewModelScope.launch {
            repository.deleteMealLog(entry.id)
            emitToast("${entry.name} dihapus dari catatan", isWarning = true)
        }
    }

    fun setWaterCount(count: Int) {
        viewModelScope.launch {
            repository.setWaterCount(dateKey, count)
        }
    }

    fun resetWater() {
        viewModelScope.launch {
            repository.setWaterCount(dateKey, 0)
            emitToast("Hitungan air putih direset", isWarning = true)
        }
    }

    fun addCustomFood(
        name: String,
        portion: String,
        calories: Int,
        category: String,
        protein: Double,
        carbs: Double,
        fat: Double
    ) {
        if (name.isBlank() || portion.isBlank() || calories <= 0) return
        viewModelScope.launch {
            repository.addCustomFood(name, portion, calories, category, protein, carbs, fat)
            emitToast("\"$name\" ditambahkan ke daftar makanan!")
        }
    }

    fun toggleRecommendedExercise(exercise: ExerciseItem) {
        val next = !exercise.isCompleted
        viewModelScope.launch {
            repository.setExerciseCheck(dateKey, exercise.id, next)
            if (next) emitToast("Mantap! ${exercise.name} selesai (+${exercise.calories} kkal).")
        }
    }

    fun toggleCustomExercise(exercise: ExerciseItem) {
        val next = !exercise.isCompleted
        viewModelScope.launch {
            repository.toggleCustomExercise(exercise.id, next)
        }
    }

    fun deleteCustomExercise(exercise: ExerciseItem) {
        viewModelScope.launch {
            repository.deleteCustomExercise(exercise.id)
            emitToast("Olahraga kustom dihapus", isWarning = true)
        }
    }

    fun addCustomExercise(name: String, duration: Int, calories: Int, time: String) {
        if (name.isBlank() || duration <= 0 || calories <= 0) return
        viewModelScope.launch {
            repository.addCustomExercise(dateKey, name, duration, calories, time)
            emitToast("\"$name\" (-$calories kkal) dicatat!")
        }
    }

    fun toggleWeeklyCheck(dayName: String) {
        val current = uiState.value.weeklyChecks[dayName] == true
        viewModelScope.launch {
            repository.toggleWeeklyCheck(dayName, !current)
        }
    }

    fun saveCalorieTarget(calories: Int) {
        if (calories !in 800..6000) {
            emitToast("Masukkan target kalori antara 800 – 6000 kkal", isWarning = true)
            return
        }
        viewModelScope.launch {
            repository.setTargetCalories(calories)
            emitToast("Target kalori disimpan: $calories kkal")
        }
    }

    fun saveScheduleTimes(sahur: String, buka: String) {
        if (sahur.isBlank() || buka.isBlank()) return
        viewModelScope.launch {
            repository.setScheduleTimes(sahur, buka)
            emitToast("Jadwal sahur & berbuka diperbarui!")
        }
    }

    fun clearTodayLogs() {
        viewModelScope.launch {
            repository.clearTodayLogs(dateKey)
            emitToast("Catatan hari ini berhasil dikosongkan", isWarning = true)
        }
    }

    // Scan Actions
    fun onPhotoSelected(uriString: String) {
        _scanUiState.value = ScanUiState.PhotoSelected(uriString)
    }

    fun resetScan() {
        _scanUiState.value = ScanUiState.Idle
    }

    fun analyzeSelectedPhoto() {
        val currentUri = when (val state = _scanUiState.value) {
            is ScanUiState.PhotoSelected -> state.uriString
            is ScanUiState.ResultReady -> state.uriString
            is ScanUiState.Error -> state.uriString
            else -> null
        } ?: return

        viewModelScope.launch {
            _scanUiState.value = ScanUiState.Analyzing(currentUri)
            try {
                val result = foodAiRepository.analyzeFoodImage(currentUri, uiState.value.isFastingMode)
                repository.saveScanHistory(result)
                _scanUiState.value = ScanUiState.ResultReady(currentUri, result)
            } catch (e: Exception) {
                _scanUiState.value = ScanUiState.Error(
                    currentUri,
                    "Gagal menganalisis foto: ${e.localizedMessage ?: "Coba lagi."}"
                )
            }
        }
    }

    fun addScannedResultToLog(result: FoodAnalysisResult) {
        val targetSlot = _selectedScanSlotKey.value
            ?.takeIf { key -> uiState.value.activeSlots.any { it.key == key } }
            ?: uiState.value.activeSlots.first().key
        val slotLabel = uiState.value.activeSlots.find { it.key == targetSlot }?.label ?: targetSlot
        val tempFood = FoodItem(
            id = "scan_${System.currentTimeMillis()}",
            name = result.name,
            portion = result.portion,
            calories = result.calories,
            protein = result.protein,
            carbs = result.carbs,
            fat = result.fat,
            category = "Scan Makanan"
        )
        viewModelScope.launch {
            repository.logFood(dateKey, tempFood, targetSlot)
            emitToast("${result.name} ditambahkan ke $slotLabel!")
        }
    }

    fun addScanHistoryItemToLog(item: ScanHistoryItem) {
        val targetSlot = _selectedScanSlotKey.value
            ?.takeIf { key -> uiState.value.activeSlots.any { it.key == key } }
            ?: uiState.value.activeSlots.first().key
        val slotLabel = uiState.value.activeSlots.find { it.key == targetSlot }?.label ?: targetSlot
        val tempFood = FoodItem(
            id = "scanhist_${item.id}",
            name = item.name,
            portion = item.portion,
            calories = item.calories,
            protein = item.protein,
            carbs = item.carbs,
            fat = item.fat,
            category = "Scan Makanan"
        )
        viewModelScope.launch {
            repository.logFood(dateKey, tempFood, targetSlot)
            emitToast("${item.name} ditambahkan ke $slotLabel!")
        }
    }

    fun clearScanHistory() {
        viewModelScope.launch {
            repository.clearScanHistory()
            emitToast("Riwayat scan dihapus", isWarning = true)
        }
    }
}
