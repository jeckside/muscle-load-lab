package com.muscleloadlab.data.repository

import com.muscleloadlab.data.local.CardioSessionEntity
import com.muscleloadlab.data.local.ExerciseEntity
import com.muscleloadlab.data.local.ExerciseEntryEntity
import com.muscleloadlab.data.local.ExerciseMuscleMapEntity
import com.muscleloadlab.data.local.MuscleEntity
import com.muscleloadlab.data.local.SetEntryEntity
import com.muscleloadlab.data.local.UserProfileEntity
import com.muscleloadlab.data.local.WorkoutSessionEntity

data class TrainingData(
    val profile: UserProfileEntity = UserProfileEntity(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val muscles: List<MuscleEntity> = emptyList(),
    val maps: List<ExerciseMuscleMapEntity> = emptyList(),
    val sessions: List<WorkoutSessionEntity> = emptyList(),
    val entries: List<ExerciseEntryEntity> = emptyList(),
    val sets: List<SetEntryEntity> = emptyList(),
    val cardioSessions: List<CardioSessionEntity> = emptyList(),
) {
    val activeSession: WorkoutSessionEntity?
        get() = sessions.firstOrNull { it.endedAtEpochMillis == null }
}
