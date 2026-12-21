package com.apexcoach.ai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TrainingGoal(val label: String, val calorieDelta: Int, val proteinPerKg: Double) {
    HYPERTROPHY("Hipertrofia Limpa", 300, 2.0),
    RECOMPOSITION("Recomposição Corporal", 0, 2.1),
    CUTTING("Definição (Cutting)", -400, 2.2),
    VOLLEYBALL_PERFORMANCE("Performance no Vôlei", 200, 1.9)
}

enum class WorkoutSplit(val label: String, val daysPerWeek: Int) {
    UPPER_LOWER("Upper / Lower (Ideal c/ Vôlei)", 4),
    PUSH_PULL_LEGS("Push / Pull / Legs (PPL)", 6),
    FULL_BODY("Full Body", 3),
    ABC("ABC Tradicional", 3)
}

enum class EquipmentCategory(val label: String) {
    FREE_WEIGHTS("Pesos Livres"),
    RACKS_BENCHES("Bancos e Racks"),
    CABLES("Cabos e Polias"),
    LOWER_MACHINES("Máquinas — Pernas"),
    UPPER_MACHINES("Máquinas — Superiores"),
    PERFORMANCE_CORE("Performance, Vôlei e Core"),
    CARDIO("Cardio")
}

enum class WorkoutCategory(val label: String) {
    HYPERTROPHY("Hipertrofia"),
    VOLLEYBALL_JUMP("Vôlei — Impulsão"),
    VOLLEYBALL_ATTACK("Vôlei — Força de Ataque"),
    ABS_CORE("Abdômen e Core")
}

data class EquipmentItem(
    val id: String,
    val name: String,
    val category: EquipmentCategory,
    val imageUrl: String = "",
    val brandReference: String = "",
    val visualTip: String = ""
)

data class ExerciseDefinition(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val category: WorkoutCategory,
    val movementPattern: String,
    val requiredEquipmentIds: List<String>, // vazio = peso corporal
    val defaultSets: Int,
    val defaultReps: String,
    val restSeconds: Int,
    val rirTarget: Int,
    val coachingCue: String,
    val setupHeightTip: String = "",
    val positioningTip: String = "",
    val safetyCautions: String = "",
    val demoImageStartUrl: String = "",
    val demoImageEndUrl: String = "",
    val shortVideoUrl: String = "",
    val fallbackExerciseIds: List<String> = emptyList()
)

data class AdaptedExercise(
    val exercise: ExerciseDefinition,
    val isAdapted: Boolean,
    val originalExerciseName: String? = null,
    val missingEquipmentNote: String? = null
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val isOnboarded: Boolean = false,
    val name: String = "Atleta",
    val birthDate: String = "01/01/1998", // dd/MM/yyyy
    val gender: UserGender = UserGender.MALE,
    val age: Int = 28,
    val isMale: Boolean = true,
    val heightCm: Double = 180.0,
    val weightKg: Double = 78.0,
    val bodyFatPercent: Double? = 15.0,
    val activityMultiplier: Double = 1.6,
    val goal: TrainingGoal = TrainingGoal.HYPERTROPHY,
    val split: WorkoutSplit = WorkoutSplit.UPPER_LOWER,
    val activeGymId: Long = 1L,
    val calorieTarget: Int = 2850,
    val proteinTargetG: Int = 160,
    val carbsTargetG: Int = 365,
    val fatTargetG: Int = 78,
    // Progressão RPG (estilo Solo Leveling + Ragnarok)
    val avatarId: String = "shadow",
    val rpgClass: RpgClass = RpgClass.NOVICE,
    val totalXp: Int = 0,
    val statStr: Int = 5,
    val statAgi: Int = 5,
    val statVit: Int = 5,
    val statInt: Int = 5,
    val statDex: Int = 5,
    val statLuk: Int = 5,
    val streakDays: Int = 1,
    // Preferências de Dieta (Liv Up, Suplementos e Horários de Treino)
    val dislikedIngredientsCsv: String = "",
    val selectedSupplementsCsv: String = "yopro_25,whey_conc,creatina",
    val gymWorkoutTime: String = "18:30",
    val volleyballTime: String = "20:00",
    // Entrevista de Treino
    val hasCompletedWorkoutInterview: Boolean = false,
    val experienceLevel: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val trainingDaysCsv: String = "1,3,5", // 1=Seg .. 7=Dom
    val includeVolleyballPlan: Boolean = true,
    val includeAbsPlan: Boolean = true,
    val jointCautions: String = ""
) {
    fun dislikedSet(): Set<String> =
        dislikedIngredientsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun supplementsSet(): Set<String> =
        selectedSupplementsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun trainingDaysSet(): Set<Int> =
        trainingDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
}

