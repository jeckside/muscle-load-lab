package com.muscleloadlab.domain

import com.muscleloadlab.data.local.CardioType
import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.MuscleRegion
import com.muscleloadlab.data.local.StimulusType
import kotlin.math.roundToInt

object LoadCalculator {
    private const val DayMillis = 24L * 60L * 60L * 1000L

    fun e1Rm(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        return weightKg * (1.0 + reps / 30.0)
    }

    fun rirFactor(rir: Int): Double = when {
        rir <= 1 -> 1.0
        rir <= 3 -> 0.9
        rir <= 5 -> 0.6
        else -> 0.3
    }

    fun techniqueFactor(techniqueScore: Int?): Double = when (techniqueScore) {
        null -> 1.0
        1 -> 0.6
        2 -> 0.75
        3 -> 0.9
        else -> 1.0
    }

    fun effectiveSet(record: SetRecord, contribution: ExerciseMuscleContribution): Double {
        if (record.isWarmup) return 0.0
        return rirFactor(record.rir) * contribution.coefficient * techniqueFactor(record.techniqueScore)
    }

    fun analyze(input: AnalysisInput, nowMillis: Long = System.currentTimeMillis()): WeeklyDashboard {
        val sets = input.sets
        val start7 = nowMillis - 7L * DayMillis
        val start14 = nowMillis - 14L * DayMillis
        val start28 = nowMillis - 28L * DayMillis
        val currentWeekSets = sets.filter { it.sessionStartedAt >= start7 }
        val previousWeekSets = sets.filter { it.sessionStartedAt in start14 until start7 }
        val monthSets = sets.filter { it.sessionStartedAt >= start28 }

        val muscleLoads = buildMuscleLoads(currentWeekSets, monthSets)
        val strength = buildStrengthProgress(currentWeekSets, previousWeekSets)
        val balance = buildUpperBalance(currentWeekSets, previousWeekSets, muscleLoads)
        val cardio7d = input.cardioSessions.filter { it.dateEpochMillis >= start7 }
        val runs28d = input.cardioSessions.filter {
            it.type == CardioType.RUN && it.dateEpochMillis >= start28
        }
        val bestRun28d = runs28d.maxOfOrNull { it.distanceMeters } ?: 0.0
        val nextRunTarget = when {
            bestRun28d <= 0.0 -> 1_000.0
            bestRun28d < 2_000.0 -> bestRun28d + 250.0
            bestRun28d < 5_000.0 -> bestRun28d + 500.0
            else -> 5_000.0
        }.coerceAtMost(5_000.0)

        val calfDirect = currentWeekSets.sumOf { record ->
            if (record.movementPattern == MovementPattern.CALVES) {
                record.contributions
                    .filter { it.muscleId == "calves" || it.muscleId == "soleus" }
                    .sumOf { effectiveSet(record, it) }
            } else {
                0.0
            }
        }

        val legEndurance = currentWeekSets.sumOf { record ->
            if (record.movementPattern == MovementPattern.SQUAT_ENDURANCE) {
                record.contributions
                    .filter { it.region == MuscleRegion.LEGS }
                    .sumOf { effectiveSet(record, it) * record.reps }
            } else {
                0.0
            }
        }

        val locomotionLoad = cardio7d.sumOf { cardio ->
            val minutes = cardio.durationSeconds / 60.0
            val typeFactor = if (cardio.type == CardioType.RUN) 1.0 else 0.45
            val heartRateFactor = when {
                cardio.avgHeartRate == null -> 1.0
                cardio.avgHeartRate >= 150 -> 1.25
                cardio.avgHeartRate >= 130 -> 1.1
                else -> 0.9
            }
            minutes * typeFactor * heartRateFactor
        }

        val dashboard = WeeklyDashboard(
            generatedAtMillis = nowMillis,
            muscleLoads = muscleLoads,
            strengthProgress = strength,
            upperBalance = balance,
            calfDirectSets7d = calfDirect,
            legEnduranceLoad7d = legEndurance,
            locomotionLoad7d = locomotionLoad,
            cardioDistanceMeters7d = cardio7d.sumOf { it.distanceMeters },
            cardioDurationSeconds7d = cardio7d.sumOf { it.durationSeconds },
            bestRunDistanceMeters28d = bestRun28d,
            nextRunTargetMeters = nextRunTarget,
            insights = emptyList(),
        )
        return dashboard.copy(insights = InsightAnalyzer.analyze(dashboard, sets, nowMillis))
    }

    private fun buildMuscleLoads(
        currentWeekSets: List<SetRecord>,
        monthSets: List<SetRecord>,
    ): List<MuscleLoadSummary> {
        val allContributions = monthSets.flatMap { record ->
            record.contributions.map { contribution -> contribution.muscleId to contribution }
        }.associate { it }

        return allContributions.values
            .distinctBy { it.muscleId }
            .map { contribution ->
                val currentForMuscle = currentWeekSets.flatMap { record ->
                    record.contributions
                        .filter { it.muscleId == contribution.muscleId }
                        .map { record to it }
                }
                val monthForMuscle = monthSets.flatMap { record ->
                    record.contributions
                        .filter { it.muscleId == contribution.muscleId }
                        .map { record to it }
                }
                MuscleLoadSummary(
                    muscleId = contribution.muscleId,
                    muscleName = contribution.muscleName,
                    region = contribution.region,
                    effectiveSets7d = currentForMuscle.sumOf { (record, item) -> effectiveSet(record, item) },
                    effectiveSets28d = monthForMuscle.sumOf { (record, item) -> effectiveSet(record, item) },
                    volumeLoad7d = currentForMuscle.sumOf { (record, item) -> record.weightKg * record.reps * item.coefficient },
                    strengthStimulus7d = currentForMuscle.sumOf { (record, item) ->
                        if (record.category == ExerciseCategory.STRENGTH) effectiveSet(record, item) * intensityFactor(record) else 0.0
                    },
                    hypertrophyStimulus7d = currentForMuscle.sumOf { (record, item) ->
                        if (item.stimulusType == StimulusType.HYPERTROPHY) effectiveSet(record, item) * repRangeFactor(record.reps) else 0.0
                    },
                    enduranceStimulus7d = currentForMuscle.sumOf { (record, item) ->
                        if (item.stimulusType == StimulusType.ENDURANCE) effectiveSet(record, item) * record.reps else 0.0
                    },
                )
            }
            .sortedWith(compareByDescending<MuscleLoadSummary> { it.effectiveSets7d }.thenBy { it.muscleName })
    }

