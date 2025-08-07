package com.example.tictachabitss.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material.MaterialTheme
import com.example.tictachabitss.ui.HabitListScreen
import com.example.tictachabitss.ui.StatsScreen
import viewmodel.HabitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nav = rememberNavController()
            val vm: HabitViewModel = viewModel()

            MaterialTheme {
                NavHost(navController = nav, startDestination = "habits") {
                    composable("habits") {
                        HabitListScreen(
                            viewModel = vm,
                            onStatsClick = { nav.navigate("stats") } // 👈 acceso a estadísticas
                        )
                    }
                    composable("stats") {
                        StatsScreen(viewModel = vm)
                    }
                }
            }
        }
    }
}
