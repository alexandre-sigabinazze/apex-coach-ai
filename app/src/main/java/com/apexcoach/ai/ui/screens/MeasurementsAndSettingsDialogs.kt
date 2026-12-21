package com.apexcoach.ai.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.apexcoach.ai.BuildConfig
import com.apexcoach.ai.data.update.UpdateUiState
import com.apexcoach.ai.ui.theme.DarkGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SystemPanelGray

data class BodyMeasurementFormData(
    val weightKg: Double?,
    val bioBodyFat: Double?,
    val skeletalMuscleKg: Double?,
    val bodyWater: Double?,
    val visceralFat: Int?,
    val foldChest: Double?,
    val foldAbdomen: Double?,
    val foldThigh: Double?,
    val waistCm: Double?,
    val abdomenCm: Double?,
    val chestCm: Double?,
    val armCm: Double?,
    val thighCm: Double?,
    val calfCm: Double?,
    val dailyPhotoBitmap: Bitmap?,
    val notes: String
)

@Composable
fun BodyMeasurementDialog(
    onDismiss: () -> Unit,
    onSave: (BodyMeasurementFormData) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var bioBf by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }
    var water by remember { mutableStateOf("") }
    var visceral by remember { mutableStateOf("") }

    var foldChest by remember { mutableStateOf("") }
    var foldAbdomen by remember { mutableStateOf("") }
    var foldThigh by remember { mutableStateOf("") }

    var waist by remember { mutableStateOf("") }
    var abdomen by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var thigh by remember { mutableStateOf("") }
    var calf by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dailyPhoto by remember { mutableStateOf<Bitmap?>(null) }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) dailyPhoto = bmp
    }

    fun String.toD(): Double? = replace(",", ".").toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = { Text("Indicadores & Foto Diária", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { photoLauncher.launch(null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (dailyPhoto == null) "Tirar Foto Diária de Evolução" else "Foto Diária Capturada ✓")
                }

                Text("Balança de Bioimpedância", style = MaterialTheme.typography.titleMedium, color = RoyalPurple)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Peso (kg)", weight, { weight = it }, Modifier.weight(1f))
                    NumField("% Gordura", bioBf, { bioBf = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Massa Musc. (kg)", muscle, { muscle = it }, Modifier.weight(1f))
                    NumField("Água (%)", water, { water = it }, Modifier.weight(1f))
                }
                NumField("Gordura Visceral (nível)", visceral, { visceral = it }, Modifier.fillMaxWidth())

                Text("Adipômetro (Jackson-Pollock 3 Dobras — mm)", style = MaterialTheme.typography.titleMedium, color = RoyalPurple)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Peitoral/Tríceps", foldChest, { foldChest = it }, Modifier.weight(1f))
                    NumField("Abdômen/Supra", foldAbdomen, { foldAbdomen = it }, Modifier.weight(1f))
                    NumField("Coxa", foldThigh, { foldThigh = it }, Modifier.weight(1f))
                }

                Text("Fita Métrica (cm)", style = MaterialTheme.typography.titleMedium, color = RoyalPurple)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Cintura", waist, { waist = it }, Modifier.weight(1f))
                    NumField("Abdômen", abdomen, { abdomen = it }, Modifier.weight(1f))
                    NumField("Tórax", chest, { chest = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Braço", arm, { arm = it }, Modifier.weight(1f))
                    NumField("Coxa", thigh, { thigh = it }, Modifier.weight(1f))
                    NumField("Panturrilha", calf, { calf = it }, Modifier.weight(1f))
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observações do dia") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BodyMeasurementFormData(
                            weightKg = weight.toD(),
                            bioBodyFat = bioBf.toD(),
                            skeletalMuscleKg = muscle.toD(),
                            bodyWater = water.toD(),
                            visceralFat = visceral.toIntOrNull(),
                            foldChest = foldChest.toD(),
                            foldAbdomen = foldAbdomen.toD(),
                            foldThigh = foldThigh.toD(),
                            waistCm = waist.toD(),
                            abdomenCm = abdomen.toD(),
                            chestCm = chest.toD(),
                            armCm = arm.toD(),
                            thighCm = thigh.toD(),
                            calfCm = calf.toD(),
                            dailyPhotoBitmap = dailyPhoto,
                            notes = notes
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) {
                Text("Salvar Indicadores")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
}

@Composable
private fun NumField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
fun SettingsDialog(
    currentApiKey: String,
    updateState: UpdateUiState,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: (apkUrl: String, latestVersion: String) -> Unit,
    onDismiss: () -> Unit,
    onSaveApiKey: (String) -> Unit
) {
    var key by remember { mutableStateOf(currentApiKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = { Text("Configurações e Atualizações", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Atualização Automática (v${BuildConfig.VERSION_NAME})",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalPurple
                )
                when (updateState) {
                    is UpdateUiState.Checking -> {
                        Text("Verificando nova versão no GitHub...", style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = EnergeticOrange)
                    }
                    is UpdateUiState.Available -> {
                        Text(
                            "Nova versão v${updateState.latestVersion} disponível!",
                            style = MaterialTheme.typography.labelLarge,
                            color = EnergeticOrange
                        )
                        if (updateState.releaseNotes.isNotBlank()) {
                            Text(updateState.releaseNotes, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                        }
                        Button(
                            onClick = { onInstallUpdate(updateState.apkDownloadUrl, updateState.latestVersion) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Baixar e Atualizar para v${updateState.latestVersion}")
                        }
                    }
                    is UpdateUiState.Downloading -> {
                        Text("Baixando atualização: ${updateState.progressPercent}%", style = MaterialTheme.typography.bodyMedium, color = RoyalPurple)
                        LinearProgressIndicator(
                            progress = { updateState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = EnergeticOrange
                        )
                    }
                    is UpdateUiState.UpToDate -> {
                        Text("Seu app já está na versão mais recente (v${updateState.currentVersion}).", style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                        OutlinedButton(
                            onClick = onCheckUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Verificar Novamente") }
                    }
                    is UpdateUiState.ReadyToInstall -> {
                        Text("Instalador da v${updateState.latestVersion} aberto!", style = MaterialTheme.typography.bodyMedium, color = RoyalPurple)
                    }
                    is UpdateUiState.Error -> {
                        Text(updateState.message, style = MaterialTheme.typography.bodyMedium, color = EnergeticOrange)
                        OutlinedButton(
                            onClick = onCheckUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Tentar Novamente") }
                    }
                    is UpdateUiState.Idle -> {
                        Button(
                            onClick = onCheckUpdate,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verificar e Atualizar App")
                        }
                    }
                }

                Text(
                    "Google Gemini / Vertex API Key:",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalPurple
                )
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("API Key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Como sincronizar seus relógios:",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalPurple
                )
                Text(
                    "• Samsung Health: Configurações > Health Connect > Permitir tudo.\n" +
                        "• Fitbit: Perfil > Configurações do Fitbit > Health Connect.\n" +
                        "• Xiaomi (Mi Fitness): Perfil > Dados de terceiros > Health Connect.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkGray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveApiKey(key) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fechar", color = MediumGray) }
        }
    )
}
