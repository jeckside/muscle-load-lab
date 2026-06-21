package com.muscleloadlab.domain

import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.MuscleRegion
import com.muscleloadlab.data.local.MuscleRole
import com.muscleloadlab.data.local.StimulusType
import org.junit.Assert.assertTrue
import org.junit.Test

class InsightAnalyzerTest {
    @Test
    fun detectsPushPullImbalanceAcrossTwoRollingWeeks() {
        val now = 30L * Day
        val sets = buildList {
            repeat(4) { add(record(now, MovementPattern.HORIZONTAL_PUSH, "push-$it", "chest")) }
            add(record(now, MovementPattern.VERTICAL_PULL, "pull-current", "lats"))
            repeat(4) { add(record(now - 8L * Day, MovementPattern.HORIZONTAL_PUSH, "old-push-$it", "chest")) }
            add(record(now - 8L * Day, MovementPattern.VERTICAL_PULL, "old-pull", "lats"))
        }

        val dashboard = LoadCalculator.analyze(AnalysisInput(sets, emptyList()), now)

        assertTrue(dashboard.insights.any { it.title.contains("Жимовой объём") })
    }

    @Test
    fun detectsAnteriorPosteriorDeltImbalance() {
        val now = 40L * Day
        val sets = buildList {
            repeat(14) {
                add(
                    record(
                        now = now,
                        pattern = MovementPattern.VERTICAL_PUSH,
                        sessionId = "press-$it",
                        muscleId = "anterior_delts",
                        muscleName = "Передняя дельта",
                        region = MuscleRegion.SHOULDERS,
                    ),
                )
            }
            repeat(2) {
                add(
                    record(
                        now = now,
                        pattern = MovementPattern.HORIZONTAL_PULL,
                        sessionId = "rear-$it",
                        muscleId = "posterior_delts",
                        muscleName = "Задняя дельта",
                        region = MuscleRegion.SHOULDERS,
                    ),
                )
            }
        }

        val dashboard = LoadCalculator.analyze(AnalysisInput(sets, emptyList()), now)

        assertTrue(dashboard.insights.any { it.title.contains("Передняя дельта") })
    }

    private fun record(
        now: Long,
        pattern: MovementPattern,
        sessionId: String,
        muscleId: String,
        muscleName: String = muscleId,
        region: MuscleRegion = MuscleRegion.CHEST,
    ) = SetRecord(
        sessionId = sessionId,
        exerciseEntryId = "$sessionId-entry",
        exerciseId = "$sessionId-exercise",
        exerciseName = "Exercise",
        category = ExerciseCategory.STRENGTH,
        movementPattern = pattern,
        sessionStartedAt = now,
        weightKg = 80.0,
        reps = 8,
        rir = 1,
        contributions = listOf(
            ExerciseMuscleContribution(
                muscleId = muscleId,
                muscleName = muscleName,
                region = region,
                coefficient = 1.0,
                role = MuscleRole.PRIMARY,
                stimulusType = StimulusType.HYPERTROPHY,
            ),
        ),
    )

    private companion object {
        const val Day = 24L * 60L * 60L * 1000L
    }
}
