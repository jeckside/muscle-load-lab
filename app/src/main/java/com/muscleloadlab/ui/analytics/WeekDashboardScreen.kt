package com.muscleloadlab.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muscleloadlab.domain.InsightSeverity
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.LabColors
import com.muscleloadlab.ui.LoadBar
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.MetricCard
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.StatusPill
import com.muscleloadlab.ui.kmLabel
import com.muscleloadlab.ui.minutesLabel
import com.muscleloadlab.ui.oneDecimal

@Composable
fun WeekDashboardScreen(uiState: MainUiState) {
    val dashboard = uiState.dashboard
    val balance = dashboard.upperBalance
    val topMuscles = dashboard.muscleLoads.take(6)
    val maxMuscle = topMuscles.maxOfOrNull { it.effectiveSets7d }?.coerceAtLeast(1.0) ?: 1.0
    val pushPullValue = when {
        balance.push7d <= 0.0 && balance.pull7d <= 0.0 -> "0"
        balance.pull7d <= 0.0 -> "нет"
        else -> balance.pushPullRatio.oneDecimal()
    }
    val pushPullCaption = when {
        balance.pull7d <= 0.0 && balance.push7d > 0.0 -> "${balance.push7d.oneDecimal()} / 0, нужна тяга"
        else -> "${balance.push7d.oneDecimal()} / ${balance.pull7d.oneDecimal()}"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AppCard(containerColor = LabColors.PanelHigh) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Вектор недели", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Сила, мышцы и кардио в одном пульте.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill(
                        text = if (uiState.data.activeSession == null) "готов" else "live",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Push/Pull",
                    value = pushPullValue,
                    caption = pushPullCaption,
                    modifier = Modifier.weight(1f),
                    accent = LabColors.Blue,
                )
                MetricCard(
                    title = "Икры",
                    value = dashboard.calfDirectSets7d.oneDecimal(),
                    caption = "прямые сеты",
                    modifier = Modifier.weight(1f),
                    accent = LabColors.Amber,
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Ноги",
                    value = dashboard.legEnduranceLoad7d.oneDecimal(),
                    caption = "выносливостная нагрузка",
                    modifier = Modifier.weight(1f),
                    accent = LabColors.Violet,
                )
                MetricCard(
                    title = "Кардио",
                    value = dashboard.cardioDistanceMeters7d.kmLabel(),
                    caption = dashboard.cardioDurationSeconds7d.minutesLabel(),
                    modifier = Modifier.weight(1f),
                    accent = LabColors.Mint,
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Бег 28 дней",
                    value = dashboard.bestRunDistanceMeters28d.kmLabel(),
                    caption = "лучший отрезок",
                    modifier = Modifier.weight(1f),
                    accent = LabColors.Mint,
                )
                MetricCard(
                    title = "Следующая цель",
                    value = dashboard.nextRunTargetMeters.kmLabel(),
                    caption = "на 9 км/ч",
                    modifier = Modifier.weight(1f),
                    accent = LabColors.Blue,
                )
            }
        }
        item { SectionTitle("Мышцы недели") }
        item {
            AppCard {
                if (topMuscles.isEmpty()) {
                    Text(
                        text = "После первых рабочих подходов здесь появится карта мышц.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    topMuscles.forEach { muscle ->
                        LoadBar(
                            label = muscle.muscleName,
                            value = muscle.effectiveSets7d,
                            max = maxMuscle,
                            trailing = "${muscle.effectiveSets7d.oneDecimal()} сетов",
                            color = if (muscle.effectiveSets7d >= 10.0) {
                                LabColors.Amber
                            } else {
                                LabColors.Mint
                            },
                        )
                    }
                }
            }
        }
        item { SectionTitle("Сила") }
        if (dashboard.strengthProgress.isEmpty()) {
            item {
                AppCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = "Пока нет рабочих силовых подходов для графика e1RM.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(dashboard.strengthProgress.take(4)) { item ->
                AppCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(item.exerciseName, fontWeight = FontWeight.Bold)
                            Text("Лучший подход ${item.bestSetLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Text("${item.bestE1Rm7d.oneDecimal()} кг", fontWeight = FontWeight.Bold)
                            StatusPill(deltaLabel(item.deltaPercent))
                        }
                    }
                }
            }
        }
        item { SectionTitle("Выводы") }
        items(dashboard.insights) { insight ->
            AppCard(
                containerColor = if (insight.severity == InsightSeverity.WARNING) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    LabColors.Panel
                },
            ) {
                Text(insight.title, fontWeight = FontWeight.Bold)
                Text(insight.body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun deltaLabel(delta: Double): String =
    when {
        delta > 0.1 -> "+${delta.oneDecimal()}%"
        delta < -0.1 -> "${delta.oneDecimal()}%"
        else -> "без сравнения"
    }
