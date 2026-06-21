package com.muscleloadlab.domain

import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.ExerciseEntity
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.SetEntryEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionAdvisorTest {
    @Test
    fun recommendsLoadIncreaseWhenTopOfRangeFeelsEasy() {
        val recommendation = ProgressionAdvisor.recommend(
            exercise = chestPress,
            sets = listOf(
                set(reps = 12, rir = 3),
                set(reps = 12, rir = 4),
                set(reps = 13, rir = 3),
            ),
        )

        assertEquals(ProgressionState.PROGRESS, recommendation.state)
        assertTrue(recommendation.body.contains("Увеличь вес"))
    }

    @Test
    fun recommendsMoreSetsWhenBelowMinimum() {
        val recommendation = ProgressionAdvisor.recommend(
            exercise = chestPress,
            sets = listOf(set(reps = 10, rir = 3)),
        )

        assertEquals(ProgressionState.TODO, recommendation.state)
        assertTrue(recommendation.title.contains("Добери"))
    }

    @Test
    fun blocksProgressionWhenPressingPainIsPresent() {
        val recommendation = ProgressionAdvisor.recommend(
            exercise = chestPress,
            sets = listOf(
                set(reps = 12, rir = 4, pain = 3),
                set(reps = 12, rir = 4, pain = 2),
                set(reps = 12, rir = 4, pain = 2),
            ),
        )

        assertEquals(ProgressionState.CAUTION, recommendation.state)
        assertTrue(recommendation.title.contains("не повышать"))
    }

    @Test
    fun assistedPullUpProgressionMeansLessAssistance() {
        val recommendation = ProgressionAdvisor.recommend(
            exercise = assistedPullUp,
            sets = listOf(
                set(reps = 12, rir = 3),
                set(reps = 12, rir = 4),
                set(reps = 12, rir = 3),
            ),
        )

        assertEquals(ProgressionState.PROGRESS, recommendation.state)
        assertTrue(recommendation.body.contains("Уменьши помощь"))
    }

    private fun set(
        reps: Int,
        rir: Int,
        pain: Int = 0,
    ) = SetEntryEntity(
        id = "${reps}_${rir}_$pain",
        exerciseEntryId = "entry",
        weightKg = 50.0,
        reps = reps,
        rir = rir,
        painScore = pain,
    )

    private val chestPress = ExerciseEntity(
        id = "machine_chest_press",
        name = "ChestPress",
        category = ExerciseCategory.STRENGTH,
        movementPattern = MovementPattern.HORIZONTAL_PUSH,
        equipment = "Тренажёр",
    )

    private val assistedPullUp = ExerciseEntity(
        id = "assisted_pull_up_medium_grip",
        name = "Гравитрон: подтягивания средним хватом",
        category = ExerciseCategory.STRENGTH,
        movementPattern = MovementPattern.VERTICAL_PULL,
        equipment = "Гравитрон",
        isBodyweight = true,
    )
}
