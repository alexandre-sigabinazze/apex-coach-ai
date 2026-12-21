package com.apexcoach.ai.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.FitProductItem
import com.apexcoach.ai.data.model.LivUpAndSupplementsCatalog
import com.apexcoach.ai.data.model.LivUpMeal
import com.apexcoach.ai.data.model.MealEntryEntity
import com.apexcoach.ai.data.model.SatietyLevel
import com.apexcoach.ai.data.model.SportType
import com.apexcoach.ai.data.model.WeeklyScheduleEntryEntity
import com.apexcoach.ai.ui.components.CalorieRingGauge
import com.apexcoach.ai.ui.components.SegmentedToggleBar
import com.apexcoach.ai.ui.components.SystemWindowCard
import com.apexcoach.ai.ui.theme.EnergeticOrange
import com.apexcoach.ai.ui.theme.ManaPurpleGlow
import com.apexcoach.ai.ui.theme.MutedTextGray
import com.apexcoach.ai.ui.theme.PureWhite
import com.apexcoach.ai.ui.theme.RankGoldOrange
import com.apexcoach.ai.ui.theme.RoyalPurple
import com.apexcoach.ai.ui.theme.SoftGreen
import com.apexcoach.ai.ui.theme.SoftOrange
import com.apexcoach.ai.ui.theme.SoftPurple
import com.apexcoach.ai.ui.theme.SuccessGreen
import com.apexcoach.ai.ui.theme.SystemObsidian
import com.apexcoach.ai.ui.theme.SystemPanelBorder
import com.apexcoach.ai.ui.theme.SystemPanelElevated
import com.apexcoach.ai.ui.theme.SystemPanelGray
import com.apexcoach.ai.ui.theme.SystemTextGray
import com.apexcoach.ai.ui.viewmodel.ApexCoachViewModel
import java.io.File
import java.time.LocalDate