@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // yyyy-MM-dd
    val mealType: String, // Café, Almoço, Pré-treino, Pós-treino, Jantar, Lanche
    val description: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val photoPath: String? = null,
    val aiConfidenceNote: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "gyms")
data class GymEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val locationNote: String = "",
    val equipmentIdsCsv: String // IDs separados por vírgula
) {
    fun equipmentSet(): Set<String> =
        equipmentIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
}

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val workoutCategory: WorkoutCategory,
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val rir: Int = 2,
    val notes: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    // Balança de Bioimpedância
    val weightKg: Double? = null,
    val bioBodyFatPercent: Double? = null,
    val skeletalMuscleKg: Double? = null,
    val bodyWaterPercent: Double? = null,
    val visceralFatLevel: Int? = null,
    // Adipômetro (Dobras Cutâneas em mm - Jackson-Pollock 3 ou 7 dobras)
    val skinfoldChestMm: Double? = null,
    val skinfoldAbdomenMm: Double? = null,
    val skinfoldThighMm: Double? = null,
    val skinfoldTricepsMm: Double? = null,
    val skinfoldSuprailiacMm: Double? = null,
    val skinfoldSubscapularMm: Double? = null,
    val skinfoldMidaxillaryMm: Double? = null,
    val caliperBodyFatPercent: Double? = null,
    // Fita métrica (cm)
    val waistCm: Double? = null,
    val abdomenCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val calfCm: Double? = null,
    // Foto diária de evolução
    val dailyPhotoPath: String? = null,
    val notes: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "movement_analyses")
data class MovementAnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val exerciseName: String,
    val score: Int, // 0..100
    val isFormCorrect: Boolean,
    val summary: String,
    val positivesCsv: String,
    val correctionsCsv: String,
    val videoPath: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "volleyball_tests")
data class VolleyballTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val verticalJumpCm: Double,
    val approachJumpCm: Double,
    val attackReachCm: Double,
    val notes: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "rpg_xp_events")
data class RpgXpEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val actionLabel: String,
    val xpEarned: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_satiety_logs")
data class DailySatietyLogEntity(
    @PrimaryKey val dateIso: String,
    val level: SatietyLevel,
    val note: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

enum class SportType(
    val label: String,
    val emoji: String,
    val preWorkoutTip: String,
    val postWorkoutTip: String
) {
    GYM(
        label = "Musculação",
        emoji = "🏋️",
        preWorkoutTip = "Carboidrato complexo + proteína leve (pão/banana + Whey ou YoPRO)",
        postWorkoutTip = "Whey/YoPRO 25g + Creatina 5g + carboidrato para hipertrofia"
    ),
    VOLLEYBALL(
        label = "Vôlei",
        emoji = "🏐",
        preWorkoutTip = "Energia rápida (banana/mel/pão) + eletrólitos para máxima impulsão",
        postWorkoutTip = "Reidratação + proteína rápida (Whey/YoPRO) + carboidrato"
    ),
    RUNNING(
        label = "Corrida",
        emoji = "🏃",
        preWorkoutTip = "Carboidrato de digestão rápida (banana/mel/tapioca), pouca fibra/gordura",
        postWorkoutTip = "Água + eletrólitos + carboidrato + proteína para reposição de glicogênio"
    ),
    TENNIS(
        label = "Tênis",
        emoji = "🎾",
        preWorkoutTip = "Carboidrato moderado + hidratação com eletrólitos para partidas longas",
        postWorkoutTip = "Reposição de líquidos + proteína magra (YoPRO/Whey) + fruta"
    ),
    SWIMMING(
        label = "Natação",
        emoji = "🏊",
        preWorkoutTip = "Lanche leve 60 min antes (banana/pão) para evitar desconforto na água",
        postWorkoutTip = "Refeição completa rica em carboidratos e 30g+ de proteína"
    ),
    CYCLING(
        label = "Ciclismo",
        emoji = "🚴",
        preWorkoutTip = "Carboidrato sustentado (aveia/pão integral) + garrafa com eletrólitos",
        postWorkoutTip = "Carboidrato + proteína (Whey/YoPRO 25g) para recuperação de pernas"
    ),
    BEACH_FOOTBALL(
        label = "Futebol / Beach Tennis",
        emoji = "⚽",
        preWorkoutTip = "Carboidrato leve + eletrólitos (areia/campo exige alta hidratação)",
        postWorkoutTip = "Isotônico/água + proteína rápida + carboidrato"
    ),
    FUNCTIONAL(
        label = "Funcional / Cross",
        emoji = "🔥",
        preWorkoutTip = "Carboidrato moderado + proteína leve 60–75 min antes",
        postWorkoutTip = "Whey/YoPRO 25g + Creatina 5g + refeição balanceada"
    ),
    MARTIAL_ARTS(
        label = "Lutas / Boxe / Jiu-Jitsu",
        emoji = "🥋",
        preWorkoutTip = "Lanche leve rico em carboidrato (evite refeições pesadas 90 min antes)",
        postWorkoutTip = "Hidratação intensa + proteína + carboidrato para recuperação muscular"
    ),
    ABS_MOBILITY(
        label = "Abdômen / Mobilidade",
        emoji = "🧘",
        preWorkoutTip = "Hidratação normal; evite estômago muito cheio",
        postWorkoutTip = "Manter distribuição normal de proteínas do dia"
    )
}

@Entity(tableName = "weekly_schedule_entries")
data class WeeklyScheduleEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int, // 1 = Segunda .. 7 = Domingo (ISO java.time.DayOfWeek.value)
    val timeText: String, // HH:mm
    val sport: SportType
)

