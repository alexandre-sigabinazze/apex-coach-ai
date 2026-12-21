package com.apexcoach.ai.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.EquipmentCatalog
import com.apexcoach.ai.data.model.ExerciseDefinition
import com.apexcoach.ai.ui.theme.BorderGray
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.DarkGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SoftRed
import com.apexcoach.ai.ui.theme.AlertRed
import com.apexcoach.ai.ui.theme.SurfaceGray
import kotlinx.coroutines.delay

@Composable
fun ExerciseGuideDialog(
    exercise: ExerciseDefinition,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showEndFrame by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }

    LaunchedEffect(isPlaying, exercise.id) {
        while (isPlaying) {
            delay(1100L)
            showEndFrame = !showEndFrame
        }
    }

    val currentImageUrl = if (showEndFrame && exercise.demoImageEndUrl.isNotBlank()) {
        exercise.demoImageEndUrl
    } else {
        exercise.demoImageStartUrl
    }

    val requiredEquipment = exercise.requiredEquipmentIds.mapNotNull { EquipmentCatalog.equipmentById[it] }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = com.apexcoach.ai.ui.theme.SystemPanelGray,
        title = {
            Column {
                Text(exercise.name, style = MaterialTheme.typography.titleLarge, color = CharcoalGray)
                Text(exercise.muscleGroup, style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Demonstração animada (alternando posição inicial <-> final)
                if (currentImageUrl.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceGray)
                            .clickable { isPlaying = !isPlaying }
                    ) {
                        AsyncImage(
                            model = currentImageUrl,
                            contentDescription = exercise.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CharcoalGray.copy(alpha = 0.78f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (showEndFrame) "Fase 2: Contração (toque p/ pausar)" else "Fase 1: Início (toque p/ pausar)",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite
                            )
                        }
                    }
                }

                // Botão para Vídeo Curto (YouTube Shorts)
                if (exercise.shortVideoUrl.isNotBlank()) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(exercise.shortVideoUrl))
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayCircleFilled, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Assistir Vídeo Curto de Execução")
                    }
                }

                if (exercise.setupHeightTip.isNotBlank()) {
                    TipSectionCard(
                        icon = Icons.Default.Straighten,
                        title = "Altura e Regulagem da Máquina",
                        body = exercise.setupHeightTip,
                        bgColor = SoftPurple,
                        accentColor = RoyalPurple
                    )
                }

                if (exercise.positioningTip.isNotBlank()) {
                    TipSectionCard(
                        icon = Icons.Default.AccessibilityNew,
                        title = "Posicionamento Correto",
                        body = exercise.positioningTip,
                        bgColor = SoftOrange,
                        accentColor = EnergeticOrange
                    )
                }

                if (exercise.safetyCautions.isNotBlank()) {
                    TipSectionCard(
                        icon = Icons.Default.Warning,
                        title = "Cuidados e Erros a Evitar",
                        body = exercise.safetyCautions,
                        bgColor = SoftRed,
                        accentColor = AlertRed
                    )
                }

                if (requiredEquipment.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceGray),
                        border = BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Aparelho(s) na Smart Fit / Gaviões:", style = MaterialTheme.typography.labelLarge, color = CharcoalGray)
                            requiredEquipment.forEach { eq ->
                                Text("• ${eq.name}: ${eq.brandReference}", style = MaterialTheme.typography.labelSmall, color = DarkGray)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar", color = RoyalPurple, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TipSectionCard(
    icon: ImageVector,
    title: String,
    body: String,
    bgColor: Color,
    accentColor: Color
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accentColor)
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, color = accentColor, fontWeight = FontWeight.Bold)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = CharcoalGray)
        }
    }
}
