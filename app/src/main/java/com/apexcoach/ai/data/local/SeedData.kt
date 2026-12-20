package com.apexcoach.ai.data.local

import com.apexcoach.ai.data.model.BodyMeasurementEntity
import com.apexcoach.ai.data.model.EquipmentCatalog
import com.apexcoach.ai.data.model.GymEntity
import com.apexcoach.ai.data.model.MealEntryEntity
import com.apexcoach.ai.data.model.UserProfileEntity
import com.apexcoach.ai.data.model.VolleyballTestEntity
import java.time.LocalDate

object SeedData {
    suspend fun seedIfEmpty(db: ApexCoachDatabase) {
        if (db.gymDao().count() == 0) {
            val fullGymEquipment = EquipmentCatalog.allEquipment.joinToString(",") { it.id }
            val condoGymEquipment = listOf(
                "dumbbells", "bench_adjustable", "cable_crossover",
                "leg_press_45", "treadmill", "resistance_bands"
            ).joinToString(",")

            val mainGymId = db.gymDao().upsert(
                GymEntity(
                    name = "Academia Principal (Completa)",
                    locationNote = "Estrutura completa de musculação + área funcional",
                    equipmentIdsCsv = fullGymEquipment
                )
            )
            db.gymDao().upsert(
                GymEntity(
                    name = "Academia do Condomínio",
                    locationNote = "Halteres, polia, leg press e elásticos",
                    equipmentIdsCsv = condoGymEquipment
                )
            )

            if (db.userProfileDao().getProfileOnce() == null) {
                db.userProfileDao().upsert(
                    UserProfileEntity(
                        id = 1,
                        name = "Atleta",
                        activeGymId = mainGymId
                    )
                )
            }

            val today = LocalDate.now().toString()
            db.mealDao().insert(
                MealEntryEntity(
                    dateIso = today,
                    mealType = "Café da Manhã",
                    description = "Ovos mexidos (3 un), pão integral (2 fatias) e banana com aveia",
                    calories = 520,
                    proteinG = 31,
                    carbsG = 58,
                    fatG = 17,
                    aiConfidenceNote = "Exemplo inicial — tire uma foto para registrar via IA"
                )
            )
            val weekAgo = LocalDate.now().minusDays(7).toString()
            db.bodyMeasurementDao().insert(
                BodyMeasurementEntity(
                    dateIso = weekAgo,
                    weightKg = 78.6,
                    bioBodyFatPercent = 15.8,
                    skeletalMuscleKg = 37.4,
                    bodyWaterPercent = 60.0,
                    visceralFatLevel = 6,
                    skinfoldChestMm = 12.0,
                    skinfoldAbdomenMm = 19.0,
                    skinfoldThighMm = 14.5,
                    caliperBodyFatPercent = 15.1,
                    waistCm = 82.2,
                    abdomenCm = 84.8,
                    chestCm = 101.5,
                    armCm = 37.3,
                    thighCm = 57.6,
                    calfCm = 38.4,
                    notes = "Medição semana anterior",
                    timestampMs = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
                )
            )
            db.bodyMeasurementDao().insert(
                BodyMeasurementEntity(
                    dateIso = today,
                    weightKg = 78.2,
                    bioBodyFatPercent = 15.2,
                    skeletalMuscleKg = 37.8,
                    bodyWaterPercent = 60.4,
                    visceralFatLevel = 6,
                    skinfoldChestMm = 11.0,
                    skinfoldAbdomenMm = 18.0,
                    skinfoldThighMm = 14.0,
                    caliperBodyFatPercent = 14.4,
                    waistCm = 81.5,
                    abdomenCm = 84.0,
                    chestCm = 102.0,
                    armCm = 37.5,
                    thighCm = 58.0,
                    calfCm = 38.5,
                    notes = "Avaliação base (Bioimpedância + Adipômetro + Fita)"
                )
            )
            db.volleyballTestDao().insert(
                VolleyballTestEntity(
                    dateIso = weekAgo,
                    verticalJumpCm = 54.0,
                    approachJumpCm = 63.0,
                    attackReachCm = 296.0,
                    notes = "Baseline inicial",
                    timestampMs = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
                )
            )
            db.volleyballTestDao().insert(
                VolleyballTestEntity(
                    dateIso = today,
                    verticalJumpCm = 56.5,
                    approachJumpCm = 66.0,
                    attackReachCm = 299.0,
                    notes = "Após 1 semana de pliometria"
                )
            )
        }
    }
}
