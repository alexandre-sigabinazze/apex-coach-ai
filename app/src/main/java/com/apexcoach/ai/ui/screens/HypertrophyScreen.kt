package com.apexcoach.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.AdaptedExercise
import com.apexcoach.ai.data.model.TrainingGoal
import com.apexcoach.ai.data.model.WorkoutCategory
import com.apexcoach.ai.data.model.WorkoutSplit
import com.apexcoach.ai.ui.components.ExerciseGuideDialog
import com.apexcoach.ai.ui.components.RestTimerBar
import com.apexcoach.ai.ui.theme.BorderGray
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.DarkGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SurfaceGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

@Composable
fun HypertrophyScreen(
    viewModel: ApexCoachViewModel,
    onOpenMovementAnalysis: (String) -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val activeGym by viewModel.activeGym.collectAsState()
    val recentLogs by viewModel.recentWorkoutLogs.collectAsState()
    val restTotal by viewModel.restTotalSeconds.collectAsState()
    val restRemaining by viewModel.restRemainingSeconds.collectAsState()
    val restRunning by viewModel.isRestRunning.collectAsState()

    val exercises = remember(activeGym) {
        viewModel.getAdaptedExercises(WorkoutCategory.HYPERTROPHY)
    }

    var loggingExercise by remember { mutableStateOf<AdaptedExercise?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Treino de Hipertrofia", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Defina objetivos, registre cargas/séries e grave sua execução para feedback da IA.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            RestTimerBar(
                totalSeconds = restTotal,
                remainingSeconds = restRemaining,
                isRunning = restRunning,
                onTick = { viewModel.tickRestTimer() },
                onToggleRunning = { viewModel.toggleRestTimer() },
                onAdjustSeconds = { viewModel.adjustRestTimer(it) },
                onReset = { viewModel.resetRestTimer() }
            )
        }

        // Banner da Academia Ativa
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = RoyalPurple)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Academia ativa: ${activeGym?.name ?: "Padrão"}",
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalPurple
                        )
                        val adaptedCount = exercises.count { it.isAdapted }
                        Text(
                            text = if (adaptedCount > 0) {
                                "$adaptedCount exercício(s) adaptado(s) aos aparelhos disponíveis."
                            } else {
                                "Todos os aparelhos do treino estão disponíveis nesta academia."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkGray
                        )
                    }
                }
            }
        }

        // Objetivo e Divisão
        item {
            Text("Objetivo", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TrainingGoal.entries) { goal ->
                    FilterChip(
                        selected = profile.goal == goal,
                        onClick = { viewModel.updateProfileGoalAndSplit(goal, profile.split) },
                        label = { Text(goal.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPurple,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Estilo / Divisão", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WorkoutSplit.entries) { split ->
                    FilterChip(
                        selected = profile.split == split,
                        onClick = { viewModel.updateProfileGoalAndSplit(profile.goal, split) },
                        label = { Text(split.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EnergeticOrange,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        // Lista de Exercícios
        items(exercises, key = { it.exercise.id }) { adapted ->
            val lastLog = recentLogs.firstOrNull { it.exerciseId == adapted.exercise.id }
            ExerciseCard(
                adapted = adapted,
                lastLogText = lastLog?.let { "Última série: ${it.weightKg} kg × ${it.reps} reps (RIR ${it.rir})" },
                onLogClick = { loggingExercise = adapted },
                onRecordVideoClick = { onOpenMovementAnalysis(adapted.exercise.name) }
            )
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    loggingExercise?.let { target ->
        LogSetDialog(
            exerciseName = target.exercise.name,
            onDismiss = { loggingExercise = null },
            onSave = { setNum, weight, reps, rir ->
                viewModel.logWorkoutSet(
                    category = WorkoutCategory.HYPERTROPHY,
                    exerciseId = target.exercise.id,
                    exerciseName = target.exercise.name,
                    setNumber = setNum,
                    weightKg = weight,
                    reps = reps,
                    rir = rir
                )
                viewModel.startRestTimer(target.exercise.restSeconds)
                loggingExercise = null
            }
        )
    }
}

@Composable
fun ExerciseCard(
    adapted: AdaptedExercise,
    lastLogText: String?,
    onLogClick: () -> Unit,
    onRecordVideoClick: () -> Unit
) {
    val ex = adapted.exercise
    var showGuide by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (ex.demoImageStartUrl.isNotBlank()) {
                    AsyncImage(
                        model = ex.demoImageStartUrl,
                        contentDescription = ex.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceGray)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(ex.name, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    Text(ex.muscleGroup, style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
                }
                Text(
                    text = "${ex.defaultSets}× ${ex.defaultReps}",
                    style = MaterialTheme.typography.labelLarge,
                    color = EnergeticOrange,
                    fontWeight = FontWeight.Bold
                )
            }

            if (adapted.isAdapted && adapted.missingEquipmentNote != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "⚡ ${adapted.missingEquipmentNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EnergeticOrange,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(ex.coachingCue, style = MaterialTheme.typography.bodyMedium, color = DarkGray)

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Descanso: ${ex.restSeconds}s  •  Alvo RIR: ${ex.rirTarget}",
                style = MaterialTheme.typography.labelSmall,
                color = MediumGray
            )

            lastLogText?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalPurple,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { showGuide = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple)
            ) {
                Icon(Icons.Default.PlayCircleOutline, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Como Fazer • Vídeo Curto, Altura e Cuidados")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLogClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Registrar Série")
                }
                OutlinedButton(
                    onClick = onRecordVideoClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EnergeticOrange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EnergeticOrange)
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gravar Vídeo")
                }
            }
        }
    }

    if (showGuide) {
        ExerciseGuideDialog(
            exercise = ex,
            onDismiss = { showGuide = false }
        )
    }
}

@Composable
fun LogSetDialog(
    exerciseName: String,
    onDismiss: () -> Unit,
    onSave: (setNum: Int, weightKg: Double, reps: Int, rir: Int) -> Unit
) {
    var setNum by remember { mutableStateOf("1") }
    var weight by remember { mutableStateOf("40") }
    var reps by remember { mutableStateOf("10") }
    var rir by remember { mutableStateOf("2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = com.apexcoach.ai.ui.theme.SystemPanelGray,
        title = { Text("Registrar Série — $exerciseName", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = setNum,
                    onValueChange = { setNum = it },
                    label = { Text("Nº da Série") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Carga (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Repetições") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = rir,
                    onValueChange = { rir = it },
                    label = { Text("RIR (Repetições na Reserva: 0 a 4)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        setNum.toIntOrNull() ?: 1,
                        weight.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        reps.toIntOrNull() ?: 10,
                        rir.toIntOrNull() ?: 2
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
}
