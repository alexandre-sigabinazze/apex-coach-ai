package com.apexcoach.ai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexcoach.ai.data.model.HunterAvatar
import com.apexcoach.ai.data.model.HunterRank
import com.apexcoach.ai.data.model.UserGender
import com.apexcoach.ai.ui.components.HunterAvatarPortrait
import com.apexcoach.ai.ui.components.SystemWindowCard
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray

@Composable
fun OnboardingScreen(
    onComplete: (
        name: String,
        birthDate: String,
        gender: UserGender,
        heightCm: Double,
        weightKg: Double,
        avatarId: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("15/05/1996") }
    var gender by remember { mutableStateOf(UserGender.MALE) }
    var height by remember { mutableStateOf("180") }
    var weight by remember { mutableStateOf("78") }
    var selectedAvatar by remember { mutableStateOf(HunterAvatar.SHADOW) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ManaPurpleGlow,
        unfocusedBorderColor = SystemPanelBorder,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = RankGoldOrange,
        unfocusedLabelColor = SystemTextGray,
        cursorColor = EnergeticOrange,
        focusedContainerColor = SystemObsidian,
        unfocusedContainerColor = SystemObsidian
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SystemObsidian, SystemPanelGray, SystemObsidian)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Janela de Notificação estilo Solo Leveling
            SystemWindowCard(
                systemHeader = "NOTIFICAÇÃO DO SISTEMA",
                badgeText = "DESPERTAR"
            ) {
                Text(
                    text = "VOCÊ ADQUIRIU A QUALIFICAÇÃO PARA SE TORNAR UM JOGADOR.",
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 0.6.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Você iniciará como Rank E • Aprendiz (Nível 1). Evolua com treinos, dieta e fotos — ao alcançar o Nível 20, escolha sua Classe!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SystemTextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Seletor de Avatar RPG estilo Solo Leveling
            SystemWindowCard(
                systemHeader = "ESCOLHA SEU AVATAR",
                badgeText = selectedAvatar.label.uppercase()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HunterAvatar.entries.forEach { avatar ->
                        val selected = selectedAvatar == avatar
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { selectedAvatar = avatar }
                        ) {
                            HunterAvatarPortrait(
                                avatarId = avatar.id,
                                rank = if (selected) HunterRank.E else null,
                                size = if (selected) 74.dp else 62.dp,
                                isSelected = selected
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = avatar.label,
                                color = if (selected) RankGoldOrange else SystemTextGray,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                            Text(
                                text = avatar.archetype,
                                color = SystemTextGray.copy(alpha = 0.75f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Registro do Jogador
            SystemWindowCard(
                systemHeader = "REGISTRO DO CAÇADOR",
                badgeText = "NV. 1"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Jogador") },
                        placeholder = { Text("Ex: Alexandre", color = SystemTextGray.copy(alpha = 0.5f)) },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { birthDate = it },
                        label = { Text("Data de Nascimento (dd/mm/aaaa)") },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Gênero", color = SystemTextGray, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserGender.entries.forEach { option ->
                            FilterChip(
                                selected = gender == option,
                                onClick = { gender = option },
                                label = { Text(option.label) },
                                border = BorderStroke(
                                    1.dp,
                                    if (gender == option) EnergeticOrange else SystemPanelBorder
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPurple,
                                    selectedLabelColor = PureWhite,
                                    containerColor = SystemObsidian,
                                    labelColor = SystemTextGray
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = height,
                            onValueChange = { height = it },
                            label = { Text("Altura (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = textFieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Peso (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = textFieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onComplete(
                        name.ifBlank { "Caçador" },
                        birthDate,
                        gender,
                        height.replace(",", ".").toDoubleOrNull() ?: 180.0,
                        weight.replace(",", ".").toDoubleOrNull() ?: 78.0,
                        selectedAvatar.id
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EnergeticOrange,
                    contentColor = PureWhite
                )
            ) {
                Text(
                    text = "[ ACEITAR E DESPERTAR ]",
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
