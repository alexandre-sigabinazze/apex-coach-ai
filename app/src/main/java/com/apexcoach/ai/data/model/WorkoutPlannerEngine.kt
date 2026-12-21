package com.apexcoach.ai.data.model

import kotlin.math.roundToInt

/**
 * Motor de Planejamento Semanal de Treinos e Sugestão Inteligente de Cargas/Repetições.
 * Gera a grade de treinos para os dias escolhidos na entrevista e recalcula cargas com base
 * no peso corporal, nível de experiência, último log e feedback de execução.
 */
object WorkoutPlannerEngine {

    private data class DayTemplate(
        val title: String,
        val focus: String,
        val category: WorkoutCategory,
        val exerciseIds: List<String>,
        val minutes: Int
    )

    fun generateWeeklyPlan(
        selectedDays: Set<Int>,
        goal: TrainingGoal,
        includeVolleyball: Boolean,
        includeAbs: Boolean
    ): List<PlannedWorkoutDayEntity> {
        val sortedDays = selectedDays.filter { it in 1..7 }.sorted()
        if (sortedDays.isEmpty()) return emptyList()

        val templates = mutableListOf<DayTemplate>()

        val lowerBase = listOf("barbell_squat", "romanian_deadlift", "bulgarian_split_squat", "leg_curl_ex")
        val upperPushPull = listOf("incline_db_press", "lat_pulldown_ex", "db_row", "lateral_raise_cable")
        val pushDay = listOf("incline_db_press", "machine_chest_press", "lateral_raise_cable")
        val pullDay = listOf("lat_pulldown_ex", "weighted_pullup", "db_row", "cable_face_pull")
        val volleyJumpBlock = listOf("trap_bar_jump_complex", "depth_jump_box", "pogo_jumps", "cmj_approach")
        val volleyAttackBlock = listOf("medball_rotational_throw", "medball_overhead_slam", "landmine_explosive_press", "band_spike_pull")
        val absBlock = listOf("cable_crunch", "ab_wheel_rollout", "pallof_press", "side_plank_reach")

        when (sortedDays.size) {
            1, 2 -> {
                templates.add(
                    DayTemplate(
                        title = "Treino A — Full Body Força",
                        focus = "Pernas, Peito, Costas" + if (includeAbs) " + Core" else "",
                        category = WorkoutCategory.HYPERTROPHY,
                        exerciseIds = listOf("barbell_squat", "incline_db_press", "lat_pulldown_ex", "romanian_deadlift") +
                            if (includeAbs) listOf("cable_crunch", "pallof_press") else emptyList(),
                        minutes = 60
                    )
                )
                templates.add(
                    DayTemplate(
                        title = if (includeVolleyball) "Treino B — Vôlei & Superiores" else "Treino B — Full Body Hipertrofia",
                        focus = if (includeVolleyball) "Impulsão, Ataque e Costas" else "Pernas, Ombros e Costas",
                        category = if (includeVolleyball) WorkoutCategory.VOLLEYBALL_JUMP else WorkoutCategory.HYPERTROPHY,
                        exerciseIds = if (includeVolleyball) {
                            listOf("depth_jump_box", "cmj_approach", "medball_rotational_throw", "db_row", "band_spike_pull")
                        } else {
                            listOf("bulgarian_split_squat", "db_row", "lateral_raise_cable", "leg_curl_ex") +
                                if (includeAbs) listOf("ab_wheel_rollout") else emptyList()
                        },
                        minutes = 55
                    )
                )
            }
            3 -> {
                templates.add(
                    DayTemplate(
                        title = "Treino A — Inferiores & Força",
                        focus = "Quadríceps, Posteriores e Glúteos" + if (includeAbs) " + Core" else "",
                        category = WorkoutCategory.HYPERTROPHY,
                        exerciseIds = lowerBase + if (includeAbs) listOf("cable_crunch") else emptyList(),
                        minutes = 55
                    )
                )
                templates.add(
                    DayTemplate(
                        title = "Treino B — Superiores Completo",
                        focus = "Peito, Costas, Ombros e Blindagem",
                        category = WorkoutCategory.HYPERTROPHY,
                        exerciseIds = upperPushPull + listOf("cable_face_pull"),
                        minutes = 55
                    )
                )
                templates.add(
                    DayTemplate(
                        title = if (includeVolleyball) "Treino C — Vôlei (Impulsão & Ataque)" else "Treino C — Hipertrofia & Core",
                        focus = if (includeVolleyball) "Pliometria, Potência Rotacional e Ombro" else "Compostos + Abdômen Completo",
                        category = if (includeVolleyball) WorkoutCategory.VOLLEYBALL_JUMP else WorkoutCategory.HYPERTROPHY,
                        exerciseIds = if (includeVolleyball) {
                            listOf("trap_bar_jump_complex", "depth_jump_box", "pogo_jumps", "medball_rotational_throw", "band_spike_pull")
                        } else {
                            listOf("barbell_squat", "incline_db_press", "db_row") + absBlock.take(2)
                        },
                        minutes = 55
                    )
                )
            }
            4 -> {
                templates.add(
                    DayTemplate(
                        title = "Treino A — Inferiores (Força)",
                        focus = "Base de força para hipertrofia e salto",
                        category = WorkoutCategory.HYPERTROPHY,
                        exerciseIds = lowerBase + if (includeAbs) listOf("pallof_press") else emptyList(),
                        minutes = 55
                    )
                )
                templates.add(
                    DayTemplate(
                        title = "Treino B — Superiores (Empurrar & Puxar)",
                        focus = "Peitoral, Dorsais e Deltoide Lateral",
                        category = WorkoutCategory.HYPERTROPHY,
                        exerciseIds = upperPushPull,
                        minutes = 55
                    )
                )
                templates.add(
                    DayTemplate(
                        title = if (includeVolleyball) "Treino C — Vôlei: Impulsão Vertical" else "Treino C — Inferiores (Hipertrofia)",
                        focus = if (includeVolleyball) "Complexo PAP + Pliometria Reativa" else "Volume de quadríceps e posteriores",
                        category = if (includeVolleyball) WorkoutCategory.VOLLEYBALL_JUMP else WorkoutCategory.HYPERTROPHY,
                        exerciseIds = if (includeVolleyball) volleyJumpBlock + if (includeAbs) listOf("ab_wheel_rollout") else emptyList()
                        else listOf("hack_squat", "db_rdl", "bulgarian_split_squat", "leg_curl_ex"),
                        minutes = 50
                    )
                )
                templates.add(
                    DayTemplate(
                        title = if (includeVolleyball) "Treino D — Ataque Vôlei & Core" else "Treino D — Superiores & Abdômen",
                        focus = if (includeVolleyball) "Torque de cortada, manguito e abdômen" else "Costas, ombros e core nos 4 padrões",
                        category = if (includeVolleyball) WorkoutCategory.VOLLEYBALL_ATTACK else WorkoutCategory.ABS_CORE,
                        exerciseIds = if (includeVolleyball) volleyAttackBlock + if (includeAbs) listOf("cable_crunch") else emptyList()
                        else pullDay + if (includeAbs) absBlock.take(2) else emptyList(),
                        minutes = 50
                    )
                )
            }
            else -> {
                // 5 a 7 dias: PPL + Vôlei/Core
                templates.add(DayTemplate("Treino A — Empurrar (Peito & Ombros)", "Hipertrofia de peitoral e deltoide", WorkoutCategory.HYPERTROPHY, pushDay + if (includeAbs) listOf("cable_crunch") else emptyList(), 50))
                templates.add(DayTemplate("Treino B — Puxar (Costas & Ombro)", "Dorsais fortes para hipertrofia e ataque", WorkoutCategory.HYPERTROPHY, pullDay, 50))
                templates.add(DayTemplate("Treino C — Pernas Completo", "Quadríceps, posteriores e glúteos", WorkoutCategory.HYPERTROPHY, lowerBase, 55))
                templates.add(
                    DayTemplate(
                        title = if (includeVolleyball) "Treino D — Vôlei: Impulsão & Pliometria" else "Treino D — Superiores Volume",
                        focus = if (includeVolleyball) "Salto vertical e rigidez de tornozelo" else "Peito, costas e ombros",
                        category = if (includeVolleyball) WorkoutCategory.VOLLEYBALL_JUMP else WorkoutCategory.HYPERTROPHY,
                        exerciseIds = if (includeVolleyball) volleyJumpBlock else upperPushPull,
                        minutes = 50
                    )
                )
                templates.add(
                    DayTemplate(
                        title = if (includeVolleyball) "Treino E — Força de Ataque & Abdômen" else "Treino E — Abdômen & Core Completo",
                        focus = if (includeVolleyball) "Potência rotacional + 4 padrões de core" else "Core funcional e estabilidade",
                        category = if (includeVolleyball) WorkoutCategory.VOLLEYBALL_ATTACK else WorkoutCategory.ABS_CORE,
                        exerciseIds = if (includeVolleyball) volleyAttackBlock.take(3) + absBlock.take(2) else absBlock,
                        minutes = 45
                    )
                )
                templates.add(DayTemplate("Treino F — Pernas & Core Extra", "Unilaterais e estabilidade", WorkoutCategory.HYPERTROPHY, listOf("bulgarian_split_squat", "db_rdl", "pallof_press", "side_plank_reach"), 45))
                templates.add(DayTemplate("Treino G — Mobilidade & Core", "Recuperação ativa e abdômen", WorkoutCategory.ABS_CORE, absBlock, 35))
            }
        }

        return sortedDays.mapIndexed { index, dayOfWeek ->
            val tpl = templates[index % templates.size]
            val titleSuffix = if (goal == TrainingGoal.CUTTING) " (Metabólico)" else ""
            PlannedWorkoutDayEntity(
                dayOfWeek = dayOfWeek,
                title = tpl.title + titleSuffix,
                focusSummary = tpl.focus,
                category = tpl.category,
                exerciseIdsCsv = tpl.exerciseIds.joinToString(","),
                estimatedMinutes = tpl.minutes
            )
        }
    }

