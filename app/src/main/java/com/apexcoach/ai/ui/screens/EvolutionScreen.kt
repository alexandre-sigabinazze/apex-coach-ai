package com.apexcoach.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexcoach.ai.data.model.HunterAvatar
import com.apexcoach.ai.data.model.RpgClass
import com.apexcoach.ai.data.model.RpgEngine
import com.apexcoach.ai.ui.components.BentoMetricCard
import com.apexcoach.ai.ui.components.DailyPhotoTimelineCard
import com.apexcoach.ai.ui.components.HunterAvatarPortrait
import com.apexcoach.ai.ui.components.SegmentedToggleBar
import com.apexcoach.ai.ui.components.SystemStatPill
import com.apexcoach.ai.ui.components.SystemWindowCard
import com.apexcoach.ai.ui.components.TrendLineChartCard
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

@Composable
fun EvolutionScreen(viewModel: ApexCoachViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val measurements by viewModel.measurements.collectAsState()
    val volleyballTests by viewModel.volleyballTests.collectAsState()
    val xpEvents by viewModel.xpEvents.collectAsState()

    val levelInfo = remember(profile.totalXp, profile.rpgClass) {
        RpgEngine.calculateLevelInfo(profile.totalXp, profile.rpgClass)
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Status & Fases, 1 = Corpo & Fotos
    var showClassDialog by remember { mutableStateOf(false) }
    var showMeasurementDialog by remember { mutableStateOf(false) }

    val latest = measurements.firstOrNull()
    val latestJump = volleyballTests.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Evolução", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(10.dp))
            SegmentedToggleBar(
                options = listOf("Status & Fases", "Corpo & Fotos"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }

        if (selectedTab == 0) {
            // [ JANELA DE STATUS ] + Avatar + Troca Rápida
            item {
                SystemWindowCard(
                    systemHeader = "JANELA DE STATUS",
                    badgeText = "${levelInfo.rank.badge} • NV. ${levelInfo.level}"
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HunterAvatarPortrait(
                            avatarId = profile.avatarId,
                            rank = levelInfo.rank,
                            size = 82.dp,
                            isSelected = true
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                            Text(
                                text = "${profile.rpgClass.title.uppercase()} • ${levelInfo.rank.title}",
                                color = RankGoldOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Fase ${levelInfo.stage.number}: ${levelInfo.stage.name}",
                                color = SystemTextGray,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("EXP ATUAL", color = ManaPurpleGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("${levelInfo.currentLevelXp} / ${levelInfo.xpForNextLevel} XP", color = RankGoldOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Avatar:", color = SystemTextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HunterAvatar.entries.forEach { av ->
                            val active = profile.avatarId == av.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { viewModel.updateAvatar(av.id) }
                            ) {
                                HunterAvatarPortrait(
                                    avatarId = av.id,
                                    size = if (active) 54.dp else 46.dp,
                                    isSelected = active
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(av.label, color = if (active) RankGoldOrange else SystemTextGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Mudança de Classe (Lv 20 Ragnarok)
            item {
                SystemWindowCard(
                    systemHeader = "DESPERTAR DE CLASSE • NV. 20",
                    badgeText = if (levelInfo.canChooseClass) "LIBERADO" else profile.rpgClass.title.uppercase(),
                    accentOrange = levelInfo.canChooseClass
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EnergeticOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                levelInfo.canChooseClass -> "Nível 20 alcançado! Escolha sua Classe estilo Ragnarok."
                                profile.rpgClass == RpgClass.NOVICE -> "Faltam ${RpgEngine.CLASS_CHANGE_LEVEL - levelInfo.level} níveis para escolher entre Espadachim, Arqueiro, Gatuno, Noviço, Mago ou Mercador."
                                else -> profile.rpgClass.bonusDescription
                            },
                            color = SystemTextGray,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (levelInfo.canChooseClass) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showClassDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("[ ESCOLHER CLASSE ]", fontWeight = FontWeight.ExtraBold) }
                    }
                }
            }

            // Mapa de Fases / Dungeons
            item {
                Text(
                    text = "[ MAPA DE FASES / DUNGEONS ]",
                    color = ManaPurpleGlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp
                )
            }

            items(RpgEngine.stages, key = { it.number }) { stage ->
                val isCompleted = levelInfo.level > stage.maxLevel
                val isCurrent = levelInfo.stage.number == stage.number
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) RoyalPurple.copy(alpha = 0.3f) else SystemPanelGray
                    ),
                    border = BorderStroke(
                        width = if (isCurrent) 1.8.dp else 1.dp,
                        color = when {
                            isCurrent -> EnergeticOrange
                            isCompleted -> ManaPurpleGlow
                            else -> SystemPanelBorder
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                isCompleted -> Icons.Default.CheckCircle
                                isCurrent -> Icons.Default.EmojiEvents
                                else -> Icons.Default.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                isCompleted -> SuccessGreen
                                isCurrent -> EnergeticOrange
                                else -> SystemTextGray.copy(alpha = 0.45f)
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Fase ${stage.number} — ${stage.name}", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(stage.description, style = MaterialTheme.typography.bodyMedium, color = SystemTextGray)
                        }
                        Text(
                            text = "NV ${stage.minLevel}+",
                            color = if (isCurrent) EnergeticOrange else ManaPurpleGlow,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (xpEvents.isNotEmpty()) {
                item {
                    Text(
                        text = "[ LOG DE XP RECENTE ]",
                        color = ManaPurpleGlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        letterSpacing = 1.2.sp
                    )
                }
                items(xpEvents.take(6), key = { it.id }) { ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SystemPanelGray)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ev.actionLabel, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        Text(
                            text = if (ev.xpEarned > 0) "+${ev.xpEarned} XP" else "MARCO",
                            color = RankGoldOrange,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            // Segmento 1: Corpo, Bioimpedância, Adipômetro, Fita e Fotos Diárias
            item {
                Button(
                    onClick = { showMeasurementDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar Bioimpedância, Adipômetro, Fita & Foto", fontWeight = FontWeight.Bold)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoMetricCard(
                            icon = Icons.Default.MonitorWeight,
                            label = "Peso Atual",
                            value = "${latest?.weightKg ?: profile.weightKg} kg",
                            sublabel = "músculo: ${latest?.skeletalMuscleKg ?: "-"} kg",
                            accent = ManaPurpleGlow,
                            modifier = Modifier.weight(1f)
                        )
                        BentoMetricCard(
                            icon = Icons.Default.AutoAwesome,
                            label = "% Gordura",
                            value = "${latest?.caliperBodyFatPercent ?: latest?.bioBodyFatPercent ?: "-"}%",
                            sublabel = "adipômetro / bio",
                            accent = EnergeticOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoMetricCard(
                            icon = Icons.Default.Straighten,
                            label = "Fita Métrica",
                            value = "${latest?.waistCm ?: "-"} cm",
                            sublabel = "cintura • braço ${latest?.armCm ?: "-"} cm",
                            accent = ManaPurpleGlow,
                            modifier = Modifier.weight(1f)
                        )
                        BentoMetricCard(
                            icon = Icons.Default.SportsVolleyball,
                            label = "Impulsão",
                            value = "${latestJump?.approachJumpCm ?: "-"} cm",
                            sublabel = "alcance ${latestJump?.attackReachCm ?: "-"} cm",
                            accent = EnergeticOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                val weightPoints = measurements.reversed().mapNotNull { m ->
                    m.weightKg?.let { m.dateIso.takeLast(5) to it }
                }
                TrendLineChartCard(
                    title = "Evolução de Peso",
                    subtitle = "Balança de Bioimpedância",
                    points = weightPoints,
                    unit = "kg",
                    lineColor = ManaPurpleGlow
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
                    title = "Impulsão no Vôlei",
                    subtitle = "Passada de Ataque (cm)",
                    points = jumpPoints,
                    unit = "cm",
                    lineColor = ManaPurpleGlow
                )
            }

            item {
                DailyPhotoTimelineCard(measurements = measurements)
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }

    if (showClassDialog) {
        AlertDialog(
            onDismissRequest = { showClassDialog = false },
            containerColor = SystemPanelGray,
            title = { Text("[ ESCOLHA SUA CLASSE • NV. 20 ]", color = ManaPurpleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RpgClass.level20Choices.forEach { rpgClass ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = SystemObsidian),
                            border = BorderStroke(1.dp, ManaPurpleGlow.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.chooseRpgClass(rpgClass)
                                    showClassDialog = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(rpgClass.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                    Text(rpgClass.primaryFocus, style = MaterialTheme.typography.labelSmall, color = EnergeticOrange, fontWeight = FontWeight.Bold)
                                }
                                Text(rpgClass.subtitle, style = MaterialTheme.typography.labelLarge, color = RankGoldOrange)
                                Text(rpgClass.bonusDescription, style = MaterialTheme.typography.bodyMedium, color = SystemTextGray)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showClassDialog = false }) { Text("Fechar", color = SystemTextGray) }
            }
        )
    }

    if (showMeasurementDialog) {
        BodyMeasurementDialog(
            onDismiss = { showMeasurementDialog = false },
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
                showMeasurementDialog = false
            }
        )
    }
}
