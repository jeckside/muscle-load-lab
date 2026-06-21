package com.muscleloadlab.domain

import com.muscleloadlab.data.local.CardioSessionEntity
import com.muscleloadlab.data.local.CardioType
import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.MuscleRegion
import com.muscleloadlab.data.local.MuscleRole
import com.muscleloadlab.data.local.StimulusType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadCalculatorTest {
    @Test
    fun e1RmHandlesNormalHighRepZeroAndBodyweightStyleInputs() {
        assertEquals(120.0, LoadCalculator.e1Rm(100.0, 6), 0.001)
        assertEquals(80.0, LoadCalculator.e1Rm(40.0, 30), 0.001)
        assertEquals(0.0, LoadCalculator.e1Rm(0.0, 10), 0.001)
        assertEquals(0.0, LoadCalculator.e1Rm(0.0, 20), 0.001)
    }

    @Test
    fun rirFactorMatchesMvpContract() {
        assertEquals(1.0, LoadCalculator.rirFactor(0), 0.001)
        assertEquals(1.0, LoadCalculator.rirFactor(1), 0.001)
        assertEquals(0.9, LoadCalculator.rirFactor(2), 0.001)
        assertEquals(0.9, LoadCalculator.rirFactor(3), 0.001)
        assertEquals(0.6, LoadCalculator.rirFactor(4), 0.001)
        assertEquals(0.6, LoadCalculator.rirFactor(5), 0.001)
        assertEquals(0.3, LoadCalculator.rirFactor(6), 0.001)
    }

    @Test
    fun warmupSetsContributeZeroEffectiveSets() {
        val record = setRecord(
            isWarmup = true,
            contributions = listOf(contribution("chest", "Грудь", 1.0)),
        )

        assertEquals(0.0, LoadCalculator.effectiveSet(record, record.contributions.first()), 0.001)
    }

    @Test
    fun compoundLiftAggregatesFractionalMuscleSets() {
        val now = 10_000L
        val record = setRecord(
            now = now,
            rir = 2,
            contributions = listOf(
                contribution("chest", "Грудь", 1.0),
                contribution("triceps", "Трицепс", 0.5),
                contribution("anterior_delts", "Передняя дельта", 0.5),
            ),
        )

        val dashboard = LoadCalculator.analyze(AnalysisInput(listOf(record), emptyList()), now)

        assertEquals(0.9, dashboard.muscleLoads.first { it.muscleId == "chest" }.effectiveSets7d, 0.001)
        assertEquals(0.45, dashboard.muscleLoads.first { it.muscleId == "triceps" }.effectiveSets7d, 0.001)
        assertEquals(0.45, dashboard.muscleLoads.first { it.muscleId == "anterior_delts" }.effectiveSets7d, 0.001)
    }

    @Test
    fun cardioSessionsDoNotIncreaseLegStrengthStimulus() {
        val now = 20_000L
        val cardio = CardioSessionEntity(
            id = "run",
            dateEpochMillis = now,
            type = CardioType.RUN,
            distanceMeters = 5_000.0,
            durationSeconds = 1_800L,
        )

        val dashboard = LoadCalculator.analyze(AnalysisInput(emptyList(), listOf(cardio)), now)

        assertTrue(dashboard.locomotionLoad7d > 0.0)
        assertEquals(0.0, dashboard.muscleLoads.filter { it.region == MuscleRegion.LEGS }.sumOf { it.strengthStimulus7d }, 0.001)
    }

    private fun setRecord(
        now: Long = 10_000L,
        rir: Int = 2,
        isWarmup: Boolean = false,
        contributions: List<ExerciseMuscleContribution>,
    ) = SetRecord(
        sessionId = "session",
        exerciseEntryId = "entry",
        exerciseId = "bench_press",
        exerciseName = "Жим лёжа",
        category = ExerciseCategory.STRENGTH,
        movementPattern = MovementPattern.HORIZONTAL_PUSH,
        sessionStartedAt = now,
        weightKg = 100.0,
        reps = 6,
        rir = rir,
        isWarmup = isWarmup,
        contributions = contributions,
    )

    private fun contribution(
        id: String,
        name: String,
        coefficient: Double,
    ) = ExerciseMuscleContribution(
        muscleId = id,
        muscleName = name,
        region = if (id.contains("delt")) MuscleRegion.SHOULDERS else MuscleRegion.ARMS,
        coefficient = coefficient,
        role = MuscleRole.PRIMARY,
        stimulusType = StimulusType.HYPERTROPHY,
    )
}
