package com.apexcoach.ai.data.model

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

enum class HunterAvatar(
    val id: String,
    val label: String,
    val archetype: String
) {
    SHADOW("shadow", "Sombra", "Caçador Ágil"),
    VALKYRIE("valkyrie", "Valquíria", "Caçadora Veloz"),
    TITAN("titan", "Titã", "Força Bruta");

    companion object {
        fun fromId(id: String): HunterAvatar = entries.firstOrNull { it.id == id } ?: SHADOW
    }
}

enum class HunterRank(val badge: String, val title: String, val minLevel: Int) {
    E("RANK E", "Desperto", 1),
    D("RANK D", "Caçador Iniciante", 6),
    C("RANK C", "Caçador de Elite", 11),
    B("RANK B", "Líder de Raid", 16),
    A("RANK A", "Mestre da Guilda", 20),
    S("RANK S", "Caçador Nacional", 30),
    MONARCH("MONARCA", "Soberano das Sombras", 45);

    companion object {
        fun forLevel(level: Int): HunterRank = entries.lastOrNull { level >= it.minLevel } ?: E
    }
}

enum class UserGender(val label: String) {
    MALE("Masculino"),
    FEMALE("Feminino"),
    OTHER("Outro")
}

enum class RpgClass(
    val title: String,
    val subtitle: String,
    val bonusDescription: String,
    val primaryFocus: String,
    val isStarter: Boolean = false
) {
    NOVICE(
        title = "Aprendiz",
        subtitle = "Início da Jornada",
        bonusDescription = "Alcance o Nível 20 para desbloquear sua Classe (estilo Ragnarok)!",
        primaryFocus = "Equilíbrio geral",
        isStarter = true
    ),
    SWORDSMAN(
        title = "Espadachim",
        subtitle = "Mestre da Hipertrofia",
        bonusDescription = "+15% XP em treinos de Hipertrofia e progressão de carga",
        primaryFocus = "FOR / VIT"
    ),
    ARCHER(
        title = "Arqueiro",
        subtitle = "Sniper do Vôlei",
        bonusDescription = "+15% XP em treinos de Impulsão, Ataque e Testes de Vôlei",
        primaryFocus = "AGI / DES"
    ),
    THIEF(
        title = "Gatuno",
        subtitle = "Agilidade & Core de Aço",
        bonusDescription = "+15% XP em Abdômen/Core e controle de definição",
        primaryFocus = "AGI / SOR"
    ),
    ACOLYTE(
        title = "Noviço",
        subtitle = "Guardião da Nutrição",
        bonusDescription = "+15% XP em Dieta por Foto, Fotos Diárias e Health Connect",
        primaryFocus = "INT / VIT"
    ),
    MAGE(
        title = "Mago",
        subtitle = "Estrategista Biomecânico",
        bonusDescription = "+15% XP em Análise de Movimento por Vídeo e Indicadores",
        primaryFocus = "INT / DES"
    ),
    MERCHANT(
        title = "Mercador",
        subtitle = "Mestre das Metas",
        bonusDescription = "+10% XP bônus em todas as atividades e academias",
        primaryFocus = "SOR / FOR"
    );

    companion object {
        val level20Choices: List<RpgClass> = entries.filter { !it.isStarter }
    }
}

data class GameStage(
    val number: Int,
    val name: String,
    val minLevel: Int,
    val maxLevel: Int,
    val description: String
)

data class RpgLevelInfo(
    val level: Int,
    val currentLevelXp: Int,
    val xpForNextLevel: Int,
    val progressFraction: Float,
    val stage: GameStage,
    val rank: HunterRank,
    val canChooseClass: Boolean
)

enum class XpActionType {
    MEAL_PHOTO,
    MEAL_MANUAL,
    HYPERTROPHY_SET,
    VOLLEYBALL_SET,
    ABS_SET,
    MOVEMENT_VIDEO,
    VOLLEYBALL_TEST,
    BODY_MEASUREMENT,
    DAILY_PHOTO,
    HEALTH_SYNC
}

data class XpReward(
    val xp: Int,
    val strDelta: Int = 0,
    val agiDelta: Int = 0,
    val vitDelta: Int = 0,
    val intDelta: Int = 0,
    val dexDelta: Int = 0,
    val lukDelta: Int = 0,
    val label: String
)

object RpgEngine {

    const val CLASS_CHANGE_LEVEL = 20

