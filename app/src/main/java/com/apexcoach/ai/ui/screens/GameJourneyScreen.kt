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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.apexcoach.ai.data.model.HunterAvatar
import com.apexcoach.ai.data.model.RpgClass
import com.apexcoach.ai.data.model.RpgEngine
import com.apexcoach.ai.ui.components.HunterAvatarPortrait
import com.apexcoach.ai.ui.components.SystemStatPill
import com.apexcoach.ai.ui.components.SystemWindowCard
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
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel
import java.time.LocalDate

@Composable
fun GameJourneyScreen(
    viewModel: ApexCoachViewModel,
    onBack: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()
    val todayMeals by viewModel.todayMeals.collectAsState()
    val recentWorkouts by viewModel.recentWorkoutLogs.collectAsState()
    val measurements by viewModel.measurements.collectAsState()
    val xpEvents by viewModel.xpEvents.collectAsState()
    val health by viewModel.healthSnapshot.collectAsState()

    val levelInfo = remember(profile.totalXp, profile.rpgClass) {
        RpgEngine.calculateLevelInfo(profile.totalXp, profile.rpgClass)
    }

    var showClassChoiceDialog by remember { mutableStateOf(false) }

    val todayIso = LocalDate.now().toString()
    val dailyQuests = listOf(
        Triple("Registrar refeição (Foto ou Liv Up)", "+45 XP", todayMeals.isNotEmpty()),
        Triple("Completar série de treino hoje", "+35 XP", recentWorkouts.any { it.dateIso == todayIso }),
        Triple("Registrar indicadores ou foto diária", "+100 XP", measurements.any { it.dateIso == todayIso }),
        Triple("Sincronizar Health Connect", "+30 XP", health.isConnected)
    )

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = PureWhite)
                }
                Column {
                    Text(
                        text = "[ SISTEMA • JORNADA ]",
                        color = ManaPurpleGlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = "Solo Leveling Fitness • Classe Ragnarok no Nível 20",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SystemTextGray
                    )
                }
            }
        }

        // Janela de Status do Caçador com Avatar e Troca Rápida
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
                            text = "CLASSE: ${profile.rpgClass.title.uppercase()}",
                            color = RankGoldOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "TÍTULO: ${levelInfo.rank.title} • ${profile.age} anos",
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
                    Text("Fase ${levelInfo.stage.number}: ${levelInfo.stage.name}", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("${levelInfo.currentLevelXp} / ${levelInfo.xpForNextLevel} XP", color = RankGoldOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { levelInfo.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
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
                Text("Trocar Avatar:", color = SystemTextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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

        // Quest Diária estilo Solo Leveling
        item {
            SystemWindowCard(
                systemHeader = "QUEST DIÁRIA",
                badgeText = "PREPARAÇÃO"
            ) {
                Text(
                    text = "PREPARAÇÃO PARA SE TORNAR MAIS FORTE",
                    color = RankGoldOrange,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                dailyQuests.forEach { (title, xpLabel, done) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) SuccessGreen else ManaPurpleGlow
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(title, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        }
                        Text(
                            text = if (done) "[OK]" else xpLabel,
                            color = if (done) SuccessGreen else EnergeticOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Mudança de Classe no Nível 20 (Ragnarok)
        item {
            SystemWindowCard(
                systemHeader = "DESPERTAR DE CLASSE • NV. 20",
                badgeText = if (levelInfo.canChooseClass) "LIBERADO!" else profile.rpgClass.title.uppercase()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EnergeticOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            levelInfo.canChooseClass -> "Você atingiu o Nível 20! Escolha sua Classe estilo Ragnarok agora."
                            profile.rpgClass == RpgClass.NOVICE -> "Faltam ${RpgEngine.CLASS_CHANGE_LEVEL - levelInfo.level} níveis para evoluir de Aprendiz para Espadachim, Arqueiro, Gatuno, Noviço, Mago ou Mercador."
                            else -> profile.rpgClass.bonusDescription
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SystemTextGray
                    )
                }
                if (levelInfo.canChooseClass) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { showClassChoiceDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("[ ESCOLHER CLASSE AGORA ]", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Mapa de Fases / Dungeons
        item {
            Text(
                text = "[ MAPA DE FASES / DUNGEONS ]",
                color = ManaPurpleGlow,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                letterSpacing = 1.2.sp
            )
        }

        items(RpgEngine.stages, key = { it.number }) { stage ->
            val isCompleted = levelInfo.level > stage.maxLevel
            val isCurrent = levelInfo.stage.number == stage.number
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) RoyalPurple.copy(alpha = 0.35f) else SystemPanelGray
                ),
                border = BorderStroke(
                    width = if (isCurrent) 2.dp else 1.dp,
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
                            else -> SystemTextGray.copy(alpha = 0.5f)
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
                    text = "[ LOG DO SISTEMA • XP RECENTE ]",
                    color = ManaPurpleGlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.2.sp
                )
            }
            items(xpEvents.take(8), key = { it.id }) { ev ->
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
                        fontSize = 13.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(48.dp)) }
    }

    if (showClassChoiceDialog) {
        ClassSelectionDialog(
            onDismiss = { showClassChoiceDialog = false },
            onSelect = { chosen ->
                viewModel.chooseRpgClass(chosen)
                showClassChoiceDialog = false
            }
        )
    }
}

@Composable
private fun ClassSelectionDialog(
    onDismiss: () -> Unit,
    onSelect: (RpgClass) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = {
            Text(
                "[ ESCOLHA SUA CLASSE • NV. 20 ]",
                color = ManaPurpleGlow,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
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
                            .clickable { onSelect(rpgClass) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(rpgClass.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(rpgClass.primaryFocus, style = MaterialTheme.typography.labelSmall, color = EnergeticOrange, fontWeight = FontWeight.Bold)
                            }
                            Text(rpgClass.subtitle, style = MaterialTheme.typography.labelLarge, color = RankGoldOrange)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(rpgClass.bonusDescription, style = MaterialTheme.typography.bodyMedium, color = SystemTextGray)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fechar", color = SystemTextGray) }
        }
    )
}
