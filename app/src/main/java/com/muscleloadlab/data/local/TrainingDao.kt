package com.muscleloadlab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingDao {
    @Query("SELECT COUNT(*) FROM muscles")
    suspend fun muscleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMuscles(items: List<MuscleEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingMuscles(items: List<MuscleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingExercises(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseMuscleMaps(items: List<ExerciseMuscleMapEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingExerciseMuscleMaps(items: List<ExerciseMuscleMapEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(item: UserProfileEntity)

    @Query("SELECT * FROM user_profiles WHERE id = 'default' LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Update
    suspend fun updateProfile(item: UserProfileEntity)

    @Query("SELECT * FROM exercises ORDER BY category, name")
    fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM muscles ORDER BY region, name")
    fun observeMuscles(): Flow<List<MuscleEntity>>

    @Query("SELECT * FROM exercise_muscle_maps ORDER BY exerciseId, coefficient DESC")
    fun observeExerciseMuscleMaps(): Flow<List<ExerciseMuscleMapEntity>>

    @Query("SELECT * FROM exercise_muscle_maps WHERE exerciseId = :exerciseId ORDER BY coefficient DESC")
    fun observeMapsForExercise(exerciseId: String): Flow<List<ExerciseMuscleMapEntity>>

    @Query("UPDATE exercise_muscle_maps SET coefficient = :coefficient WHERE exerciseId = :exerciseId AND muscleId = :muscleId")
    suspend fun updateMuscleCoefficient(exerciseId: String, muscleId: String, coefficient: Double)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(item: WorkoutSessionEntity)

    @Query("UPDATE workout_sessions SET endedAtEpochMillis = :endedAt, durationSeconds = :durationSeconds WHERE id = :workoutId")
    suspend fun finishWorkout(workoutId: String, endedAt: Long, durationSeconds: Long)

    @Query("SELECT * FROM workout_sessions WHERE endedAtEpochMillis IS NULL ORDER BY startedAtEpochMillis DESC LIMIT 1")
    fun observeActiveWorkout(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE id = :workoutId LIMIT 1")
    suspend fun getWorkoutSession(workoutId: String): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions ORDER BY startedAtEpochMillis DESC")
    fun observeWorkoutSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseEntry(item: ExerciseEntryEntity)

    @Query("SELECT COALESCE(MAX(orderIndex), -1) + 1 FROM exercise_entries WHERE workoutId = :workoutId")
    suspend fun nextExerciseOrder(workoutId: String): Int

    @Query("SELECT * FROM exercise_entries ORDER BY workoutId, orderIndex")
    fun observeExerciseEntries(): Flow<List<ExerciseEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetEntry(item: SetEntryEntity)

    @Query("SELECT * FROM set_entries ORDER BY exerciseEntryId")
    fun observeSetEntries(): Flow<List<SetEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCardioSession(item: CardioSessionEntity)

    @Query("SELECT * FROM cardio_sessions ORDER BY dateEpochMillis DESC")
    fun observeCardioSessions(): Flow<List<CardioSessionEntity>>
}
