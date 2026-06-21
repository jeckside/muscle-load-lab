package com.muscleloadlab.domain

import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.MovementPattern
import com.muscleloadlab.data.local.MuscleRegion

object InsightAnalyzer {
    private const val DayMillis = 24L * 60L * 60L * 1000L

    fun analyze(
        dashboard: WeeklyDashboard,
        allSets: List<SetRecord>,
        nowMillis: Long = System.currentTimeMillis(),
    ): List<TrainingInsight> {
        val insights = mutableListOf<TrainingInsight>()
        val balance = dashboard.upperBalance

        if (
            balance.pull7d > 0.0 &&
            balance.pushPullRatio > 1.3 &&
            balance.previousPushPullRatio > 1.3
        ) {
            insights += TrainingInsight(
                title = "Жимовой объём выше тягового",
                body = "Push/Pull держится выше 1.3 две недели подряд. Это не диагноз, но стоит проверить горизонтальные тяги и заднюю дельту.",
                severity = InsightSeverity.WARNING,
            )
        }

        if (balance.anteriorDelt7d > 12.0 && balance.posteriorDelt7d < 6.0) {
            insights += TrainingInsight(
                title = "Передняя дельта получает сильный акцент",
                body = "Передняя дельта выше 12 эффективных сетов, а задняя ниже 6. Можно добавить face pull, разведения назад или тяги.",
                severity = InsightSeverity.WARNING,
            )
        }

        decliningStrengthInsight(allSets, nowMillis)?.let { insights += it }
        pressingPainInsight(allSets, nowMillis)?.let { insights += it }
        runProgressInsight(dashboard)?.let { insights += it }

        val directLegStrength = dashboard.muscleLoads
            .filter { it.region == MuscleRegion.LEGS }
            .sumOf { it.strengthStimulus7d }
        if (
            directLegStrength < 0.5 &&
            (dashboard.legEnduranceLoad7d > 0.0 || dashboard.locomotionLoad7d > 0.0)
        ) {
            insights += TrainingInsight(
                title = "Ноги нагружены не силовым способом",
                body = "Есть выносливостная или локомоторная работа, но силовой стимул ног почти нулевой. Бег и ходьба не смешиваются с тяжёлыми сетами ног.",
                severity = InsightSeverity.INFO,
            )
        }

        if (insights.isEmpty()) {
            insights += TrainingInsight(
                title = "Неделя выглядит ровно",
                body = "Критичных перекосов по MVP-правилам не найдено. Продолжай смотреть на тренд, а не на один день.",
            )
        }

        return insights
    }

    private fun decliningStrengthInsight(
        allSets: List<SetRecord>,
        nowMillis: Long,
    ): TrainingInsight? {
        val recent = allSets
            .filter {
                it.category == ExerciseCategory.STRENGTH &&
                    !it.isWarmup &&
                    it.sessionStartedAt >= nowMillis - 28L * DayMillis
            }
            .groupBy { it.exerciseId }

        recent.forEach { (_, records) ->
            val bySession = records
                .groupBy { it.sessionId }
                .mapNotNull { (_, sessionRecords) ->
                    val best = sessionRecords.maxByOrNull { LoadCalculator.e1Rm(it.weightKg, it.reps) }
                    best?.let {
                        SessionStrength(
                            startedAt = it.sessionStartedAt,
                            exerciseName = it.exerciseName,
                            e1Rm = LoadCalculator.e1Rm(it.weightKg, it.reps),
                            averageRir = sessionRecords.map { item -> item.rir }.average(),
                            hasHighRpe = sessionRecords.any { item -> item.rpe != null && item.rpe >= 8 },
                        )
                    }
                }
                .sortedByDescending { it.startedAt }
                .take(3)

            if (bySession.size == 3) {
                val latest = bySession[0]
                val previous = bySession[1]
                val before = bySession[2]
                val falling = latest.e1Rm < previous.e1Rm && previous.e1Rm < before.e1Rm
                val highEffort = bySession.all { it.averageRir <= 2.5 || it.hasHighRpe }
                if (falling && highEffort) {
                    return TrainingInsight(
                        title = "Сила в ${latest.exerciseName} снижается",
                        body = "e1RM падает 3 тренировки подряд при высокой близости к отказу. Проверь сон, отдых и общий объём жимов/тяг.",
                        severity = InsightSeverity.WARNING,
                    )
                }
            }
        }
        return null
    }

    private fun pressingPainInsight(
        allSets: List<SetRecord>,
        nowMillis: Long,
    ): TrainingInsight? {
        val painfulPressSets = allSets.filter {
            it.sessionStartedAt >= nowMillis - 14L * DayMillis &&
                !it.isWarmup &&
                it.movementPattern in setOf(MovementPattern.HORIZONTAL_PUSH, MovementPattern.VERTICAL_PUSH) &&
                (it.painScore ?: 0) >= 2
        }
        if (painfulPressSets.isEmpty()) return null

        val maxPain = painfulPressSets.maxOf { it.painScore ?: 0 }
        return TrainingInsight(
            title = "Отмечена боль локтя на жимах",
            body = "На тяжёлых жимовых подходах есть боль до $maxPain/10. Для трекинга это сигнал снизить агрессию прогрессии, оставлять запас повторов и не считать боль нормальной ценой подхода.",
            severity = InsightSeverity.WARNING,
        )
    }

    private fun runProgressInsight(dashboard: WeeklyDashboard): TrainingInsight? {
        val best = dashboard.bestRunDistanceMeters28d
        if (best >= 5_000.0) {
            return TrainingInsight(
                title = "Цель 5 км на дорожке достигнута",
                body = "Лучший бег за 28 дней уже дошёл до 5 км. Следующий шаг — закреплять дистанцию без роста усталости.",
            )
        }
        val nextKm = dashboard.nextRunTargetMeters / 1000.0
        val currentKm = best / 1000.0
        return TrainingInsight(
            title = "План дорожки: 5 км на 9 км/ч",
            body = if (best <= 0.0) {
                "Начни с текущего шаблона: 200–300 м ходьбы на 6 км/ч и 1 км бега на 9 км/ч. Приложение будет поднимать следующую цель постепенно."
            } else {
                "Лучший бег за 28 дней: ${currentKm.formatKm()} км. Следующая аккуратная цель: ${nextKm.formatKm()} км на 9 км/ч; если усталость высокая, повтори текущую дистанцию."
            },
        )
    }

    private data class SessionStrength(
        val startedAt: Long,
        val exerciseName: String,
        val e1Rm: Double,
        val averageRir: Double,
        val hasHighRpe: Boolean,
    )

    private fun Double.formatKm(): String {
        val rounded = kotlin.math.round(this * 10.0) / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }
}
