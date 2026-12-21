package com.apexcoach.ai.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.apexcoach.ai.data.model.MovementAnalysisEntity
import com.apexcoach.ai.ui.theme.AlertRed
import com.apexcoach.ai.ui.theme.BorderGray
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.DarkGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftGreen
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SoftRed
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel
import java.io.File

@Composable
fun MovementAnalysisScreen(
    initialExerciseName: String,
    viewModel: ApexCoachViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val analyses by viewModel.movementAnalyses.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    var exerciseName by remember { mutableStateOf(initialExerciseName.ifBlank { "Agachamento Livre" }) }
    var pendingVideoUri by remember { mutableStateOf<Uri?>(null) }

    val recordVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val uri = pendingVideoUri
        if (success && uri != null) {
            viewModel.analyzeRecordedMovement(uri, exerciseName)
        }
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.analyzeRecordedMovement(uri, exerciseName)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                }
                Column {
                    Text("Análise de Movimento IA", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Grave sua execução para avaliar postura, amplitude e segurança.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = exerciseName,
                        onValueChange = { exerciseName = it },
                        label = { Text("Exercício avaliado") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val dir = File(context.filesDir, "videos").apply { mkdirs() }
                                val videoFile = File(dir, "mov_${System.currentTimeMillis()}.mp4")
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    videoFile
                                )
                                pendingVideoUri = uri
                                recordVideoLauncher.launch(uri)
                            },
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange)
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBusy) "Analisando..." else "Gravar Agora")
                        }
                        OutlinedButton(
                            onClick = { pickVideoLauncher.launch("video/*") },
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RoyalPurple),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple)
                        ) {
                            Icon(Icons.Default.VideoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galeria")
                        }
                    }
                    Text(
                        text = "Dica: filme de lado ou em diagonal (45°) mostrando corpo inteiro para melhor leitura de joelhos, quadril e coluna.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DarkGray
                    )
                }
            }
        }

        item {
            Text("Histórico de Feedbacks (${analyses.size})", style = MaterialTheme.typography.titleMedium)
        }

        items(analyses, key = { it.id }) { analysis ->
            MovementResultCard(analysis)
        }

        item { Spacer(modifier = Modifier.height(48.dp)) }
    }
}

@Composable
private fun MovementResultCard(analysis: MovementAnalysisEntity) {
    val badgeBg = if (analysis.isFormCorrect) SoftGreen else SoftRed
    val badgeFg = if (analysis.isFormCorrect) SuccessGreen else AlertRed

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(analysis.exerciseName, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    Text(analysis.dateIso, style = MaterialTheme.typography.labelSmall, color = MediumGray)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${analysis.score}/100 • ${if (analysis.isFormCorrect) "Correto" else "Ajustar"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(analysis.summary, style = MaterialTheme.typography.bodyMedium, color = DarkGray)

            val positives = analysis.positivesCsv.split("|").filter { it.isNotBlank() }
            if (positives.isNotEmpty()) {
                Text("Pontos Positivos", style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
                positives.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(item, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                    }
                }
            }

            val corrections = analysis.correctionsCsv.split("|").filter { it.isNotBlank() }
            if (corrections.isNotEmpty()) {
                Text("O que Ajustar", style = MaterialTheme.typography.labelLarge, color = EnergeticOrange)
                corrections.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = EnergeticOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(item, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                    }
                }
            }
        }
    }
}
