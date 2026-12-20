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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.apexcoach.ai.data.model.AdaptedExercise
import com.apexcoach.ai.data.model.WorkoutCategory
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
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

@Composable
fun SpecificTrainingScreen(
    viewModel: ApexCoachViewModel,
    onOpenMovementAnalysis: (String) -> Unit
) {
    val activeGym by viewModel.activeGym.collectAsState()
    val recentLogs by viewModel.recentWorkoutLogs.collectAsState()
    val volleyballTests by viewModel.volleyballTests.collectAsState()
    val restTotal by viewModel.restTotalSeconds.collectAsState()
    val restRemaining by viewModel.restRemainingSeconds.collectAsState()
    val restRunning by viewModel.isRestRunning.collectAsState()

    val categories = listOf(
        WorkoutCategory.VOLLEYBALL_JUMP,
        WorkoutCategory.VOLLEYBALL_ATTACK,
        WorkoutCategory.ABS_CORE
    )
    var selectedCategory by remember { mutableStateOf(WorkoutCategory.VOLLEYBALL_JUMP) }
    var loggingExercise by remember { mutableStateOf<AdaptedExercise?>(null) }
    var showJumpTestDialog by remember { mutableStateOf(false) }

    val exercises = remember(activeGym, selectedCategory) {
        viewModel.getAdaptedExercises(selectedCategory)
    }
    val latestTest = volleyballTests.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Treinos Específicos", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Impulsão vertical, força de ataque no vôlei e core funcional — adaptados à sua academia.",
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

        // Card de Teste de Impulsão Vertical e Alcance de Ataque no Vôlei
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SportsVolleyball, contentDescription = null, tint = EnergeticOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Marcas de Impulsão (Vôlei)", style = MaterialTheme.typography.titleMedium)
                        }
                        TextButton(onClick = { showJumpTestDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = RoyalPurple)
                            Text("Registrar", color = RoyalPurple)
                        }
                    }
                    if (latestTest != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Salto Parado", style = MaterialTheme.typography.labelSmall)
                                Text("${latestTest.verticalJumpCm} cm", style = MaterialTheme.typography.titleMedium, color = RoyalPurple, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Passada Ataque", style = MaterialTheme.typography.labelSmall)
                                Text("${latestTest.approachJumpCm} cm", style = MaterialTheme.typography.titleMedium, color = EnergeticOrange, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text("Alcance Ataque", style = MaterialTheme.typography.labelSmall)
                                Text("${latestTest.attackReachCm} cm", style = MaterialTheme.typography.titleMedium, color = CharcoalGray, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (cat == WorkoutCategory.ABS_CORE) RoyalPurple else EnergeticOrange,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        item {
            val (title, tip, bgColor, borderColor) = when (selectedCategory) {
                WorkoutCategory.VOLLEYBALL_JUMP -> Quadruple(
                    "Protocolo de Impulsão Vertical (Vôlei)",
                    "Regra de ouro da pliometria: execute descansado e com intenção máxima de altura. Se o salto cair mais de 10%, encerre o bloco.",
                    SoftOrange,
                    EnergeticOrange.copy(alpha = 0.35f)
                )
                WorkoutCategory.VOLLEYBALL_ATTACK -> Quadruple(
                    "Potência de Cortada & Blindagem de Ombro",
                    "Combina torque rotacional (quadril -> tronco -> braço) com pré-hab de manguito rotador para atacar forte sem dor no ombro.",
                    SoftOrange,
                    EnergeticOrange.copy(alpha = 0.35f)
                )
                else -> Quadruple(
                    "Abdômen & Core Funcional (4 Padrões)",
                    "Trabalha flexão de tronco, anti-extensão, anti-rotação e anti-flexão lateral — definição abdominal + estabilidade no ar no vôlei.",
                    SoftPurple,
                    RoyalPurple.copy(alpha = 0.35f)
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(tip, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                }
            }
        }

        items(exercises, key = { it.exercise.id }) { adapted ->
            val lastLog = recentLogs.firstOrNull { it.exerciseId == adapted.exercise.id }
            ExerciseCard(
                adapted = adapted,
                lastLogText = lastLog?.let { "Último registro: ${it.weightKg} kg × ${it.reps} reps (RIR ${it.rir})" },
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
                    category = selectedCategory,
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

    if (showJumpTestDialog) {
        VolleyballTestDialog(
            onDismiss = { showJumpTestDialog = false },
            onSave = { vj, aj, reach, note ->
                viewModel.saveVolleyballTest(vj, aj, reach, note)
                showJumpTestDialog = false
            }
        )
    }
}

@Composable
private fun VolleyballTestDialog(
    onDismiss: () -> Unit,
    onSave: (verticalJump: Double, approachJump: Double, attackReach: Double, note: String) -> Unit
) {
    var vertical by remember { mutableStateOf("57") }
    var approach by remember { mutableStateOf("67") }
    var reach by remember { mutableStateOf("300") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Teste de Impulsão — Vôlei") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vertical,
                    onValueChange = { vertical = it },
                    label = { Text("Salto Vertical Parado (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = approach,
                    onValueChange = { approach = it },
                    label = { Text("Impulsão com Passada de Ataque (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = reach,
                    onValueChange = { reach = it },
                    label = { Text("Alcance Máximo de Ataque (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Observação") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        vertical.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        approach.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        reach.replace(",", ".").toDoubleOrNull() ?: 0.0,
                        note
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange)
            ) { Text("Salvar Teste") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
