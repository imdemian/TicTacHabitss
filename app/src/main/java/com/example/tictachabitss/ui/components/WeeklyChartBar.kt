package com.example.tictachabitss.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Composable
fun WeeklyBarChart(
    counts: List<Int>,              // tamaño 7
    maxBars: Int = max(1, counts.maxOrNull() ?: 1),
    barColor: Color = Color(0xFF67D7FF),
    backgroundBar: Color = Color(0x22FFFFFF),
    modifier: Modifier = Modifier
) {
    val bars = if (counts.size >= 7) counts.takeLast(7) else List(7 - counts.size) { 0 } + counts
    Canvas(modifier = modifier.height(80.dp).fillMaxWidth()) {
        val spacing = size.width / (bars.size * 2f) // espacio entre barras
        val barWidth = spacing
        val chartHeight = size.height

        bars.forEachIndexed { i, value ->
            val x = spacing + i * (barWidth + spacing)
            val ratio = (if (maxBars == 0) 0f else value.toFloat() / maxBars)
            val barHeight = chartHeight * ratio

            // fondo
            drawRoundRect(
                color = backgroundBar,
                topLeft = androidx.compose.ui.geometry.Offset(x, 0f),
                size = androidx.compose.ui.geometry.Size(barWidth, chartHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // barra
            drawRoundRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(x, chartHeight - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
    }
}