    val stages: List<GameStage> = listOf(
        GameStage(1, "Campo dos Aprendizes", 1, 5, "Primeiros passos: criar rotina de dieta, treinos e fotos."),
        GameStage(2, "Vila da Disciplina", 6, 10, "Constância nas refeições, sobrecarga progressiva e sono."),
        GameStage(3, "Arena do Ferro & Vôlei", 11, 15, "Combinação de hipertrofia pesada com impulsão explosiva."),
        GameStage(4, "Portões da Guilda", 16, 19, "Reta final como Aprendiz antes da mudança de classe!"),
        GameStage(5, "Santuário das Classes", 20, 29, "Classe escolhida! Domínio avançado da sua especialidade."),
        GameStage(6, "Templo dos Campeões", 30, 44, "Alta performance atlética, composição corporal e técnica."),
        GameStage(7, "Valhalla Atlética", 45, 99, "Nível lendário de disciplina, força e impulsão.")
    )

    fun xpRequiredForLevel(level: Int): Int {
        // Curva suave estilo RPG: Lv 1 precisa 100 XP, Lv 20 precisa ~480 XP
        return 100 + ((level - 1) * 20)
    }

    fun calculateLevelInfo(totalXp: Int, rpgClass: RpgClass): RpgLevelInfo {
        var remaining = totalXp.coerceAtLeast(0)
        var level = 1
        while (level < 99) {
            val needed = xpRequiredForLevel(level)
            if (remaining >= needed) {
                remaining -= needed
                level++
            } else {
                break
            }
        }
        val neededNext = xpRequiredForLevel(level)
        val stage = stages.lastOrNull { level >= it.minLevel } ?: stages.first()
        return RpgLevelInfo(
            level = level,
            currentLevelXp = remaining,
            xpForNextLevel = neededNext,
            progressFraction = (remaining.toFloat() / neededNext.toFloat()).coerceIn(0f, 1f),
            stage = stage,
            rank = HunterRank.forLevel(level),
            canChooseClass = level >= CLASS_CHANGE_LEVEL && rpgClass == RpgClass.NOVICE
        )
    }

    fun rewardFor(action: XpActionType, currentClass: RpgClass): XpReward {
        val base = when (action) {
            XpActionType.MEAL_PHOTO -> XpReward(45, vitDelta = 2, intDelta = 1, label = "Foto de Refeição com IA")
            XpActionType.MEAL_MANUAL -> XpReward(25, vitDelta = 1, label = "Refeição Registrada")
            XpActionType.HYPERTROPHY_SET -> XpReward(35, strDelta = 2, vitDelta = 1, label = "Série de Hipertrofia")
            XpActionType.VOLLEYBALL_SET -> XpReward(40, agiDelta = 2, dexDelta = 2, label = "Treino de Vôlei")
            XpActionType.ABS_SET -> XpReward(30, strDelta = 1, agiDelta = 1, vitDelta = 1, label = "Treino de Abdômen/Core")
            XpActionType.MOVEMENT_VIDEO -> XpReward(80, dexDelta = 3, intDelta = 2, label = "Análise de Vídeo IA")
            XpActionType.VOLLEYBALL_TEST -> XpReward(90, agiDelta = 3, strDelta = 2, label = "Teste de Impulsão")
            XpActionType.BODY_MEASUREMENT -> XpReward(60, intDelta = 2, lukDelta = 1, label = "Indicadores Corporais")
            XpActionType.DAILY_PHOTO -> XpReward(100, lukDelta = 3, vitDelta = 2, label = "Foto Diária de Evolução")
            XpActionType.HEALTH_SYNC -> XpReward(30, agiDelta = 1, vitDelta = 1, label = "Sync Health Connect")
        }

        val bonusMultiplier = when (currentClass) {
            RpgClass.SWORDSMAN -> if (action == XpActionType.HYPERTROPHY_SET) 1.15 else 1.0
            RpgClass.ARCHER -> if (action == XpActionType.VOLLEYBALL_SET || action == XpActionType.VOLLEYBALL_TEST) 1.15 else 1.0
            RpgClass.THIEF -> if (action == XpActionType.ABS_SET || action == XpActionType.MEAL_PHOTO) 1.15 else 1.0
            RpgClass.ACOLYTE -> if (action == XpActionType.MEAL_PHOTO || action == XpActionType.DAILY_PHOTO || action == XpActionType.HEALTH_SYNC) 1.15 else 1.0
            RpgClass.MAGE -> if (action == XpActionType.MOVEMENT_VIDEO || action == XpActionType.BODY_MEASUREMENT) 1.15 else 1.0
            RpgClass.MERCHANT -> 1.10
            RpgClass.NOVICE -> 1.0
        }

        return base.copy(xp = (base.xp * bonusMultiplier).toInt())
    }

    fun calculateAgeFromBirthDate(birthDateBr: String): Int {
        return runCatching {
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val dob = LocalDate.parse(birthDateBr.trim(), formatter)
            Period.between(dob, LocalDate.now()).years.coerceIn(12, 95)
        }.getOrDefault(28)
    }
}
