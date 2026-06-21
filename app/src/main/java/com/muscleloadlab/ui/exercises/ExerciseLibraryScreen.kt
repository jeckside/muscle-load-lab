package com.muscleloadlab.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.MainViewModel
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.StatusPill
import com.muscleloadlab.ui.oneDecimal

@Composable
fun ExerciseLibraryScreen(uiState: MainUiState, viewModel: MainViewModel) {
    val selectedExercise = uiState.data.exercises.firstOrNull { it.id == uiState.selectedExerciseId }
        ?: uiState.data.exercises.firstOrNull()
    val muscles = uiState.data.muscles.associateBy { it.id }
    val maps = uiState.data.maps
        .filter { it.exerciseId == selectedExercise?.id }
        .sortedByDescending { it.coefficient }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("Библиотека упражнений") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.data.exercises) { exercise ->
                    if (exercise.id == selectedExercise?.id) {
                        Button(onClick = { viewModel.selectExercise(exercise.id) }) {
                            Text(exercise.name)
                        }
                    } else {
                        TextButton(onClick = { viewModel.selectExercise(exercise.id) }) {
                            Text(exercise.name)
                        }
                    }
                }
            }
        }
        if (selectedExercise != null) {
            item {
                AppCard {
                    Text(selectedExercise.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(selectedExercise.category.name.lowercase())
                        StatusPill(selectedExercise.equipment)
                    }
                    Text(
                        text = "Коэффициенты можно подправить под свою технику.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(maps) { map ->
                val muscle = muscles[map.muscleId]
                CoefficientRow(
                    muscleName = muscle?.name ?: map.muscleId,
                    role = map.role.name.lowercase(),
                    stimulus = map.stimulusType.name.lowercase(),
                    coefficient = map.coefficient,
                    onSave = { value ->
                        viewModel.updateCoefficient(map.exerciseId, map.muscleId, value)
                    },
                )
            }
        }
    }
}

@Composable
private fun CoefficientRow(
    muscleName: String,
    role: String,
    stimulus: String,
    coefficient: Double,
    onSave: (Double) -> Unit,
) {
    var text by remember(muscleName, coefficient) { mutableStateOf(coefficient.oneDecimal()) }

    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(muscleName, fontWeight = FontWeight.Bold)
                Text("$role · $stimulus", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(0.8f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text("Коэф.") },
            )
            TextButton(onClick = { onSave(text.toDoubleOrNull() ?: coefficient) }) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Text("OK", modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}
