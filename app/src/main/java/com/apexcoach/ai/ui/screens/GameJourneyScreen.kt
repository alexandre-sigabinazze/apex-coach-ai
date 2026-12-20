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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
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
import com.apexcoach.ai.data.model.RpgClass
import com.apexcoach.ai.data.model.RpgEngine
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
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SurfaceGray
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
        Triple("Registrar refeição hoje", "+45 XP", todayMeals.isNotEmpty()),
        Triple("Registrar série de treino hoje", "+35 XP", recentWorkouts.any { it.dateIso == todayIso }),
        Triple("Registrar indicadores ou foto diária", "+100 XP", measurements.any { it.dateIso == todayIso }),
        Triple("Sincronizar Health Connect", "+30 XP", health.isConnected)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                }
                Column {
                    Text("Jornada RPG • Fases", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Evolua com treinos, dieta e fotos • Classe no Nível 20",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Cartão do Personagem
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(EnergeticOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = PureWhite, modifier = Modifier.size(30.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(profile.name, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                Text(
                                    "${profile.rpgClass.title} • ${profile.gender.label} • ${profile.age} anos",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftOrange
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PureWhite.copy(alpha = 0.18f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Nv. ${levelInfo.level}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Fase ${levelInfo.stage.number}: ${levelInfo.stage.name}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                            Text(
                                "${levelInfo.currentLevelXp} / ${levelInfo.xpForNextLevel} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftOrange
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { levelInfo.progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = EnergeticOrange,
                            trackColor = PureWhite.copy(alpha = 0.25f)
                        )
                    }

                    // Atributos RPG estilo Ragnarok
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatBadge("FOR", profile.statStr, Modifier.weight(1f))
                        StatBadge("AGI", profile.statAgi, Modifier.weight(1f))
                        StatBadge("VIT", profile.statVit, Modifier.weight(1f))
                        StatBadge("INT", profile.statInt, Modifier.weight(1f))
                        StatBadge("DES", profile.statDex, Modifier.weight(1f))
                        StatBadge("SOR", profile.statLuk, Modifier.weight(1f))
                    }

                    Text(
                        text = profile.rpgClass.bonusDescription,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftOrange
                    )
                }
            }
        }

        // Banner de Mudança de Classe (Nível 20 estilo Ragnarok)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (levelInfo.canChooseClass) SoftOrange else SoftPurple
                ),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (levelInfo.canChooseClass) EnergeticOrange else RoyalPurple.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (levelInfo.canChooseClass) EnergeticOrange else RoyalPurple
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                levelInfo.canChooseClass -> "MUDANÇA DE CLASSE LIBERADA (NV. 20)!"
                                profile.rpgClass == RpgClass.NOVICE -> "Salão das Classes (Desbloqueia no Nível 20)"
                                else -> "Classe Ativa: ${profile.rpgClass.title} (${profile.rpgClass.subtitle})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalGray
                        )
                    }
                    Text(
                        text = when {
                            levelInfo.canChooseClass -> "Você concluiu o estágio de Aprendiz! Escolha agora sua classe estilo Ragnarok."
                            profile.rpgClass == RpgClass.NOVICE -> "Faltam ${RpgEngine.CLASS_CHANGE_LEVEL - levelInfo.level} níveis para deixar de ser Aprendiz e escolher entre Espadachim, Arqueiro, Gatuno, Noviço, Mago ou Mercador."
                            else -> profile.rpgClass.bonusDescription
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkGray
                    )
                    if (levelInfo.canChooseClass) {
                        Button(
                            onClick = { showClassChoiceDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Escolher Minha Classe Agora!")
                        }
                    }
                }
            }
        }

        // Missões Diárias
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Missões Diárias", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    dailyQuests.forEach { (title, xpLabel, done) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (done) SuccessGreen else MediumGray
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(title, style = MaterialTheme.typography.bodyMedium, color = CharcoalGray)
                            }
                            Text(
                                text = if (done) "Feito" else xpLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (done) SuccessGreen else EnergeticOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Mapa de Fases
        item {
            Text("Mapa de Fases (Evolução)", style = MaterialTheme.typography.titleMedium)
        }

        items(RpgEngine.stages, key = { it.number }) { stage ->
            val isCompleted = levelInfo.level > stage.maxLevel
            val isCurrent = levelInfo.stage.number == stage.number
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isCurrent -> SoftOrange
                        isCompleted -> SoftGreen
                        else -> SurfaceGray
                    }
                ),
                border = BorderStroke(
                    width = if (isCurrent) 2.dp else 1.dp,
                    color = if (isCurrent) EnergeticOrange else BorderGray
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
                            else -> MediumGray
                        }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Fase ${stage.number} — ${stage.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CharcoalGray
                        )
                        Text(stage.description, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                    }
                    Text(
                        text = "Nv ${stage.minLevel}+",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent) EnergeticOrange else RoyalPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Histórico recente de XP
        if (xpEvents.isNotEmpty()) {
            item {
                Text("XP Ganho Recentemente", style = MaterialTheme.typography.titleMedium)
            }
            items(xpEvents.take(8), key = { it.id }) { ev ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceGray)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(ev.actionLabel, style = MaterialTheme.typography.bodyMedium, color = CharcoalGray)
                    Text(
                        text = if (ev.xpEarned > 0) "+${ev.xpEarned} XP" else "Marco",
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold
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
private fun StatBadge(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PureWhite.copy(alpha = 0.16f))
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = SoftOrange)
        Text("$value", style = MaterialTheme.typography.labelLarge, color = PureWhite, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ClassSelectionDialog(
    onDismiss: () -> Unit,
    onSelect: (RpgClass) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Escolha sua Classe (Nível 20)", style = MaterialTheme.typography.titleLarge) },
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
                        colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.6f)),
                        border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(rpgClass) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(rpgClass.title, style = MaterialTheme.typography.titleMedium, color = RoyalPurple)
                                Text(rpgClass.primaryFocus, style = MaterialTheme.typography.labelSmall, color = EnergeticOrange, fontWeight = FontWeight.Bold)
                            }
                            Text(rpgClass.subtitle, style = MaterialTheme.typography.labelLarge, color = CharcoalGray)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(rpgClass.bonusDescription, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fechar", color = MediumGray) }
        }
    )
}
