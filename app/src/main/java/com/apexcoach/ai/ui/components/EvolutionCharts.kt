package com.apexcoach.ai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.BodyMeasurementEntity
import com.apexcoach.ai.ui.theme.BorderGray
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SurfaceGray
import java.io.File

@Composable
fun TrendLineChartCard(
    title: String,
    subtitle: String,
    points: List<Pair<String, Double>>,
    unit: String,
    lineColor: Color = RoyalPurple
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = com.apexcoach.ai.ui.theme.SystemPanelGray),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MediumGray)
                }
                points.lastOrNull()?.let { (_, lastVal) ->
                    Text(
                        text = "${"%.1f".format(lastVal)} $unit",
                        style = MaterialTheme.typography.titleMedium,
                        color = lineColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (points.size < 2) {
                Text(
                    text = "Adicione pelo menos 2 medições para visualizar a linha de evolução.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MediumGray
                )
            } else {
                val values = points.map { it.second }
                val minVal = (values.minOrNull() ?: 0.0) - 0.5
                val maxVal = (values.maxOrNull() ?: 1.0) + 0.5
                val range = (maxVal - minVal).coerceAtLeast(1.0)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                    val path = Path()
                    val coords = points.mapIndexed { idx, (_, value) ->
                        val x = idx * stepX
                        val normY = ((value - minVal) / range).toFloat()
                        val y = size.height - (normY * (size.height - 16f)) - 8f
                        Offset(x, y)
                    }

                    // Linhas de grade sutis
                    listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                        val y = size.height * frac
                        drawLine(
                            color = BorderGray,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f
                        )
                    }

                    coords.forEachIndexed { i, pt ->
                        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    coords.forEach { pt ->
                        drawCircle(color = PureWhite, radius = 10f, center = pt)
                        drawCircle(color = EnergeticOrange, radius = 6f, center = pt)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(points.first().first, style = MaterialTheme.typography.labelSmall, color = MediumGray)
                    Text(points.last().first, style = MaterialTheme.typography.labelSmall, color = MediumGray)
                }
            }
        }
    }
}

@Composable
fun DailyPhotoTimelineCard(measurements: List<BodyMeasurementEntity>) {
    val withPhotos = measurements.filter { !it.dailyPhotoPath.isNullOrBlank() }
    if (withPhotos.isEmpty()) return

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = com.apexcoach.ai.ui.theme.SystemPanelGray),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Linha do Tempo — Fotos Diárias", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(withPhotos, key = { it.id }) { m ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(width = 88.dp, height = 112.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceGray)
                        ) {
                            AsyncImage(
                                model = File(m.dailyPhotoPath!!),
                                contentDescription = "Foto ${m.dateIso}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(m.dateIso.takeLast(5), style = MaterialTheme.typography.labelSmall, color = MediumGray)
                    }
                }
            }
        }
    }
}
