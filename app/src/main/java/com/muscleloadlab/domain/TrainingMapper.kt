package com.muscleloadlab.domain

import com.muscleloadlab.data.repository.TrainingData

object TrainingMapper {
    fun toAnalysisInput(data: TrainingData): AnalysisInput {
        val exercises = data.exercises.associateBy { it.id }
        val muscles = data.muscles.associateBy { it.id }
        val entries = data.entries.associateBy { it.id }
        val sessions = data.sessions.associateBy { it.id }
        val mapsByExercise = data.maps.groupBy { it.exerciseId }

        val records = data.sets.mapNotNull { set ->
            val entry = entries[set.exerciseEntryId] ?: return@mapNotNull null
            val exercise = exercises[entry.exerciseId] ?: return@mapNotNull null
            val session = sessions[entry.workoutId] ?: return@mapNotNull null
            val contributions = mapsByExercise[exercise.id].orEmpty().mapNotNull { map ->
                val muscle = muscles[map.muscleId] ?: return@mapNotNull null
                ExerciseMuscleContribution(
                    muscleId = muscle.id,
                    muscleName = muscle.name,
                    region = muscle.region,
                    coefficient = map.coefficient,
                    role = map.role,
                    stimulusType = map.stimulusType,
                )
            }
            SetRecord(
                sessionId = session.id,
                exerciseEntryId = entry.id,
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                category = exercise.category,
                movementPattern = exercise.movementPattern,
                sessionStartedAt = session.startedAtEpochMillis,
                weightKg = set.weightKg,
                reps = set.reps,
                rir = set.rir,
                rpe = set.rpe,
                isWarmup = set.isWarmup,
                painScore = set.painScore,
                techniqueScore = set.techniqueScore,
                contributions = contributions,
            )
        }
        return AnalysisInput(records, data.cardioSessions)
    }
}
