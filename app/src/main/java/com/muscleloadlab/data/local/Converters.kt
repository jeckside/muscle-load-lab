package com.muscleloadlab.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun toExerciseCategory(value: String): ExerciseCategory = ExerciseCategory.valueOf(value)

    @TypeConverter
    fun fromExerciseCategory(value: ExerciseCategory): String = value.name

    @TypeConverter
    fun toMovementPattern(value: String): MovementPattern = MovementPattern.valueOf(value)

    @TypeConverter
    fun fromMovementPattern(value: MovementPattern): String = value.name

    @TypeConverter
    fun toMuscleRegion(value: String): MuscleRegion = MuscleRegion.valueOf(value)

    @TypeConverter
    fun fromMuscleRegion(value: MuscleRegion): String = value.name

    @TypeConverter
    fun toMuscleRole(value: String): MuscleRole = MuscleRole.valueOf(value)

    @TypeConverter
    fun fromMuscleRole(value: MuscleRole): String = value.name

    @TypeConverter
    fun toStimulusType(value: String): StimulusType = StimulusType.valueOf(value)

    @TypeConverter
    fun fromStimulusType(value: StimulusType): String = value.name

    @TypeConverter
    fun toCardioType(value: String): CardioType = CardioType.valueOf(value)

    @TypeConverter
    fun fromCardioType(value: CardioType): String = value.name
}
