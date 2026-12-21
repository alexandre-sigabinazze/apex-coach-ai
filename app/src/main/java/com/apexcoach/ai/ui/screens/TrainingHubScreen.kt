package com.apexcoach.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.AdaptedExercise
import com.apexcoach.ai.data.model.TrainingGoal
import com.apexcoach.ai.data.model.WorkoutCategory
import com.apexcoach.ai.data.model.WorkoutSplit
import com.apexcoach.ai.ui.components.ExerciseGuideDialog
import com.apexcoach.ai.ui.components.RestTimerBar
import com.apexcoach.ai.ui.components.SegmentedToggleBar
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MutedTextGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelElevated
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

@Composable
fun TrainingHubScreen(
    viewModel: ApexCoachViewModel,
    onOpenGyms: () -> Unit,
    onOpenMovementAnalysis: (String) -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val activeGym by viewModel.activeGym.collectAsState()
    val recentLogs by viewModel.recentWorkoutLogs.collectAsState()
    val volleyballTests by viewModel.volleyballTests.collectAsState()
    val restTotal by viewModel.restTotalSeconds.collectAsState()
    val restRemaining by viewModel.restRemainingSeconds.collectAsState()
    val restRunning by viewModel.isRestRunning.collectAsState()

    var mainSegment by remember { mutableIntStateOf(0) } // 0=Hipertrofia, 1=Vôlei, 2=Abdômen
    var volleySubSegment by remember { mutableIntStateOf(0) } // 0=Impulsão, 1=Força Ataque
    var showTimerManually by remember { mutableStateOf(false) }
    var loggingExercise by remember { mutableStateOf<AdaptedExercise?>(null) }
    var showJumpTestDialog by remember { mutableStateOf(false) }

    val currentCategory = when (mainSegment) {
        0 -> WorkoutCategory.HYPERTROPHY
        1 -> if (volleySubSegment == 0) WorkoutCategory.VOLLEYBALL_JUMP else WorkoutCategory.VOLLEYBALL_ATTACK
        else -> WorkoutCategory.ABS_CORE
    }

    val exercises = remember(activeGym, currentCategory) {
        viewModel.getAdaptedExercises(currentCategory)
    }
    val latestTest = volleyballTests.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Treinos", style = MaterialTheme.typography.headlineLarge)
                IconButton(onClick = { showTimerManually = !showTimerManually }) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = "Cronômetro",
                        tint = if (restRunning || showTimerManually) EnergeticOrange else SystemTextGray
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            SegmentedToggleBar(
                options = listOf("Hipertrofia", "Vôlei", "Abdômen"),
                selectedIndex = mainSegment,
                onSelect = { mainSegment = it }
            )
        }

        // Seletor compacto da Academia Ativa (sem ocupar uma aba inteira!)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                border = BorderStroke(1.dp, ManaPurpleGlow.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenGyms() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = activeGym?.name ?: "Selecionar Academia",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            val adapted = exercises.count { it.isAdapted }
                            Text(
                                text = if (adapted > 0) "$adapted exercício(s) adaptado(s) aos aparelhos" else "${activeGym?.equipmentSet()?.size ?: 0} aparelhos disponíveis",
                                color = SystemTextGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Trocar", color = ManaPurpleGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ManaPurpleGlow, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Cronômetro só aparece quando ativo ou aberto manualmente
        if (restRunning || showTimerManually) {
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
        }

        // Controles contextuais de cada modalidade
        if (mainSegment == 0) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TrainingGoal.entries) { goal ->
                        FilterChip(
                            selected = profile.goal == goal,
                            onClick = { viewModel.updateProfileGoalAndSplit(goal, profile.split) },
                            label = { Text(goal.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurple,
                                selectedLabelColor = PureWhite,
                                containerColor = SystemPanelGray,
                                labelColor = SystemTextGray
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WorkoutSplit.entries) { split ->
                        FilterChip(
                            selected = profile.split == split,
                            onClick = { viewModel.updateProfileGoalAndSplit(profile.goal, split) },
                            label = { Text(split.label.substringBefore(" ("), fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnergeticOrange,
                                selectedLabelColor = PureWhite,
                                containerColor = SystemPanelGray,
                                labelColor = SystemTextGray
                            )
                        )
                    }
                }
            }
        } else if (mainSegment == 1) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                    border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.45f)),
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
                                Text("Marcas de Impulsão", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { showJumpTestDialog = true }) {
                                Text("+ Novo Teste", color = RankGoldOrange, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (latestTest != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                JumpStatMini("Parado", "${latestTest.verticalJumpCm} cm")
                                JumpStatMini("Passada", "${latestTest.approachJumpCm} cm")
                                JumpStatMini("Alcance", "${latestTest.attackReachCm} cm")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                SegmentedToggleBar(
                    options = listOf("Impulsão Vertical", "Força de Ataque"),
                    selectedIndex = volleySubSegment,
                    onSelect = { volleySubSegment = it }
                )
            }
        }

        // Lista de Exercícios (cards limpos, visuais e diretos)
        items(exercises, key = { it.exercise.id }) { adapted ->
            val lastLog = recentLogs.firstOrNull { it.exerciseId == adapted.exercise.id }
            DarkExerciseCard(
                adapted = adapted,
                lastLogText = lastLog?.let { "Última: ${it.weightKg} kg × ${it.reps} (RIR ${it.rir})" },
                onLogClick = { loggingExercise = adapted },
                onRecordVideoClick = { onOpenMovementAnalysis(adapted.exercise.name) }
            )
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }

    loggingExercise?.let { target ->
        LogSetDialog(
            exerciseName = target.exercise.name,
            onDismiss = { loggingExercise = null },
            onSave = { setNum, weight, reps, rir ->
                viewModel.logWorkoutSet(
                    category = currentCategory,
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
        JumpTestQuickDialog(
            onDismiss = { showJumpTestDialog = false },
            onSave = { vj, aj, reach, note ->
                viewModel.saveVolleyballTest(vj, aj, reach, note)
                showJumpTestDialog = false
            }
        )
    }
}

@Composable
private fun JumpStatMini(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SystemObsidian)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = MutedTextGray, fontSize = 10.sp)
        Text(value, color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
    }
}

@Composable
private fun DarkExerciseCard(
    adapted: AdaptedExercise,
    lastLogText: String?,
    onLogClick: () -> Unit,
    onRecordVideoClick: () -> Unit
) {
    val ex = adapted.exercise
    var showGuide by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.dp, SystemPanelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (ex.demoImageStartUrl.isNotBlank()) {
                    AsyncImage(
                        model = ex.demoImageStartUrl,
                        contentDescription = ex.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SystemPanelElevated)
                            .clickable { showGuide = true }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(ex.name, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(ex.muscleGroup, color = ManaPurpleGlow, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    if (lastLogText != null) {
                        Text(lastLogText, color = RankGoldOrange, fontSize = 11.sp)
                    } else {
                        Text("Descanso ${ex.restSeconds}s • RIR ${ex.rirTarget}", color = MutedTextGray, fontSize = 11.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(EnergeticOrange.copy(alpha = 0.18f))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text("${ex.defaultSets}×${ex.defaultReps}", color = RankGoldOrange, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }

            if (adapted.isAdapted && adapted.missingEquipmentNote != null) {
                Text("⚡ ${adapted.missingEquipmentNote}", color = RankGoldOrange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onLogClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Série", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { showGuide = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, SystemPanelBorder),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guia", color = PureWhite, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onRecordVideoClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vídeo", color = EnergeticOrange, fontSize = 12.sp)
                }
            }
        }
    }

    if (showGuide) {
        ExerciseGuideDialog(exercise = ex, onDismiss = { showGuide = false })
    }
}

@Composable
private fun JumpTestQuickDialog(
    onDismiss: () -> Unit,
    onSave: (verticalJump: Double, approachJump: Double, attackReach: Double, note: String) -> Unit
) {
    var vertical by remember { mutableStateOf("57") }
    var approach by remember { mutableStateOf("67") }
    var reach by remember { mutableStateOf("300") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = { Text("Teste de Impulsão — Vôlei", color = PureWhite) },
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
                    label = { Text("Passada de Ataque (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = reach,
                    onValueChange = { reach = it },
                    label = { Text("Alcance Máximo (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Observação") })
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
            ) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SystemTextGray) }
        }
    )
}
