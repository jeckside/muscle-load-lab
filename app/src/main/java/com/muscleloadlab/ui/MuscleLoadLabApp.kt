package com.muscleloadlab.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import com.muscleloadlab.ui.analytics.MuscleLoadScreen
import com.muscleloadlab.ui.analytics.StrengthProgressScreen
import com.muscleloadlab.ui.analytics.UpperBalanceScreen
import com.muscleloadlab.ui.analytics.WeekDashboardScreen
import com.muscleloadlab.ui.exercises.ExerciseLibraryScreen
import com.muscleloadlab.ui.history.HistoryScreen
import com.muscleloadlab.ui.settings.SettingsScreen
import com.muscleloadlab.ui.workout.WorkoutScreen

private enum class AppSection(val title: String, val icon: ImageVector) {
    Week("Неделя", Icons.Filled.Home),
    Today("Сегодня", Icons.Filled.Today),
    History("История", Icons.Filled.History),
    Muscles("Мышцы", Icons.Filled.Analytics),
    Strength("Сила", Icons.AutoMirrored.Filled.ShowChart),
    Balance("Баланс", Icons.Filled.Balance),
    Library("Упражнения", Icons.AutoMirrored.Filled.LibraryBooks),
    Settings("Настройки", Icons.Filled.Settings),
}

@Composable
fun MuscleLoadLabApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var selected by remember { mutableStateOf(AppSection.Week) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF101A1F), Color(0xFF0A1016)),
                        ),
                    )
                    .padding(bottom = 6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Muscle Load Lab",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            val active = uiState.data.activeSession
                            StatusPill(
                                text = if (active == null) "Неделя под контролем" else "Тренировка идёт",
                                containerColor = if (active == null) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                contentColor = if (active == null) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                        val active = uiState.data.activeSession
                        if (active == null) {
                            Button(
                                onClick = {
                                    viewModel.startWorkout()
                                    selected = AppSection.Today
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LabColors.Mint,
                                    contentColor = Color(0xFF011F19),
                                ),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Text("Старт", modifier = Modifier.padding(start = 6.dp))
                            }
                        } else {
                            TextButton(onClick = { viewModel.finishWorkout(active.id) }) {
                                Icon(Icons.Filled.Stop, contentDescription = null)
                                Text("Завершить", modifier = Modifier.padding(start = 6.dp))
                            }
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        items(AppSection.entries) { item ->
                            val isSelected = item == selected
                            NavChip(
                                item = item,
                                selected = isSelected,
                                onClick = { selected = item },
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(labScreenBrush())
                .padding(padding),
        ) {
            when (selected) {
                AppSection.Week -> WeekDashboardScreen(uiState)
                AppSection.Today -> WorkoutScreen(uiState, viewModel)
                AppSection.History -> HistoryScreen(uiState)
                AppSection.Muscles -> MuscleLoadScreen(uiState)
                AppSection.Strength -> StrengthProgressScreen(uiState)
                AppSection.Balance -> UpperBalanceScreen(uiState)
                AppSection.Library -> ExerciseLibraryScreen(uiState, viewModel)
                AppSection.Settings -> SettingsScreen(uiState, viewModel)
            }
        }
    }
}

@Composable
private fun NavChip(
    item: AppSection,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val color = if (selected) LabColors.Mint else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = color,
        border = BorderStroke(
            1.dp,
            if (selected) LabColors.Mint.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(item.icon, contentDescription = null)
            Text(item.title, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold)
        }
    }
}
