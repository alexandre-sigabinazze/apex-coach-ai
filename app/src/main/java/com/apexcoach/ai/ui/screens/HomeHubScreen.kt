package com.apexcoach.ai.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import com.apexcoach.ai.data.model.RpgEngine
import com.apexcoach.ai.ui.components.BentoMetricCard
import com.apexcoach.ai.ui.components.HunterAvatarPortrait
import com.apexcoach.ai.ui.components.SystemWindowCard
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MutedTextGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelElevated
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel
import java.time.LocalDate

@Composable
fun HomeHubScreen(
    viewModel: ApexCoachViewModel,
    onNavigateTab: (String) -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val todayMeals by viewModel.todayMeals.collectAsState()
    val recentWorkouts by viewModel.recentWorkoutLogs.collectAsState()
    val measurements by viewModel.measurements.collectAsState()
    val weeklySchedule by viewModel.weeklySchedule.collectAsState()
    val health by viewModel.healthSnapshot.collectAsState()
    val advice by viewModel.coachAdvice.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    val levelInfo = remember(profile.totalXp, profile.rpgClass) {
        RpgEngine.calculateLevelInfo(profile.totalXp, profile.rpgClass)
    }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showCoachDetailDialog by remember { mutableStateOf(false) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { _ ->
        viewModel.syncHealthConnect()
    }

    val todayIso = LocalDate.now().toString()
    val todayDow = LocalDate.now().dayOfWeek.value
    val todaySports = remember(weeklySchedule, todayDow) {
        weeklySchedule.filter { it.dayOfWeek == todayDow }
    }

    val totalKcal = todayMeals.sumOf { it.calories }
    val totalProtein = todayMeals.sumOf { it.proteinG }

    val mealQuestDone = todayMeals.isNotEmpty()
    val workoutQuestDone = recentWorkouts.any { it.dateIso == todayIso }
    val bodyQuestDone = measurements.any { it.dateIso == todayIso }
    val healthQuestDone = health.isConnected
    val completedQuests = listOf(mealQuestDone, workoutQuestDone, bodyQuestDone, healthQuestDone).count { it }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header do Caçador (compacto, limpo e com identidade forte)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTab("evolution") },
                verticalAlignment = Alignment.CenterVertically
            ) {
                HunterAvatarPortrait(
                    avatarId = profile.avatarId,
                    rank = levelInfo.rank,
                    size = 58.dp,
                    isSelected = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )
                    Text(
                        text = "${profile.rpgClass.title} • Nv. ${levelInfo.level} • Fase ${levelInfo.stage.number}",
                        color = RankGoldOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = { levelInfo.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EnergeticOrange,
                        trackColor = SystemPanelElevated
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(onClick = {
                    viewModel.checkForAppUpdate()
                    showSettingsDialog = true
                }) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = "Atualizar", tint = EnergeticOrange)
                }
                IconButton(onClick = { showSettingsDialog = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Configurações", tint = SystemTextGray)
                }
            }
        }

        // Alerta épico se atingiu Nível 20 (Mudança de Classe estilo Ragnarok)
        if (levelInfo.canChooseClass) {
            item {
                SystemWindowCard(
                    systemHeader = "DESPERTAR DE CLASSE",
                    badgeText = "NV. 20!",
                    accentOrange = true,
                    modifier = Modifier.clickable { onNavigateTab("evolution") }
                ) {
                    Text(
                        text = "Você deixou de ser Aprendiz! Toque para escolher sua Classe (Espadachim, Arqueiro, Gatuno, Noviço, Mago ou Mercador).",
                        color = PureWhite,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // [ QUEST DIÁRIA ] — Guia a jornada do dia com 1 toque para cada ação
        item {
            SystemWindowCard(
                systemHeader = "QUEST DIÁRIA",
                badgeText = "$completedQuests / 4"
            ) {
                QuestActionRow(
                    title = "Registrar refeição (Foto IA ou Liv Up)",
                    xp = "+45 XP",
                    done = mealQuestDone,
                    onClick = { onNavigateTab("nutrition") }
                )
                QuestActionRow(
                    title = "Completar série de treino",
                    xp = "+35 XP",
                    done = workoutQuestDone,
                    onClick = { onNavigateTab("training") }
                )
                QuestActionRow(
                    title = "Registrar corpo / foto diária",
                    xp = "+100 XP",
                    done = bodyQuestDone,
                    onClick = { onNavigateTab("evolution") }
                )
                QuestActionRow(
                    title = "Sincronizar Samsung / Fitbit / Xiaomi",
                    xp = "+30 XP",
                    done = healthQuestDone,
                    onClick = {
                        if (viewModel.healthManager.isAvailable()) {
                            healthPermissionLauncher.launch(viewModel.healthManager.requiredPermissions)
                        } else {
                            showSettingsDialog = true
                        }
                    }
                )
            }
        }

        // Bento Grid 2x2 — Resumo vivo e escaneável (sem paredes de texto)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoMetricCard(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Calorias",
                        value = "$totalKcal",
                        sublabel = "meta ${profile.calorieTarget} • ${totalProtein}g P",
                        accent = EnergeticOrange,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab("nutrition") }
                    )
                    BentoMetricCard(
                        icon = Icons.Default.FitnessCenter,
                        label = "Treino Hoje",
                        value = todaySports.firstOrNull()?.sport?.label ?: "Hipertrofia",
                        sublabel = todaySports.firstOrNull()?.let { "${it.sport.emoji} às ${it.timeText}" } ?: profile.split.label.substringBefore(" ("),
                        accent = ManaPurpleGlow,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab("training") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoMetricCard(
                        icon = Icons.Default.Watch,
                        label = "Wearables",
                        value = if (health.isConnected) "${health.stepsToday}" else "Conectar",
                        sublabel = if (health.isConnected) "passos • sono ${health.sleepHoursLastNight}h" else "Samsung • Fitbit • Xiaomi",
                        accent = ManaPurpleGlow,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (viewModel.healthManager.isAvailable()) {
                                healthPermissionLauncher.launch(viewModel.healthManager.requiredPermissions)
                            } else {
                                showSettingsDialog = true
                            }
                        }
                    )
                    BentoMetricCard(
                        icon = Icons.Default.AutoAwesome,
                        label = "Prontidão IA",
                        value = "${advice?.readinessScore ?: 85}/100",
                        sublabel = if (isBusy) "analisando..." else "ver leitura do Coach",
                        accent = EnergeticOrange,
                        modifier = Modifier.weight(1f),
                        onClick = { showCoachDetailDialog = true }
                    )
                }
            }
        }

        // Insight compacto do Coach IA (1 resumo direto + botão para expandir)
        item {
            SystemWindowCard(
                systemHeader = "DIRETRIZ DO COACH IA",
                badgeText = advice?.generatedAt ?: "AO VIVO",
                modifier = Modifier.clickable { showCoachDetailDialog = true }
            ) {
                Text(
                    text = advice?.headline ?: "Plano do dia calibrado para ${profile.goal.label}",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = advice?.nutritionAdjustment ?: "Toque para ver os ajustes completos de dieta, hipertrofia e vôlei.",
                    color = SystemTextGray,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ver análise completa →",
                        color = RankGoldOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    TextButton(
                        onClick = { viewModel.refreshCoachAdvice() },
                        enabled = !isBusy
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = ManaPurpleGlow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBusy) "Atualizando..." else "Recalcular", color = ManaPurpleGlow, fontSize = 12.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }

    if (showCoachDetailDialog) {
        AlertDialog(
            onDismissRequest = { showCoachDetailDialog = false },
            containerColor = SystemPanelGray,
            title = {
                Text("[ ANÁLISE COMPLETA DO COACH ]", color = ManaPurpleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    advice?.let { c ->
                        CoachDetailBlock("NUTRIÇÃO", c.nutritionAdjustment)
                        CoachDetailBlock("HIPERTROFIA", c.hypertrophyAdjustment)
                        CoachDetailBlock("VÔLEI & RECUPERAÇÃO", c.volleyballAndRecoveryNote)
                        CoachDetailBlock("COMPOSIÇÃO CORPORAL", c.bodyCompositionTrend)
                    } ?: Text("Sem análise ainda.", color = SystemTextGray)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.refreshCoachAdvice() },
                    colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange)
                ) { Text("Atualizar IA") }
            },
            dismissButton = {
                TextButton(onClick = { showCoachDetailDialog = false }) {
                    Text("Fechar", color = SystemTextGray)
                }
            }
        )
    }

    if (showSettingsDialog) {
        val currentKey by viewModel.geminiApiKey.collectAsState()
        val updateState by viewModel.updateState.collectAsState()
        SettingsDialog(
            currentApiKey = currentKey,
            updateState = updateState,
            onCheckUpdate = { viewModel.checkForAppUpdate() },
            onInstallUpdate = { url, ver -> viewModel.downloadAndInstallUpdate(url, ver) },
            onDismiss = { showSettingsDialog = false },
            onSaveApiKey = {
                viewModel.saveGeminiApiKey(it)
                showSettingsDialog = false
            }
        )
    }
}

@Composable
private fun QuestActionRow(
    title: String,
    xp: String,
    done: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (done) SuccessGreen else ManaPurpleGlow,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = if (done) MutedTextGray else PureWhite,
                fontSize = 13.sp,
                fontWeight = if (done) FontWeight.Normal else FontWeight.Medium
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (done) "FEITO" else xp,
                color = if (done) SuccessGreen else RankGoldOrange,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
            if (!done) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MutedTextGray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun CoachDetailBlock(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SystemObsidian)
            .padding(12.dp)
    ) {
        Text(title, color = RankGoldOrange, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(body, color = PureWhite, style = MaterialTheme.typography.bodyMedium)
    }
}
