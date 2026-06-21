package com.muscleloadlab

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.muscleloadlab.ui.MainViewModel
import com.muscleloadlab.ui.MainViewModelFactory
import com.muscleloadlab.ui.MuscleLoadLabApp
import com.muscleloadlab.ui.theme.MuscleLoadLabTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        val app = application as MuscleLoadLabApplication
        MainViewModelFactory(
            trainingRepository = app.container.trainingRepository,
            settingsRepository = app.container.settingsRepository,
        )
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 11, 15)
        window.navigationBarColor = Color.BLACK
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            MuscleLoadLabTheme {
                MuscleLoadLabApp(viewModel = viewModel)
            }
        }
    }
}
