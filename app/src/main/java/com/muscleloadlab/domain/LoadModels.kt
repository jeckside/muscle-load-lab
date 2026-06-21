package com.muscleloadlab.domain

import com.muscleloadlab.data.local.CardioSessionEntity
import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.MuscleRegion
import com.muscleloadlab.data.local.MuscleRole
import com.muscleloadlab.data.local.StimulusType

data class ExerciseMuscleContribution(
    val muscleId: String,
    val muscleName: String,
    val region: MuscleRegion,
    val coefficient: Double,
    val role: MuscleRole,
    val stimulusType: StimulusType,
)

data class SetRecord(
    val sessionId: String,
    val exerciseEntryId: String,
    val exerciseId: String,
    val exerciseName: String,
    val category: ExerciseCategory,
    val movementPattern: MovementPattern,
    val sessionStartedAt: Long,
    val weightKg: Double,
    val reps: Int,
    val rir: Int,
    val rpe: Int? = null,
    val isWarmup: Boolean = false,
    val painScore: Int? = null,
    val techniqueScore: Int? = null,
    val contributions: List<ExerciseMuscleContribution> = emptyList(),
)

data class MuscleLoadSummary(
    val muscleId: String,
    val muscleName: String,
    val region: MuscleRegion,
    val effectiveSets7d: Double,
    val effectiveSets28d: Double,
    val volumeLoad7d: Double,
    val strengthStimulus7d: Double,
    val hypertrophyStimulus7d: Double,
    val enduranceStimulus7d: Double,
)

data class StrengthProgress(
    val exerciseId: String,
    val exerciseName: String,
    val bestE1Rm7d: Double,
    val previousBestE1Rm7d: Double,
    val deltaPercent: Double,
    val bestSetLabel: String,
    val heavySets7d: Int,
)

data class UpperBalance(
    val push7d: Double,
    val pull7d: Double,
    val pushPullRatio: Double,
    val previousPushPullRatio: Double,
    val horizontalPush7d: Double,
    val verticalPush7d: Double,
    val horizontalPull7d: Double,
    val verticalPull7d: Double,
    val anteriorDelt7d: Double,
    val posteriorDelt7d: Double,
    val anteriorPosteriorDeltRatio: Double,
    val triceps7d: Double,
    val biceps7d: Double,
)

data class WeeklyDashboard(
    val generatedAtMillis: Long,
    val muscleLoads: List<MuscleLoadSummary>,
    val strengthProgress: List<StrengthProgress>,
    val upperBalance: UpperBalance,
    val calfDirectSets7d: Double,
    val legEnduranceLoad7d: Double,
    val locomotionLoad7d: Double,
    val cardioDistanceMeters7d: Double,
    val cardioDurationSeconds7d: Long,
    val bestRunDistanceMeters28d: Double,
    val nextRunTargetMeters: Double,
    val insights: List<TrainingInsight>,
)

data class TrainingInsight(
    val title: String,
    val body: String,
    val severity: InsightSeverity = InsightSeverity.INFO,
)

enum class InsightSeverity {
    INFO,
    WARNING,
}

data class AnalysisInput(
    val sets: List<SetRecord>,
    val cardioSessions: List<CardioSessionEntity>,
)
