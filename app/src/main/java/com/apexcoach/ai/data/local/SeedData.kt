package com.apexcoach.ai.data.local

import com.apexcoach.ai.data.model.EquipmentCatalog
import com.apexcoach.ai.data.model.GymEntity
import com.apexcoach.ai.data.model.UserProfileEntity

object SeedData {
    /**
     * Popula apenas os 2 modelos iniciais de academia (Smart Fit e Condomínio)
     * e o perfil vazio para o Onboarding. NENHUM dado fictício de refeição,
     * peso, gordura ou salto é inserido.
     */
    suspend fun seedIfEmpty(db: ApexCoachDatabase) {
        if (db.gymDao().count() == 0) {
            val smartFitEquipment = EquipmentCatalog.smartFitPresetIds.joinToString(",")
            val condoGymEquipment = listOf(
                "dumbbells", "bench_adjustable", "cable_crossover",
                "leg_press_45", "treadmill", "resistance_bands"
            ).joinToString(",")

            val mainGymId = db.gymDao().upsert(
                GymEntity(
                    name = "Smart Fit (Padrão)",
                    locationNote = "Matrix / Life Fitness / Hammer / Movement",
                    equipmentIdsCsv = smartFitEquipment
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
                        isOnboarded = false,
                        name = "",
                        activeGymId = mainGymId
                    )
                )
            }
        }
    }
}
