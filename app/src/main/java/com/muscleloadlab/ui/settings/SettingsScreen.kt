package com.muscleloadlab.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.muscleloadlab.ui.AppCard
import com.muscleloadlab.ui.MainUiState
import com.muscleloadlab.ui.MainViewModel
import com.muscleloadlab.ui.SectionTitle
import com.muscleloadlab.ui.oneDecimal

@Composable
fun SettingsScreen(uiState: MainUiState, viewModel: MainViewModel) {
    val profile = uiState.data.profile
    var bodyWeight by remember(profile.bodyWeightKg) { mutableStateOf(profile.bodyWeightKg.oneDecimal()) }
    var goal by remember(profile.goal) { mutableStateOf(profile.goal) }
    var style by remember(profile.trainingStyle) { mutableStateOf(profile.trainingStyle) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("Настройки") }
        item {
            AppCard {
                Text("Профиль", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = bodyWeight,
                    onValueChange = { bodyWeight = it },
                    label = { Text("Вес тела, кг") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = goal,
                    onValueChange = { goal = it },
                    label = { Text("Цель") },
                )
                OutlinedTextField(
                    value = style,
                    onValueChange = { style = it },
                    label = { Text("Стиль тренировок") },
                )
                Button(
                    onClick = {
                        viewModel.updateProfile(
                            profile.copy(
                                bodyWeightKg = bodyWeight.toDoubleOrNull() ?: profile.bodyWeightKg,
                                goal = goal,
                                trainingStyle = style,
                            ),
                        )
                    },
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Text("Сохранить", modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        item {
            AppCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Компактный ввод", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Оставляет быстрый сценарий подхода главным.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = uiState.settings.compactWorkoutInput,
                        onCheckedChange = viewModel::setCompactWorkoutInput,
                    )
                }
            }
        }
        item {
            AppCard(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                    text = "Данные хранятся только на устройстве.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
