package com.apexcoach.ai.data.model

import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class SatietyLevel(
    val label: String,
    val emoji: String,
    val calorieAdjustment: Int,
    val coachGuidance: String
) {
    VERY_HUNGRY(
        label = "Muita Fome",
        emoji = "😫",
        calorieAdjustment = 150,
        coachGuidance = "Você relatou muita fome. Sugestão: +150 kcal hoje com foco em volume (legumes/fibras), marmita Liv Up 370g (Mais Proteína) e um YoPRO 25g no lanche."
    ),
    SLIGHTLY_HUNGRY(
        label = "Um Pouco de Fome",
        emoji = "😕",
        calorieAdjustment = 80,
        coachGuidance = "Leve fome detectada. Aumente proteína/fibra nas grandes refeições (+80 kcal) e antecipe seu lanche pré-treino."
    ),
    SATISFIED(
        label = "Satisfeito (Ideal)",
        emoji = "😊",
        calorieAdjustment = 0,
        coachGuidance = "Saciedade ideal! Sua distribuição atual de calorias, proteínas e horários está bem calibrada."
    ),
    TOO_FULL(
        label = "Muito Cheio",
        emoji = "😮‍💨",
        calorieAdjustment = -100,
        coachGuidance = "Sensação de estômago pesado. Reduza volume sólido (-100 kcal ou marmita 300g) e priorize proteínas líquidas leves (Whey/YoPRO 15g) perto do vôlei."
    )
}

data class FoodRestrictionOption(
    val id: String,
    val label: String
)

data class LivUpMeal(
    val id: String,
    val name: String,
    val category: String, // Frango, Carne, Suíno, Peixe, Vegetariano
    val portionG: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val ingredientTags: Set<String>, // usado para excluir o que o usuário NÃO come
    val highlight: String,
    val livUpUrl: String = "https://www.livup.com.br/marmitas-congeladas"
)

data class FitProductItem(
    val id: String,
    val name: String,
    val brandOrType: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val bestTiming: String
)

data class ScheduledMealSlot(
    val timeLabel: String,
    val mealTitle: String,
    val recommendation: String,
    val isWorkoutWindow: Boolean = false
)

object LivUpAndSupplementsCatalog {

    val foodRestrictions: List<FoodRestrictionOption> = listOf(
        FoodRestrictionOption("peixe", "Peixe / Frutos do Mar"),
        FoodRestrictionOption("carne_vermelha", "Carne Vermelha"),
        FoodRestrictionOption("porco", "Carne Suína (Porco)"),
        FoodRestrictionOption("frango", "Frango"),
        FoodRestrictionOption("laticinio", "Leite / Queijo / Creme"),
        FoodRestrictionOption("gluten", "Glúten / Massas"),
        FoodRestrictionOption("brocolis", "Brócolis"),
        FoodRestrictionOption("feijao", "Feijão"),
        FoodRestrictionOption("cogumelo", "Cogumelos"),
        FoodRestrictionOption("batata_doce", "Batata-Doce"),
        FoodRestrictionOption("castanha", "Castanhas / Amêndoas"),
        FoodRestrictionOption("lentilha", "Lentilha / Grão-de-Bico"),
        FoodRestrictionOption("espinafre", "Espinafre")
    )

