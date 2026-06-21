package com.muscleloadlab.ui.workout

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.muscleloadlab.data.local.CardioType
import com.muscleloadlab.data.local.ExerciseCategory
import com.muscleloadlab.data.local.ExerciseEntity
import com.muscleloadlab.data.local.ExerciseEntryEntity
import com.muscleloadlab.data.local.SetEntryEntity
import com.muscleloadlab.domain.ProgressionAdvisor
import com.muscleloadlab.domain.ProgressionRecommendation
import com.muscleloadlab.domain.ProgressionState
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.LabColors
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.MainViewModel
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.StatusPill
import com.muscleloadlab.ui.formatDateTime
import com.muscleloadlab.ui.oneDecimal

@Composable
fun WorkoutScreen(uiState: MainUiState, viewModel: MainViewModel) {
    val activeSession = uiState.data.activeSession
    var showExerciseDialog by remember { mutableStateOf(false) }
    var showCardioDialog by remember { mutableStateOf(false) }
    var setEntry by remember { mutableStateOf<ExerciseEntryEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            if (activeSession == null) {
                EmptyWorkoutState(onStart = viewModel::startWorkout)
            } else {
                AppCard(containerColor = LabColors.PanelHigh) {
                    Text(
                        text = "Начато ${activeSession.startedAtEpochMillis.formatDateTime()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Button(
                                onClick = { showExerciseDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LabColors.Mint,
                                    contentColor = androidx.compose.ui.graphics.Color(0xFF011F19),
                                ),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Text("Упражнение", modifier = Modifier.padding(start = 6.dp))
                            }
                        }
                        item {
                            FilledTonalButton(onClick = { showCardioDialog = true }) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsRun, contentDescription = null)
                                Text("Бег/ходьба", modifier = Modifier.padding(start = 6.dp))
                            }
                        }
                        item {
                            FilledTonalButton(onClick = viewModel::addDefaultTreadmillSession) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsRun, contentDescription = null)
                                Text("Дорожка 1 км", modifier = Modifier.padding(start = 6.dp))
                            }
                        }
                    }
                }
            }
        }

        if (activeSession != null) {
            val entries = uiState.data.entries
                .filter { it.workoutId == activeSession.id }
                .sortedBy { it.orderIndex }
            val setsByEntry = uiState.data.sets.groupBy { it.exerciseEntryId }
            items(entries) { entry ->
                val exercise = uiState.data.exercises.firstOrNull { it.id == entry.exerciseId }
                ExerciseEntryCard(
                    exercise = exercise,
                    sets = setsByEntry[entry.id].orEmpty(),
                    onAddSet = { setEntry = entry },
                )
            }
            if (entries.isEmpty()) {
                item {
                    AppCard(containerColor = LabColors.PanelHigh) {
                        Text(
                            text = "Добавь первое упражнение. Карточка покажет, добирать подходы или прогрессировать вес.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showExerciseDialog && activeSession != null) {
        ExercisePickerDialog(
            uiState = uiState,
            onDismiss = { showExerciseDialog = false },
            onPick = { exerciseId ->
                viewModel.addExercise(activeSession.id, exerciseId)
                showExerciseDialog = false
            },
        )
    }

    setEntry?.let { entry ->
        AddSetDialog(
            onDismiss = { setEntry = null },
            onSave = { weight, reps, rir, warmup, pain ->
                viewModel.addSet(entry.id, weight, reps, rir, warmup, pain)
                setEntry = null
            },
        )
    }

    if (showCardioDialog) {
        AddCardioDialog(
            onDismiss = { showCardioDialog = false },
            onSave = { type, distanceKm, durationMinutes, steps, heartRate ->
                viewModel.addCardio(type, distanceKm, durationMinutes, steps, heartRate)
                showCardioDialog = false
            },
        )
    }
}

@Composable
private fun EmptyWorkoutState(onStart: () -> Unit) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                SectionTitle("Сегодняшняя тренировка")
                Text("Вес, повторы, RIR и боль после рабочего подхода.")
            }
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LabColors.Mint,
                    contentColor = androidx.compose.ui.graphics.Color(0xFF011F19),
                ),
            ) {
                Icon(Icons.Filled.FitnessCenter, contentDescription = null)
                Text("Начать", modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun ExerciseEntryCard(
    exercise: ExerciseEntity?,
    sets: List<SetEntryEntity>,
    onAddSet: () -> Unit,
) {
    val recommendation = exercise?.let { ProgressionAdvisor.recommend(it, sets) }
    val profile = exercise?.let { ProgressionAdvisor.profileFor(it) }
    val workingSets = sets.filter { !it.isWarmup }

    AppCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = exercise?.name ?: "Упражнение",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("${workingSets.size}/${profile?.maxSets ?: 0} подходов")
                    if (profile != null) {
                        StatusPill("${profile.minReps}-${profile.maxReps} повторов")
                    }
                }
            }
            TextButton(onClick = onAddSet) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("Подход", modifier = Modifier.padding(start = 4.dp))
            }
        }
        if (sets.isEmpty()) {
            Text("Подходов пока нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sets.forEachIndexed { index, set ->
                    SetRow(index = index + 1, set = set)
                }
            }
        }
        if (recommendation != null) {
            ProgressionAdviceBlock(recommendation)
        }
    }
}

