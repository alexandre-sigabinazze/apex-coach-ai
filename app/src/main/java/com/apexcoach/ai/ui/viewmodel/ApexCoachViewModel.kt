package com.apexcoach.ai.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apexcoach.ai.BuildConfig
import com.apexcoach.ai.data.ai.GeminiCoachService
import com.apexcoach.ai.data.ai.PoseFormAnalyzer
import com.apexcoach.ai.data.health.HealthConnectManager
import com.apexcoach.ai.data.local.ApexCoachDatabase
import com.apexcoach.ai.data.local.SeedData
import com.apexcoach.ai.data.model.AdaptedExercise
import com.apexcoach.ai.data.model.BodyMeasurementEntity
import com.apexcoach.ai.data.model.CoachAdvice
import com.apexcoach.ai.data.model.DailySatietyLogEntity
import com.apexcoach.ai.data.model.EquipmentCatalog
import com.apexcoach.ai.data.model.ExerciseDefinition
import com.apexcoach.ai.data.model.ExerciseFeedbackEntity
import com.apexcoach.ai.data.model.ExecutionFeedbackLevel
import com.apexcoach.ai.data.model.ExperienceLevel
import com.apexcoach.ai.data.model.FitProductItem
import com.apexcoach.ai.data.model.GymEntity
import com.apexcoach.ai.data.model.HealthSnapshot
import com.apexcoach.ai.data.model.LivUpMeal
import com.apexcoach.ai.data.model.MealEntryEntity
import com.apexcoach.ai.data.model.MovementAnalysisEntity
import com.apexcoach.ai.data.model.PlannedWorkoutDayEntity
import com.apexcoach.ai.data.model.RpgClass
import com.apexcoach.ai.data.model.RpgEngine
import com.apexcoach.ai.data.model.RpgXpEventEntity
import com.apexcoach.ai.data.model.SatietyLevel
import com.apexcoach.ai.data.model.SportType
import com.apexcoach.ai.data.model.SportsScienceEngine
import com.apexcoach.ai.data.model.TrainingGoal
import com.apexcoach.ai.data.model.UserGender
import com.apexcoach.ai.data.model.UserProfileEntity
import com.apexcoach.ai.data.model.VolleyballTestEntity
import com.apexcoach.ai.data.model.WeeklyScheduleEntryEntity
import com.apexcoach.ai.data.model.WorkoutCategory
import com.apexcoach.ai.data.model.WorkoutLogEntity
import com.apexcoach.ai.data.model.WorkoutPlannerEngine
import com.apexcoach.ai.data.model.WorkoutSplit
import com.apexcoach.ai.data.model.XpActionType
import com.apexcoach.ai.data.update.AppUpdateManager
import com.apexcoach.ai.data.update.UpdateUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

class ApexCoachViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ApexCoachDatabase.getInstance(application)
    val healthManager = HealthConnectManager(application)
    private val geminiService = GeminiCoachService()
    private val poseAnalyzer = PoseFormAnalyzer(application)
    private val updateManager = AppUpdateManager(application)
    private val prefs = application.getSharedPreferences("apex_coach_prefs", Context.MODE_PRIVATE)

    private val todayIso: String get() = LocalDate.now().toString()

    val userProfile: StateFlow<UserProfileEntity> = db.userProfileDao().observeProfile()
        .combine(MutableStateFlow(Unit)) { profile, _ -> profile ?: UserProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val todayMeals: StateFlow<List<MealEntryEntity>> = db.mealDao().observeMealsForDate(todayIso)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gyms: StateFlow<List<GymEntity>> = db.gymDao().observeGyms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentWorkoutLogs: StateFlow<List<WorkoutLogEntity>> = db.workoutLogDao().observeRecentLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val measurements: StateFlow<List<BodyMeasurementEntity>> = db.bodyMeasurementDao().observeMeasurements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val movementAnalyses: StateFlow<List<MovementAnalysisEntity>> = db.movementAnalysisDao().observeAnalyses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val volleyballTests: StateFlow<List<VolleyballTestEntity>> = db.volleyballTestDao().observeTests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val xpEvents: StateFlow<List<RpgXpEventEntity>> = db.rpgXpEventDao().observeEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySatiety: StateFlow<DailySatietyLogEntity?> = db.dailySatietyDao().observeForDate(todayIso)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weeklySchedule: StateFlow<List<WeeklyScheduleEntryEntity>> = db.weeklyScheduleDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plannedWorkoutDays: StateFlow<List<PlannedWorkoutDayEntity>> = db.plannedWorkoutDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exerciseFeedbacks: StateFlow<List<ExerciseFeedbackEntity>> = db.exerciseFeedbackDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionDay = MutableStateFlow<Int?>(null)
    val activeSessionDay: StateFlow<Int?> = _activeSessionDay.asStateFlow()

    private val _isProfileLoaded = MutableStateFlow(false)
    val isProfileLoaded: StateFlow<Boolean> = _isProfileLoaded.asStateFlow()

    private val _restTotalSeconds = MutableStateFlow(90)
    val restTotalSeconds: StateFlow<Int> = _restTotalSeconds.asStateFlow()

    private val _restRemainingSeconds = MutableStateFlow(90)
    val restRemainingSeconds: StateFlow<Int> = _restRemainingSeconds.asStateFlow()

    private val _isRestRunning = MutableStateFlow(false)
    val isRestRunning: StateFlow<Boolean> = _isRestRunning.asStateFlow()

    val activeGym: StateFlow<GymEntity?> = combine(gyms, userProfile) { gymList, profile ->
        gymList.firstOrNull { it.id == profile.activeGymId } ?: gymList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _healthSnapshot = MutableStateFlow(HealthSnapshot())
    val healthSnapshot: StateFlow<HealthSnapshot> = _healthSnapshot.asStateFlow()

    private val _coachAdvice = MutableStateFlow<CoachAdvice?>(null)
    val coachAdvice: StateFlow<CoachAdvice?> = _coachAdvice.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _geminiApiKey = MutableStateFlow(
        prefs.getString("gemini_api_key", BuildConfig.GEMINI_API_KEY).orEmpty()
    )
    val geminiApiKey: StateFlow<String> = _geminiApiKey.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    init {
        viewModelScope.launch {
            SeedData.seedIfEmpty(db)
            _isProfileLoaded.value = true
            syncHealthConnect()
            refreshCoachAdvice()
        }
    }

    fun completeOnboarding(
        name: String,
        birthDate: String,
        gender: UserGender,
        heightCm: Double,
        weightKg: Double,
        avatarId: String = "shadow"
    ) {
        viewModelScope.launch {
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            val age = RpgEngine.calculateAgeFromBirthDate(birthDate)
            val isMale = gender != UserGender.FEMALE
            val targets = SportsScienceEngine.calculateMacroTargets(
                weightKg = weightKg,
                heightCm = heightCm,
                age = age,
                isMale = isMale,
                bodyFatPercent = current.bodyFatPercent,
                activityMultiplier = current.activityMultiplier,
                goal = current.goal
            )
            db.userProfileDao().upsert(
                current.copy(
                    isOnboarded = true,
                    name = name.trim().ifBlank { "Caçador" },
                    birthDate = birthDate.trim(),
                    gender = gender,
                    age = age,
                    isMale = isMale,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    avatarId = avatarId,
                    calorieTarget = targets.calories,
                    proteinTargetG = targets.proteinG,
                    carbsTargetG = targets.carbsG,
                    fatTargetG = targets.fatG,
                    rpgClass = RpgClass.NOVICE,
                    totalXp = 0
                )
            )
            _statusMessage.value = "[SISTEMA] Despertar concluído! Bem-vindo, $name (Rank E • Aprendiz)."
        }
    }

    fun updateAvatar(avatarId: String) {
        viewModelScope.launch {
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            db.userProfileDao().upsert(current.copy(avatarId = avatarId))
            _statusMessage.value = "[SISTEMA] Avatar do Caçador atualizado!"
        }
    }

    fun updateAccountProfile(
        name: String,
        birthDate: String,
        gender: UserGender,
        heightCm: Double,
        weightKg: Double,
        avatarId: String,
        apiKey: String
    ) {
        viewModelScope.launch {
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            val age = RpgEngine.calculateAgeFromBirthDate(birthDate)
            val isMale = gender != UserGender.FEMALE
            val targets = SportsScienceEngine.calculateMacroTargets(
                weightKg = weightKg,
                heightCm = heightCm,
                age = age,
                isMale = isMale,
                bodyFatPercent = current.bodyFatPercent,
                activityMultiplier = current.activityMultiplier,
                goal = current.goal,
                extraActiveCalories = _healthSnapshot.value.activeCaloriesToday
            )
            db.userProfileDao().upsert(
                current.copy(
                    name = name.trim().ifBlank { current.name },
                    birthDate = birthDate.trim().ifBlank { current.birthDate },
                    gender = gender,
                    age = age,
                    isMale = isMale,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    avatarId = avatarId,
                    calorieTarget = targets.calories,
                    proteinTargetG = targets.proteinG,
                    carbsTargetG = targets.carbsG,
                    fatTargetG = targets.fatG
                )
            )
            saveGeminiApiKey(apiKey)
            _statusMessage.value = "Conta e configurações salvas!"
        }
    }

    fun addWeeklyScheduleEntry(dayOfWeek: Int, timeText: String, sport: SportType) {
        viewModelScope.launch {
            val cleanTime = timeText.trim().ifBlank { "18:30" }
            db.weeklyScheduleDao().insert(
                WeeklyScheduleEntryEntity(
                    dayOfWeek = dayOfWeek,
                    timeText = cleanTime,
                    sport = sport
                )
            )
            _statusMessage.value = "${sport.emoji} ${sport.label} às $cleanTime adicionado à agenda!"
        }
    }

    fun removeWeeklyScheduleEntry(entry: WeeklyScheduleEntryEntity) {
        viewModelScope.launch {
            db.weeklyScheduleDao().delete(entry)
            _statusMessage.value = "${entry.sport.label} (${entry.timeText}) removido da agenda."
        }
    }

    fun updateDietPreferences(
        dislikedIds: Set<String>,
        supplementIds: Set<String>,
        gymWorkoutTime: String = "",
        volleyballTime: String = ""
    ) {
        viewModelScope.launch {
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            db.userProfileDao().upsert(
                current.copy(
                    dislikedIngredientsCsv = dislikedIds.joinToString(","),
                    selectedSupplementsCsv = supplementIds.joinToString(","),
                    gymWorkoutTime = gymWorkoutTime.trim().ifBlank { "18:30" },
                    volleyballTime = volleyballTime.trim()
                )
            )
            _statusMessage.value = "Preferências de dieta, Liv Up, suplementos e horários atualizados!"
        }
    }

    fun logDailySatiety(level: SatietyLevel, note: String = "") {
        viewModelScope.launch {
            db.dailySatietyDao().upsert(
                DailySatietyLogEntity(
                    dateIso = todayIso,
                    level = level,
                    note = note.trim()
                )
            )
            // Recalcula meta calórica considerando o feedback de fome/saciedade
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            val baseTargets = SportsScienceEngine.calculateMacroTargets(
                weightKg = current.weightKg,
                heightCm = current.heightCm,
                age = current.age,
                isMale = current.isMale,
                bodyFatPercent = current.bodyFatPercent,
                activityMultiplier = current.activityMultiplier,
                goal = current.goal,
                extraActiveCalories = _healthSnapshot.value.activeCaloriesToday
            )
            val adjustedCalories = (baseTargets.calories + level.calorieAdjustment).coerceAtLeast(1500)
            val adjustedCarbs = (baseTargets.carbsG + (level.calorieAdjustment / 4)).coerceAtLeast(80)
            db.userProfileDao().upsert(
                current.copy(
                    calorieTarget = adjustedCalories,
                    carbsTargetG = adjustedCarbs
                )
            )
            _statusMessage.value = "Saciedade registrada (${level.label}). Meta ajustada para $adjustedCalories kcal!"
            awardXp(XpActionType.MEAL_MANUAL, "Check-in Saciedade (${level.label})")
            refreshCoachAdvice()
        }
    }

    fun logLivUpMeal(meal: LivUpMeal, mealType: String) {
        viewModelScope.launch {
            db.mealDao().insert(
                MealEntryEntity(
                    dateIso = todayIso,
                    mealType = mealType,
                    description = "Liv Up: ${meal.name} (${meal.portionG}g)",
                    calories = meal.calories,
                    proteinG = meal.proteinG,
                    carbsG = meal.carbsG,
                    fatG = meal.fatG,
                    aiConfidenceNote = "Catálogo Liv Up • ${meal.highlight}"
                )
            )
            _statusMessage.value = "Marmita Liv Up adicionada ($mealType): ${meal.calories} kcal • ${meal.proteinG}g P!"
            awardXp(XpActionType.MEAL_PHOTO, "Marmita Liv Up ($mealType)")
        }
    }

    fun logFitProduct(product: FitProductItem, mealType: String = "Suplemento / Lanche") {
        viewModelScope.launch {
            db.mealDao().insert(
                MealEntryEntity(
                    dateIso = todayIso,
                    mealType = mealType,
                    description = "${product.name} — ${product.servingLabel}",
                    calories = product.calories,
                    proteinG = product.proteinG,
                    carbsG = product.carbsG,
                    fatG = product.fatG,
                    aiConfidenceNote = product.brandOrType
                )
            )
            _statusMessage.value = "${product.name} registrado! (${product.proteinG}g P)"
            awardXp(XpActionType.MEAL_MANUAL, "Produto Fit: ${product.name}")
        }
    }

    fun chooseRpgClass(selectedClass: RpgClass) {
        viewModelScope.launch {
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            val info = RpgEngine.calculateLevelInfo(current.totalXp, current.rpgClass)
            if (info.level < RpgEngine.CLASS_CHANGE_LEVEL) {
                _statusMessage.value = "Alcance o Nível ${RpgEngine.CLASS_CHANGE_LEVEL} para mudar de classe!"
                return@launch
            }
            val updated = when (selectedClass) {
                RpgClass.SWORDSMAN -> current.copy(rpgClass = selectedClass, statStr = current.statStr + 5, statVit = current.statVit + 5)
                RpgClass.ARCHER -> current.copy(rpgClass = selectedClass, statAgi = current.statAgi + 5, statDex = current.statDex + 5)
                RpgClass.THIEF -> current.copy(rpgClass = selectedClass, statAgi = current.statAgi + 5, statLuk = current.statLuk + 5)
                RpgClass.ACOLYTE -> current.copy(rpgClass = selectedClass, statInt = current.statInt + 5, statVit = current.statVit + 5)
                RpgClass.MAGE -> current.copy(rpgClass = selectedClass, statInt = current.statInt + 5, statDex = current.statDex + 5)
                RpgClass.MERCHANT -> current.copy(rpgClass = selectedClass, statLuk = current.statLuk + 5, statStr = current.statStr + 5)
                RpgClass.NOVICE -> current
            }
            db.userProfileDao().upsert(updated)
            db.rpgXpEventDao().insert(
                RpgXpEventEntity(
                    dateIso = todayIso,
                    actionLabel = "Mudança de Classe: ${selectedClass.title}!",
                    xpEarned = 0
                )
            )
            _statusMessage.value = "Parabéns! Você agora é ${selectedClass.title} (${selectedClass.subtitle})!"
        }
    }

    private suspend fun awardXp(action: XpActionType, extraLabel: String? = null) {
        val current = db.userProfileDao().getProfileOnce() ?: return
        val before = RpgEngine.calculateLevelInfo(current.totalXp, current.rpgClass)
        val reward = RpgEngine.rewardFor(action, current.rpgClass)
        val newTotalXp = current.totalXp + reward.xp
        val after = RpgEngine.calculateLevelInfo(newTotalXp, current.rpgClass)

        db.userProfileDao().upsert(
            current.copy(
                totalXp = newTotalXp,
                statStr = current.statStr + reward.strDelta,
                statAgi = current.statAgi + reward.agiDelta,
                statVit = current.statVit + reward.vitDelta,
                statInt = current.statInt + reward.intDelta,
                statDex = current.statDex + reward.dexDelta,
                statLuk = current.statLuk + reward.lukDelta
            )
        )
        db.rpgXpEventDao().insert(
            RpgXpEventEntity(
                dateIso = todayIso,
                actionLabel = extraLabel ?: reward.label,
                xpEarned = reward.xp
            )
        )

        when {
            after.canChooseClass && !before.canChooseClass -> {
                _statusMessage.value = "NÍVEL 20 ALCANÇADO! Escolha sua Classe estilo Ragnarok na aba Jornada!"
            }
            after.stage.number > before.stage.number -> {
                _statusMessage.value = "FASE ${after.stage.number} DESBLOQUEADA: ${after.stage.name}! (+${reward.xp} XP)"
            }
            after.level > before.level -> {
                _statusMessage.value = "LEVEL UP! Você chegou ao Nível ${after.level}! (+${reward.xp} XP)"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun checkForAppUpdate() {
        viewModelScope.launch {
            _updateState.value = UpdateUiState.Checking
            val result = updateManager.checkLatestRelease()
            _updateState.value = result
            when (result) {
                is UpdateUiState.Available -> _statusMessage.value = "Nova versão v${result.latestVersion} disponível!"
                is UpdateUiState.UpToDate -> _statusMessage.value = "Você já está na última versão (v${result.currentVersion})."
                is UpdateUiState.Error -> _statusMessage.value = result.message
                else -> Unit
            }
        }
    }

    fun downloadAndInstallUpdate(apkUrl: String, latestVersion: String) {
        viewModelScope.launch {
            _updateState.value = UpdateUiState.Downloading(0)
            val result = updateManager.downloadAndLaunchInstaller(apkUrl) { pct ->
                _updateState.value = UpdateUiState.Downloading(pct)
            }
            if (result.isSuccess) {
                _updateState.value = UpdateUiState.ReadyToInstall(latestVersion)
                _statusMessage.value = "Instalador aberto para v$latestVersion!"
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Falha no download"
                _updateState.value = UpdateUiState.Error(msg)
                _statusMessage.value = msg
            }
        }
    }

    fun saveGeminiApiKey(key: String) {
        val clean = key.trim()
        prefs.edit().putString("gemini_api_key", clean).apply()
        _geminiApiKey.value = clean
        _statusMessage.value = if (clean.isNotEmpty()) {
            "Chave Gemini salva com sucesso!"
        } else {
            "Chave removida (modo demonstração ativo)."
        }
    }

    fun syncHealthConnect() {
        viewModelScope.launch {
            val snap = healthManager.readTodaySnapshot()
            _healthSnapshot.value = snap
            if (snap.isConnected) {
                _statusMessage.value = "Wearables sincronizados: ${snap.stepsToday} passos • Sono ${snap.sleepHoursLastNight}h"
            }
        }
    }

    fun openHealthConnectSettings() {
        healthManager.openHealthConnectSettingsOrStore()
    }

    fun clearAllHistoryData() {
        viewModelScope.launch {
            db.mealDao().deleteAll()
            db.workoutLogDao().deleteAll()
            db.bodyMeasurementDao().deleteAll()
            db.movementAnalysisDao().deleteAll()
            db.volleyballTestDao().deleteAll()
            db.rpgXpEventDao().deleteAll()
            db.dailySatietyDao().deleteAll()
            db.exerciseFeedbackDao().deleteAll()
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            db.userProfileDao().upsert(
                current.copy(
                    totalXp = 0,
                    rpgClass = RpgClass.NOVICE,
                    statStr = 5,
                    statAgi = 5,
                    statVit = 5,
                    statInt = 5,
                    statDex = 5,
                    statLuk = 5
                )
            )
            _statusMessage.value = "Histórico zerado! Todos os dados de exemplo foram removidos."
            refreshCoachAdvice()
        }
    }

    fun getAdaptedExercises(category: WorkoutCategory): List<AdaptedExercise> {
        val eqSet = activeGym.value?.equipmentSet()
            ?: EquipmentCatalog.allEquipment.map { it.id }.toSet()
        return EquipmentCatalog.getAdaptedWorkout(category, eqSet)
    }

    fun getAdaptedPlannedExercises(day: PlannedWorkoutDayEntity): List<AdaptedExercise> {
        val eqSet = activeGym.value?.equipmentSet()
            ?: EquipmentCatalog.allEquipment.map { it.id }.toSet()
        return WorkoutPlannerEngine.adaptPlannedExercises(day.exerciseIds(), eqSet)
    }

    fun getSuggestedLoadKg(exercise: ExerciseDefinition): Double {
        val profile = userProfile.value
        val lastLog = recentWorkoutLogs.value.firstOrNull { it.exerciseId == exercise.id }
        val lastFb = exerciseFeedbacks.value.firstOrNull { it.exerciseId == exercise.id }
        return WorkoutPlannerEngine.suggestLoadKg(
            exercise = exercise,
            bodyWeightKg = profile.weightKg,
            experience = profile.experienceLevel,
            lastLog = lastLog,
            lastFeedback = lastFb
        )
    }

    fun completeWorkoutInterview(
        goal: TrainingGoal,
        experience: ExperienceLevel,
        selectedDays: Set<Int>,
        includeVolleyball: Boolean,
        includeAbs: Boolean,
        jointCautions: String
    ) {
        viewModelScope.launch {
            val safeDays = if (selectedDays.isEmpty()) setOf(1, 3, 5) else selectedDays
            val current = db.userProfileDao().getProfileOnce() ?: userProfile.value
            val targets = SportsScienceEngine.calculateMacroTargets(
                weightKg = current.weightKg,
                heightCm = current.heightCm,
                age = current.age,
                isMale = current.isMale,
                bodyFatPercent = current.bodyFatPercent,
                activityMultiplier = current.activityMultiplier,
                goal = goal,
                extraActiveCalories = _healthSnapshot.value.activeCaloriesToday
            )
            db.userProfileDao().upsert(
                current.copy(
                    goal = goal,
                    hasCompletedWorkoutInterview = true,
                    experienceLevel = experience,
                    trainingDaysCsv = safeDays.sorted().joinToString(","),
                    includeVolleyballPlan = includeVolleyball,
                    includeAbsPlan = includeAbs,
                    jointCautions = jointCautions.trim(),
                    calorieTarget = targets.calories,
                    proteinTargetG = targets.proteinG,
                    carbsTargetG = targets.carbsG,
                    fatTargetG = targets.fatG
                )
            )
            val plan = WorkoutPlannerEngine.generateWeeklyPlan(
                selectedDays = safeDays,
                goal = goal,
                includeVolleyball = includeVolleyball,
                includeAbs = includeAbs
            )
            db.plannedWorkoutDao().deleteAll()
            db.plannedWorkoutDao().upsertAll(plan)
            _statusMessage.value = "[SISTEMA] Plano semanal montado para ${safeDays.size} dias! (+50 XP)"
            awardXp(XpActionType.HYPERTROPHY_SET, "Plano de Treino Criado")
        }
    }

    fun startWorkoutSession(dayOfWeek: Int) {
        _activeSessionDay.value = dayOfWeek
        _statusMessage.value = "[RAID INICIADA] Registre suas séries e dê feedback ao final de cada exercício!"
    }

    fun finishWorkoutSession() {
        viewModelScope.launch {
            _activeSessionDay.value = null
            _isRestRunning.value = false
            _statusMessage.value = "[RAID CONCLUÍDA] Treino finalizado! Cargas atualizadas para a próxima sessão (+120 XP)."
            awardXp(XpActionType.DAILY_PHOTO, "Treino do Dia Concluído")
        }
    }

    fun submitExerciseFeedback(
        exerciseId: String,
        exerciseName: String,
        feedback: ExecutionFeedbackLevel,
        lastUsedWeightKg: Double,
        note: String = ""
    ) {
        viewModelScope.launch {
            db.exerciseFeedbackDao().insert(
                ExerciseFeedbackEntity(
                    dateIso = todayIso,
                    exerciseId = exerciseId,
                    exerciseName = exerciseName,
                    feedback = feedback,
                    lastUsedWeightKg = lastUsedWeightKg,
                    note = note.trim()
                )
            )
            _statusMessage.value = "Feedback salvo (${feedback.label})! ${feedback.summaryTip}"
            awardXp(XpActionType.HYPERTROPHY_SET, "Feedback: $exerciseName")
        }
    }

    fun updateProfileGoalAndSplit(goal: TrainingGoal, split: WorkoutSplit) {
        viewModelScope.launch {
            val current = userProfile.value
            val targets = SportsScienceEngine.calculateMacroTargets(
                weightKg = current.weightKg,
                heightCm = current.heightCm,
                age = current.age,
                isMale = current.isMale,
                bodyFatPercent = current.bodyFatPercent,
                activityMultiplier = current.activityMultiplier,
                goal = goal,
                extraActiveCalories = _healthSnapshot.value.activeCaloriesToday
            )
            db.userProfileDao().upsert(
                current.copy(
                    goal = goal,
                    split = split,
                    calorieTarget = targets.calories,
                    proteinTargetG = targets.proteinG,
                    carbsTargetG = targets.carbsG,
                    fatTargetG = targets.fatG
                )
            )
            _statusMessage.value = "Objetivo e metas nutricionais recalculados para ${goal.label}."
        }
    }

    fun selectActiveGym(gymId: Long) {
        viewModelScope.launch {
            db.userProfileDao().upsert(userProfile.value.copy(activeGymId = gymId))
            val name = gyms.value.firstOrNull { it.id == gymId }?.name ?: "Academia"
            _statusMessage.value = "Treinos adaptados automaticamente para: $name"
        }
    }

    fun saveGym(id: Long = 0, name: String, locationNote: String, equipmentIds: Set<String>) {
        viewModelScope.launch {
            val savedId = db.gymDao().upsert(
                GymEntity(
                    id = id,
                    name = name.trim(),
                    locationNote = locationNote.trim(),
                    equipmentIdsCsv = equipmentIds.joinToString(",")
                )
            )
            if (id == 0L) {
                db.userProfileDao().upsert(userProfile.value.copy(activeGymId = savedId))
            }
            _statusMessage.value = "Academia \"$name\" salva com ${equipmentIds.size} aparelhos!"
        }
    }

    fun analyzeAndLogMealPhoto(bitmap: Bitmap, mealType: String) {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching {
                val photoPath = saveBitmapToInternalStorage(bitmap, "meals", "meal_${System.currentTimeMillis()}.jpg")
                val analyzed = geminiService.analyzeMealPhoto(_geminiApiKey.value, bitmap, mealType)
                db.mealDao().insert(
                    MealEntryEntity(
                        dateIso = todayIso,
                        mealType = mealType,
                        description = analyzed.description,
                        calories = analyzed.calories,
                        proteinG = analyzed.proteinG,
                        carbsG = analyzed.carbsG,
                        fatG = analyzed.fatG,
                        photoPath = photoPath,
                        aiConfidenceNote = analyzed.confidenceNote
                    )
                )
                _statusMessage.value = "Refeição registrada via IA: ${analyzed.calories} kcal (${analyzed.proteinG}g P) • +45 XP"
                awardXp(XpActionType.MEAL_PHOTO, "Foto de Refeição ($mealType)")
            }.onFailure {
                _statusMessage.value = "Erro ao analisar refeição: ${it.message}"
            }
            _isBusy.value = false
        }
    }

    fun deleteMeal(meal: MealEntryEntity) {
        viewModelScope.launch {
            db.mealDao().delete(meal)
        }
    }

    fun saveManualMeal(
        id: Long = 0L,
        mealType: String,
        description: String,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int,
        photoPath: String? = null
    ) {
        viewModelScope.launch {
            db.mealDao().insert(
                MealEntryEntity(
                    id = id,
                    dateIso = todayIso,
                    mealType = mealType,
                    description = description.trim(),
                    calories = calories,
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG,
                    photoPath = photoPath,
                    aiConfidenceNote = if (id == 0L) "Registro manual" else "Editado manualmente"
                )
            )
            _statusMessage.value = "Refeição salva: $calories kcal (${proteinG}g P) • +25 XP"
            if (id == 0L) awardXp(XpActionType.MEAL_MANUAL, "Refeição ($mealType)")
        }
    }

    fun saveVolleyballTest(
        verticalJumpCm: Double,
        approachJumpCm: Double,
        attackReachCm: Double,
        notes: String
    ) {
        viewModelScope.launch {
            db.volleyballTestDao().insert(
                VolleyballTestEntity(
                    dateIso = todayIso,
                    verticalJumpCm = verticalJumpCm,
                    approachJumpCm = approachJumpCm,
                    attackReachCm = attackReachCm,
                    notes = notes.trim()
                )
            )
            _statusMessage.value = "Teste de vôlei salvo! Impulsão c/ passada: ${approachJumpCm} cm • +90 XP"
            awardXp(XpActionType.VOLLEYBALL_TEST, "Teste de Impulsão (${approachJumpCm} cm)")
        }
    }

    fun startRestTimer(seconds: Int) {
        val safe = seconds.coerceAtLeast(15)
        _restTotalSeconds.value = safe
        _restRemainingSeconds.value = safe
        _isRestRunning.value = true
    }

    fun tickRestTimer() {
        val next = (_restRemainingSeconds.value - 1).coerceAtLeast(0)
        _restRemainingSeconds.value = next
        if (next == 0) _isRestRunning.value = false
    }

    fun toggleRestTimer() {
        if (_restRemainingSeconds.value == 0) {
            _restRemainingSeconds.value = _restTotalSeconds.value
        }
        _isRestRunning.value = !_isRestRunning.value
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val updated = (_restRemainingSeconds.value + deltaSeconds).coerceAtLeast(0)
        _restRemainingSeconds.value = updated
        if (updated > _restTotalSeconds.value) _restTotalSeconds.value = updated
    }

    fun resetRestTimer() {
        _isRestRunning.value = false
        _restRemainingSeconds.value = _restTotalSeconds.value
    }

    fun logWorkoutSet(
        category: WorkoutCategory,
        exerciseId: String,
        exerciseName: String,
        setNumber: Int,
        weightKg: Double,
        reps: Int,
        rir: Int
    ) {
        viewModelScope.launch {
            db.workoutLogDao().insert(
                WorkoutLogEntity(
                    dateIso = todayIso,
                    workoutCategory = category,
                    exerciseId = exerciseId,
                    exerciseName = exerciseName,
                    setNumber = setNumber,
                    weightKg = weightKg,
                    reps = reps,
                    rir = rir
                )
            )
            val next = SportsScienceEngine.suggestNextLoadKg(weightKg, reps, rir)
            _statusMessage.value = "Série salva! Próxima carga sugerida: ${next} kg"
            val xpAction = when (category) {
                WorkoutCategory.HYPERTROPHY -> XpActionType.HYPERTROPHY_SET
                WorkoutCategory.VOLLEYBALL_JUMP, WorkoutCategory.VOLLEYBALL_ATTACK -> XpActionType.VOLLEYBALL_SET
                WorkoutCategory.ABS_CORE -> XpActionType.ABS_SET
            }
            awardXp(xpAction, "Série: $exerciseName")
        }
    }

    fun analyzeRecordedMovement(videoUri: Uri, exerciseName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching {
                val telemetry = poseAnalyzer.extractAndAnalyzeVideo(videoUri, exerciseName)
                val analysis = geminiService.analyzeExerciseMovement(
                    apiKey = _geminiApiKey.value,
                    exerciseName = exerciseName,
                    frames = telemetry.extractedFrames,
                    poseSummary = telemetry,
                    videoPath = videoUri.toString()
                )
                db.movementAnalysisDao().insert(analysis)
                _statusMessage.value = "Movimento avaliado! Nota técnica: ${analysis.score}/100 • +80 XP"
                awardXp(XpActionType.MOVEMENT_VIDEO, "Vídeo IA: $exerciseName")
            }.onFailure {
                _statusMessage.value = "Falha ao analisar vídeo: ${it.message}"
            }
            _isBusy.value = false
        }
    }

    fun saveBodyMeasurement(
        weightKg: Double?,
        bioBodyFat: Double?,
        skeletalMuscleKg: Double?,
        bodyWater: Double?,
        visceralFat: Int?,
        foldChest: Double?,
        foldAbdomen: Double?,
        foldThigh: Double?,
        waistCm: Double?,
        abdomenCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        thighCm: Double?,
        calfCm: Double?,
        dailyPhotoBitmap: Bitmap?,
        notes: String
    ) {
        viewModelScope.launch {
            val profile = userProfile.value
            val caliperBf = if (foldChest != null && foldAbdomen != null && foldThigh != null) {
                SportsScienceEngine.calculateJacksonPollock3(
                    isMale = profile.isMale,
                    age = profile.age,
                    fold1Mm = foldChest,
                    fold2Mm = foldAbdomen,
                    fold3Mm = foldThigh
                )
            } else null

            val photoPath = dailyPhotoBitmap?.let {
                saveBitmapToInternalStorage(it, "progress", "daily_${todayIso}_${System.currentTimeMillis()}.jpg")
            }

            db.bodyMeasurementDao().insert(
                BodyMeasurementEntity(
                    dateIso = todayIso,
                    weightKg = weightKg,
                    bioBodyFatPercent = bioBodyFat,
                    skeletalMuscleKg = skeletalMuscleKg,
                    bodyWaterPercent = bodyWater,
                    visceralFatLevel = visceralFat,
                    skinfoldChestMm = foldChest,
                    skinfoldAbdomenMm = foldAbdomen,
                    skinfoldThighMm = foldThigh,
                    caliperBodyFatPercent = caliperBf,
                    waistCm = waistCm,
                    abdomenCm = abdomenCm,
                    chestCm = chestCm,
                    armCm = armCm,
                    thighCm = thighCm,
                    calfCm = calfCm,
                    dailyPhotoPath = photoPath,
                    notes = notes
                )
            )

            // Atualiza peso e % gordura no perfil + recalcula macros automaticamente
            val updatedWeight = weightKg ?: profile.weightKg
            val updatedBf = caliperBf ?: bioBodyFat ?: profile.bodyFatPercent
            val targets = SportsScienceEngine.calculateMacroTargets(
                weightKg = updatedWeight,
                heightCm = profile.heightCm,
                age = profile.age,
                isMale = profile.isMale,
                bodyFatPercent = updatedBf,
                activityMultiplier = profile.activityMultiplier,
                goal = profile.goal,
                extraActiveCalories = _healthSnapshot.value.activeCaloriesToday
            )
            db.userProfileDao().upsert(
                profile.copy(
                    weightKg = updatedWeight,
                    bodyFatPercent = updatedBf,
                    calorieTarget = targets.calories,
                    proteinTargetG = targets.proteinG,
                    carbsTargetG = targets.carbsG,
                    fatTargetG = targets.fatG
                )
            )
            _statusMessage.value = "Indicadores salvos! ${caliperBf?.let { "Adipômetro: $it% gordura." } ?: ""}"
            awardXp(XpActionType.BODY_MEASUREMENT, "Indicadores (Bio/Adipômetro/Fita)")
            if (dailyPhotoBitmap != null) {
                awardXp(XpActionType.DAILY_PHOTO, "Foto Diária de Evolução")
            }
            refreshCoachAdvice()
        }
    }

    fun refreshCoachAdvice() {
        viewModelScope.launch {
            _isBusy.value = true
            val latestPhoto = measurements.value.firstOrNull()?.dailyPhotoPath?.let { path ->
                withContext(Dispatchers.IO) {
                    runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
                }
            }
            _coachAdvice.value = geminiService.generateHolisticCoachAdvice(
                apiKey = _geminiApiKey.value,
                profile = userProfile.value,
                todayMeals = todayMeals.value,
                recentWorkouts = recentWorkoutLogs.value,
                latestMeasurements = measurements.value,
                health = _healthSnapshot.value,
                dailyPhotoBitmap = latestPhoto,
                todaySatiety = todaySatiety.value?.level
            )
            _isBusy.value = false
        }
    }

    private suspend fun saveBitmapToInternalStorage(
        bitmap: Bitmap,
        folderName: String,
        fileName: String
    ): String = withContext(Dispatchers.IO) {
        val dir = File(getApplication<Application>().filesDir, folderName).apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        file.absolutePath
    }
}