    val livUpMeals: List<LivUpMeal> = listOf(
        // Frango
        LivUpMeal(
            id = "livup_frango_assado_arroz_brocolis",
            name = "Frango Assado, Arroz Integral c/ Brócolis e Purê",
            category = "Frango",
            portionG = 300,
            calories = 357,
            proteinG = 30,
            carbsG = 42,
            fatG = 8,
            ingredientTags = setOf("frango", "brocolis"),
            highlight = "30g de proteína • Ótima para Almoço/Jantar"
        ),
        LivUpMeal(
            id = "livup_coxa_sobrecoxa_feijao",
            name = "Coxa e Sobrecoxa, Arroz, Feijão e Farofa",
            category = "Frango",
            portionG = 300,
            calories = 486,
            proteinG = 36,
            carbsG = 48,
            fatG = 16,
            ingredientTags = setOf("frango", "feijao"),
            highlight = "36g de proteína • Excelente para Hipertrofia"
        ),
        LivUpMeal(
            id = "livup_strogonoff_frango",
            name = "Estrogonofe de Frango, Arroz e Batata Assada",
            category = "Frango",
            portionG = 300,
            calories = 369,
            proteinG = 23,
            carbsG = 45,
            fatG = 11,
            ingredientTags = setOf("frango", "laticinio"),
            highlight = "Clássica de alta aceitação e boa energia"
        ),
        LivUpMeal(
            id = "livup_strogonoff_frango_7graos",
            name = "Estrogonofe de Frango Fit, Arroz 7 Grãos e Brócolis",
            category = "Frango",
            portionG = 300,
            calories = 339,
            proteinG = 30,
            carbsG = 36,
            fatG = 8,
            ingredientTags = setOf("frango", "laticinio", "brocolis"),
            highlight = "30g de proteína • Leve para Cutting/Recomposição"
        ),
        LivUpMeal(
            id = "livup_escondidinho_frango_bdoce",
            name = "Escondidinho de Frango com Purê de Batata-Doce",
            category = "Frango",
            portionG = 300,
            calories = 321,
            proteinG = 24,
            carbsG = 39,
            fatG = 7,
            ingredientTags = setOf("frango", "batata_doce"),
            highlight = "Carboidrato de baixo IG • Ideal pré-vôlei"
        ),
        LivUpMeal(
            id = "livup_frango_cremoso_feijao",
            name = "Frango Cremoso, Arroz, Feijão e Brócolis",
            category = "Frango",
            portionG = 300,
            calories = 294,
            proteinG = 23,
            carbsG = 35,
            fatG = 6,
            ingredientTags = setOf("frango", "laticinio", "feijao", "brocolis"),
            highlight = "Baixa caloria • Alta saciedade"
        ),
        LivUpMeal(
            id = "livup_frango_grelhado_legumes",
            name = "Filé de Frango Grelhado, Arroz Branco e Cenoura",
            category = "Frango",
            portionG = 300,
            calories = 345,
            proteinG = 33,
            carbsG = 39,
            fatG = 6,
            ingredientTags = setOf("frango"),
            highlight = "Limpa e versátil • Sem brócolis, feijão ou laticínios"
        ),

        // Carne Bovina
        LivUpMeal(
            id = "livup_patinho_mais_proteina",
            name = "Carne Moída (Patinho), Arroz Integral e Feijão (370g)",
            category = "Carne",
            portionG = 370,
            calories = 459,
            proteinG = 34,
            carbsG = 52,
            fatG = 12,
            ingredientTags = setOf("carne_vermelha", "feijao"),
            highlight = "Linha Mais Proteína 370g • Ideal para dias pesados"
        ),
        LivUpMeal(
            id = "livup_patinho_300",
            name = "Carne Moída (Patinho), Arroz Integral e Feijão (300g)",
            category = "Carne",
            portionG = 300,
            calories = 369,
            proteinG = 25,
            carbsG = 42,
            fatG = 10,
            ingredientTags = setOf("carne_vermelha", "feijao"),
            highlight = "Clássica brasileira balanceada"
        ),
        LivUpMeal(
            id = "livup_escondidinho_carne",
            name = "Escondidinho de Patinho com Purê de Batata",
            category = "Carne",
            portionG = 300,
            calories = 270,
            proteinG = 19,
            carbsG = 31,
            fatG = 7,
            ingredientTags = setOf("carne_vermelha"),
            highlight = "Leve • Ótima para jantar pós-vôlei"
        ),
        LivUpMeal(
            id = "livup_almondega_fusilli",
            name = "Almôndega de Carne com Fusilli ao Sugo (325g)",
            category = "Carne",
            portionG = 325,
            calories = 462,
            proteinG = 25,
            carbsG = 58,
            fatG = 14,
            ingredientTags = setOf("carne_vermelha", "gluten"),
            highlight = "Alto carboidrato • Reposição de glicogênio"
        ),
        LivUpMeal(
            id = "livup_iscas_carne_pure",
            name = "Iscas de Patinho Acebolado, Arroz e Purê de Mandioquinha",
            category = "Carne",
            portionG = 300,
            calories = 398,
            proteinG = 31,
            carbsG = 44,
            fatG = 10,
            ingredientTags = setOf("carne_vermelha"),
            highlight = "31g de proteína • Sem feijão nem lactose"
        ),

        // Suíno
        LivUpMeal(
            id = "livup_mignon_suino",
            name = "Filé Mignon Suíno Acebolado, Arroz e Feijão",
            category = "Suíno",
            portionG = 300,
            calories = 411,
            proteinG = 42,
            carbsG = 38,
            fatG = 10,
            ingredientTags = setOf("porco", "feijao"),
            highlight = "42g de proteína! Recordista proteica da Liv Up"
        ),

        // Peixes e Frutos do Mar
        LivUpMeal(
            id = "livup_saint_peter_couscous",
            name = "Saint Peter (Tilápia) ao Leite de Coco, Couscous e Amêndoas",
            category = "Peixe",
            portionG = 300,
            calories = 402,
            proteinG = 26,
            carbsG = 40,
            fatG = 14,
            ingredientTags = setOf("peixe", "gluten", "castanha"),
            highlight = "Digestão leve • Boa para jantar"
        ),
        LivUpMeal(
            id = "livup_salmao_risoto",
            name = "Salmão com Risoto de Limão Siciliano e Farofa de Castanha",
            category = "Peixe",
            portionG = 300,
            calories = 537,
            proteinG = 28,
            carbsG = 49,
            fatG = 24,
            ingredientTags = setOf("peixe", "laticinio", "castanha"),
            highlight = "Rico em Ômega-3 anti-inflamatório"
        ),
        LivUpMeal(
            id = "livup_bobo_camarao",
            name = "Bobó de Camarão e Arroz Jasmim",
            category = "Peixe",
            portionG = 300,
            calories = 390,
            proteinG = 22,
            carbsG = 46,
            fatG = 12,
            ingredientTags = setOf("peixe"),
            highlight = "Prato especial leve sem glúten"
        ),

        // Vegetarianas / Veganas
        LivUpMeal(
            id = "livup_lentilha_pomodoro",
            name = "Lentilha Pomodoro, Arroz de Jasmim e Brócolis (Vegano)",
            category = "Vegetariano",
            portionG = 300,
            calories = 340,
            proteinG = 15,
            carbsG = 56,
            fatG = 6,
            ingredientTags = setOf("lentilha", "brocolis"),
            highlight = "100% vegetal • Rica em fibras"
        ),
        LivUpMeal(
            id = "livup_strogonoff_cogumelo",
            name = "Estrogonofe de Cogumelo, Arroz e Batata Assada",
            category = "Vegetariano",
            portionG = 300,
            calories = 355,
            proteinG = 12,
            carbsG = 50,
            fatG = 11,
            ingredientTags = setOf("cogumelo", "laticinio"),
            highlight = "Vegetariana saborosa para variar o cardápio"
        )
    )

