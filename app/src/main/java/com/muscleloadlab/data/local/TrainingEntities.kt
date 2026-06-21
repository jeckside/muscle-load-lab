package com.muscleloadlab.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String = "default",
    val bodyWeightKg: Double = 82.0,
    val goal: String = "Сила + гипертрофия верха",
    val trainingStyle: String = "Верх силовой, ноги выносливость/локомоция",
    val preferredUnits: String = "metric",
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: ExerciseCategory,
    val movementPattern: MovementPattern,
    val equipment: String,
    val isUnilateral: Boolean = false,
    val isBodyweight: Boolean = false,
)

@Entity(tableName = "muscles")
data class MuscleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val region: MuscleRegion,
)

@Entity(
    tableName = "exercise_muscle_maps",
    primaryKeys = ["exerciseId", "muscleId"],
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = MuscleEntity::class,
            parentColumns = ["id"],
            childColumns = ["muscleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("exerciseId"), Index("muscleId")],
)
data class ExerciseMuscleMapEntity(
    val exerciseId: String,
    val muscleId: String,
    val coefficient: Double,
    val role: MuscleRole,
    val stimulusType: StimulusType,
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long? = null,
    val durationSeconds: Long? = null,
    val sessionRpe: Int? = null,
    val notes: String = "",
)

@Entity(
    tableName = "exercise_entries",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("workoutId"), Index("exerciseId")],
)
data class ExerciseEntryEntity(
    @PrimaryKey val id: String,
    val workoutId: String,
    val exerciseId: String,
    val orderIndex: Int,
)

@Entity(
    tableName = "set_entries",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntryEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseEntryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("exerciseEntryId")],
)
data class SetEntryEntity(
    @PrimaryKey val id: String,
    val exerciseEntryId: String,
    val weightKg: Double,
    val reps: Int,
    val rir: Int,
    val rpe: Int? = null,
    val restSeconds: Int? = null,
    val tempo: String = "",
    val isWarmup: Boolean = false,
    val painScore: Int? = null,
    val techniqueScore: Int? = null,
    val notes: String = "",
)

@Entity(tableName = "cardio_sessions")
data class CardioSessionEntity(
    @PrimaryKey val id: String,
    val dateEpochMillis: Long,
    val type: CardioType,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val avgPaceSecondsPerKm: Double? = null,
    val avgHeartRate: Int? = null,
    val steps: Int? = null,
    val elevationGainMeters: Double? = null,
    val source: String = "manual",
)
