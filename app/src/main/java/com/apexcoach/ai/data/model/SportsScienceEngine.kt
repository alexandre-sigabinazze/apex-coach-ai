package com.apexcoach.ai.data.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Motor científico de Nutrição Esportiva (ISSN) e Antropometria (Jackson-Pollock + Siri).
 */
object SportsScienceEngine {

    data class MacroTargets(
        val bmr: Int,
        val tdee: Int,
        val calories: Int,
        val proteinG: Int,
        val carbsG: Int,
        val fatG: Int
    )

    /**
     * Calcula TMB usando Katch-McArdle (quando há % de gordura) ou Mifflin-St Jeor.
     */
    fun calculateMacroTargets(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        isMale: Boolean,
        bodyFatPercent: Double?,
        activityMultiplier: Double,
        goal: TrainingGoal,
        extraActiveCalories: Int = 0
    ): MacroTargets {
        val bmr = if (bodyFatPercent != null && bodyFatPercent in 4.0..55.0) {
            val leanMassKg = weightKg * (1.0 - bodyFatPercent / 100.0)
            370.0 + (21.6 * leanMassKg)
        } else {
            val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
            if (isMale) base + 5.0 else base - 161.0
        }

        val tdee = (bmr * activityMultiplier) + (extraActiveCalories * 0.35)
        val targetCalories = (tdee + goal.calorieDelta).roundToInt().coerceAtLeast(1500)

        val proteinG = (weightKg * goal.proteinPerKg).roundToInt()
        val fatG = (weightKg * 0.85).roundToInt().coerceAtLeast((targetCalories * 0.20 / 9.0).roundToInt())
        val remainingCalories = (targetCalories - (proteinG * 4) - (fatG * 9)).coerceAtLeast(320)
        val carbsG = (remainingCalories / 4.0).roundToInt()

        return MacroTargets(
            bmr = bmr.roundToInt(),
            tdee = tdee.roundToInt(),
            calories = targetCalories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG
        )
    }

    /**
     * Protocolo Jackson-Pollock 3 dobras + conversão de Siri.
     * Homens: peitoral + abdômen + coxa.
     * Mulheres: tríceps + suprailíaca + coxa.
     */
    fun calculateJacksonPollock3(
        isMale: Boolean,
        age: Int,
        fold1Mm: Double,
        fold2Mm: Double,
        fold3Mm: Double
    ): Double {
        val sum = fold1Mm + fold2Mm + fold3Mm
        if (sum <= 0.0) return 0.0
        val density = if (isMale) {
            1.10938 - (0.0008267 * sum) + (0.0000016 * sum.pow(2)) - (0.0002574 * age)
        } else {
            1.0994921 - (0.0009929 * sum) + (0.0000023 * sum.pow(2)) - (0.0001392 * age)
        }
        return siriBodyFat(density)
    }

    /**
     * Protocolo Jackson-Pollock 7 dobras + conversão de Siri.
     */
    fun calculateJacksonPollock7(
        isMale: Boolean,
        age: Int,
        chestMm: Double,
        midaxillaryMm: Double,
        tricepsMm: Double,
        subscapularMm: Double,
        abdomenMm: Double,
        suprailiacMm: Double,
        thighMm: Double
    ): Double {
        val sum = chestMm + midaxillaryMm + tricepsMm + subscapularMm + abdomenMm + suprailiacMm + thighMm
        if (sum <= 0.0) return 0.0
        val density = if (isMale) {
            1.112 - (0.00043499 * sum) + (0.00000055 * sum.pow(2)) - (0.00028826 * age)
        } else {
            1.097 - (0.00046971 * sum) + (0.00000056 * sum.pow(2)) - (0.00012828 * age)
        }
        return siriBodyFat(density)
    }

    private fun siriBodyFat(bodyDensity: Double): Double {
        if (bodyDensity <= 0.9) return 0.0
        val bf = (495.0 / bodyDensity) - 450.0
        return (bf * 10.0).roundToInt() / 10.0
    }

    /**
     * Sugestão de sobrecarga progressiva baseada no último log (RIR e repetições).
     */
    fun suggestNextLoadKg(lastWeightKg: Double, lastReps: Int, lastRir: Int): Double {
        return when {
            lastRir >= 3 && lastReps >= 10 -> ((lastWeightKg + 2.5) * 2).roundToInt() / 2.0
            lastRir == 2 && lastReps >= 12 -> ((lastWeightKg + 2.0) * 2).roundToInt() / 2.0
            lastRir == 0 && lastReps < 6 -> ((lastWeightKg - 2.0).coerceAtLeast(0.0) * 2).roundToInt() / 2.0
            else -> lastWeightKg
        }
    }
}
