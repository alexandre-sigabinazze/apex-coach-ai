package com.apexcoach.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.apexcoach.ai.data.model.ExecutionFeedbackLevel
import com.apexcoach.ai.data.model.ExerciseFeedbackEntity
import com.apexcoach.ai.data.model.ExperienceLevel
import com.apexcoach.ai.data.model.PlannedWorkoutDayEntity
import com.apexcoach.ai.data.model.TrainingGoal
import com.apexcoach.ai.data.model.WorkoutCategory
import com.apexcoach.ai.ui.components.ExerciseGuideDialog
import com.apexcoach.ai.ui.components.RestTimerBar
import com.apexcoach.ai.ui.components.SystemWindowCard
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MutedTextGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftGreen
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelElevated
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel
import java.time.LocalDate

private val shortDayNames = listOf(
    1 to "Seg",
    2 to "Ter",
    3 to "Qua",
    4 to "Qui",
    5 to "Sex",
    6 to "Sáb",
    7 to "Dom"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingHubScreen(
    viewModel: ApexCoachViewModel,
    onOpenGyms: () -> Unit,
    onOpenMovementAnalysis: (String) -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val activeGym by viewModel.activeGym.collectAsState()
    val plannedDays by viewModel.plannedWorkoutDays.collectAsState()
    val recentLogs by viewModel.recentWorkoutLogs.collectAsState()
    val feedbacks by viewModel.exerciseFeedbacks.collectAsState()
    val volleyballTests by viewModel.volleyballTests.collectAsState()
    val activeSessionDay by viewModel.activeSessionDay.collectAsState()
    val restTotal by viewModel.restTotalSeconds.collectAsState()
    val restRemaining by viewModel.restRemainingSeconds.collectAsState()
    val restRunning by viewModel.isRestRunning.collectAsState()

    val todayIso = LocalDate.now().toString()
    val todayDow = LocalDate.now().dayOfWeek.value

    var showInterview by remember(profile.hasCompletedWorkoutInterview, plannedDays) {
        mutableStateOf(!profile.hasCompletedWorkoutInterview || plannedDays.isEmpty())
    }
    var selectedDayOfWeek by remember { mutableIntStateOf(todayDow) }
    var showTimerManually by remember { mutableStateOf(false) }
    var loggingTarget by remember { mutableStateOf<Pair<AdaptedExercise, Double>?>(null) }
    var feedbackTarget by remember { mutableStateOf<Pair<AdaptedExercise, Double>?>(null) }
    var showJumpTestDialog by remember { mutableStateOf(false) }

    // 1) Fluxo de Entrevista Inicial / Refazer Entrevista
    if (showInterview) {
        WorkoutInterviewContent(
            initialGoal = profile.goal,
            initialExperience = profile.experienceLevel,
            initialDays = profile.trainingDaysSet().ifEmpty { setOf(1, 3, 5) },
            initialVolley = profile.includeVolleyballPlan,
            initialAbs = profile.includeAbsPlan,
            initialCautions = profile.jointCautions,
            canCancel = profile.hasCompletedWorkoutInterview && plannedDays.isNotEmpty(),
            onCancel = { showInterview = false },
            onComplete = { goal, exp, days, includeVolley, includeAbs, cautions ->
                viewModel.completeWorkoutInterview(goal, exp, days, includeVolley, includeAbs, cautions)
                showInterview = false
                selectedDayOfWeek = if (todayDow in days) todayDow else days.minOrNull() ?: todayDow
            }
        )
        return
    }

    val planByDay = remember(plannedDays) { plannedDays.associateBy { it.dayOfWeek } }
    val currentDisplayDay = activeSessionDay ?: selectedDayOfWeek
    val currentPlan = planByDay[currentDisplayDay]
    val adaptedExercises = remember(currentPlan, activeGym) {
        currentPlan?.let { viewModel.getAdaptedPlannedExercises(it) } ?: emptyList()
    }
    val isSessionActive = activeSessionDay != null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabeçalho
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isSessionActive) "Treino em Andamento" else "Treinos",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = if (isSessionActive) "Registre as séries e dê feedback ao final" else "${plannedDays.size} dias planejados • ${profile.experienceLevel.label}",
                        color = SystemTextGray,
                        fontSize = 12.sp
                    )
                }
                Row {
                    if (!isSessionActive) {
                        IconButton(onClick = { showInterview = true }) {
                            Icon(Icons.Default.EditNote, contentDescription = "Refazer Entrevista", tint = ManaPurpleGlow)
                        }
                    }
                    IconButton(onClick = { showTimerManually = !showTimerManually }) {
                        Icon(
                            Icons.Default.Timer,
                            contentDescription = "Cronômetro",
                            tint = if (restRunning || showTimerManually) EnergeticOrange else SystemTextGray
                        )
                    }
                }
            }
        }

        // Seletor compacto da Academia Ativa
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
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(activeGym?.name ?: "Selecionar Academia", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${activeGym?.equipmentSet()?.size ?: 0} aparelhos • treino adaptado", color = SystemTextGray, fontSize = 11.sp)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Trocar", color = ManaPurpleGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = ManaPurpleGlow, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Cronômetro sob demanda ou automático durante treino ativo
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

        // Seletor dos 7 dias da semana (Hoje + Próximos Dias) — oculto apenas se estiver no meio do treino ativo
        if (!isSessionActive) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    shortDayNames.forEach { (dow, shortName) ->
                        val hasPlan = dow in planByDay
                        val selected = selectedDayOfWeek == dow
                        val isToday = dow == todayDow
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        selected -> RoyalPurple
                                        hasPlan -> SystemPanelGray
                                        else -> SystemObsidian
                                    }
                                )
                                .border(
                                    width = if (isToday) 1.5.dp else 1.dp,
                                    color = if (isToday) EnergeticOrange else if (selected) ManaPurpleGlow else SystemPanelBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedDayOfWeek = dow }
                                .padding(vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = shortName,
                                color = if (selected || hasPlan) PureWhite else MutedTextGray,
                                fontWeight = if (selected || isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (hasPlan) EnergeticOrange else SystemPanelBorder)
                            )
                        }
                    }
                }
            }
        }

        // Card Principal do Dia Selecionado (Planejamento ou Sessão Ativa)
        item {
            if (currentPlan != null) {
                val dayName = shortDayNames.firstOrNull { it.first == currentDisplayDay }?.second ?: ""
                val doneCount = adaptedExercises.count { adapted ->
                    feedbacks.any { it.dateIso == todayIso && it.exerciseId == adapted.exercise.id }
                }

                SystemWindowCard(
                    systemHeader = if (isSessionActive) "RAID EM ANDAMENTO • $dayName" else if (currentDisplayDay == todayDow) "TREINO DE HOJE • $dayName" else "PRÓXIMO TREINO • $dayName",
                    badgeText = if (isSessionActive) "$doneCount / ${adaptedExercises.size} FEITOS" else "~${currentPlan.estimatedMinutes} MIN",
                    accentOrange = isSessionActive
                ) {
                    Text(currentPlan.title, color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(currentPlan.focusSummary, color = SystemTextGray, fontSize = 13.sp)
                    if (profile.jointCautions.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("⚠ Atenção: ${profile.jointCautions}", color = RankGoldOrange, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (!isSessionActive) {
                        Button(
                            onClick = { viewModel.startWorkoutSession(currentDisplayDay) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentDisplayDay == todayDow) "INICIAR TREINO DE HOJE" else "INICIAR ESTE TREINO AGORA",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    } else {
                        Button(
                            onClick = { viewModel.finishWorkoutSession() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("FINALIZAR TREINO DO DIA (+120 XP)", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else {
                // Dia de Descanso
                val nextPlanned = plannedDays.firstOrNull { it.dayOfWeek > currentDisplayDay } ?: plannedDays.firstOrNull()
                val nextDayLabel = shortDayNames.firstOrNull { it.first == nextPlanned?.dayOfWeek }?.second ?: ""
                SystemWindowCard(
                    systemHeader = "DIA DE DESCANSO",
                    badgeText = "RECUPERAÇÃO"
                ) {
                    Text("Sem treino previsto para este dia.", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = nextPlanned?.let { "Próximo treino: $nextDayLabel — ${it.title}." }
                            ?: "Refaça a entrevista para definir seus dias de treino.",
                        color = SystemTextGray,
                        fontSize = 13.sp
                    )
                    if (nextPlanned != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { selectedDayOfWeek = nextPlanned.dayOfWeek },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ManaPurpleGlow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ver Próximo Treino ($nextDayLabel)", color = ManaPurpleGlow)
                        }
                    }
                }
            }
        }

        // Lista de Exercícios Previstos (ou em execução com Registro + Feedback)
        if (currentPlan != null) {
            items(adaptedExercises, key = { it.exercise.id }) { adapted ->
                val ex = adapted.exercise
                val suggestedKg = viewModel.getSuggestedLoadKg(ex)
                val todaySetsCount = recentLogs.count { it.dateIso == todayIso && it.exerciseId == ex.id }
                val todayFeedback = feedbacks.firstOrNull { it.dateIso == todayIso && it.exerciseId == ex.id }
                val lastFeedback = feedbacks.firstOrNull { it.exerciseId == ex.id }

                PlannedExerciseCard(
                    adapted = adapted,
                    suggestedLoadKg = suggestedKg,
                    setsDoneToday = todaySetsCount,
                    isSessionActive = isSessionActive,
                    todayFeedback = todayFeedback,
                    lastFeedback = lastFeedback,
                    onLogSetClick = { loggingTarget = adapted to suggestedKg },
                    onFeedbackClick = { feedbackTarget = adapted to suggestedKg },
                    onRecordVideoClick = { onOpenMovementAnalysis(ex.name) }
                )
            }
        }

        // Card compacto de Marcas de Impulsão (se vôlei estiver no plano)
        if (profile.includeVolleyballPlan && !isSessionActive) {
            item {
                val latestTest = volleyballTests.firstOrNull()
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                    border = BorderStroke(1.dp, SystemPanelBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SportsVolleyball, contentDescription = null, tint = EnergeticOrange)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Impulsão Vôlei", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = latestTest?.let { "Parado ${it.verticalJumpCm} cm • Passada ${it.approachJumpCm} cm" }
                                        ?: "Registre sua marca de salto vertical",
                                    color = SystemTextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        TextButton(onClick = { showJumpTestDialog = true }) {
                            Text("+ Teste", color = RankGoldOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }

    // Dialog de Registro de Série (já pré-preenchido com Carga Sugerida e Nº da Série!)
    loggingTarget?.let { (adapted, suggestedKg) ->
        val ex = adapted.exercise
        val nextSetNum = recentLogs.count { it.dateIso == todayIso && it.exerciseId == ex.id } + 1
        val defaultReps = ex.defaultReps.filter { it.isDigit() }.take(2).toIntOrNull()?.coerceIn(4, 25) ?: 10
        SmartLogSetDialog(
            exerciseName = ex.name,
            suggestedSetNum = nextSetNum,
            suggestedLoadKg = suggestedKg,
            suggestedReps = defaultReps,
            targetRepsLabel = "${ex.defaultSets}× ${ex.defaultReps} (RIR ${ex.rirTarget})",
            onDismiss = { loggingTarget = null },
            onSave = { setNum, weight, reps, rir ->
                viewModel.logWorkoutSet(
                    category = currentPlan?.category ?: WorkoutCategory.HYPERTROPHY,
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    setNumber = setNum,
                    weightKg = weight,
                    reps = reps,
                    rir = rir
                )
                viewModel.startRestTimer(ex.restSeconds)
                loggingTarget = null
            }
        )
    }

    // Dialog de Feedback de Execução do Exercício
    feedbackTarget?.let { (adapted, suggestedKg) ->
        val ex = adapted.exercise
        val lastWeightToday = recentLogs.firstOrNull { it.dateIso == todayIso && it.exerciseId == ex.id }?.weightKg ?: suggestedKg
        ExerciseFeedbackDialog(
            exerciseName = ex.name,
            usedWeightKg = lastWeightToday,
            onDismiss = { feedbackTarget = null },
            onSave = { fbLevel, note ->
                viewModel.submitExerciseFeedback(
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    feedback = fbLevel,
                    lastUsedWeightKg = lastWeightToday,
                    note = note
                )
                feedbackTarget = null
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutInterviewContent(
    initialGoal: TrainingGoal,
    initialExperience: ExperienceLevel,
    initialDays: Set<Int>,
    initialVolley: Boolean,
    initialAbs: Boolean,
    initialCautions: String,
    canCancel: Boolean,
    onCancel: () -> Unit,
    onComplete: (TrainingGoal, ExperienceLevel, Set<Int>, Boolean, Boolean, String) -> Unit
) {
    var goal by remember { mutableStateOf(initialGoal) }
    var experience by remember { mutableStateOf(initialExperience) }
    var selectedDays by remember { mutableStateOf(initialDays) }
    var includeVolley by remember { mutableStateOf(initialVolley) }
    var includeAbs by remember { mutableStateOf(initialAbs) }
    var cautions by remember { mutableStateOf(initialCautions) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Entrevista de Treino", style = MaterialTheme.typography.headlineLarge)
                if (canCancel) {
                    TextButton(onClick = onCancel) { Text("Voltar", color = SystemTextGray) }
                }
            }
            Text(
                "Responda rápido para eu montar seu plano semanal com exercícios, repetições e cargas sugeridas.",
                color = SystemTextGray,
                fontSize = 13.sp
            )
        }

        item {
            SystemWindowCard(systemHeader = "1 • OBJETIVO PRINCIPAL") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrainingGoal.entries.forEach { opt ->
                        FilterChip(
                            selected = goal == opt,
                            onClick = { goal = opt },
                            label = { Text(opt.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalPurple,
                                selectedLabelColor = PureWhite,
                                containerColor = SystemObsidian,
                                labelColor = SystemTextGray
                            )
                        )
                    }
                }
            }
        }

        item {
            SystemWindowCard(systemHeader = "2 • NÍVEL DE EXPERIÊNCIA") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExperienceLevel.entries.forEach { exp ->
                        FilterChip(
                            selected = experience == exp,
                            onClick = { experience = exp },
                            label = { Text(exp.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnergeticOrange,
                                selectedLabelColor = PureWhite,
                                containerColor = SystemObsidian,
                                labelColor = SystemTextGray
                            )
                        )
                    }
                }
            }
        }

        item {
            SystemWindowCard(
                systemHeader = "3 • DIAS QUE VOCÊ VAI TREINAR",
                badgeText = "${selectedDays.size} DIAS"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    shortDayNames.forEach { (dow, label) ->
                        val active = dow in selectedDays
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) EnergeticOrange else SystemObsidian)
                                .border(1.dp, if (active) RankGoldOrange else SystemPanelBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedDays = if (active) selectedDays - dow else selectedDays + dow
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (active) PureWhite else SystemTextGray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            SystemWindowCard(systemHeader = "4 • ESPECÍFICOS & CUIDADOS") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Incluir Treino de Vôlei", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Impulsão vertical, pliometria e força de ataque", color = SystemTextGray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = includeVolley,
                        onCheckedChange = { includeVolley = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = EnergeticOrange)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Incluir Abdômen & Core", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("4 padrões funcionais + estabilidade no salto", color = SystemTextGray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = includeAbs,
                        onCheckedChange = { includeAbs = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = RoyalPurple)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = cautions,
                    onValueChange = { cautions = it },
                    label = { Text("Alguma dor ou cuidado? (ex: ombro, joelho)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Button(
                onClick = { onComplete(goal, experience, selectedDays, includeVolley, includeAbs, cautions) },
                enabled = selectedDays.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("[ GERAR MEU PLANO SEMANAL ]", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }
}

@Composable
private fun PlannedExerciseCard(
    adapted: AdaptedExercise,
    suggestedLoadKg: Double,
    setsDoneToday: Int,
    isSessionActive: Boolean,
    todayFeedback: ExerciseFeedbackEntity?,
    lastFeedback: ExerciseFeedbackEntity?,
    onLogSetClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onRecordVideoClick: () -> Unit
) {
    val ex = adapted.exercise
    var showGuide by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (todayFeedback != null) SoftGreen else SystemPanelGray
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (todayFeedback != null) SuccessGreen.copy(alpha = 0.65f) else SystemPanelBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Alvo: ${ex.defaultSets}× ${ex.defaultReps}",
                            color = PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (suggestedLoadKg > 0) "• Sugerido: ${suggestedLoadKg.toInt()} kg" else "• Peso Corporal",
                            color = RankGoldOrange,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (adapted.isAdapted && adapted.missingEquipmentNote != null) {
                Text("⚡ ${adapted.missingEquipmentNote}", color = RankGoldOrange, fontSize = 11.sp)
            }

            if (todayFeedback != null) {
                Text(
                    text = "✓ Feedback de hoje: ${todayFeedback.feedback.emoji} ${todayFeedback.feedback.label}",
                    color = SuccessGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            } else if (lastFeedback != null) {
                Text(
                    text = "Último feedback: ${lastFeedback.feedback.emoji} ${lastFeedback.feedback.summaryTip}",
                    color = SystemTextGray,
                    fontSize = 11.sp
                )
            }

            if (isSessionActive) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onLogSetClick,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Série ($setsDoneToday/${ex.defaultSets})", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onFeedbackClick,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text(if (todayFeedback != null) "Editar Feedback" else "Feedback ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showGuide = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SystemPanelBorder),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Guia / Vídeo", color = PureWhite, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onRecordVideoClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ManaPurpleGlow.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = ManaPurpleGlow, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Analisar Vídeo IA", color = ManaPurpleGlow, fontSize = 11.sp)
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showGuide = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SystemPanelBorder),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Como Fazer / Dicas", color = PureWhite, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onRecordVideoClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gravar Vídeo", color = EnergeticOrange, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showGuide) {
        ExerciseGuideDialog(exercise = ex, onDismiss = { showGuide = false })
    }
}

@Composable
private fun SmartLogSetDialog(
    exerciseName: String,
    suggestedSetNum: Int,
    suggestedLoadKg: Double,
    suggestedReps: Int,
    targetRepsLabel: String,
    onDismiss: () -> Unit,
    onSave: (setNum: Int, weightKg: Double, reps: Int, rir: Int) -> Unit
) {
    var setNum by remember { mutableStateOf(suggestedSetNum.toString()) }
    var weight by remember { mutableStateOf(if (suggestedLoadKg > 0) suggestedLoadKg.toInt().toString() else "0") }
    var reps by remember { mutableStateOf(suggestedReps.toString()) }
    var rir by remember { mutableStateOf("2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = {
            Column {
                Text(exerciseName, color = PureWhite, style = MaterialTheme.typography.titleMedium)
                Text("Meta: $targetRepsLabel", color = RankGoldOrange, fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = setNum,
                        onValueChange = { setNum = it },
                        label = { Text("Série nº") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Carga (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        label = { Text("Repetições") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rir,
                        onValueChange = { rir = it },
                        label = { Text("RIR (0–4)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        setNum.toIntOrNull() ?: suggestedSetNum,
                        weight.replace(",", ".").toDoubleOrNull() ?: suggestedLoadKg,
                        reps.toIntOrNull() ?: suggestedReps,
                        rir.toIntOrNull() ?: 2
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) { Text("Salvar Série") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SystemTextGray) }
        }
    )
}

@Composable
private fun ExerciseFeedbackDialog(
    exerciseName: String,
    usedWeightKg: Double,
    onDismiss: () -> Unit,
    onSave: (ExecutionFeedbackLevel, String) -> Unit
) {
    var selected by remember { mutableStateOf(ExecutionFeedbackLevel.IDEAL) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = {
            Column {
                Text("[ FEEDBACK DE EXECUÇÃO ]", color = ManaPurpleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text("$exerciseName (${usedWeightKg.toInt()} kg)", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Como foi executar este exercício?", color = SystemTextGray, fontSize = 13.sp)
                ExecutionFeedbackLevel.entries.forEach { level ->
                    val isSelected = selected == level
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) RoyalPurple.copy(alpha = 0.35f) else SystemObsidian
                        ),
                        border = BorderStroke(1.dp, if (isSelected) EnergeticOrange else SystemPanelBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = level }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${level.emoji} ${level.label}", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(level.summaryTip, color = SystemTextGray, fontSize = 11.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Observação (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selected, note) },
                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange)
            ) { Text("Salvar Feedback") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SystemTextGray) }
        }
    )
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
                OutlinedTextField(value = vertical, onValueChange = { vertical = it }, label = { Text("Salto Vertical Parado (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = approach, onValueChange = { approach = it }, label = { Text("Passada de Ataque (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = reach, onValueChange = { reach = it }, label = { Text("Alcance Máximo (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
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
