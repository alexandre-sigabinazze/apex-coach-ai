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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.apexcoach.ai.data.model.RpgEngine
import com.apexcoach.ai.ui.components.DailyPhotoTimelineCard
import com.apexcoach.ai.ui.components.HunterAvatarPortrait
import com.apexcoach.ai.ui.components.SystemStatPill
import com.apexcoach.ai.ui.components.SystemWindowCard
import com.apexcoach.ai.ui.components.TrendLineChartCard
import com.apexcoach.ai.ui.theme.BorderGray
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.DarkGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SurfaceGray
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

@Composable
fun CoachDashboardScreen(
    viewModel: ApexCoachViewModel,
    onOpenJourney: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val health by viewModel.healthSnapshot.collectAsState()
    val advice by viewModel.coachAdvice.collectAsState()
    val measurements by viewModel.measurements.collectAsState()
    val volleyballTests by viewModel.volleyballTests.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    val levelInfo = remember(profile.totalXp, profile.rpgClass) {
        RpgEngine.calculateLevelInfo(profile.totalXp, profile.rpgClass)
    }

    var showMeasurementsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { _ ->
        viewModel.syncHealthConnect()
    }

    val latest = measurements.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Coach IA • ApexCoach", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "Visão integrada: dieta, academia, vôlei, wearables e evolução física.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row {
                    IconButton(onClick = {
                        viewModel.checkForAppUpdate()
                        showSettingsDialog = true
                    }) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = "Atualizar App", tint = EnergeticOrange)
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Configurações", tint = RoyalPurple)
                    }
                }
            }
        }

        // Card Solo Leveling [ STATUS DO CAÇADOR ] com Avatar RPG
        item {
            SystemWindowCard(
                systemHeader = "STATUS DO CAÇADOR",
                badgeText = if (levelInfo.canChooseClass) "CLASSE NV. 20!" else "NV. ${levelInfo.level}",
                modifier = Modifier.clickable { onOpenJourney() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HunterAvatarPortrait(
                        avatarId = profile.avatarId,
                        rank = levelInfo.rank,
                        size = 76.dp,
                        isSelected = true
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${profile.rpgClass.title} • ${levelInfo.rank.title}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RankGoldOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Fase ${levelInfo.stage.number}: ${levelInfo.stage.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SystemTextGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "EXP ${levelInfo.currentLevelXp} / ${levelInfo.xpForNextLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ManaPurpleGlow,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (levelInfo.canChooseClass) "TOQUE P/ ESCOLHER CLASSE →" else "ABRIR DUNGEONS →",
                        style = MaterialTheme.typography.labelSmall,
                        color = EnergeticOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { levelInfo.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = EnergeticOrange,
                    trackColor = SystemObsidian
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SystemStatPill("FOR", profile.statStr, Modifier.weight(1f))
                    SystemStatPill("AGI", profile.statAgi, Modifier.weight(1f))
                    SystemStatPill("VIT", profile.statVit, Modifier.weight(1f))
                    SystemStatPill("INT", profile.statInt, Modifier.weight(1f))
                    SystemStatPill("DES", profile.statDex, Modifier.weight(1f))
                    SystemStatPill("SOR", profile.statLuk, Modifier.weight(1f))
                }
            }
        }

        // Card Principal do Coach IA (Roxo)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EnergeticOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Análise do Coach IA",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(EnergeticOrange)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Prontidão ${advice?.readinessScore ?: 85}/100",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = advice?.headline ?: "Sincronize seus dados para receber ajustes personalizados.",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )

                    advice?.let { c ->
                        CoachAdviceRow("Dieta", c.nutritionAdjustment)
                        CoachAdviceRow("Hipertrofia", c.hypertrophyAdjustment)
                        CoachAdviceRow("Vôlei & Recuperação", c.volleyballAndRecoveryNote)
                        CoachAdviceRow("Composição Corporal", c.bodyCompositionTrend)
                    }

                    Button(
                        onClick = { viewModel.refreshCoachAdvice() },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnergeticOrange,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBusy) "Analisando indicadores..." else "Atualizar Recomendações do Coach")
                    }
                }
            }
        }

        // Integração Health Connect (Samsung Health, Fitbit, Xiaomi)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Watch, contentDescription = null, tint = RoyalPurple)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Health Connect", style = MaterialTheme.typography.titleMedium)
                                Text(health.sourceSummary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Text(
                            text = if (health.isConnected) "Conectado" else "Conectar",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (health.isConnected) RoyalPurple else EnergeticOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricTile("Passos", "${health.stepsToday}", Modifier.weight(1f))
                        MetricTile("Kcal Ativas", "${health.activeCaloriesToday}", Modifier.weight(1f))
                        MetricTile("FC Média", if (health.avgHeartRateBpm > 0) "${health.avgHeartRateBpm} bpm" else "--", Modifier.weight(1f))
                        MetricTile("Sono", if (health.sleepHoursLastNight > 0) "${health.sleepHoursLastNight}h" else "--", Modifier.weight(1f))
                    }

                    Text(
                        text = "${health.lastSyncedLabel} • Vôlei (7d): ${health.volleyballSessionsThisWeek} sessão(ões)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MediumGray
                    )

                    OutlinedButton(
                        onClick = {
                            if (viewModel.healthManager.isAvailable()) {
                                healthPermissionLauncher.launch(viewModel.healthManager.requiredPermissions)
                            } else {
                                showSettingsDialog = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoyalPurple),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Conectar / Sincronizar Samsung Health, Fitbit e Xiaomi")
                    }
                }
            }
        }

        // Indicadores: Bioimpedância + Adipômetro + Fita Métrica + Foto Diária
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = RoyalPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Acompanhamento Corporal & Foto Diária", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Balança de Bioimpedância • Adipômetro • Fita Métrica • Foto",
                                style = MaterialTheme.typography.labelSmall,
                                color = DarkGray
                            )
                        }
                    }

                    if (latest != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricTile("Peso", "${latest.weightKg ?: "-"} kg", Modifier.weight(1f))
                            MetricTile("Bio %G", "${latest.bioBodyFatPercent ?: "-"}%", Modifier.weight(1f))
                            MetricTile("Adipôm.", "${latest.caliperBodyFatPercent ?: "-"}%", Modifier.weight(1f))
                            MetricTile("Cintura", "${latest.waistCm ?: "-"} cm", Modifier.weight(1f))
                        }
                        Text(
                            text = "Massa Muscular: ${latest.skeletalMuscleKg ?: "-"} kg • Braço: ${latest.armCm ?: "-"} cm • Coxa: ${latest.thighCm ?: "-"} cm • Foto diária: ${if (latest.dailyPhotoPath != null) "Registrada" else "Pendente"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkGray
                        )
                    }

                    Button(
                        onClick = { showMeasurementsDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Registrar Bioimpedância, Adipômetro, Fita e Foto")
                    }
                }
            }
        }

        // Gráficos de Evolução (Peso, % Gordura e Impulsão no Vôlei) + Fotos Diárias
        item {
            val weightPoints = measurements.reversed().mapNotNull { m ->
                m.weightKg?.let { m.dateIso.takeLast(5) to it }
            }
            TrendLineChartCard(
                title = "Evolução de Peso",
                subtitle = "Balança de Bioimpedância",
                points = weightPoints,
                unit = "kg",
                lineColor = RoyalPurple
            )
        }

        item {
            val bfPoints = measurements.reversed().mapNotNull { m ->
                (m.caliperBodyFatPercent ?: m.bioBodyFatPercent)?.let { m.dateIso.takeLast(5) to it }
            }
            TrendLineChartCard(
                title = "Evolução % Gordura",
                subtitle = "Adipômetro (Jackson-Pollock) / Bioimpedância",
                points = bfPoints,
                unit = "%",
                lineColor = EnergeticOrange
            )
        }

        item {
            val jumpPoints = volleyballTests.reversed().map { t ->
                t.dateIso.takeLast(5) to t.approachJumpCm
            }
            TrendLineChartCard(
                title = "Impulsão no Vôlei (Passada de Ataque)",
                subtitle = "Evolução em centímetros",
                points = jumpPoints,
                unit = "cm",
                lineColor = RoyalPurple
            )
        }

        item {
            DailyPhotoTimelineCard(measurements = measurements)
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showMeasurementsDialog) {
        BodyMeasurementDialog(
            onDismiss = { showMeasurementsDialog = false },
            onSave = { data ->
                viewModel.saveBodyMeasurement(
                    weightKg = data.weightKg,
                    bioBodyFat = data.bioBodyFat,
                    skeletalMuscleKg = data.skeletalMuscleKg,
                    bodyWater = data.bodyWater,
                    visceralFat = data.visceralFat,
                    foldChest = data.foldChest,
                    foldAbdomen = data.foldAbdomen,
                    foldThigh = data.foldThigh,
                    waistCm = data.waistCm,
                    abdomenCm = data.abdomenCm,
                    chestCm = data.chestCm,
                    armCm = data.armCm,
                    thighCm = data.thighCm,
                    calfCm = data.calfCm,
                    dailyPhotoBitmap = data.dailyPhotoBitmap,
                    notes = data.notes
                )
                showMeasurementsDialog = false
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
private fun CoachAdviceRow(label: String, text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PureWhite.copy(alpha = 0.14f))
            .padding(10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = SoftOrange, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
    }
}

@Composable
private fun MetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceGray)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MediumGray)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.labelLarge, color = CharcoalGray, fontWeight = FontWeight.Bold)
    }
}