private val weekDaysPt: List<Pair<Int, String>> = listOf(
    1 to "Segunda-feira",
    2 to "Terça-feira",
    3 to "Quarta-feira",
    4 to "Quinta-feira",
    5 to "Sexta-feira",
    6 to "Sábado",
    7 to "Domingo"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietScreen(viewModel: ApexCoachViewModel) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsState()
    val meals by viewModel.todayMeals.collectAsState()
    val todaySatiety by viewModel.todaySatiety.collectAsState()
    val weeklySchedule by viewModel.weeklySchedule.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Hoje, 1=Agenda, 2=Liv Up, 3=Suplem.
    val mealTypes = listOf("Café", "Almoço", "Pré-Treino", "Pós-Treino", "Jantar", "Lanche")
    var selectedMealType by remember { mutableStateOf("Almoço") }
    var editingMeal by remember { mutableStateOf<MealEntryEntity?>(null) }
    var addingManual by remember { mutableStateOf(false) }
    var addingScheduleForDay by remember { mutableStateOf<Pair<Int, String>?>(null) }

    val todayDayOfWeek = LocalDate.now().dayOfWeek.value
    val todayWorkouts = remember(weeklySchedule, todayDayOfWeek) {
        weeklySchedule.filter { it.dayOfWeek == todayDayOfWeek }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.analyzeAndLogMealPhoto(bitmap, selectedMealType)
        }
    }

    val dislikedSet = remember(profile.dislikedIngredientsCsv) { profile.dislikedSet() }
    val supplementSet = remember(profile.selectedSupplementsCsv) { profile.supplementsSet() }
    val livUpFiltered = remember(dislikedSet, profile.goal, todaySatiety) {
        LivUpAndSupplementsCatalog.filterLivUpMeals(dislikedSet, profile.goal, todaySatiety?.level)
    }
    val scheduleSlots = remember(todayWorkouts, livUpFiltered, supplementSet, todaySatiety) {
        LivUpAndSupplementsCatalog.buildDailyMealScheduleForToday(
            todayWorkouts = todayWorkouts,
            suggestedMeals = livUpFiltered,
            selectedProductIds = supplementSet,
            satiety = todaySatiety?.level
        )
    }

    val totalKcal = meals.sumOf { it.calories }
    val totalProtein = meals.sumOf { it.proteinG }
    val totalCarbs = meals.sumOf { it.carbsG }
    val totalFat = meals.sumOf { it.fatG }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemObsidian),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Nutrição", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(10.dp))
            SegmentedToggleBar(
                options = listOf("Hoje", "Agenda", "Liv Up", "Suplem."),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }

        when (selectedTab) {
            0 -> {
                // Hero: Anel de Calorias + Barras de Macros
                item {
                    SystemWindowCard(
                        systemHeader = "ENERGIA & MACROS",
                        badgeText = profile.goal.label.uppercase()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CalorieRingGauge(consumed = totalKcal, target = profile.calorieTarget, size = 128.dp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MacroProgressRow("Proteína", totalProtein, profile.proteinTargetG, ManaPurpleGlow)
                                MacroProgressRow("Carbos", totalCarbs, profile.carbsTargetG, EnergeticOrange)
                                MacroProgressRow("Gordura", totalFat, profile.fatTargetG, PureWhite)
                            }
                        }
                    }
                }

                // Ação principal: Foto IA + Manual
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                        border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(mealTypes) { type ->
                                    FilterChip(
                                        selected = selectedMealType == type,
                                        onClick = { selectedMealType = type },
                                        label = { Text(type, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalPurple,
                                            selectedLabelColor = PureWhite,
                                            containerColor = SystemObsidian,
                                            labelColor = SystemTextGray
                                        )
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { cameraLauncher.launch(null) },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .weight(1.7f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isBusy) "Analisando..." else "Foto IA ($selectedMealType)", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { addingManual = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SystemPanelBorder)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Manual", color = PureWhite, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Check-in rápido de Saciedade
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                        border = BorderStroke(1.dp, SystemPanelBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Saciedade hoje", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SatietyLevel.entries.forEach { level ->
                                    val selected = todaySatiety?.level == level
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.logDailySatiety(level) },
                                        label = { Text("${level.emoji} ${level.label}", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EnergeticOrange,
                                            selectedLabelColor = PureWhite,
                                            containerColor = SystemObsidian,
                                            labelColor = SystemTextGray
                                        )
                                    )
                                }
                            }
                            todaySatiety?.level?.let {
                                Text(it.coachGuidance, color = SystemTextGray, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Timeline Alimentar de Hoje (baseada nos esportes de hoje)
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                        border = BorderStroke(1.dp, SystemPanelBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = ManaPurpleGlow, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Roteiro de Hoje", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            text = if (todayWorkouts.isEmpty()) "Dia de Descanso" else todayWorkouts.joinToString(" • ") { "${it.sport.emoji} ${it.timeText}" },
                                            color = RankGoldOrange,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                TextButton(onClick = { selectedTab = 1 }) {
                                    Text("Editar Agenda", color = ManaPurpleGlow, fontSize = 12.sp)
                                }
                            }
                            scheduleSlots.forEach { slot ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (slot.isWorkoutWindow) SoftOrange else SystemObsidian)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = slot.timeLabel,
                                        color = if (slot.isWorkoutWindow) EnergeticOrange else ManaPurpleGlow,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(slot.mealTitle, color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text(slot.recommendation, color = SystemTextGray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Refeições Registradas (${meals.size})", style = MaterialTheme.typography.titleMedium)
                }

                items(meals, key = { it.id }) { meal ->
                    MealCard(
                        meal = meal,
                        onEdit = { editingMeal = meal },
                        onDelete = { viewModel.deleteMeal(meal) }
                    )
                }
            }

            1 -> {
                items(weekDaysPt, key = { it.first }) { (dayNum, dayLabel) ->
                    val isToday = dayNum == todayDayOfWeek
                    val dayEntries = weeklySchedule.filter { it.dayOfWeek == dayNum }
                    DayScheduleBox(
                        dayLabel = dayLabel,
                        isToday = isToday,
                        entries = dayEntries,
                        onAddClick = { addingScheduleForDay = dayNum to dayLabel },
                        onRemoveEntry = { viewModel.removeWeeklyScheduleEntry(it) }
                    )
                }
            }

            2 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
                        border = BorderStroke(1.dp, SystemPanelBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("O que você NÃO come", color = PureWhite, fontWeight = FontWeight.Bold)
                                TextButton(onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.livup.com.br/marmitas-congeladas")))
                                    }
                                }) {
                                    Text("Site Liv Up", color = EnergeticOrange, fontSize = 12.sp)
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(15.dp))
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LivUpAndSupplementsCatalog.foodRestrictions.forEach { opt ->
                                    val excluded = opt.id in dislikedSet
                                    FilterChip(
                                        selected = excluded,
                                        onClick = {
                                            val next = if (excluded) dislikedSet - opt.id else dislikedSet + opt.id
                                            viewModel.updateDietPreferences(next, supplementSet)
                                        },
                                        label = { Text(if (excluded) "✕ ${opt.label}" else opt.label, fontSize = 11.sp) },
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
                }

                item {
                    Text("Marmitas Liv Up Compatíveis (${livUpFiltered.size})", style = MaterialTheme.typography.titleMedium)
                }

                items(livUpFiltered, key = { it.id }) { livMeal ->
                    LivUpMealCard(
                        meal = livMeal,
                        onLogLunch = { viewModel.logLivUpMeal(livMeal, "Almoço") },
                        onLogDinner = { viewModel.logLivUpMeal(livMeal, "Jantar") }
                    )
                }
            }

            3 -> {
                items(LivUpAndSupplementsCatalog.fitProducts, key = { it.id }) { prod ->
                    val enabled = prod.id in supplementSet
                    FitProductCard(
                        product = prod,
                        isSelectedInStack = enabled,
                        onToggleStack = {
                            val next = if (enabled) supplementSet - prod.id else supplementSet + prod.id
                            viewModel.updateDietPreferences(dislikedSet, next)
                        },
                        onQuickLog = { viewModel.logFitProduct(prod) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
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

    addingScheduleForDay?.let { (dayNum, dayLabel) ->
        AddSportScheduleDialog(
            dayLabel = dayLabel,
            onDismiss = { addingScheduleForDay = null },
            onSave = { time, sport ->
                viewModel.addWeeklyScheduleEntry(dayNum, time, sport)
                addingScheduleForDay = null
            }
        )
    }
}

@Composable
private fun MacroProgressRow(label: String, current: Int, target: Int, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = SystemTextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("${current}g / ${target}g", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (current.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = SystemObsidian
        )
    }
}

@Composable
private fun DayScheduleBox(
    dayLabel: String,
    isToday: Boolean,
    entries: List<WeeklyScheduleEntryEntity>,
    onAddClick: () -> Unit,
    onRemoveEntry: (WeeklyScheduleEntryEntity) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(if (isToday) 1.8.dp else 1.dp, if (isToday) EnergeticOrange else SystemPanelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dayLabel, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (isToday) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EnergeticOrange)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text("HOJE", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                TextButton(onClick = onAddClick) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = ManaPurpleGlow, modifier = Modifier.size(16.dp))
                    Text("Adicionar", color = ManaPurpleGlow, fontSize = 12.sp)
                }
            }
            if (entries.isEmpty()) {
                Text("Descanso", color = MutedTextGray, fontSize = 12.sp)
            } else {
                entries.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SystemObsidian)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.timeText, color = RankGoldOrange, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("${item.sport.emoji} ${item.sport.label}", color = PureWhite, fontSize = 13.sp)
                        }
                        IconButton(onClick = { onRemoveEntry(item) }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Remover", tint = MutedTextGray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddSportScheduleDialog(
    dayLabel: String,
    onDismiss: () -> Unit,
    onSave: (timeText: String, sport: SportType) -> Unit
) {
    var timeText by remember { mutableStateOf("18:30") }
    var selectedSport by remember { mutableStateOf(SportType.GYM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SystemPanelGray,
        title = { Text("Adicionar em $dayLabel", color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text("Horário (HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Esporte:", color = ManaPurpleGlow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SportType.entries.forEach { sport ->
                        FilterChip(
                            selected = selectedSport == sport,
                            onClick = { selectedSport = sport },
                            label = { Text("${sport.emoji} ${sport.label}", fontSize = 11.sp) },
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
        },
        confirmButton = {
            Button(onClick = { onSave(timeText, selectedSport) }, colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SystemTextGray) }
        }
    )
}

@Composable
private fun LivUpMealCard(meal: LivUpMeal, onLogLunch: () -> Unit, onLogDinner: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.dp, SystemPanelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalDining, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(meal.name, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${meal.category} • ${meal.portionG}g", color = ManaPurpleGlow, fontSize = 11.sp)
                    }
                }
                Text("${meal.calories} kcal", color = RankGoldOrange, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
            Text("P: ${meal.proteinG}g  •  C: ${meal.carbsG}g  •  G: ${meal.fatG}g", color = SystemTextGray, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onLogLunch, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)) {
                    Text("+ Almoço", fontSize = 12.sp)
                }
                OutlinedButton(onClick = onLogDinner, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, EnergeticOrange)) {
                    Text("+ Jantar", color = EnergeticOrange, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun FitProductCard(
    product: FitProductItem,
    isSelectedInStack: Boolean,
    onToggleStack: () -> Unit,
    onQuickLog: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelectedInStack) SoftGreen else SystemPanelGray),
        border = BorderStroke(1.dp, if (isSelectedInStack) SuccessGreen.copy(alpha = 0.6f) else SystemPanelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggleStack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = isSelectedInStack, onCheckedChange = { onToggleStack() }, colors = CheckboxDefaults.colors(checkedColor = RoyalPurple))
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${product.servingLabel} • ${product.bestTiming}", color = SystemTextGray, fontSize = 11.sp)
                }
                Text("${product.calories} kcal", color = RankGoldOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Button(
                onClick = onQuickLog,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Lançar Hoje (${product.proteinG}g P)", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun MealCard(meal: MealEntryEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SystemPanelGray),
        border = BorderStroke(1.dp, SystemPanelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)).background(SoftPurple),
                contentAlignment = Alignment.Center
            ) {
                if (!meal.photoPath.isNullOrBlank()) {
                    AsyncImage(model = File(meal.photoPath), contentDescription = meal.mealType, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
                } else {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = ManaPurpleGlow)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(meal.mealType, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${meal.calories} kcal", color = RankGoldOrange, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                Text(meal.description, color = SystemTextGray, fontSize = 12.sp)
                Text("P: ${meal.proteinG}g • C: ${meal.carbsG}g • G: ${meal.fatG}g", color = ManaPurpleGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = ManaPurpleGlow, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remover", tint = MutedTextGray, modifier = Modifier.size(18.dp))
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
        containerColor = SystemPanelGray,
        title = { Text(if (initial == null) "Nova Refeição" else "Editar Refeição", color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = mealType, onValueChange = { mealType = it }, label = { Text("Tipo") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Alimentos / Porções") })
                OutlinedTextField(value = kcal, onValueChange = { kcal = it }, label = { Text("Calorias") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Prot") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("Carb") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Gord") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (description.isNotBlank()) {
                        onSave(mealType, description, kcal.toIntOrNull() ?: 0, protein.toIntOrNull() ?: 0, carbs.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SystemTextGray) }
        }
    )
}
