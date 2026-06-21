package com.muscleloadlab.domain

import com.muscleloadlab.data.local.ExerciseEntity
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.SetEntryEntity
import kotlin.math.roundToInt

data class ProgressionProfile(
    val minSets: Int,
    val targetSets: Int,
    val maxSets: Int,
    val minReps: Int,
    val maxReps: Int,
    val easyRir: Int = 3,
    val hardRir: Int = 1,
)

data class ProgressionRecommendation(
    val title: String,
    val body: String,
    val state: ProgressionState,
)

enum class ProgressionState {
    TODO,
    HOLD,
    PROGRESS,
    CAUTION,
    DONE,
}

object ProgressionAdvisor {
    fun profileFor(exercise: ExerciseEntity): ProgressionProfile = when (exercise.movementPattern) {
        MovementPattern.HORIZONTAL_PUSH -> ProgressionProfile(3, 3, 4, 8, 12)
        MovementPattern.VERTICAL_PULL -> ProgressionProfile(3, 3, 4, 8, 12)
        MovementPattern.HORIZONTAL_PULL -> ProgressionProfile(3, 3, 4, 8, 12)
        MovementPattern.CALVES -> ProgressionProfile(3, 4, 5, 10, 20)
        MovementPattern.SHOULDER_ISOLATION -> ProgressionProfile(3, 3, 4, 12, 20)
        MovementPattern.ARMS -> if (exercise.id == "barbell_wrist_curl") {
            ProgressionProfile(2, 3, 4, 12, 20)
        } else {
            ProgressionProfile(2, 3, 4, 8, 15)
        }
        MovementPattern.SQUAT_ENDURANCE -> ProgressionProfile(2, 3, 4, 20, 50)
        else -> ProgressionProfile(3, 3, 4, 8, 12)
    }

    fun recommend(
        exercise: ExerciseEntity,
        sets: List<SetEntryEntity>,
    ): ProgressionRecommendation {
        val profile = profileFor(exercise)
        val workingSets = sets.filter { !it.isWarmup }
        val targetText = "${profile.minSets}-${profile.maxSets} подхода по ${profile.minReps}-${profile.maxReps}"

        if (workingSets.isEmpty()) {
            return ProgressionRecommendation(
                title = "План упражнения",
                body = "Цель: $targetText повторов. Начни с веса, где останется примерно RIR 2-3.",
                state = ProgressionState.TODO,
            )
        }

        val count = workingSets.size
        val maxPain = workingSets.maxOf { it.painScore ?: 0 }
        val averageRir = workingSets.map { it.rir }.average()
        val minReps = workingSets.minOf { it.reps }
        val maxReps = workingSets.maxOf { it.reps }
        val last = workingSets.last()

        if (maxPain >= 3 && exercise.movementPattern == MovementPattern.HORIZONTAL_PUSH) {
            return ProgressionRecommendation(
                title = "Вес пока не повышать",
                body = "На жиме боль до $maxPain/10. Следующая цель: тот же или чуть меньший вес, RIR 3-4, боль 0-1/10. Рост веса сейчас не приоритет.",
                state = ProgressionState.CAUTION,
            )
        }

        if (maxPain in 1..2 && exercise.movementPattern == MovementPattern.HORIZONTAL_PUSH) {
            return ProgressionRecommendation(
                title = "Осторожно с прогрессией",
                body = "Локоть уже подаёт сигнал $maxPain/10. Не добавляй вес сегодня; закрепи технику и остановись до усиления боли.",
                state = ProgressionState.CAUTION,
            )
        }

        if (count < profile.minSets) {
            return ProgressionRecommendation(
                title = "Добери рабочие подходы",
                body = "Сделано $count из минимальных ${profile.minSets}. Если техника стабильна и RIR не ниже ${profile.hardRir}, добавь ещё ${profile.minSets - count}.",
                state = ProgressionState.TODO,
            )
        }

        if (count > profile.maxSets) {
            val next = if (averageRir >= profile.easyRir) {
                "${loadIncreaseAction(exercise)} в следующий раз, а не добавляй новые подходы."
            } else {
                "Остановись: объём уже выше верхней границы, лучше восстановиться."
            }
            return ProgressionRecommendation(
                title = "Объёма уже много",
                body = "Сделано $count подходов при верхней границе ${profile.maxSets}. $next",
                state = if (averageRir >= profile.easyRir) ProgressionState.PROGRESS else ProgressionState.DONE,
            )
        }

        val hitTopOfRange = count >= profile.targetSets && minReps >= profile.maxReps
        val feltEasy = averageRir >= profile.easyRir
        if (hitTopOfRange && feltEasy) {
            return ProgressionRecommendation(
                title = "Пора усложнить",
                body = "Ты сделал ${count} подхода по ${profile.maxReps}+ повторов и средний RIR ${averageRir.oneDecimal()}. ${loadIncreaseAction(exercise)} на следующей тренировке.",
                state = ProgressionState.PROGRESS,
            )
        }

        if (count >= profile.maxSets && feltEasy && maxReps >= profile.maxReps) {
            return ProgressionRecommendation(
                title = "Не добавляй подходы, повышай стимул",
                body = "Ты уже у верхней границы подходов, и было легко. В следующий раз лучше ${loadIncreaseAction(exercise).lowercase()}, чем делать ещё больше объёма.",
                state = ProgressionState.PROGRESS,
            )
        }

        if (minReps < profile.minReps || averageRir <= profile.hardRir) {
            return ProgressionRecommendation(
                title = "Закрепи вес",
                body = "Подходы пока тяжёлые: минимум $minReps повторов, средний RIR ${averageRir.oneDecimal()}. Оставь вес и попробуй поднять повторы до диапазона ${profile.minReps}-${profile.maxReps}.",
                state = ProgressionState.HOLD,
            )
        }

        if (count < profile.targetSets && last.rir >= profile.easyRir) {
            return ProgressionRecommendation(
                title = "Можно добавить подход",
                body = "Сейчас $count подходов, последний RIR ${last.rir}. Если техника не плывёт, добавь ещё один рабочий подход.",
                state = ProgressionState.TODO,
            )
        }

        if (maxReps < profile.maxReps) {
            return ProgressionRecommendation(
                title = "Добавляй повторы",
                body = "Вес подходит. Следующая цель: с тем же весом приблизить все подходы к ${profile.maxReps} повторам, держа RIR 1-3.",
                state = ProgressionState.HOLD,
            )
        }

        return ProgressionRecommendation(
            title = "Норма на сегодня",
            body = "Ты в целевом коридоре $targetText. Если следующий раз будет так же легко, приложение предложит усложнить нагрузку.",
            state = ProgressionState.DONE,
        )
    }

    private fun loadIncreaseAction(exercise: ExerciseEntity): String = when {
        exercise.id == "assisted_pull_up_medium_grip" -> "Уменьши помощь в гравитроне на минимальный шаг"
        exercise.isBodyweight -> "Усложни вариант упражнения"
        exercise.equipment.contains("Гант", ignoreCase = true) -> "Увеличь гантели на минимальный шаг"
        else -> "Увеличь вес на минимальный шаг тренажёра"
    }

    private fun Double.oneDecimal(): String {
        val rounded = (this * 10).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }
}