    val fitProducts: List<FitProductItem> = listOf(
        FitProductItem(
            id = "yopro_25",
            name = "YoPRO 25g Proteína",
            brandOrType = "Danone • Whey + Caseína (Zero Lactose)",
            servingLabel = "1 caixinha (250 ml)",
            calories = 175,
            proteinG = 25,
            carbsG = 14,
            fatG = 2,
            bestTiming = "Lanche da tarde ou pós-treino (alta saciedade)"
        ),
        FitProductItem(
            id = "yopro_15",
            name = "YoPRO 15g Proteína",
            brandOrType = "Danone • Whey + Caseína (Zero Lactose)",
            servingLabel = "1 caixinha (250 ml)",
            calories = 75,
            proteinG = 15,
            carbsG = 7,
            fatG = 1,
            bestTiming = "Lanche leve / cutting ou pré-vôlei"
        ),
        FitProductItem(
            id = "whey_conc",
            name = "Whey Protein Concentrado",
            brandOrType = "Suplemento Proteico",
            servingLabel = "1 scoop (30g)",
            calories = 120,
            proteinG = 24,
            carbsG = 3,
            fatG = 2,
            bestTiming = "Pós-treino imediato ou batido com fruta no café/lanche"
        ),
        FitProductItem(
            id = "whey_iso",
            name = "Whey Protein Isolado",
            brandOrType = "Suplemento Zero Lactose / Baixo Carb",
            servingLabel = "1 scoop (30g)",
            calories = 110,
            proteinG = 26,
            carbsG = 1,
            fatG = 0,
            bestTiming = "Pós-treino rápido ou intolerância à lactose"
        ),
        FitProductItem(
            id = "creatina",
            name = "Creatina Monohidratada (5g)",
            brandOrType = "Força, Hipertrofia e Impulsão no Vôlei",
            servingLabel = "1 dosador (5g) — uso diário",
            calories = 0,
            proteinG = 0,
            carbsG = 0,
            fatG = 0,
            bestTiming = "Todos os dias (junto ao pós-treino, Whey ou YoPRO)"
        ),
        FitProductItem(
            id = "barra_proteina",
            name = "Barra de Proteína",
            brandOrType = "Lanche Prático",
            servingLabel = "1 barra (45g)",
            calories = 180,
            proteinG = 15,
            carbsG = 18,
            fatG = 6,
            bestTiming = "Pré-treino rápido ou correria no trabalho"
        ),
        FitProductItem(
            id = "eletrolitos",
            name = "Eletrólitos / Isotônico (Vôlei)",
            brandOrType = "Hidratação + Sódio/Potássio",
            servingLabel = "500 ml",
            calories = 60,
            proteinG = 0,
            carbsG = 15,
            fatG = 0,
            bestTiming = "Durante jogos/treinos intensos de vôlei"
        )
    )

