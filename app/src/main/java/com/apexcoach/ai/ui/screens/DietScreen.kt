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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.apexcoach.ai.data.model.FitProductItem
import com.apexcoach.ai.data.model.LivUpAndSupplementsCatalog
import com.apexcoach.ai.data.model.LivUpMeal
import com.apexcoach.ai.data.model.MealEntryEntity
import com.apexcoach.ai.data.model.SatietyLevel
import com.apexcoach.ai.data.model.SportType
import com.apexcoach.ai.data.model.WeeklyScheduleEntryEntity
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
import java.io.File
import java.time.LocalDate

private enum class DietTab(val label: String) {
    TODAY("Hoje"),
    WEEKLY_SCHEDULE("Agenda Semanal"),
    LIVUP("Liv Up & Restrições"),
    SUPPLEMENTS("YoPRO, Whey & Creatina")
}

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

    var activeTab by remember { mutableStateOf(DietTab.TODAY) }
    val mealTypes = listOf("Café da Manhã", "Almoço", "Pré-Treino", "Pós-Treino", "Jantar", "Lanche")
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
            .background(PureWhite),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = "Dieta Inteligente", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Foto com IA, marmitas Liv Up filtradas, YoPRO/Whey/Creatina e horários de treino.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Navegação entre sub-abas da Dieta
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DietTab.entries) { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (tab == DietTab.LIVUP) EnergeticOrange else RoyalPurple,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        when (activeTab) {
            DietTab.TODAY -> {
                // Botão fácil e em destaque (Laranja) para tirar foto da refeição
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftOrange),
                        border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Registrar Refeição por Foto", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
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
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange, contentColor = PureWhite)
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

                // Check-in de Saciedade / Fome do Dia
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.55f)),
                        border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Como você se sentiu hoje? (Ajusta a Dieta)", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SatietyLevel.entries.forEach { level ->
                                    val selected = todaySatiety?.level == level
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.logDailySatiety(level) },
                                        label = { Text("${level.emoji} ${level.label}") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EnergeticOrange,
                                            selectedLabelColor = PureWhite,
                                            containerColor = PureWhite
                                        )
                                    )
                                }
                            }
                            todaySatiety?.level?.let { currentLevel ->
                                Text(
                                    text = currentLevel.coachGuidance,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DarkGray
                                )
                            }
                        }
                    }
                }

                // Cronograma Alimentar ajustado aos Horários de Treino
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, BorderGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = RoyalPurple)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Plano Alimentar de Hoje", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = if (todayWorkouts.isEmpty()) {
                                                "Nenhum treino agendado hoje (Dia de Descanso)"
                                            } else {
                                                todayWorkouts.joinToString(" • ") { "${it.sport.emoji} ${it.sport.label} ${it.timeText}" }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EnergeticOrange
                                        )
                                    }
                                }
                                TextButton(onClick = { activeTab = DietTab.WEEKLY_SCHEDULE }) {
                                    Text("Agenda", color = RoyalPurple)
                                }
                            }
                            scheduleSlots.forEach { slot ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (slot.isWorkoutWindow) SoftOrange.copy(alpha = 0.65f) else SurfaceGray)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = slot.timeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (slot.isWorkoutWindow) EnergeticOrange else RoyalPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(slot.mealTitle, style = MaterialTheme.typography.labelLarge, color = CharcoalGray)
                                        Text(slot.recommendation, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                                    }
                                }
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
            }

            DietTab.WEEKLY_SCHEDULE -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Sua Semana de Treinos & Esportes", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                            Text(
                                "Adicione em cada dia da semana os horários e esportes (Musculação, Vôlei, Corrida, Tênis, Natação etc.). A dieta do dia se ajusta sozinha!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkGray
                            )
                        }
                    }
                }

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

            DietTab.LIVUP -> {
                // Etapa: O que você NÃO come
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("O que você NÃO come? (Filtro Automático)", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                            Text(
                                "Marque abaixo o que quer evitar — as sugestões de marmitas Liv Up para Almoço e Jantar se ajustam na hora.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkGray
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LivUpAndSupplementsCatalog.foodRestrictions.forEach { opt ->
                                    val excluded = opt.id in dislikedSet
                                    FilterChip(
                                        selected = excluded,
                                        onClick = {
                                            val next = if (excluded) dislikedSet - opt.id else dislikedSet + opt.id
                                            viewModel.updateDietPreferences(
                                                dislikedIds = next,
                                                supplementIds = supplementSet,
                                                gymWorkoutTime = profile.gymWorkoutTime,
                                                volleyballTime = profile.volleyballTime
                                            )
                                        },
                                        label = { Text(if (excluded) "✕ ${opt.label}" else opt.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EnergeticOrange,
                                            selectedLabelColor = PureWhite,
                                            containerColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Sugestão do Dia (Almoço & Jantar)
                item {
                    val lunch = livUpFiltered.getOrNull(0)
                    val dinner = livUpFiltered.getOrNull(1)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftOrange),
                        border = BorderStroke(1.dp, EnergeticOrange.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sugestão Liv Up p/ Hoje", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                                TextButton(onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.livup.com.br/marmitas-congeladas")))
                                    }
                                }) {
                                    Text("Abrir Liv Up", color = EnergeticOrange)
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = EnergeticOrange, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (lunch != null) {
                                Text("Almoço: ${lunch.name} (${lunch.calories} kcal • ${lunch.proteinG}g P)", style = MaterialTheme.typography.bodyMedium, color = CharcoalGray)
                            }
                            if (dinner != null) {
                                Text("Jantar: ${dinner.name} (${dinner.calories} kcal • ${dinner.proteinG}g P)", style = MaterialTheme.typography.bodyMedium, color = CharcoalGray)
                            }
                            if (lunch == null) {
                                Text("Muitos filtros ativos — desmarque algum item acima para liberar marmitas.", style = MaterialTheme.typography.bodyMedium, color = DarkGray)
                            }
                        }
                    }
                }

                item {
                    Text("Cardápio Liv Up Compatível (${livUpFiltered.size} marmitas)", style = MaterialTheme.typography.titleMedium)
                }

                items(livUpFiltered, key = { it.id }) { livMeal ->
                    LivUpMealCard(
                        meal = livMeal,
                        onLogLunch = { viewModel.logLivUpMeal(livMeal, "Almoço") },
                        onLogDinner = { viewModel.logLivUpMeal(livMeal, "Jantar") }
                    )
                }
            }

            DietTab.SUPPLEMENTS -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftPurple.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Seus Produtos Fit & Suplementos", style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                            Text(
                                "Marque os produtos que você usa (YoPRO, Whey, Creatina etc.) para entrar automaticamente no seu plano e lançar em 1 toque.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkGray
                            )
                        }
                    }
                }

                items(LivUpAndSupplementsCatalog.fitProducts, key = { it.id }) { prod ->
                    val enabled = prod.id in supplementSet
                    FitProductCard(
                        product = prod,
                        isSelectedInStack = enabled,
                        onToggleStack = {
                            val next = if (enabled) supplementSet - prod.id else supplementSet + prod.id
                            viewModel.updateDietPreferences(
                                dislikedIds = dislikedSet,
                                supplementIds = next,
                                gymWorkoutTime = profile.gymWorkoutTime,
                                volleyballTime = profile.volleyballTime
                            )
                        },
                        onQuickLog = { viewModel.logFitProduct(prod) }
                    )
                }
            }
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
private fun DayScheduleBox(
    dayLabel: String,
    isToday: Boolean,
    entries: List<WeeklyScheduleEntryEntity>,
    onAddClick: () -> Unit,
    onRemoveEntry: (WeeklyScheduleEntryEntity) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) SoftOrange.copy(alpha = 0.55f) else PureWhite
        ),
        border = BorderStroke(
            width = if (isToday) 2.dp else 1.dp,
            color = if (isToday) EnergeticOrange else BorderGray
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dayLabel, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    if (isToday) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EnergeticOrange)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("HOJE", style = MaterialTheme.typography.labelSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                TextButton(onClick = onAddClick) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = RoyalPurple)
                    Text("Adicionar", color = RoyalPurple)
                }
            }

            if (entries.isEmpty()) {
                Text("Descanso / sem treinos cadastrados", style = MaterialTheme.typography.bodyMedium, color = MediumGray)
            } else {
                entries.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceGray)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.timeText,
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalPurple,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${item.sport.emoji} ${item.sport.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CharcoalGray
                            )
                        }
                        IconButton(onClick = { onRemoveEntry(item) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Remover", tint = MediumGray, modifier = Modifier.size(18.dp))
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
        containerColor = PureWhite,
        title = { Text("Adicionar em $dayLabel", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text("Horário (HH:mm)") },
                    placeholder = { Text("Ex: 07:00 ou 19:30") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Escolha o Esporte:", style = MaterialTheme.typography.titleMedium, color = RoyalPurple)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SportType.entries.forEach { sport ->
                        FilterChip(
                            selected = selectedSport == sport,
                            onClick = { selectedSport = sport },
                            label = { Text("${sport.emoji} ${sport.label}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EnergeticOrange,
                                selectedLabelColor = PureWhite,
                                containerColor = SurfaceGray
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(timeText, selectedSport) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
}

@Composable
private fun LivUpMealCard(
    meal: LivUpMeal,
    onLogLunch: () -> Unit,
    onLogDinner: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalDining, contentDescription = null, tint = EnergeticOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(meal.name, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                        Text("${meal.category} • ${meal.portionG}g", style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
                    }
                }
                Text("${meal.calories} kcal", style = MaterialTheme.typography.labelLarge, color = EnergeticOrange, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "P: ${meal.proteinG}g  •  C: ${meal.carbsG}g  •  G: ${meal.fatG}g",
                style = MaterialTheme.typography.labelSmall,
                color = RoyalPurple,
                fontWeight = FontWeight.SemiBold
            )
            Text(meal.highlight, style = MaterialTheme.typography.bodyMedium, color = DarkGray)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onLogLunch,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) { Text("+ Almoço") }
                OutlinedButton(
                    onClick = onLogDinner,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EnergeticOrange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EnergeticOrange)
                ) { Text("+ Jantar") }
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
        colors = CardDefaults.cardColors(containerColor = if (isSelectedInStack) SoftGreen.copy(alpha = 0.4f) else PureWhite),
        border = BorderStroke(1.dp, if (isSelectedInStack) SuccessGreen.copy(alpha = 0.45f) else BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleStack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isSelectedInStack,
                    onCheckedChange = { onToggleStack() },
                    colors = CheckboxDefaults.colors(checkedColor = RoyalPurple)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium, color = CharcoalGray)
                    Text("${product.brandOrType} • ${product.servingLabel}", style = MaterialTheme.typography.labelSmall, color = MediumGray)
                }
                Text("${product.calories} kcal", style = MaterialTheme.typography.labelLarge, color = EnergeticOrange)
            }
            Text(
                text = "P: ${product.proteinG}g  •  C: ${product.carbsG}g  •  G: ${product.fatG}g",
                style = MaterialTheme.typography.labelSmall,
                color = RoyalPurple,
                fontWeight = FontWeight.Bold
            )
            Text("Melhor horário: ${product.bestTiming}", style = MaterialTheme.typography.bodyMedium, color = DarkGray)
            Button(
                onClick = onQuickLog,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EnergeticOrange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Registrar na Dieta Hoje")
            }
        }
    }
}

@Composable
private fun WorkoutScheduleDialog(
    initialGymTime: String,
    initialVolleyTime: String,
    onDismiss: () -> Unit,
    onSave: (gymTime: String, volleyTime: String) -> Unit
) {
    var gymTime by remember { mutableStateOf(initialGymTime) }
    var volleyTime by remember { mutableStateOf(initialVolleyTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Horários de Treino") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Informe os horários para ajustarmos automaticamente seu Pré-Treino, Pós-Treino e grandes refeições.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkGray
                )
                OutlinedTextField(
                    value = gymTime,
                    onValueChange = { gymTime = it },
                    label = { Text("Musculação (ex: 07:00 ou 18:30)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = volleyTime,
                    onValueChange = { volleyTime = it },
                    label = { Text("Vôlei (ex: 20:00 — deixe vazio se não treinar hoje)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(gymTime, volleyTime) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
            ) { Text("Salvar Horários") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = MediumGray) }
        }
    )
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
