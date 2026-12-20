package com.apexcoach.ai.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.MealEntryEntity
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
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel
import java.io.File

@Composable
fun DietScreen(viewModel: ApexCoachViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val meals by viewModel.todayMeals.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    val mealTypes = listOf("Café da Manhã", "Almoço", "Pré-Treino", "Pós-Treino", "Jantar", "Lanche")
    var selectedMealType by remember { mutableStateOf("Almoço") }
    var editingMeal by remember { mutableStateOf<MealEntryEntity?>(null) }
    var addingManual by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.analyzeAndLogMealPhoto(bitmap, selectedMealType)
        }
    }

    val totalKcal = meals.sumOf { it.calories }
    val totalProtein = meals.sumOf { it.proteinG }
    val totalCarbs = meals.sumOf { it.carbsG }
    val totalFat = meals.sumOf { it.fatG }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Dieta Inteligente", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Tire uma foto do prato e a IA calcula calorias e macros automaticamente — ou ajuste manualmente.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Botão fácil e em destaque (Laranja) para tirar foto da refeição
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftOrange),
                border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Registrar Refeição por Foto",
                        style = MaterialTheme.typography.titleMedium,
                        color = CharcoalGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mealTypes) { type ->
                            FilterChip(
                                selected = selectedMealType == type,
                                onClick = { selectedMealType = type },
                                label = { Text(type) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalPurple,
                                    selectedLabelColor = PureWhite,
                                    containerColor = PureWhite
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EnergeticOrange,
                            contentColor = PureWhite
                        )
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isBusy) "Analisando foto com IA..." else "Tirar Foto ($selectedMealType)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { addingManual = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoyalPurple),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalPurple)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Adicionar Refeição Manualmente")
                    }
                }
            }
        }

        // Resumo de Calorias e Macronutrientes
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Calorias Hoje", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "$totalKcal / ${profile.calorieTarget} kcal",
                                style = MaterialTheme.typography.headlineMedium,
                                color = RoyalPurple
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(SoftPurple)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = profile.goal.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalPurple,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (totalKcal.toFloat() / profile.calorieTarget.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = EnergeticOrange,
                        trackColor = SurfaceGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MacroPill("Proteína", "${totalProtein}g", "/ ${profile.proteinTargetG}g", RoyalPurple, Modifier.weight(1f))
                        MacroPill("Carbos", "${totalCarbs}g", "/ ${profile.carbsTargetG}g", EnergeticOrange, Modifier.weight(1f))
                        MacroPill("Gorduras", "${totalFat}g", "/ ${profile.fatTargetG}g", DarkGray, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Text(text = "Refeições de Hoje (${meals.size})", style = MaterialTheme.typography.titleMedium)
        }

        items(meals, key = { it.id }) { meal ->
            MealCard(
                meal = meal,
                onEdit = { editingMeal = meal },
                onDelete = { viewModel.deleteMeal(meal) }
            )
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (addingManual) {
        MealEditorDialog(
            initial = null,
            defaultMealType = selectedMealType,
            onDismiss = { addingManual = false },
            onSave = { type, desc, kcal, p, c, f ->
                viewModel.saveManualMeal(0L, type, desc, kcal, p, c, f)
                addingManual = false
            }
        )
    }

    editingMeal?.let { meal ->
        MealEditorDialog(
            initial = meal,
            defaultMealType = meal.mealType,
            onDismiss = { editingMeal = null },
            onSave = { type, desc, kcal, p, c, f ->
                viewModel.saveManualMeal(meal.id, type, desc, kcal, p, c, f, meal.photoPath)
                editingMeal = null
            }
        )
    }
}

@Composable
private fun MacroPill(
    label: String,
    value: String,
    target: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceGray)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MediumGray)
        Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        Text(target, style = MaterialTheme.typography.labelSmall, color = MediumGray)
    }
}

@Composable
private fun MealCard(meal: MealEntryEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftPurple),
                contentAlignment = Alignment.Center
            ) {
                if (!meal.photoPath.isNullOrBlank()) {
                    AsyncImage(
                        model = File(meal.photoPath),
                        contentDescription = meal.mealType,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                } else {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = RoyalPurple)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(meal.mealType, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    Text("${meal.calories} kcal", style = MaterialTheme.typography.labelLarge, color = EnergeticOrange)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(meal.description, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "P: ${meal.proteinG}g  •  C: ${meal.carbsG}g  •  G: ${meal.fatG}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalPurple,
                    fontWeight = FontWeight.SemiBold
                )
                meal.aiConfidenceNote?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(it, style = MaterialTheme.typography.labelSmall, color = MediumGray)
                }
            }
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = RoyalPurple)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remover", tint = MediumGray)
                }
            }
        }
    }
}

@Composable
private fun MealEditorDialog(
    initial: MealEntryEntity?,
    defaultMealType: String,
    onDismiss: () -> Unit,
    onSave: (type: String, desc: String, kcal: Int, p: Int, c: Int, f: Int) -> Unit
) {
    var mealType by remember { mutableStateOf(initial?.mealType ?: defaultMealType) }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var kcal by remember { mutableStateOf(initial?.calories?.toString() ?: "500") }
    var protein by remember { mutableStateOf(initial?.proteinG?.toString() ?: "35") }
    var carbs by remember { mutableStateOf(initial?.carbsG?.toString() ?: "50") }
    var fat by remember { mutableStateOf(initial?.fatG?.toString() ?: "15") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(if (initial == null) "Nova Refeição" else "Editar Refeição") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = mealType, onValueChange = { mealType = it }, label = { Text("Tipo") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Alimentos / Porções") })
                OutlinedTextField(
                    value = kcal,
                    onValueChange = { kcal = it },
                    label = { Text("Calorias (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Prot (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carb (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Gord (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (description.isNotBlank()) {
                        onSave(
                            mealType,
                            description,
                            kcal.toIntOrNull() ?: 0,
                            protein.toIntOrNull() ?: 0,
                            carbs.toIntOrNull() ?: 0,
                            fat.toIntOrNull() ?: 0
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
}
