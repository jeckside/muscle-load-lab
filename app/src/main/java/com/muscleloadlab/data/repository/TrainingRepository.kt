package com.muscleloadlab.data.repository

import com.muscleloadlab.data.local.CardioSessionEntity
import com.muscleloadlab.data.local.CardioType
import com.muscleloadlab.data.local.SeedData
import com.muscleloadlab.data.local.SetEntryEntity
import com.muscleloadlab.data.local.TrainingDao
import com.muscleloadlab.data.local.UserProfileEntity
import com.muscleloadlab.data.local.WorkoutSessionEntity
import com.muscleloadlab.data.local.ExerciseEntryEntity
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class TrainingRepository(private val dao: TrainingDao) {
    @Suppress("UNCHECKED_CAST")
    val trainingData: Flow<TrainingData> = combine(
        dao.observeProfile().map { it as Any? },
        dao.observeExercises().map { it as Any? },
        dao.observeMuscles().map { it as Any? },
        dao.observeExerciseMuscleMaps().map { it as Any? },
        dao.observeWorkoutSessions().map { it as Any? },
        dao.observeExerciseEntries().map { it as Any? },
        dao.observeSetEntries().map { it as Any? },
        dao.observeCardioSessions().map { it as Any? },
    ) { values ->
        TrainingData(
            profile = values[0] as? UserProfileEntity ?: UserProfileEntity(),
            exercises = values[1] as List<com.muscleloadlab.data.local.ExerciseEntity>,
            muscles = values[2] as List<com.muscleloadlab.data.local.MuscleEntity>,
            maps = values[3] as List<com.muscleloadlab.data.local.ExerciseMuscleMapEntity>,
            sessions = values[4] as List<WorkoutSessionEntity>,
            entries = values[5] as List<ExerciseEntryEntity>,
            sets = values[6] as List<SetEntryEntity>,
            cardioSessions = values[7] as List<CardioSessionEntity>,
        )
    }

    suspend fun seedIfNeeded() {
        val isFirstSeed = dao.muscleCount() == 0
        if (isFirstSeed) {
            dao.insertUserProfile(UserProfileEntity())
            dao.insertMuscles(SeedData.muscles)
            dao.insertExercises(SeedData.exercises)
            dao.insertExerciseMuscleMaps(SeedData.maps)
        } else {
            dao.insertMissingMuscles(SeedData.muscles)
            dao.insertMissingExercises(SeedData.exercises)
            dao.insertMissingExerciseMuscleMaps(SeedData.maps)
        }
    }

    suspend fun startWorkout(nowMillis: Long = System.currentTimeMillis()): String {
        val id = UUID.randomUUID().toString()
        dao.insertWorkoutSession(
            WorkoutSessionEntity(
                id = id,
                startedAtEpochMillis = nowMillis,
            ),
        )
        return id
    }

    suspend fun finishWorkout(workoutId: String, nowMillis: Long = System.currentTimeMillis()) {
        val startedAt = dao.getWorkoutSession(workoutId)?.startedAtEpochMillis ?: nowMillis
        val durationSeconds = ((nowMillis - startedAt).coerceAtLeast(0L)) / 1000L
        dao.finishWorkout(workoutId, nowMillis, durationSeconds)
    }

    suspend fun addExerciseToWorkout(workoutId: String, exerciseId: String): String {
        val id = UUID.randomUUID().toString()
        dao.insertExerciseEntry(
            ExerciseEntryEntity(
                id = id,
                workoutId = workoutId,
                exerciseId = exerciseId,
                orderIndex = dao.nextExerciseOrder(workoutId),
            ),
        )
        return id
    }

    suspend fun addSet(
        exerciseEntryId: String,
        weightKg: Double,
        reps: Int,
        rir: Int,
        isWarmup: Boolean,
        rpe: Int? = null,
        restSeconds: Int? = null,
        painScore: Int? = null,
        techniqueScore: Int? = null,
        notes: String = "",
    ) {
        dao.insertSetEntry(
            SetEntryEntity(
                id = UUID.randomUUID().toString(),
                exerciseEntryId = exerciseEntryId,
                weightKg = weightKg.coerceAtLeast(0.0),
                reps = reps.coerceAtLeast(0),
                rir = rir.coerceAtLeast(0),
                rpe = rpe,
                restSeconds = restSeconds,
                isWarmup = isWarmup,
                painScore = painScore,
                techniqueScore = techniqueScore,
                notes = notes,
            ),
        )
    }

    suspend fun addCardioSession(
        type: CardioType,
        distanceMeters: Double,
        durationSeconds: Long,
        steps: Int?,
        avgHeartRate: Int?,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        val pace = if (distanceMeters > 0.0) durationSeconds / (distanceMeters / 1000.0) else null
        dao.insertCardioSession(
            CardioSessionEntity(
                id = UUID.randomUUID().toString(),
                dateEpochMillis = nowMillis,
                type = type,
                distanceMeters = distanceMeters.coerceAtLeast(0.0),
                durationSeconds = durationSeconds.coerceAtLeast(0L),
                avgPaceSecondsPerKm = pace,
                avgHeartRate = avgHeartRate,
                steps = steps,
            ),
        )
    }

    suspend fun updateMuscleCoefficient(exerciseId: String, muscleId: String, coefficient: Double) {
        dao.updateMuscleCoefficient(exerciseId, muscleId, coefficient.coerceIn(0.0, 2.0))
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        dao.updateProfile(profile)
    }
}
