package com.muscleloadlab

import android.app.Application
import com.muscleloadlab.data.local.MuscleLoadDatabase
import com.muscleloadlab.data.repository.SettingsRepository
import com.muscleloadlab.data.repository.TrainingRepository

class MuscleLoadLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        val database = MuscleLoadDatabase.get(this)
        container = AppContainer(
            trainingRepository = TrainingRepository(database.trainingDao()),
            settingsRepository = SettingsRepository(this),
        )
    }
}

data class AppContainer(
    val trainingRepository: TrainingRepository,
    val settingsRepository: SettingsRepository,
)