    fun filterLivUpMeals(
        dislikedTags: Set<String>,
        goal: TrainingGoal,
        satiety: SatietyLevel?
    ): List<LivUpMeal> {
        val allowed = livUpMeals.filter { meal ->
            meal.ingredientTags.none { it in dislikedTags }
        }
        return when {
            satiety == SatietyLevel.VERY_HUNGRY || goal == TrainingGoal.HYPERTROPHY ->
                allowed.sortedByDescending { it.proteinG * 3 + it.portionG / 10 }
            goal == TrainingGoal.CUTTING || satiety == SatietyLevel.TOO_FULL ->
                allowed.sortedByDescending { (it.proteinG * 100) / it.calories.coerceAtLeast(1) }
            else ->
                allowed.sortedByDescending { it.proteinG }
        }
    }

    /**
     * Gera o cronograma diário de refeições ajustado automaticamente aos horários de
     * Musculação e Vôlei, integrando Marmitas Liv Up e os suplementos selecionados.
     */
    fun buildDailyMealSchedule(
        gymTimeStr: String,
        volleyballTimeStr: String,
        suggestedMeals: List<LivUpMeal>,
        selectedProductIds: Set<String>,
        satiety: SatietyLevel?
    ): List<ScheduledMealSlot> {
        val fmt = DateTimeFormatter.ofPattern("HH:mm")
        val gymTime = runCatching { LocalTime.parse(gymTimeStr.trim(), fmt) }.getOrNull()
        val volleyTime = runCatching { LocalTime.parse(volleyballTimeStr.trim(), fmt) }.getOrNull()

        val lunchLivUp = suggestedMeals.getOrNull(0)?.name ?: "Prato proteico com arroz e legumes"
        val dinnerLivUp = suggestedMeals.getOrNull(1)?.name ?: lunchLivUp

        val hasYoPro25 = "yopro_25" in selectedProductIds
        val hasYoPro15 = "yopro_15" in selectedProductIds
        val hasWhey = "whey_conc" in selectedProductIds || "whey_iso" in selectedProductIds
        val hasCreatina = "creatina" in selectedProductIds

        val postProtein = when {
            hasWhey && hasCreatina -> "Whey Protein (1 scoop) + Creatina (5g) + fruta"
            hasYoPro25 && hasCreatina -> "YoPRO 25g + Creatina (5g)"
            hasYoPro25 -> "YoPRO 25g"
            hasWhey -> "Whey Protein (1 scoop)"
            hasYoPro15 -> "YoPRO 15g + fruta"
            else -> "Refeição rica em proteína magra (30g+)"
        }

        val slots = mutableListOf<ScheduledMealSlot>()
        slots.add(
            ScheduledMealSlot(
                timeLabel = "07:30",
                mealTitle = "Café da Manhã",
                recommendation = "Ovos + pão/aveia + fruta" + if (hasCreatina && gymTime != null && gymTime.hour < 11) " + Creatina 5g" else ""
            )
        )
        slots.add(
            ScheduledMealSlot(
                timeLabel = "12:30",
                mealTitle = "Almoço (Sugestão Liv Up)",
                recommendation = "Marmita Liv Up: $lunchLivUp"
            )
        )

        if (gymTime != null) {
            val preTime = gymTime.minusMinutes(75).format(fmt)
            val postTime = gymTime.plusMinutes(75).format(fmt)
            slots.add(
                ScheduledMealSlot(
                    timeLabel = preTime,
                    mealTitle = "Pré-Treino Academia (${gymTime.format(fmt)})",
                    recommendation = if (satiety == SatietyLevel.TOO_FULL) {
                        "Carboidrato leve (banana/tapioca) + ${if (hasYoPro15) "YoPRO 15g" else "proteína leve"}"
                    } else {
                        "Carboidrato de fácil digestão (pão/banana/aveia) + ${if (hasYoPro25) "YoPRO 25g" else if (hasWhey) "Whey" else "proteína magra"}"
                    },
                    isWorkoutWindow = true
                )
            )
            slots.add(
                ScheduledMealSlot(
                    timeLabel = postTime,
                    mealTitle = "Pós-Treino Academia",
                    recommendation = postProtein,
                    isWorkoutWindow = true
                )
            )
        }

        if (volleyTime != null) {
            val preVolley = volleyTime.minusMinutes(60).format(fmt)
            slots.add(
                ScheduledMealSlot(
                    timeLabel = preVolley,
                    mealTitle = "Pré-Vôlei (${volleyTime.format(fmt)})",
                    recommendation = "Energia rápida (banana/mel/pão) + hidratação com eletrólitos para máxima impulsão",
                    isWorkoutWindow = true
                )
            )
        }

        slots.add(
            ScheduledMealSlot(
                timeLabel = "20:30",
                mealTitle = "Jantar (Sugestão Liv Up)",
                recommendation = "Marmita Liv Up: $dinnerLivUp" + if (satiety == SatietyLevel.VERY_HUNGRY) " + salada/legumes extras p/ saciedade" else ""
            )
        )

        return slots.sortedBy { it.timeLabel }
    }
}
