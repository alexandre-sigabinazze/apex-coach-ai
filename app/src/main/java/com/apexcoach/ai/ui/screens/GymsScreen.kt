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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.EquipmentCatalog
import com.apexcoach.ai.data.model.EquipmentCategory
import com.apexcoach.ai.data.model.GymEntity
import com.apexcoach.ai.ui.theme.BorderGray
import com.apexcoach.ai.ui.theme.CharcoalGray
import com.apexcoach.ai.ui.theme.DarkGray
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.MediumGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SurfaceGray
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel

@Composable
fun GymsScreen(
    viewModel: ApexCoachViewModel,
    onBack: (() -> Unit)? = null
) {
    val gyms by viewModel.gyms.collectAsState()
    val activeGym by viewModel.activeGym.collectAsState()

    var editingGym by remember { mutableStateOf<GymEntity?>(null) }
    var creatingNew by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = PureWhite)
                    }
                }
                Column {
                    Text("Minhas Academias", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Presets Smart Fit / Gaviões ou personalize os aparelhos.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Button(
                onClick = { creatingNew = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cadastrar Nova Academia", style = MaterialTheme.typography.labelLarge)
            }
        }

        items(gyms, key = { it.id }) { gym ->
            val isActive = gym.id == activeGym?.id
            val count = gym.equipmentSet().size
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) SoftPurple else SystemPanelGray
                ),
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) RoyalPurple else BorderGray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectActiveGym(gym.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(gym.name, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                            if (isActive) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(RoyalPurple)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("ATIVA", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                            }
                        }
                        if (gym.locationNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(gym.locationNote, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$count de ${EquipmentCatalog.allEquipment.size} aparelhos cadastrados",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) RoyalPurple else EnergeticOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = { editingGym = gym }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar aparelhos", tint = RoyalPurple)
                    }
                    if (isActive) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Ativa", tint = RoyalPurple)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (creatingNew) {
        GymEditorDialog(
            initial = null,
            onDismiss = { creatingNew = false },
            onSave = { name, note, eqSet ->
                viewModel.saveGym(0L, name, note, eqSet)
                creatingNew = false
            }
        )
    }

    editingGym?.let { gym ->
        GymEditorDialog(
            initial = gym,
            onDismiss = { editingGym = null },
            onSave = { name, note, eqSet ->
                viewModel.saveGym(gym.id, name, note, eqSet)
                editingGym = null
            }
        )
    }
}

@Composable
private fun GymEditorDialog(
    initial: GymEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, note: String, equipmentIds: Set<String>) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var note by remember { mutableStateOf(initial?.locationNote ?: "") }
    var selectedIds by remember {
        mutableStateOf(
            initial?.equipmentSet() ?: setOf("dumbbells", "bench_adjustable", "cable_crossover")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = {
            Text(
                text = if (initial == null) "Nova Academia" else "Editar Aparelhos",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome da Academia") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Observação (ex: Smart Fit, Gaviões, condomínio)") },
                    modifier = Modifier.fillMaxWidth()
                )
                // Presets rápidos com marcas Smart Fit / Gaviões
                Text("Presets rápidos de rede:", style = MaterialTheme.typography.labelLarge, color = CharcoalGray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (name.isBlank()) name = "Smart Fit"
                            if (note.isBlank()) note = "Matrix / Life Fitness / Hammer / Movement"
                            selectedIds = EquipmentCatalog.smartFitPresetIds
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EnergeticOrange)
                    ) {
                        Text("Smart Fit", color = EnergeticOrange, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            if (name.isBlank()) name = "Academia Gaviões"
                            if (note.isBlank()) note = "Hammer Strength / Iron Tech / Life Fitness"
                            selectedIds = EquipmentCatalog.gavioesPresetIds
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoyalPurple)
                    ) {
                        Text("Gaviões", color = RoyalPurple, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Marque os aparelhos disponíveis (${selectedIds.size}):",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalPurple
                )
                EquipmentCategory.entries.forEach { category ->
                    val itemsInCat = EquipmentCatalog.allEquipment.filter { it.category == category }
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = EnergeticOrange,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    itemsInCat.forEach { eq ->
                        val checked = eq.id in selectedIds
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (checked) SoftPurple.copy(alpha = 0.45f) else SurfaceGray
                            ),
                            border = BorderStroke(1.dp, if (checked) RoyalPurple.copy(alpha = 0.4f) else BorderGray),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedIds = if (checked) selectedIds - eq.id else selectedIds + eq.id
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (eq.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = eq.imageUrl,
                                        contentDescription = eq.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(PureWhite)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(eq.name, style = MaterialTheme.typography.labelLarge, color = CharcoalGray)
                                    if (eq.brandReference.isNotBlank()) {
                                        Text(eq.brandReference, style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
                                    }
                                    if (eq.visualTip.isNotBlank()) {
                                        Text(eq.visualTip, style = MaterialTheme.typography.labelSmall, color = MediumGray)
                                    }
                                }
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        selectedIds = if (isChecked) selectedIds + eq.id else selectedIds - eq.id
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = RoyalPurple)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) onSave(name, note, selectedIds)
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) {
                Text("Salvar Academia")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
}
