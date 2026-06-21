package com.muscleloadlab.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.StatusPill
import com.muscleloadlab.ui.oneDecimal

@Composable
fun StrengthProgressScreen(uiState: MainUiState) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("Прогресс силы") }
        if (uiState.dashboard.strengthProgress.isEmpty()) {
            item {
                AppCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Text("Пока нет завершённых силовых подходов.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(uiState.dashboard.strengthProgress) { progress ->
            AppCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(progress.exerciseName, fontWeight = FontWeight.Bold)
                        Text("Лучший подход: ${progress.bestSetLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                        Text("${progress.bestE1Rm7d.oneDecimal()} кг", fontWeight = FontWeight.Bold)
                        StatusPill("${progress.deltaPercent.oneDecimal()}%")
                    }
                }
                Text("Тяжёлых подходов: ${progress.heavySets7d}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
