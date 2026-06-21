package com.muscleloadlab.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.muscleloadlab.data.local.MuscleRegion
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.LabColors
import com.muscleloadlab.ui.LoadBar
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.oneDecimal

@Composable
fun MuscleLoadScreen(uiState: MainUiState) {
    val muscles = uiState.dashboard.muscleLoads
    val max = muscles.maxOfOrNull { it.effectiveSets7d }?.coerceAtLeast(1.0) ?: 1.0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("Эффективные сеты за 7 дней") }
        if (muscles.isEmpty()) {
            item {
                AppCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = "После рабочих подходов здесь появится карта нагрузки по мышцам.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(muscles) { muscle ->
            AppCard {
                LoadBar(
                    label = muscle.muscleName,
                    value = muscle.effectiveSets7d,
                    max = max,
                    trailing = "${muscle.effectiveSets7d.oneDecimal()} / 28д ${muscle.effectiveSets28d.oneDecimal()}",
                    color = regionColor(muscle.region),
                )
                Text(
                    text = "Сила ${muscle.strengthStimulus7d.oneDecimal()} · Гипертрофия ${muscle.hypertrophyStimulus7d.oneDecimal()} · Выносливость ${muscle.enduranceStimulus7d.oneDecimal()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun regionColor(region: MuscleRegion) = when (region) {
    MuscleRegion.BACK -> LabColors.Blue
    MuscleRegion.LEGS -> LabColors.Violet
    MuscleRegion.SHOULDERS -> LabColors.Mint
    MuscleRegion.ARMS -> LabColors.Amber
    MuscleRegion.CARDIO -> LabColors.Mint
    MuscleRegion.CHEST -> LabColors.Rose
}
