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
    // Progressão RPG (estilo Ragnarok)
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
    val volleyballTime: String = "20:00"
) {
    fun dislikedSet(): Set<String> =
        dislikedIngredientsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun supplementsSet(): Set<String> =
        selectedSupplementsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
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
