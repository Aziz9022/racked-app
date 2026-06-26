package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.WorkoutDayNote
import com.example.data.database.WorkoutSetStatus
import com.example.data.database.WorkoutWeight
import com.example.data.model.WorkoutDay
import com.example.data.model.WorkoutSchedule
import com.example.data.repository.WorkoutRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = WorkoutRepository(database.workoutDao())

    // --- State ---
    private val _currentDate = MutableStateFlow(Calendar.getInstance())
    val currentDate: StateFlow<Calendar> = _currentDate.asStateFlow()

    // Format for storage key: "yyyy-MM-dd"
    val dateKey: StateFlow<String> = _currentDate.map { calendar ->
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.format(calendar.time)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, getFormattedDate(Calendar.getInstance()))

    // Current scheduled day
    val currentWorkoutDay: StateFlow<WorkoutDay> = _currentDate.map { calendar ->
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        // Calendar.SUNDAY is 1, MONDAY is 2, etc. Schedule has Sunday as 0, Monday as 1, etc.
        val mappedDay = when (dayOfWeek) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 0
        }
        WorkoutSchedule.DAYS[mappedDay] ?: WorkoutSchedule.DAYS[0]!!
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        WorkoutSchedule.DAYS[0]!!
    )

    // Reactive list of set statuses for the currently selected date
    val currentSetStatuses: StateFlow<List<WorkoutSetStatus>> = dateKey.flatMapLatest { key ->
        repository.getSetStatusesForDate(key)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Map of weight configs for all exercises
    val weights: StateFlow<Map<String, Double>> = repository.allWeights.map { list ->
        list.associate { it.exerciseId to it.weight }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Day note
    val currentDayNote: StateFlow<WorkoutDayNote?> = dateKey.flatMapLatest { key ->
        repository.getDayNoteForDate(key)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All historic completions for statistics and progress tracking
    val allHistory: StateFlow<List<WorkoutSetStatus>> = repository.allSetStatuses.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Streak / Completion aggregations for "track progress"
    val completedSetsByDate: StateFlow<Map<String, Int>> = allHistory.map { history ->
        history.filter { it.isDone }.groupBy { it.date }.mapValues { entry -> entry.value.size }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // --- Rest Timer State ---
    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _timerMaxSeconds = MutableStateFlow(0)
    val timerMaxSeconds: StateFlow<Int> = _timerMaxSeconds.asStateFlow()

    private val _timerExerciseName = MutableStateFlow("")
    val timerExerciseName: StateFlow<String> = _timerExerciseName.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private var timerJob: Job? = null

    // --- Methods ---

    fun previousDay() {
        val cal = _currentDate.value.clone() as Calendar
        cal.add(Calendar.DAY_OF_YEAR, -1)
        _currentDate.value = cal
    }

    fun nextDay() {
        val cal = _currentDate.value.clone() as Calendar
        cal.add(Calendar.DAY_OF_YEAR, 1)
        _currentDate.value = cal
    }

    fun goToToday() {
        _currentDate.value = Calendar.getInstance()
    }

    fun selectDate(year: Int, month: Int, dayOfMonth: Int) {
        val cal = Calendar.getInstance()
        cal.set(year, month, dayOfMonth)
        _currentDate.value = cal
    }

    // Toggle a set completion state
    fun toggleSetStatus(itemId: String, setIndex: Int, isCurrentlyDone: Boolean) {
        viewModelScope.launch {
            repository.saveSetStatus(dateKey.value, itemId, setIndex, !isCurrentlyDone)
            triggerHapticFeedback(15)
        }
    }

    // Weight Increment / Decrement
    fun incrementWeight(exerciseId: String, currentWeight: Double) {
        viewModelScope.launch {
            repository.saveWeight(exerciseId, currentWeight + 2.5)
            triggerHapticFeedback(5)
        }
    }

    fun decrementWeight(exerciseId: String, currentWeight: Double) {
        viewModelScope.launch {
            val newWeight = (currentWeight - 2.5).coerceAtLeast(0.0)
            repository.saveWeight(exerciseId, newWeight)
            triggerHapticFeedback(5)
        }
    }

    // Day note updates
    fun saveDayNote(noteText: String) {
        viewModelScope.launch {
            repository.saveDayNote(dateKey.value, noteText)
        }
    }

    // --- Rest Timer Methods ---

    fun startRestTimer(seconds: Int, exerciseName: String) {
        timerJob?.cancel()
        _timerMaxSeconds.value = seconds
        _timerSeconds.value = seconds
        _timerExerciseName.value = exerciseName
        _isTimerRunning.value = true

        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0) {
                delay(1000)
                _timerSeconds.value -= 1
            }
            onTimerFinished()
        }
    }

    fun stopRestTimer() {
        timerJob?.cancel()
        _isTimerRunning.value = false
        _timerSeconds.value = 0
    }

    fun addTimerTime() {
        _timerSeconds.value += 15
        _timerMaxSeconds.value = maxOf(_timerMaxSeconds.value, _timerSeconds.value)
    }

    fun subtractTimerTime() {
        _timerSeconds.value = (_timerSeconds.value - 15).coerceAtLeast(0)
        if (_timerSeconds.value == 0) {
            onTimerFinished()
        }
    }

    private fun onTimerFinished() {
        _isTimerRunning.value = false
        triggerFinishedVibration()
    }

    // --- Helpers ---

    private fun getFormattedDate(calendar: Calendar): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(calendar.time)
    }

    private fun triggerHapticFeedback(durationMs: Long) {
        try {
            val vibrator = getVibrator()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (e: Exception) {
            // Safe fallback if vibrator is unavailable
        }
    }

    private fun triggerFinishedVibration() {
        try {
            val vibrator = getVibrator()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Vibrate with pattern [wait 0ms, vibrate 200ms, wait 100ms, vibrate 200ms, wait 100ms, vibrate 200ms]
                vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 200, 100, 200, 100, 200), -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 200, 100, 200, 100, 200), -1)
            }
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    private fun getVibrator(): Vibrator? {
        val context = getApplication<Application>().applicationContext
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