@Composable
private fun SetRow(index: Int, set: SetEntryEntity) {
    val pain = set.painScore ?: 0
    val container = when {
        pain >= 3 -> MaterialTheme.colorScheme.errorContainer
        set.isWarmup -> MaterialTheme.colorScheme.surfaceVariant
        else -> LabColors.PanelHigh
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = container,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("$index", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${set.weightKg.oneDecimal()} кг x ${set.reps}", fontWeight = FontWeight.SemiBold)
            Text("RIR ${set.rir}")
            Text(if (pain > 0) "Боль $pain" else if (set.isWarmup) "Разм." else "OK")
        }
    }
}

@Composable
private fun ProgressionAdviceBlock(recommendation: ProgressionRecommendation) {
    val container = when (recommendation.state) {
        ProgressionState.PROGRESS -> MaterialTheme.colorScheme.primaryContainer
        ProgressionState.CAUTION -> MaterialTheme.colorScheme.errorContainer
        ProgressionState.TODO -> MaterialTheme.colorScheme.secondaryContainer
        ProgressionState.HOLD -> MaterialTheme.colorScheme.surfaceVariant
        ProgressionState.DONE -> MaterialTheme.colorScheme.tertiaryContainer
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = container,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(recommendation.title, fontWeight = FontWeight.Bold)
            Text(recommendation.body, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить упражнение") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(uiState.data.exercises.filter { it.category != ExerciseCategory.CARDIO }) { exercise ->
                    TextButton(onClick = { onPick(exercise.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(exercise.name, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        },
    )
}

@Composable
private fun AddSetDialog(
    onDismiss: () -> Unit,
    onSave: (Double, Int, Int, Boolean, Int?) -> Unit,
) {
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var rir by remember { mutableStateOf("2") }
    var pain by remember { mutableStateOf("0") }
    var warmup by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый подход") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Вес, кг") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Повторы") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = rir,
                        onValueChange = { rir = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("RIR") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = pain,
                    onValueChange = { pain = it },
                    label = { Text("Боль/локоть 0-10") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = warmup, onCheckedChange = { warmup = it })
                    Text("Разминка")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        weight.toDoubleOrNull() ?: 0.0,
                        reps.toIntOrNull() ?: 0,
                        rir.toIntOrNull() ?: 2,
                        warmup,
                        pain.toIntOrNull()?.coerceIn(0, 10),
                    )
                },
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Text("Сохранить", modifier = Modifier.padding(start = 6.dp))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        },
    )
}

@Composable
private fun AddCardioDialog(
    onDismiss: () -> Unit,
    onSave: (CardioType, Double, Double, Int?, Int?) -> Unit,
) {
    var type by remember { mutableStateOf(CardioType.RUN) }
    var distance by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Беговая дорожка") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == CardioType.RUN, onClick = { type = CardioType.RUN })
                    Text("Бег")
                    RadioButton(selected = type == CardioType.WALK, onClick = { type = CardioType.WALK })
                    Text("Ходьба")
                }
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("Дистанция, км") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Мин") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = heartRate,
                        onValueChange = { heartRate = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Пульс") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = steps,
                    onValueChange = { steps = it },
                    label = { Text("Шаги") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        type,
                        distance.toDoubleOrNull() ?: 0.0,
                        duration.toDoubleOrNull() ?: 0.0,
                        steps.toIntOrNull(),
                        heartRate.toIntOrNull(),
                    )
                },
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Text("Сохранить", modifier = Modifier.padding(start = 6.dp))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        },
    )
}
