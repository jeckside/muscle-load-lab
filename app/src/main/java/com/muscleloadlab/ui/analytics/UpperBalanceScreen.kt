package com.muscleloadlab.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.LabColors
import com.muscleloadlab.ui.LoadBar
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.MetricCard
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.oneDecimal

@Composable
fun UpperBalanceScreen(uiState: MainUiState) {
    val balance = uiState.dashboard.upperBalance
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("Баланс верха тела") }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Push", balance.push7d.oneDecimal(), Modifier.weight(1f), "жимовые паттерны", LabColors.Rose)
                MetricCard("Pull", balance.pull7d.oneDecimal(), Modifier.weight(1f), "тяговые паттерны", LabColors.Blue)
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Перед/зад дельта", balance.anteriorPosteriorDeltRatio.oneDecimal(), Modifier.weight(1f), accent = LabColors.Mint)
                MetricCard("Трицепс/бицепс", ratioLabel(balance.triceps7d, balance.biceps7d), Modifier.weight(1f), accent = LabColors.Amber)
            }
        }
        item { SectionTitle("Паттерны") }
        item {
            val maxPattern = maxOf(
                balance.horizontalPush7d,
                balance.verticalPush7d,
                balance.horizontalPull7d,
                balance.verticalPull7d,
                1.0,
            )
            AppCard {
                LoadBar("Горизонтальный жим", balance.horizontalPush7d, maxPattern, balance.horizontalPush7d.oneDecimal(), color = LabColors.Rose)
                LoadBar("Вертикальный жим", balance.verticalPush7d, maxPattern, balance.verticalPush7d.oneDecimal(), color = LabColors.Violet)
                LoadBar("Горизонтальная тяга", balance.horizontalPull7d, maxPattern, balance.horizontalPull7d.oneDecimal(), color = LabColors.Blue)
                LoadBar("Вертикальная тяга", balance.verticalPull7d, maxPattern, balance.verticalPull7d.oneDecimal(), color = LabColors.Mint)
            }
        }
        item { SectionTitle("Инсайты") }
        item {
            AppCard {
                uiState.dashboard.insights.forEach { insight ->
                    Text(insight.title, style = MaterialTheme.typography.titleSmall)
                    Text(insight.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun ratioLabel(a: Double, b: Double): String =
    if (b <= 0.0) {
        if (a > 0.0) "∞" else "0"
    } else {
        (a / b).oneDecimal()
    }
