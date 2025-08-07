package com.example.tictachabitss.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.ScalingLazyListState
import androidx.wear.compose.material.rememberScalingLazyListState
import com.example.tictachabitss.ui.components.WeeklyBarChart
import viewmodel.HabitViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    viewModel: HabitViewModel,
    listState: ScalingLazyListState = rememberScalingLazyListState()
) {
    val habits by viewModel.habits.collectAsState()

    val total = habits.size
    val completed = habits.count { it.done }
    val todayProgress = if (total > 0) completed.toFloat() / total else 0f
    val todayPctText = "${(todayProgress * 100).roundToInt()}%"

    // Datos semanales de progreso (0..1). La última barra es "hoy".
    var weekData by remember {
        mutableStateOf(mutableListOf(0.25f, 0.4f, 0.35f, 0.6f, 0.5f, 0.2f, 0f))
    }
    LaunchedEffect(todayProgress) {
        weekData = weekData.toMutableList().also { it[6] = todayProgress.coerceIn(0f, 1f) }
    }

    // Convertimos a "conteos" de 0..10 para el gráfico actual.
    val counts: List<Int> = remember(weekData) { weekData.map { (it * 10).roundToInt() } }

    // Fondo igual que la pantalla principal
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F0F23)
                    )
                )
            )
    ) {
        ScalingLazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            item {
                Text(
                    text = "Estadísticas",
                    style = MaterialTheme.typography.title3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White
                )
            }

            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Progreso hoy",
                        style = MaterialTheme.typography.caption1,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$completed / $total  •  $todayPctText",
                        style = MaterialTheme.typography.body2,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Gráfico semanal
            item {
                WeeklyBarChart(
                    counts = counts,    // tamaño 7
                    maxBars = 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                )
            }

            item {
                Text(
                    text = "Tip: cuando tengas repo de estadísticas, reemplaza weekData por tus datos reales.",
                    style = MaterialTheme.typography.caption2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    color = Color.LightGray
                )
            }
        }
    }
}
