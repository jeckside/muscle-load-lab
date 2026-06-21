package com.muscleloadlab.ui.history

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
import com.muscleloadlab.ui.formatDateTime
import com.muscleloadlab.ui.minutesLabel

@Composable
fun HistoryScreen(uiState: MainUiState) {
    val exercises = uiState.data.exercises.associateBy { it.id }
    val entriesByWorkout = uiState.data.entries.groupBy { it.workoutId }
    val setsByEntry = uiState.data.sets.groupBy { it.exerciseEntryId }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("История тренировок") }
        if (uiState.data.sessions.isEmpty()) {
            item {
                AppCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = "История появится после первой тренировки.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(uiState.data.sessions) { session ->
            val entries = entriesByWorkout[session.id].orEmpty()
            val setCount = entries.sumOf { setsByEntry[it.id].orEmpty().size }
            AppCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(session.startedAtEpochMillis.formatDateTime(), fontWeight = FontWeight.Bold)
                    StatusPill(if (session.endedAtEpochMillis == null) "идёт" else session.durationSeconds?.minutesLabel().orEmpty())
                }
                Text("$setCount подходов · ${entries.size} упражнений")
                Text(
                    entries.take(4).joinToString(" · ") { entry ->
                        exercises[entry.exerciseId]?.name ?: "Упражнение"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