    /**
     * Adapta a lista de IDs planejados para a academia ativa.
     */
    fun adaptPlannedExercises(
        plannedIds: List<String>,
        availableEquipmentIds: Set<String>
    ): List<AdaptedExercise> {
        val bankById = EquipmentCatalog.exerciseBank.associateBy { it.id }
        val used = mutableSetOf<String>()
        return plannedIds.mapNotNull { id ->
            val original = bankById[id] ?: return@mapNotNull null
            val supported = original.requiredEquipmentIds.all { it in availableEquipmentIds }
            if (supported) {
                used.add(original.id)
                AdaptedExercise(exercise = original, isAdapted = false)
            } else {
                val missingNames = original.requiredEquipmentIds
                    .filter { it !in availableEquipmentIds }
                    .mapNotNull { EquipmentCatalog.equipmentById[it]?.name }
                    .joinToString(", ")
                val sub = original.fallbackExerciseIds
                    .mapNotNull { bankById[it] }
                    .firstOrNull { cand -> cand.requiredEquipmentIds.all { it in availableEquipmentIds } && cand.id !in used }
                    ?: original
                used.add(sub.id)
                AdaptedExercise(
                    exercise = sub,
                    isAdapted = sub.id != original.id,
                    originalExerciseName = original.name,
                    missingEquipmentNote = if (missingNames.isNotEmpty()) "Adaptado (sem $missingNames)" else null
                )
            }
        }
    }

