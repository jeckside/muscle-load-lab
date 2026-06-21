package com.muscleloadlab.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.muscleloadlab.data.local.CardioType
import com.muscleloadlab.data.local.UserProfileEntity
import com.muscleloadlab.data.repository.AppSettings
import com.muscleloadlab.data.repository.SettingsRepository
import com.muscleloadlab.data.repository.TrainingData
import com.muscleloadlab.data.repository.TrainingRepository
import com.muscleloadlab.domain.AnalysisInput
import com.muscleloadlab.domain.LoadCalculator
import com.muscleloadlab.domain.TrainingMapper
import com.muscleloadlab.domain.WeeklyDashboard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val data: TrainingData = TrainingData(),
    val settings: AppSettings = AppSettings(),
    val dashboard: WeeklyDashboard = LoadCalculator.analyze(AnalysisInput(emptyList(), emptyList())),
    val selectedExerciseId: String? = null,
)

class MainViewModel(
    private val trainingRepository: TrainingRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val selectedExerciseId = MutableStateFlow<String?>(null)

    val uiState = combine(
        trainingRepository.trainingData,
        settingsRepository.settings,
        selectedExerciseId,
    ) { data, settings, selected ->
        val dashboard = LoadCalculator.analyze(TrainingMapper.toAnalysisInput(data))
        MainUiState(
            data = data,
            settings = settings,
            dashboard = dashboard,
            selectedExerciseId = selected ?: data.exercises.firstOrNull()?.id,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    init {
        viewModelScope.launch {
            trainingRepository.seedIfNeeded()
        }
    }

    fun selectExercise(exerciseId: String) {
        selectedExerciseId.value = exerciseId
    }

    fun startWorkout() {
        viewModelScope.launch {
            trainingRepository.startWorkout()
        }
    }

    fun finishWorkout(workoutId: String) {
        viewModelScope.launch {
            trainingRepository.finishWorkout(workoutId)
        }
    }

    fun addExercise(workoutId: String, exerciseId: String) {
        viewModelScope.launch {
            trainingRepository.addExerciseToWorkout(workoutId, exerciseId)
        }
    }

    fun addSet(
        exerciseEntryId: String,
        weightKg: Double,
        reps: Int,
        rir: Int,
        isWarmup: Boolean,
        painScore: Int? = null,
    ) {
        viewModelScope.launch {
            trainingRepository.addSet(
                exerciseEntryId = exerciseEntryId,
                weightKg = weightKg,
                reps = reps,
                rir = rir,
                isWarmup = isWarmup,
                painScore = painScore,
            )
        }
    }

    fun addDefaultTreadmillSession() {
        viewModelScope.launch {
            trainingRepository.addCardioSession(
                type = CardioType.WALK,
                distanceMeters = 250.0,
                durationSeconds = 150L,
                steps = null,
                avgHeartRate = null,
            )
            trainingRepository.addCardioSession(
                type = CardioType.RUN,
                distanceMeters = 1_000.0,
                durationSeconds = 400L,
                steps = null,
                avgHeartRate = null,
            )
        }
    }

    fun addCardio(
        type: CardioType,
        distanceKm: Double,
        durationMinutes: Double,
        steps: Int?,
        avgHeartRate: Int?,
    ) {
        viewModelScope.launch {
            trainingRepository.addCardioSession(
                type = type,
                distanceMeters = distanceKm * 1000.0,
                durationSeconds = (durationMinutes * 60.0).toLong(),
                steps = steps,
                avgHeartRate = avgHeartRate,
            )
        }
    }

    fun updateCoefficient(exerciseId: String, muscleId: String, coefficient: Double) {
        viewModelScope.launch {
            trainingRepository.updateMuscleCoefficient(exerciseId, muscleId, coefficient)
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            trainingRepository.updateProfile(profile)
            settingsRepository.setPreferredUnits(profile.preferredUnits)
        }
    }

    fun setCompactWorkoutInput(value: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCompactWorkoutInput(value)
        }
    }
}

class MainViewModelFactory(
    private val trainingRepository: TrainingRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(trainingRepository, settingsRepository) as T
        }
        error("Unknown ViewModel class: ${modelClass.name}")
    }
}