    private fun buildStrengthProgress(
        currentWeekSets: List<SetRecord>,
        previousWeekSets: List<SetRecord>,
    ): List<StrengthProgress> {
        return currentWeekSets
            .filter { it.category == ExerciseCategory.STRENGTH && !it.isWarmup }
            .groupBy { it.exerciseId }
            .mapNotNull { (exerciseId, records) ->
                val best = records.maxByOrNull { e1Rm(it.weightKg, it.reps) } ?: return@mapNotNull null
                val currentBest = e1Rm(best.weightKg, best.reps)
                val previousBest = previousWeekSets
                    .filter { it.exerciseId == exerciseId && !it.isWarmup }
                    .maxOfOrNull { e1Rm(it.weightKg, it.reps) } ?: 0.0
                val delta = if (previousBest > 0.0) (currentBest - previousBest) / previousBest * 100.0 else 0.0
                val threshold = currentBest * 0.8
                StrengthProgress(
                    exerciseId = exerciseId,
                    exerciseName = best.exerciseName,
                    bestE1Rm7d = currentBest,
                    previousBestE1Rm7d = previousBest,
                    deltaPercent = delta,
                    bestSetLabel = "${best.weightKg.clean()} x ${best.reps}",
                    heavySets7d = records.count { e1Rm(it.weightKg, it.reps) >= threshold && it.reps <= 8 },
                )
            }
            .sortedBy { it.exerciseName }
    }

    private fun buildUpperBalance(
        currentWeekSets: List<SetRecord>,
        previousWeekSets: List<SetRecord>,
        muscleLoads: List<MuscleLoadSummary>,
    ): UpperBalance {
        val push = currentWeekSets.movementLoad(MovementPattern.HORIZONTAL_PUSH, MovementPattern.VERTICAL_PUSH)
        val pull = currentWeekSets.movementLoad(MovementPattern.HORIZONTAL_PULL, MovementPattern.VERTICAL_PULL)
        val prevPush = previousWeekSets.movementLoad(MovementPattern.HORIZONTAL_PUSH, MovementPattern.VERTICAL_PUSH)
        val prevPull = previousWeekSets.movementLoad(MovementPattern.HORIZONTAL_PULL, MovementPattern.VERTICAL_PULL)

        fun muscle(id: String) = muscleLoads.firstOrNull { it.muscleId == id }?.effectiveSets7d ?: 0.0

        val anterior = muscle("anterior_delts")
        val posterior = muscle("posterior_delts")
        return UpperBalance(
            push7d = push,
            pull7d = pull,
            pushPullRatio = ratio(push, pull),
            previousPushPullRatio = ratio(prevPush, prevPull),
            horizontalPush7d = currentWeekSets.movementLoad(MovementPattern.HORIZONTAL_PUSH),
            verticalPush7d = currentWeekSets.movementLoad(MovementPattern.VERTICAL_PUSH),
            horizontalPull7d = currentWeekSets.movementLoad(MovementPattern.HORIZONTAL_PULL),
            verticalPull7d = currentWeekSets.movementLoad(MovementPattern.VERTICAL_PULL),
            anteriorDelt7d = anterior,
            posteriorDelt7d = posterior,
            anteriorPosteriorDeltRatio = ratio(anterior, posterior),
            triceps7d = muscle("triceps"),
            biceps7d = muscle("biceps"),
        )
    }

    private fun List<SetRecord>.movementLoad(vararg patterns: MovementPattern): Double {
        val allowed = patterns.toSet()
        return filter { it.movementPattern in allowed && !it.isWarmup }
            .sumOf { rirFactor(it.rir) * techniqueFactor(it.techniqueScore) }
    }

    private fun intensityFactor(record: SetRecord): Double {
        val estimated = e1Rm(record.weightKg, record.reps)
        if (estimated <= 0.0) return 0.0
        val percent = record.weightKg / estimated
        return when {
            percent >= 0.85 -> 1.0
            percent >= 0.80 -> 0.9
            percent >= 0.70 -> 0.6
            else -> 0.3
        }
    }

    private fun repRangeFactor(reps: Int): Double = when {
        reps <= 0 -> 0.0
        reps <= 5 -> 0.75
        reps <= 15 -> 1.0
        reps <= 30 -> 0.85
        else -> 0.45
    }

    private fun ratio(numerator: Double, denominator: Double): Double {
        if (denominator <= 0.0) return if (numerator > 0.0) 99.0 else 0.0
        return numerator / denominator
    }

    private fun Double.clean(): String {
        val rounded = (this * 10).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }
}