    /**
     * Sugere carga inicial ou progressiva (kg) com base no último log, feedback de execução,
     * peso corporal do atleta e nível de experiência.
     */
    fun suggestLoadKg(
        exercise: ExerciseDefinition,
        bodyWeightKg: Double,
        experience: ExperienceLevel,
        lastLog: WorkoutLogEntity?,
        lastFeedback: ExerciseFeedbackEntity?
    ): Double {
        if (exercise.requiredEquipmentIds.isEmpty()) return 0.0 // peso corporal

        // Se já existe feedback recente para o exercício, ajusta em cima da última carga usada
        if (lastFeedback != null && lastFeedback.lastUsedWeightKg > 0.0) {
            val raw = lastFeedback.lastUsedWeightKg * lastFeedback.feedback.nextLoadMultiplier
            return roundToGymPlate(raw)
        }

        // Se já existe último log sem feedback, aplica sobrecarga progressiva pelo RIR
        if (lastLog != null && lastLog.weightKg > 0.0) {
            return SportsScienceEngine.suggestNextLoadKg(lastLog.weightKg, lastLog.reps, lastLog.rir)
        }

        // Estimativa inicial segura baseada no peso corporal e nível
        val patternRatio = when {
            exercise.id.contains("leg_press") -> 1.40
            exercise.id.contains("squat") || exercise.id.contains("hack") || exercise.id.contains("deadlift") || exercise.id.contains("trap_bar") -> 0.65
            exercise.id.contains("rdl") || exercise.id.contains("lat_pulldown") || exercise.id.contains("cable_row") -> 0.50
            exercise.id.contains("press") || exercise.id.contains("row") -> 0.30
            exercise.id.contains("bulgarian") || exercise.id.contains("goblet") -> 0.22
            exercise.id.contains("lateral_raise") || exercise.id.contains("face_pull") || exercise.id.contains("pallof") -> 0.12
            exercise.id.contains("medball") -> 0.06
            else -> 0.25
        }
        val estimated = bodyWeightKg * patternRatio * experience.loadFactor
        return roundToGymPlate(estimated.coerceAtLeast(4.0))
    }

    private fun roundToGymPlate(kg: Double): Double {
        return (kg / 2.0).roundToInt() * 2.0
    }
}
