package com.muscleloadlab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserProfileEntity::class,
        ExerciseEntity::class,
        MuscleEntity::class,
        ExerciseMuscleMapEntity::class,
        WorkoutSessionEntity::class,
        ExerciseEntryEntity::class,
        SetEntryEntity::class,
        CardioSessionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class MuscleLoadDatabase : RoomDatabase() {
    abstract fun trainingDao(): TrainingDao

    companion object {
        @Volatile
        private var instance: MuscleLoadDatabase? = null

        fun get(context: Context): MuscleLoadDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MuscleLoadDatabase::class.java,
                    "muscle_load_lab.db",
                ).build().also { instance = it }
            }
    }
}