enum class ExperienceLevel(val label: String, val loadFactor: Double) {
    BEGINNER("Iniciante (0–6m)", 0.65),
    INTERMEDIATE("Intermediário (6m–2a)", 1.0),
    ADVANCED("Avançado (2a+)", 1.35)
}

enum class ExecutionFeedbackLevel(
    val label: String,
    val emoji: String,
    val nextLoadMultiplier: Double,
    val summaryTip: String
) {
    TOO_LIGHT("Leve (subir carga)", "🟢", 1.08, "Carga leve: +5% a +8% sugerido no próximo treino."),
    IDEAL("Perfeito (ideal)", "🟣", 1.03, "Execução ideal! Micro-progressão de +2,5% na próxima."),
    HEAVY("Pesado (manter)", "🟠", 1.00, "No limite bom: manter a carga até estabilizar as reps."),
    PAIN_OR_FORM_BREAK("Desconforto / Técnica", "🔴", 0.90, "Reduzir ~10% da carga e revisar postura/vídeo.")
}

@Entity(tableName = "planned_workout_days")
data class PlannedWorkoutDayEntity(
    @PrimaryKey val dayOfWeek: Int, // 1=Seg .. 7=Dom
    val title: String, // ex: "Treino A — Inferiores & Impulsão"
    val focusSummary: String,
    val category: WorkoutCategory,
    val exerciseIdsCsv: String,
    val estimatedMinutes: Int = 55
) {
    fun exerciseIds(): List<String> =
        exerciseIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "exercise_feedbacks")
data class ExerciseFeedbackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val exerciseId: String,
    val exerciseName: String,
    val feedback: ExecutionFeedbackLevel,
    val lastUsedWeightKg: Double,
    val note: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

data class HealthSnapshot(
    val isConnected: Boolean = false,
    val sourceSummary: String = "Samsung Health • Fitbit • Xiaomi Mi Fitness",
    val stepsToday: Long = 0,
    val activeCaloriesToday: Int = 0,
    val avgHeartRateBpm: Int = 0,
    val sleepHoursLastNight: Double = 0.0,
    val lastSyncedLabel: String = "Não sincronizado",
    val volleyballSessionsThisWeek: Int = 0
)

data class CoachAdvice(
    val headline: String,
    val readinessScore: Int, // 0..100
    val nutritionAdjustment: String,
    val hypertrophyAdjustment: String,
    val volleyballAndRecoveryNote: String,
    val bodyCompositionTrend: String,
    val generatedAt: String
)

data class AnalyzedMealResult(
    val description: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val confidenceNote: String
)
