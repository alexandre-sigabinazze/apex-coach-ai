package com.apexcoach.ai.data.model

import android.net.Uri

/**
 * Catálogo completo de aparelhos com fotos reais, referência de marcas (Smart Fit / Gaviões),
 * banco de exercícios com demonstração animada (2 quadros), vídeo curto e guia técnico
 * (altura/regulagem, posicionamento e cuidados).
 */
object EquipmentCatalog {

    private const val IMG_BASE = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"

    private fun img0(folder: String) = "$IMG_BASE/$folder/0.jpg"
    private fun img1(folder: String) = "$IMG_BASE/$folder/1.jpg"
    private fun shortsUrl(query: String) =
        "https://www.youtube.com/results?search_query=${Uri.encode("$query execucao correta shorts")}"

    val allEquipment: List<EquipmentItem> = listOf(
        // Pesos Livres
        EquipmentItem(
            id = "dumbbells",
            name = "Halteres",
            category = EquipmentCategory.FREE_WEIGHTS,
            imageUrl = img0("Dumbbell_Bicep_Curl"),
            brandReference = "Smart Fit: Matrix/Life Fitness • Gaviões: Iron Tech/Hammer",
            visualTip = "Estantes com pares emborrachados ou sextavados de 2 kg a 50+ kg."
        ),
        EquipmentItem(
            id = "barbell",
            name = "Barra Olímpica e Anilhas",
            category = EquipmentCategory.FREE_WEIGHTS,
            imageUrl = img0("Barbell_Full_Squat"),
            brandReference = "Smart Fit: Matrix • Gaviões: Hammer Strength / Iron Tech",
            visualTip = "Barra reta de 20 kg (2,20 m) com anilhas olímpicas de 5 a 25 kg."
        ),
        EquipmentItem(
            id = "trap_bar",
            name = "Barra Hexagonal (Trap Bar)",
            category = EquipmentCategory.FREE_WEIGHTS,
            imageUrl = img0("Barbell_Deadlift"),
            brandReference = "Gaviões: Iron Tech/Hammer • Smart Fit: unidades maiores",
            visualTip = "Barra em formato de hexágono onde você entra no centro para segurar."
        ),
        EquipmentItem(
            id = "ez_bar",
            name = "Barra W (EZ)",
            category = EquipmentCategory.FREE_WEIGHTS,
            imageUrl = img0("EZ-Bar_Curl"),
            brandReference = "Smart Fit & Gaviões (área de pesos livres)",
            visualTip = "Barra curta ondulada em formato de W para rosca bíceps e tríceps testa."
        ),
        EquipmentItem(
            id = "kettlebell",
            name = "Kettlebells",
            category = EquipmentCategory.FREE_WEIGHTS,
            imageUrl = img0("One-Arm_Kettlebell_Swings"),
            brandReference = "Smart Fit: área funcional • Gaviões: área funcional/força",
            visualTip = "Bola de ferro/emborrachada com alça superior fixa."
        ),

        // Bancos e Racks
        EquipmentItem(
            id = "power_rack",
            name = "Rack de Agachamento (Gaiola)",
            category = EquipmentCategory.RACKS_BENCHES,
            imageUrl = img0("Barbell_Full_Squat"),
            brandReference = "Smart Fit: Matrix Half Rack • Gaviões: Hammer Strength Power Rack",
            visualTip = "Estrutura alta com pinos ajustáveis de barra e travas laterais de segurança."
        ),
        EquipmentItem(
            id = "bench_adjustable",
            name = "Banco Regulável (Reto/Inclinado)",
            category = EquipmentCategory.RACKS_BENCHES,
            imageUrl = img0("Incline_Dumbbell_Press"),
            brandReference = "Smart Fit: Matrix / Life Fitness • Gaviões: Hammer / Iron Tech",
            visualTip = "Banco móvel com pino traseiro para inclinar de 0° a 85°."
        ),
        EquipmentItem(
            id = "pullup_bar",
            name = "Barra Fixa / Graviton",
            category = EquipmentCategory.RACKS_BENCHES,
            imageUrl = img0("Pullups"),
            brandReference = "Smart Fit: Matrix Graviton/Cross • Gaviões: Hammer / Iron Tech",
            visualTip = "Barra superior no Cross Over ou torre do Graviton com pegada aberta/neutra."
        ),
        EquipmentItem(
            id = "dip_station",
            name = "Estação de Paralelas / Apoio Abdominal",
            category = EquipmentCategory.RACKS_BENCHES,
            imageUrl = img0("Dips_-_Chest_Version"),
            brandReference = "Smart Fit: Matrix Torre • Gaviões: Iron Tech / Movement",
            visualTip = "Torre vertical com apoio de antebraço para abdômen e barras paralelas."
        ),

        // Cabos e Polias
        EquipmentItem(
            id = "cable_crossover",
            name = "Cross Over / Polia Regulável",
            category = EquipmentCategory.CABLES,
            imageUrl = img0("Cable_Crossover"),
            brandReference = "Smart Fit: Matrix Aura/Versa • Gaviões: Life Fitness / Iron Tech",
            visualTip = "Duas torres de cabos com trilho vertical numerado para subir/descer a polia."
        ),
        EquipmentItem(
            id = "lat_pulldown",
            name = "Puxador Alto (Polia)",
            category = EquipmentCategory.CABLES,
            imageUrl = img0("Wide-Grip_Lat_Pulldown"),
            brandReference = "Smart Fit: Matrix / Life Fitness • Gaviões: Hammer / Iron Tech",
            visualTip = "Banco com trava acolchoada para os joelhos e barra suspensa acima da cabeça."
        ),
        EquipmentItem(
            id = "seated_cable_row",
            name = "Remada Baixa (Polia)",
            category = EquipmentCategory.CABLES,
            imageUrl = img0("Seated_Cable_Rows"),
            brandReference = "Smart Fit: Matrix • Gaviões: Life Fitness / Movement",
            visualTip = "Banco longo com apoio metálico para os pés e cabo saindo de baixo com triângulo."
        ),

        // Máquinas — Pernas
        EquipmentItem(
            id = "leg_press_45",
            name = "Leg Press 45°",
            category = EquipmentCategory.LOWER_MACHINES,
            imageUrl = img0("Leg_Press"),
            brandReference = "Smart Fit: Matrix / Hammer • Gaviões: Hammer Strength / Iron Tech",
            visualTip = "Plataforma inclinada a 45° onde você empurra o carrinho com anilhas laterais."
        ),
        EquipmentItem(
            id = "hack_machine",
            name = "Hack Machine (Agachamento Hack)",
            category = EquipmentCategory.LOWER_MACHINES,
            imageUrl = img0("Hack_Squat"),
            brandReference = "Gaviões: Hammer Strength / Iron Tech • Smart Fit: Matrix",
            visualTip = "Encosto inclinado com ombreiras acolchoadas e trava lateral para agachar guiado."
        ),
        EquipmentItem(
            id = "leg_extension",
            name = "Cadeira Extensora",
            category = EquipmentCategory.LOWER_MACHINES,
            imageUrl = img0("Leg_Extensions"),
            brandReference = "Smart Fit: Matrix Versa • Gaviões: Life Fitness / Iron Tech",
            visualTip = "Cadeira com rolo acolchoado na canela para estender os joelhos (quadríceps)."
        ),
        EquipmentItem(
            id = "leg_curl",
            name = "Mesa / Cadeira Flexora",
            category = EquipmentCategory.LOWER_MACHINES,
            imageUrl = img0("Lying_Leg_Curls"),
            brandReference = "Smart Fit: Matrix • Gaviões: Life Fitness / Hammer / Iron Tech",
            visualTip = "Mesa (deitado) ou cadeira (sentado) para flexionar os joelhos (posteriores)."
        ),
        EquipmentItem(
            id = "smith_machine",
            name = "Smith Machine (Barra Guiada)",
            category = EquipmentCategory.LOWER_MACHINES,
            imageUrl = img0("Smith_Machine_Squat"),
            brandReference = "Smart Fit: Matrix Smith • Gaviões: Hammer Strength / Iron Tech",
            visualTip = "Barra presa em dois trilhos verticais com ganchos de trava giratórios."
        ),
        EquipmentItem(
            id = "calf_machine",
            name = "Panturrilha Máquina (Em Pé / Sentado)",
            category = EquipmentCategory.LOWER_MACHINES,
            imageUrl = img0("Standing_Calf_Raises"),
            brandReference = "Smart Fit: Matrix • Gaviões: Iron Tech / Hammer Strength",
            visualTip = "Degrau metálico com apoio nos ombros (em pé) ou sobre os joelhos (sentado)."
        ),

        // Máquinas — Superiores
        EquipmentItem(
            id = "chest_press_machine",
            name = "Supino Articulado Máquina",
            category = EquipmentCategory.UPPER_MACHINES,
            imageUrl = img0("Machine_Bench_Press"),
            brandReference = "Smart Fit: Matrix / Life Fitness • Gaviões: Hammer Strength Iso-Lateral",
            visualTip = "Cadeira vertical ou inclinada com braços independentes para empurrar à frente."
        ),
        EquipmentItem(
            id = "peck_deck",
            name = "Peck Deck (Voador / Crucifixo Máquina)",
            category = EquipmentCategory.UPPER_MACHINES,
            imageUrl = img0("Butterfly"),
            brandReference = "Smart Fit: Matrix Versa • Gaviões: Life Fitness / Movement",
            visualTip = "Cadeira com dois braços longos articulados para fechar na frente do peito."
        ),
        EquipmentItem(
            id = "shoulder_press_machine",
            name = "Desenvolvimento Articulado",
            category = EquipmentCategory.UPPER_MACHINES,
            imageUrl = img0("Machine_Shoulder_Military_Press"),
            brandReference = "Smart Fit: Matrix • Gaviões: Hammer Strength / Iron Tech",
            visualTip = "Cadeira com pegadas acima dos ombros para empurrar verticalmente."
        ),
        EquipmentItem(
            id = "row_machine",
            name = "Remada Articulada / Cavalinho",
            category = EquipmentCategory.UPPER_MACHINES,
            imageUrl = img0("Leverage_Iso_Row"),
            brandReference = "Gaviões: Hammer Strength Iso-Row • Smart Fit: Matrix",
            visualTip = "Apoio frontal no peito com alavancas independentes para puxar para trás."
        ),

        // Performance, Vôlei e Core
        EquipmentItem(
            id = "plyo_box",
            name = "Caixa de Pliometria (Plyo Box)",
            category = EquipmentCategory.PERFORMANCE_CORE,
            imageUrl = img0("Box_Jump_Multiple_Response"),
            brandReference = "Smart Fit: área Smart Box/Funcional • Gaviões: área funcional",
            visualTip = "Caixa de espuma ou madeira (30 / 45 / 60 cm) para saltos verticais."
        ),
        EquipmentItem(
            id = "med_ball",
            name = "Medicine Ball (3–6 kg)",
            category = EquipmentCategory.PERFORMANCE_CORE,
            imageUrl = img0("Overhead_Slam"),
            brandReference = "Smart Fit: área funcional • Gaviões: área funcional",
            visualTip = "Bola pesada emborrachada (Slam Ball / Wall Ball) para arremessos explosivos."
        ),
        EquipmentItem(
            id = "resistance_bands",
            name = "Elásticos / Mini-Bands",
            category = EquipmentCategory.PERFORMANCE_CORE,
            imageUrl = img0("Face_Pull"),
            brandReference = "Smart Fit & Gaviões (ou kit pessoal na mochila)",
            visualTip = "Superbands ou faixas elásticas para manguito rotador e ativação de glúteo."
        ),
        EquipmentItem(
            id = "ab_wheel",
            name = "Rodinha Abdominal (Ab Wheel)",
            category = EquipmentCategory.PERFORMANCE_CORE,
            imageUrl = img0("Ab_Roller"),
            brandReference = "Smart Fit: área abdominal/funcional • Gaviões: área funcional",
            visualTip = "Roda pequena com eixo lateral para deslizar no colchonete."
        ),
        EquipmentItem(
            id = "landmine",
            name = "Suporte Landmine",
            category = EquipmentCategory.PERFORMANCE_CORE,
            imageUrl = img0("Landmine_180s"),
            brandReference = "Gaviões: acoplado ao Power Rack • Smart Fit: área funcional",
            visualTip = "Pino articulado no chão onde se encaixa uma ponta da barra olímpica."
        ),

        // Cardio
        EquipmentItem(
            id = "treadmill",
            name = "Esteira",
            category = EquipmentCategory.CARDIO,
            imageUrl = img0("Jogging_Treadmill"),
            brandReference = "Smart Fit: Matrix / Movement • Gaviões: Movement / Life Fitness",
            visualTip = "Fileira principal de cardio para aquecimento ou corrida."
        ),
        EquipmentItem(
            id = "bike",
            name = "Bicicleta Ergométrica",
            category = EquipmentCategory.CARDIO,
            imageUrl = img0("Bicycling_Stationary"),
            brandReference = "Smart Fit: Matrix / Movement • Gaviões: Movement / Life Fitness",
            visualTip = "Vertical ou horizontal na área de cardio."
        )
    )

    // Presets prontos para 1 toque no Cadastro de Academia
    val smartFitPresetIds: Set<String> = setOf(
        "dumbbells", "barbell", "ez_bar", "kettlebell",
        "power_rack", "bench_adjustable", "pullup_bar", "dip_station",
        "cable_crossover", "lat_pulldown", "seated_cable_row",
        "leg_press_45", "hack_machine", "leg_extension", "leg_curl", "smith_machine", "calf_machine",
        "chest_press_machine", "peck_deck", "shoulder_press_machine", "row_machine",
        "plyo_box", "med_ball", "resistance_bands", "ab_wheel",
        "treadmill", "bike"
    )

    val gavioesPresetIds: Set<String> = allEquipment.map { it.id }.toSet()

    val equipmentById: Map<String, EquipmentItem> = allEquipment.associateBy { it.id }

    val exerciseBank: List<ExerciseDefinition> = listOf(
        // ==================== HIPERTROFIA ====================
        ExerciseDefinition(
            id = "barbell_squat",
            name = "Agachamento Livre com Barra",
            muscleGroup = "Quadríceps e Glúteos",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Agachamento",
            requiredEquipmentIds = listOf("barbell", "power_rack"),
            defaultSets = 4,
            defaultReps = "6–8",
            restSeconds = 150,
            rirTarget = 2,
            coachingCue = "Peito aberto, joelhos acompanhando a ponta dos pés e descida controlada até quebrar a paralela.",
            setupHeightTip = "Regule os ganchos do rack na altura do meio do peitoral (nunca acima dos ombros). Coloque as travas de segurança logo abaixo do ponto mais baixo do seu agachamento.",
            positioningTip = "Apoie a barra no trapézio (não na cervical), pés na largura dos ombros com pontas 15° para fora, abdômen travado (bracing) antes de descer.",
            safetyCautions = "Evite valgo dinâmico (joelhos caindo para dentro), não tire os calcanhares do chão e não arredonde a lombar no fundo (butt wink excessivo).",
            demoImageStartUrl = img0("Barbell_Full_Squat"),
            demoImageEndUrl = img1("Barbell_Full_Squat"),
            shortVideoUrl = shortsUrl("agachamento livre com barra"),
            fallbackExerciseIds = listOf("hack_squat", "leg_press", "goblet_squat", "bulgarian_split_squat")
        ),
        ExerciseDefinition(
            id = "hack_squat",
            name = "Agachamento no Hack Machine",
            muscleGroup = "Quadríceps",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Agachamento",
            requiredEquipmentIds = listOf("hack_machine"),
            defaultSets = 4,
            defaultReps = "8–10",
            restSeconds = 120,
            rirTarget = 1,
            coachingCue = "Lombar firme no encosto, amplitude máxima sem tirar os calcanhares da plataforma.",
            setupHeightTip = "Ajuste o limitador de profundidade da máquina (Matrix/Hammer) para permitir flexão profunda sem descolar a lombar.",
            positioningTip = "Ombros bem encaixados nas almofadas, pés no centro/parte baixa da plataforma na largura do quadril.",
            safetyCautions = "Não hiperestenda (trave) os joelhos no topo; mantenha as mãos nas alças para estabilizar o tronco.",
            demoImageStartUrl = img0("Hack_Squat"),
            demoImageEndUrl = img1("Hack_Squat"),
            shortVideoUrl = shortsUrl("agachamento hack machine"),
            fallbackExerciseIds = listOf("leg_press", "barbell_squat", "goblet_squat")
        ),
        ExerciseDefinition(
            id = "leg_press",
            name = "Leg Press 45°",
            muscleGroup = "Quadríceps e Glúteos",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Agachamento",
            requiredEquipmentIds = listOf("leg_press_45"),
            defaultSets = 4,
            defaultReps = "10–12",
            restSeconds = 120,
            rirTarget = 1,
            coachingCue = "Não trave os joelhos no topo e evite retirar o quadril do banco no final da descida.",
            setupHeightTip = "Ajuste a inclinação do encosto para conforto do quadril e posicione o pino de trava de segurança antes de iniciar.",
            positioningTip = "Pés apoiados inteiros na plataforma na largura dos ombros; segure firme nas alças laterais puxando o quadril contra o banco.",
            safetyCautions = "NUNCA trave totalmente os joelhos na extensão e pare a descida assim que o glúteo ameaçar levantar do assento (protege a lombar).",
            demoImageStartUrl = img0("Leg_Press"),
            demoImageEndUrl = img1("Leg_Press"),
            shortVideoUrl = shortsUrl("leg press 45"),
            fallbackExerciseIds = listOf("bulgarian_split_squat", "goblet_squat")
        ),
        ExerciseDefinition(
            id = "goblet_squat",
            name = "Agachamento Goblet com Halter",
            muscleGroup = "Quadríceps e Core",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Agachamento",
            requiredEquipmentIds = listOf("dumbbells"),
            defaultSets = 4,
            defaultReps = "10–12",
            restSeconds = 90,
            rirTarget = 2,
            coachingCue = "Segure o halter próximo ao peito, cotovelos apontados para baixo e tronco ereto.",
            setupHeightTip = "Não requer regulagem; caso tenha pouca mobilidade de tornozelo, use duas anilhas finas sob os calcanhares.",
            positioningTip = "Segure a cabeça do halter na vertical encostada no esterno, pés um pouco mais abertos que os ombros.",
            safetyCautions = "Não deixe o halter afastar do peito (sobrecarrega a lombar) e empurre os joelhos para fora na subida.",
            demoImageStartUrl = img0("Goblet_Squat"),
            demoImageEndUrl = img1("Goblet_Squat"),
            shortVideoUrl = shortsUrl("agachamento goblet halter"),
            fallbackExerciseIds = listOf("bulgarian_split_squat")
        ),
        ExerciseDefinition(
            id = "bulgarian_split_squat",
            name = "Agachamento Búlgaro",
            muscleGroup = "Quadríceps e Glúteos",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Unilateral Pernas",
            requiredEquipmentIds = listOf("dumbbells", "bench_adjustable"),
            defaultSets = 3,
            defaultReps = "8–10/perna",
            restSeconds = 90,
            rirTarget = 2,
            coachingCue = "Tronco levemente inclinado à frente, empurre o chão com o meio do pé da frente.",
            setupHeightTip = "Use um banco na altura aproximada do joelho (40–45 cm). Banco alto demais força a lombar.",
            positioningTip = "Dê 2 passos curtos à frente do banco, apoie o peito do pé traseiro e distribua 80% do peso na perna da frente.",
            safetyCautions = "Evite alinhar um pé atrás do outro (perde equilíbrio — mantenha largura de trilho de trem) e controle a descida sem bater o joelho no chão.",
            demoImageStartUrl = img0("Dumbbell_Lunges"),
            demoImageEndUrl = img1("Dumbbell_Lunges"),
            shortVideoUrl = shortsUrl("agachamento bulgaro"),
            fallbackExerciseIds = listOf("bodyweight_lunge")
        ),
        ExerciseDefinition(
            id = "bodyweight_lunge",
            name = "Afundo Controlado (Peso Corporal)",
            muscleGroup = "Quadríceps e Glúteos",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Unilateral Pernas",
            requiredEquipmentIds = emptyList(),
            defaultSets = 3,
            defaultReps = "12–15/perna",
            restSeconds = 60,
            rirTarget = 1,
            coachingCue = "Cadência 3-1-1 mantendo joelho alinhado ao segundo dedo do pé.",
            setupHeightTip = "Sem equipamento; execute em superfície plana e firme.",
            positioningTip = "Passo largo mantendo tronco estável e abdômen contraído.",
            safetyCautions = "Não deixe o joelho da frente desabar para dentro na subida.",
            demoImageStartUrl = img0("Dumbbell_Lunges"),
            demoImageEndUrl = img1("Dumbbell_Lunges"),
            shortVideoUrl = shortsUrl("afundo exercicio"),
        ),
        ExerciseDefinition(
            id = "romanian_deadlift",
            name = "Stiff / Levantamento Terra Romeno",
            muscleGroup = "Posteriores e Glúteos",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Dobradiça de Quadril",
            requiredEquipmentIds = listOf("barbell"),
            defaultSets = 3,
            defaultReps = "8–10",
            restSeconds = 120,
            rirTarget = 2,
            coachingCue = "Coluna neutra, empurre o quadril para trás mantendo a barra rente às coxas.",
            setupHeightTip = "Se retirar a barra do rack, ajuste os pinos na altura do meio da coxa para evitar pegar do chão com a coluna fria.",
            positioningTip = "Pés na largura do quadril, joelhos levemente destravados (15°), ombros encaixados para trás (dorsais ativadas).",
            safetyCautions = "Pare a descida assim que o quadril parar de ir para trás (geralmente abaixo do joelho). Não arredonde a lombar nem olhe para o teto.",
            demoImageStartUrl = img0("Romanian_Deadlift"),
            demoImageEndUrl = img1("Romanian_Deadlift"),
            shortVideoUrl = shortsUrl("stiff levantamento terra romeno"),
            fallbackExerciseIds = listOf("db_rdl", "leg_curl_ex")
        ),
        ExerciseDefinition(
            id = "db_rdl",
            name = "Terra Romeno com Halteres",
            muscleGroup = "Posteriores e Glúteos",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Dobradiça de Quadril",
            requiredEquipmentIds = listOf("dumbbells"),
            defaultSets = 3,
            defaultReps = "10–12",
            restSeconds = 90,
            rirTarget = 2,
            coachingCue = "Alongue bem os posteriores com joelhos semi-flexionados e abdômen travado.",
            setupHeightTip = "Sem regulagem; mantenha os halteres deslizando rente às coxas/canelas.",
            positioningTip = "Escápulas firmes, peso distribuído no meio do pé e calcanhar.",
            safetyCautions = "Evite jogar o tronco para trás no topo; finalize contraindo os glúteos em postura neutra.",
            demoImageStartUrl = img0("Stiff-Legged_Dumbbell_Deadlift"),
            demoImageEndUrl = img1("Stiff-Legged_Dumbbell_Deadlift"),
            shortVideoUrl = shortsUrl("stiff com halteres"),
            fallbackExerciseIds = listOf("leg_curl_ex")
        ),
        ExerciseDefinition(
            id = "leg_curl_ex",
            name = "Cadeira / Mesa Flexora",
            muscleGroup = "Posteriores de Coxa",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Flexão de Joelho",
            requiredEquipmentIds = listOf("leg_curl"),
            defaultSets = 3,
            defaultReps = "10–12",
            restSeconds = 90,
            rirTarget = 1,
            coachingCue = "Controle a fase excêntrica em 2 segundos e evite levantar o quadril.",
            setupHeightTip = "Alinhe o eixo de rotação da máquina (bolinha vermelha/amarela na Matrix/Life Fitness) exatamente com a lateral do seu joelho. Rolo apoiado acima do calcanhar (tendão de Aquiles).",
            positioningTip = "Quadril bem pressionado contra o banco e mãos firmes nas alças laterais.",
            safetyCautions = "Não dê trancos com a lombar para puxar o peso; mantenha dorsiflexão (ponta do pé puxada) para recrutar mais posteriores.",
            demoImageStartUrl = img0("Lying_Leg_Curls"),
            demoImageEndUrl = img1("Lying_Leg_Curls"),
            shortVideoUrl = shortsUrl("mesa cadeira flexora"),
            fallbackExerciseIds = listOf("db_rdl")
        ),
        ExerciseDefinition(
            id = "incline_db_press",
            name = "Supino Inclinado com Halteres",
            muscleGroup = "Peitoral Superior e Deltoide Anterior",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Empurrar Horizontal",
            requiredEquipmentIds = listOf("dumbbells", "bench_adjustable"),
            defaultSets = 4,
            defaultReps = "8–10",
            restSeconds = 120,
            rirTarget = 2,
            coachingCue = "Banco a 30°, escápulas retraídas e cotovelos a ~45° do tronco.",
            setupHeightTip = "Regule o encosto do banco em 30° (geralmente o 2º ou 3º furo após o reto — 45° já ativa demais o ombro) e levante levemente o assento para não escorregar.",
            positioningTip = "Pés firmes no chão, leve arco torácico, ombros longe das orelhas e punhos neutros alinhados ao antebraço.",
            safetyCautions = "Não abra os cotovelos a 90° (risco de impacto no ombro, crítico para quem joga vôlei!). Use os joelhos para subir os halteres com segurança.",
            demoImageStartUrl = img0("Incline_Dumbbell_Press"),
            demoImageEndUrl = img1("Incline_Dumbbell_Press"),
            shortVideoUrl = shortsUrl("supino inclinado com halteres"),
            fallbackExerciseIds = listOf("machine_chest_press", "pushup_tempo")
        ),
        ExerciseDefinition(
            id = "machine_chest_press",
            name = "Supino Articulado na Máquina",
            muscleGroup = "Peitoral",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Empurrar Horizontal",
            requiredEquipmentIds = listOf("chest_press_machine"),
            defaultSets = 4,
            defaultReps = "8–12",
            restSeconds = 90,
            rirTarget = 1,
            coachingCue = "Ajuste o assento na linha média do peitoral e mantenha tensão contínua.",
            setupHeightTip = "Ajuste a altura do banco para que as manoplas fiquem exatamente na linha média/inferior do peitoral (nunca na altura dos ombros).",
            positioningTip = "Costas e cabeça apoiadas no encosto, escápulas fechadas e pés firmes no chão.",
            safetyCautions = "Evite projetar os ombros para frente no final da empurrada; use o pedal de partida (se houver na Matrix/Hammer) para iniciar sem forçar o manguito.",
            demoImageStartUrl = img0("Machine_Bench_Press"),
            demoImageEndUrl = img1("Machine_Bench_Press"),
            shortVideoUrl = shortsUrl("supino maquina articulado"),
            fallbackExerciseIds = listOf("incline_db_press", "pushup_tempo")
        ),
        ExerciseDefinition(
            id = "pushup_tempo",
            name = "Flexão de Braço Cadenciada",
            muscleGroup = "Peitoral e Tríceps",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Empurrar Horizontal",
            requiredEquipmentIds = emptyList(),
            defaultSets = 4,
            defaultReps = "12–18",
            restSeconds = 75,
            rirTarget = 1,
            coachingCue = "Corpo em prancha rígida, descida de 3 segundos até o peito quase tocar o chão.",
            setupHeightTip = "Sem equipamento; pode elevar as mãos em um banco se precisar reduzir a carga.",
            positioningTip = "Mãos um pouco mais abertas que os ombros, cotovelos a 45° e glúteos/abdômen contraídos.",
            safetyCautions = "Não deixe o quadril cair (hiperextensão lombar) nem abra os cotovelos a 90°.",
            demoImageStartUrl = img0("Pushups"),
            demoImageEndUrl = img1("Pushups"),
            shortVideoUrl = shortsUrl("flexao de braco"),
        ),
        ExerciseDefinition(
            id = "lat_pulldown_ex",
            name = "Puxada Frontal na Polia",
            muscleGroup = "Dorsais e Bíceps",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Puxar Vertical",
            requiredEquipmentIds = listOf("lat_pulldown"),
            defaultSets = 4,
            defaultReps = "8–12",
            restSeconds = 90,
            rirTarget = 2,
            coachingCue = "Puxe os cotovelos em direção ao quadril sem balançar excessivamente o tronco.",
            setupHeightTip = "Trave o apoio de joelhos bem justo sobre as coxas para que o peso não te levante do banco.",
            positioningTip = "Pegada um pouco mais aberta que os ombros, tronco levemente inclinado (~15° para trás), inicie deprimindo as escápulas.",
            safetyCautions = "NUNCA faça puxada atrás da nuca (estresse severo no ombro). Puxe até a linha do queixo/clavícula sem roubar com a lombar.",
            demoImageStartUrl = img0("Wide-Grip_Lat_Pulldown"),
            demoImageEndUrl = img1("Wide-Grip_Lat_Pulldown"),
            shortVideoUrl = shortsUrl("puxada frontal polia alta"),
            fallbackExerciseIds = listOf("weighted_pullup", "db_row")
        ),
        ExerciseDefinition(
            id = "weighted_pullup",
            name = "Barra Fixa (Pronada)",
            muscleGroup = "Dorsais (Essencial para Ataque no Vôlei)",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Puxar Vertical",
            requiredEquipmentIds = listOf("pullup_bar"),
            defaultSets = 4,
            defaultReps = "6–10",
            restSeconds = 120,
            rirTarget = 2,
            coachingCue = "Inicie deprimindo as escápulas e leve o peito em direção à barra.",
            setupHeightTip = "Se usar o Graviton (Smart Fit/Gaviões), quanto maior o peso selecionado, maior a ajuda.",
            positioningTip = "Pegada na largura dos ombros ou ligeiramente aberta, core firme e pernas levemente à frente (hollow body).",
            safetyCautions = "Evite balanços bruscos (kipping) e controle a descida até alongar totalmente sem soltar os ombros de repente.",
            demoImageStartUrl = img0("Pullups"),
            demoImageEndUrl = img1("Pullups"),
            shortVideoUrl = shortsUrl("barra fixa pronada"),
            fallbackExerciseIds = listOf("lat_pulldown_ex", "db_row")
        ),
        ExerciseDefinition(
            id = "db_row",
            name = "Remada Unilateral com Halter (Serrote)",
            muscleGroup = "Costas e Trapézio Médio",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Puxar Horizontal",
            requiredEquipmentIds = listOf("dumbbells"),
            defaultSets = 3,
            defaultReps = "10–12/lado",
            restSeconds = 90,
            rirTarget = 2,
            coachingCue = "Coluna estável, puxe o halter na direção do bolso lateral da calça.",
            setupHeightTip = "Apoie a mão livre em um banco reto ou no rack de halteres na altura da cintura.",
            positioningTip = "Coluna neutra quase paralela ao chão, pés bem afastados para base sólida.",
            safetyCautions = "Não gire excessivamente o tronco para levantar o peso e não puxe o halter na direção do peito (foca bíceps em vez da dorsal).",
            demoImageStartUrl = img0("One-Arm_Dumbbell_Row"),
            demoImageEndUrl = img1("One-Arm_Dumbbell_Row"),
            shortVideoUrl = shortsUrl("remada unilateral serrote halter"),
            fallbackExerciseIds = listOf("cable_row")
        ),
        ExerciseDefinition(
            id = "cable_row",
            name = "Remada Baixa na Polia",
            muscleGroup = "Costas",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Puxar Horizontal",
            requiredEquipmentIds = listOf("seated_cable_row"),
            defaultSets = 3,
            defaultReps = "10–12",
            restSeconds = 90,
            rirTarget = 2,
            coachingCue = "Aproxime as escápulas no final da puxada e alongue controladamente na volta.",
            setupHeightTip = "Use o pegador triângulo (pegada neutra) ou barra média; ajuste o banco se for máquina articulada.",
            positioningTip = "Joelhos levemente flexionados, peito aberto e coluna ereta; puxe o triângulo em direção ao umbigo.",
            safetyCautions = "Evite inclinar muito para trás e para frente como um pêndulo (sobrecarrega a lombar).",
            demoImageStartUrl = img0("Seated_Cable_Rows"),
            demoImageEndUrl = img1("Seated_Cable_Rows"),
            shortVideoUrl = shortsUrl("remada baixa polia"),
            fallbackExerciseIds = listOf("db_row")
        ),
        ExerciseDefinition(
            id = "lateral_raise_cable",
            name = "Elevação Lateral na Polia",
            muscleGroup = "Deltoide Lateral",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Abdução de Ombro",
            requiredEquipmentIds = listOf("cable_crossover"),
            defaultSets = 4,
            defaultReps = "12–15",
            restSeconds = 60,
            rirTarget = 1,
            coachingCue = "Polia na altura do punho, eleve no plano escapular (30° à frente).",
            setupHeightTip = "Posicione a polia do Cross Over na altura do seu punho/quadril (melhor curva de tensão do que no chão).",
            positioningTip = "Fique de lado para a polia, segure a torre com a mão livre e leve o braço lateralmente ligeiramente à frente do tronco.",
            safetyCautions = "Não suba acima da linha dos ombros e evite encolher o trapézio.",
            demoImageStartUrl = img0("Cable_Seated_Lateral_Raise"),
            demoImageEndUrl = img1("Cable_Seated_Lateral_Raise"),
            shortVideoUrl = shortsUrl("elevacao lateral na polia"),
            fallbackExerciseIds = listOf("lateral_raise_db")
        ),
        ExerciseDefinition(
            id = "lateral_raise_db",
            name = "Elevação Lateral com Halteres",
            muscleGroup = "Deltoide Lateral",
            category = WorkoutCategory.HYPERTROPHY,
            movementPattern = "Abdução de Ombro",
            requiredEquipmentIds = listOf("dumbbells"),
            defaultSets = 4,
            defaultReps = "12–15",
            restSeconds = 60,
            rirTarget = 1,
            coachingCue = "Cotovelos levemente flexionados, suba até a linha dos ombros sem encolher o trapézio.",
            setupHeightTip = "Sem regulagem; escolha carga moderada que permita controle total.",
            positioningTip = "Tronco ligeiramente inclinado à frente (~10°), braços sobem no plano escapular (30° à frente da linha lateral).",
            safetyCautions = "Não faça rotação interna ('virar a jarra de água' com o polegar para baixo) — isso pinça o tendão do supraespinhal!",
            demoImageStartUrl = img0("Side_Lateral_Raise"),
            demoImageEndUrl = img1("Side_Lateral_Raise"),
            shortVideoUrl = shortsUrl("elevacao lateral halteres"),
        ),

        // ==================== VÔLEI — IMPULSÃO VERTICAL ====================
        ExerciseDefinition(
            id = "trap_bar_jump_complex",
            name = "Complexo PAP: Terra Hexagonal + Salto Vertical",
            muscleGroup = "Potência de Impulsão (Cadeia Posterior + Quadríceps)",
            category = WorkoutCategory.VOLLEYBALL_JUMP,
            movementPattern = "Potência Vertical",
            requiredEquipmentIds = listOf("trap_bar"),
            defaultSets = 4,
            defaultReps = "3 reps @ 80% + 4 saltos máx.",
            restSeconds = 180,
            rirTarget = 3,
            coachingCue = "Suba a barra com máxima intenção de velocidade; descanse 30s e execute 4 saltos máximos.",
            setupHeightTip = "Use as pegadas altas da Trap Bar se tiver menor mobilidade de quadril.",
            positioningTip = "Entre no centro da barra, pés na largura do quadril, coluna neutra e empurre o chão com máxima explosão.",
            safetyCautions = "Execute apenas bem aquecido e descansado. Pare o bloco se sentir fadiga neural ou dor patelar.",
            demoImageStartUrl = img0("Barbell_Deadlift"),
            demoImageEndUrl = img1("Barbell_Deadlift"),
            shortVideoUrl = shortsUrl("trap bar deadlift impulsao volei"),
            fallbackExerciseIds = listOf("db_jump_squat", "cmj_approach")
        ),
        ExerciseDefinition(
            id = "db_jump_squat",
            name = "Agachamento com Salto (Halteres Leves)",
            muscleGroup = "Potência de Impulsão",
            category = WorkoutCategory.VOLLEYBALL_JUMP,
            movementPattern = "Potência Vertical",
            requiredEquipmentIds = listOf("dumbbells"),
            defaultSets = 4,
            defaultReps = "5 saltos explosivos",
            restSeconds = 120,
            rirTarget = 3,
            coachingCue = "Use 15–20% do peso corporal; aterrisse silenciosamente absorvendo pelo quadril.",
            setupHeightTip = "Use halteres leves (ex: 6 a 12 kg cada) em piso emborrachado.",
            positioningTip = "Desça em meio-agachamento rápido e estenda tornozelo, joelho e quadril (tripla extensão) no salto.",
            safetyCautions = "Aterrissagem macia ('pousar como um gato') sem deixar os joelhos entrarem em valgo!",
            demoImageStartUrl = img0("Dumbbell_Squat"),
            demoImageEndUrl = img1("Dumbbell_Squat"),
            shortVideoUrl = shortsUrl("agachamento com salto halteres impulsao"),
            fallbackExerciseIds = listOf("cmj_approach")
        ),
        ExerciseDefinition(
            id = "depth_jump_box",
            name = "Depth Jump (Salto em Profundidade)",
            muscleGroup = "Pliometria Reativa (SSC)",
            category = WorkoutCategory.VOLLEYBALL_JUMP,
            movementPattern = "Pliometria",
            requiredEquipmentIds = listOf("plyo_box"),
            defaultSets = 4,
            defaultReps = "4–5 reps",
            restSeconds = 150,
            rirTarget = 3,
            coachingCue = "Caia da caixa (30–45 cm) e salte imediatamente para o alto com contato mínimo no solo.",
            setupHeightTip = "Comece com caixa baixa (30 a 45 cm). Caixa alta demais aumenta o tempo de contato e sobrecarrega o tendão patelar.",
            positioningTip = "Dê um passo à frente para fora da caixa (não salte para cima ao sair) e use o balanço dos braços para explodir para o alto.",
            safetyCautions = "Qualidade máxima: se o contato no chão ficar lento ou o salto cair >10%, encerre o exercício.",
            demoImageStartUrl = img0("Depth_Jump_Leap"),
            demoImageEndUrl = img1("Depth_Jump_Leap"),
            shortVideoUrl = shortsUrl("depth jump pliometria impulsao"),
            fallbackExerciseIds = listOf("pogo_jumps")
        ),
        ExerciseDefinition(
            id = "pogo_jumps",
            name = "Pogo Jumps (Rigidez de Tornozelo)",
            muscleGroup = "Panturrilhas e Tendão de Aquiles",
            category = WorkoutCategory.VOLLEYBALL_JUMP,
            movementPattern = "Pliometria Reativa",
            requiredEquipmentIds = emptyList(),
            defaultSets = 3,
            defaultReps = "10–12 saltos rápidos",
            restSeconds = 90,
            rirTarget = 3,
            coachingCue = "Ponta dos pés ativa (dorsiflexão no ar), contato ultrarrápido com o solo como uma mola.",
            setupHeightTip = "Faça em piso firme ou borracha da academia usando tênis estável.",
            positioningTip = "Joelhos quase estendidos (semi-rígidos), tronco ereto e impulso vindo dos tornozelos.",
            safetyCautions = "Evite bater o calcanhar no chão e interrompa se houver sensibilidade no tendão de Aquiles.",
            demoImageStartUrl = img0("Box_Jump_Multiple_Response"),
            demoImageEndUrl = img1("Box_Jump_Multiple_Response"),
            shortVideoUrl = shortsUrl("pogo jumps pliometria"),
        ),
        ExerciseDefinition(
            id = "cmj_approach",
            name = "Saltos de Passada de Ataque (Approach Jump)",
            muscleGroup = "Coordenação de Impulsão do Vôlei",
            category = WorkoutCategory.VOLLEYBALL_JUMP,
            movementPattern = "Salto Específico",
            requiredEquipmentIds = emptyList(),
            defaultSets = 4,
            defaultReps = "3–4 saltos máx.",
            restSeconds = 150,
            rirTarget = 3,
            coachingCue = "Transferência horizontal-vertical na penúltima passada com balanço agressivo dos braços.",
            setupHeightTip = "Escolha um alvo alto (tabela, viga ou marca na parede) para tentar tocar em cada salto.",
            positioningTip = "Passada esquerda-direita-esquerda (destros) freando o movimento horizontal e convertendo em altura máxima.",
            safetyCautions = "Descanse 2–3 min entre séries; aterrissar sempre com os dois pés absorvendo pelo quadril.",
            demoImageStartUrl = img0("Depth_Jump_Leap"),
            demoImageEndUrl = img1("Depth_Jump_Leap"),
            shortVideoUrl = shortsUrl("passada de ataque volei impulsao"),
        ),

        // ==================== VÔLEI — FORÇA DE ATAQUE E OMBRO ====================
        ExerciseDefinition(
            id = "medball_rotational_throw",
            name = "Arremesso Rotacional com Medicine Ball",
            muscleGroup = "Potência Rotacional (Torque da Cortada)",
            category = WorkoutCategory.VOLLEYBALL_ATTACK,
            movementPattern = "Potência Rotacional",
            requiredEquipmentIds = listOf("med_ball"),
            defaultSets = 4,
            defaultReps = "6/lado (explosivo)",
            restSeconds = 90,
            rirTarget = 3,
            coachingCue = "Inicie a rotação pelo quadril e transfira energia até o arremesso explosivo contra a parede.",
            setupHeightTip = "Use Medicine Ball leve/média (3 a 5 kg) — bola pesada demais tira velocidade do gesto do vôlei.",
            positioningTip = "De lado para uma parede resistente (~2 m de distância), gire o pé de trás e o quadril antes dos braços.",
            safetyCautions = "Não torça apenas a lombar; a rotação nasce no quadril e na coluna torácica.",
            demoImageStartUrl = img0("Medicine_Ball_Full_Twist"),
            demoImageEndUrl = img1("Medicine_Ball_Full_Twist"),
            shortVideoUrl = shortsUrl("arremesso rotacional medicine ball"),
            fallbackExerciseIds = listOf("cable_woodchopper_explosive", "band_spike_pull")
        ),
        ExerciseDefinition(
            id = "medball_overhead_slam",
            name = "Overhead Slam com Medicine Ball",
            muscleGroup = "Dorsal, Abdômen e Velocidade de Braço",
            category = WorkoutCategory.VOLLEYBALL_ATTACK,
            movementPattern = "Extensão-Flexão Explosiva",
            requiredEquipmentIds = listOf("med_ball"),
            defaultSets = 4,
            defaultReps = "6 reps",
            restSeconds = 90,
            rirTarget = 3,
            coachingCue = "Estenda o corpo totalmente e arremesse a bola no chão simulando o chicote da cortada.",
            setupHeightTip = "Prefira Slam Ball (que não quica) de 4 a 6 kg em piso emborrachado.",
            positioningTip = "Suba na ponta dos pés estendendo os braços acima da cabeça e arremesse com força máxima usando dorsal e abdômen.",
            safetyCautions = "Cuidado com bolas que quicam alto perto do rosto; agache para pegar a bola do chão com coluna neutra.",
            demoImageStartUrl = img0("Overhead_Slam"),
            demoImageEndUrl = img1("Overhead_Slam"),
            shortVideoUrl = shortsUrl("medicine ball slam"),
            fallbackExerciseIds = listOf("band_spike_pull")
        ),
        ExerciseDefinition(
            id = "landmine_explosive_press",
            name = "Landmine Punch Explosivo Unilateral",
            muscleGroup = "Ombro, Peitoral e Cadeia Cinética",
            category = WorkoutCategory.VOLLEYBALL_ATTACK,
            movementPattern = "Empurrar Explosivo",
            requiredEquipmentIds = listOf("barbell", "landmine"),
            defaultSets = 3,
            defaultReps = "6/lado",
            restSeconds = 90,
            rirTarget = 3,
            coachingCue = "Empurre com velocidade máxima coordenando quadril, tronco e braço.",
            setupHeightTip = "Encaixe a barra olímpica no suporte Landmine (ou no canto protegido da gaiola) com carga leve/moderada.",
            positioningTip = "Base alternada (perna oposta à frente), core rígido e empurre em diagonal para cima e frente.",
            safetyCautions = "Não hiperestenda a lombar ao finalizar o movimento; mantenha o ombro encaixado.",
            demoImageStartUrl = img0("Landmine_180s"),
            demoImageEndUrl = img1("Landmine_180s"),
            shortVideoUrl = shortsUrl("landmine press unilateral explosivo"),
            fallbackExerciseIds = listOf("plyo_pushup")
        ),
        ExerciseDefinition(
            id = "plyo_pushup",
            name = "Flexão Pliométrica (Explosiva)",
            muscleGroup = "Potência de Membros Superiores",
            category = WorkoutCategory.VOLLEYBALL_ATTACK,
            movementPattern = "Empurrar Explosivo",
            requiredEquipmentIds = emptyList(),
            defaultSets = 3,
            defaultReps = "6–8 reps",
            restSeconds = 90,
            rirTarget = 3,
            coachingCue = "Empurre o chão com máxima velocidade tirando as mãos do solo; pare se perder explosão.",
            setupHeightTip = "Pode ser feita com as mãos em um banco/caixa baixa para reduzir impacto nos punhos.",
            positioningTip = "Corpo reto em prancha, cotovelos a 45° e absorção suave na volta.",
            safetyCautions = "Não deixe os punhos sofrerem impacto seco; flexione os cotovelos assim que as mãos tocarem o solo.",
            demoImageStartUrl = img0("Plyo_Push-up"),
            demoImageEndUrl = img1("Plyo_Push-up"),
            shortVideoUrl = shortsUrl("flexao pliometrica"),
        ),
        ExerciseDefinition(
            id = "band_spike_pull",
            name = "Simulação de Cortada + Manguito Rotador (Elástico/Polia)",
            muscleGroup = "Blindagem de Ombro e Velocidade",
            category = WorkoutCategory.VOLLEYBALL_ATTACK,
            movementPattern = "Prehab e Rotação",
            requiredEquipmentIds = listOf("resistance_bands"),
            defaultSets = 3,
            defaultReps = "12–15/lado",
            restSeconds = 60,
            rirTarget = 2,
            coachingCue = "Mantenha escápula encaixada; faça rotação externa lenta para blindar o ombro contra lesões.",
            setupHeightTip = "Prenda o elástico na altura do cotovelo (rotação externa) e depois acima da cabeça (simulação de cortada).",
            positioningTip = "Cotovelo colado ao tronco na rotação externa; ombros baixos longe das orelhas.",
            safetyCautions = "Use tensão leve/moderada com foco total em controle articular — nunca force até sentir pontada no ombro.",
            demoImageStartUrl = img0("Face_Pull"),
            demoImageEndUrl = img1("Face_Pull"),
            shortVideoUrl = shortsUrl("fortalecimento manguito rotador volei"),
            fallbackExerciseIds = listOf("cable_face_pull")
        ),
        ExerciseDefinition(
            id = "cable_face_pull",
            name = "Face Pull + Rotação Externa na Polia",
            muscleGroup = "Manguito Rotador e Escápulas",
            category = WorkoutCategory.VOLLEYBALL_ATTACK,
            movementPattern = "Prehab Ombro",
            requiredEquipmentIds = listOf("cable_crossover"),
            defaultSets = 3,
            defaultReps = "15 reps",
            restSeconds = 60,
            rirTarget = 2,
            coachingCue = "Puxe a corda na direção da testa abrindo os polegares para trás no topo.",
            setupHeightTip = "Regule a polia na altura do rosto/testa usando o acessório de corda dupla.",
            positioningTip = "Um pé à frente para estabilidade; puxe separando a corda até as mãos passarem ao lado das orelhas (posição 'duplo bíceps').",
            safetyCautions = "Não use carga pesada demais a ponto de inclinar o tronco para trás; mantenha os cotovelos altos.",
            demoImageStartUrl = img0("Face_Pull"),
            demoImageEndUrl = img1("Face_Pull"),
            shortVideoUrl = shortsUrl("face pull na polia"),
        ),

        // ==================== ABDÔMEN E CORE (4 PADRÕES FUNCIONAIS) ====================
        ExerciseDefinition(
            id = "cable_crunch",
            name = "Abdominal na Polia Alta (Cable Crunch)",
            muscleGroup = "Reto Abdominal (Flexão c/ Carga)",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Flexão de Tronco",
            requiredEquipmentIds = listOf("cable_crossover"),
            defaultSets = 4,
            defaultReps = "12–15",
            restSeconds = 60,
            rirTarget = 1,
            coachingCue = "Quadril fixo; enrole a coluna aproximando as costelas da pelve.",
            setupHeightTip = "Polia no topo com acessório de corda; ajoelhe sobre um colchonete a ~1 passo da torre.",
            positioningTip = "Segure a corda ao lado da cabeça/têmporas, mantenha o quadril imóvel sobre os joelhos e flexione apenas o tronco.",
            safetyCautions = "Não puxe com os braços nem sente nos calcanhares — o movimento é de 'enrolar' o abdômen expirando todo o ar.",
            demoImageStartUrl = img0("Cable_Crunch"),
            demoImageEndUrl = img1("Cable_Crunch"),
            shortVideoUrl = shortsUrl("abdominal na polia corda"),
            fallbackExerciseIds = listOf("hanging_leg_raise", "hollow_body_hold")
        ),
        ExerciseDefinition(
            id = "hanging_leg_raise",
            name = "Elevação de Pernas na Barra Fixa",
            muscleGroup = "Reto Abdominal Infra e Flexores",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Flexão de Tronco",
            requiredEquipmentIds = listOf("pullup_bar"),
            defaultSets = 3,
            defaultReps = "10–15",
            restSeconds = 60,
            rirTarget = 1,
            coachingCue = "Faça retroversão pélvica no topo evitando embalo do corpo.",
            setupHeightTip = "Use a barra fixa alta ou a estação de paralelas com apoio de antebraço.",
            positioningTip = "Ombros ativos (não fique totalmente pendurado solto), eleve os joelhos/pernas enrolando o quadril para cima.",
            safetyCautions = "Evite balançar o corpo para frente e para trás; controle a descida sem arquear a lombar.",
            demoImageStartUrl = img0("Hanging_Leg_Raise"),
            demoImageEndUrl = img1("Hanging_Leg_Raise"),
            shortVideoUrl = shortsUrl("elevacao de pernas barra fixa"),
            fallbackExerciseIds = listOf("hollow_body_hold")
        ),
        ExerciseDefinition(
            id = "ab_wheel_rollout",
            name = "Rodinha Abdominal (Ab Wheel)",
            muscleGroup = "Core Profundo (Anti-Extensão)",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Anti-Extensão",
            requiredEquipmentIds = listOf("ab_wheel"),
            defaultSets = 3,
            defaultReps = "8–12",
            restSeconds = 75,
            rirTarget = 2,
            coachingCue = "Contraia glúteos e abdômen para não hiperestender a lombar.",
            setupHeightTip = "Use colchonete dobrado sob os joelhos para conforto.",
            positioningTip = "Inicie com leve retroversão pélvica (encaixe do quadril), braços estendidos e deslize à frente mantendo o abdômen travado.",
            safetyCautions = "Vá apenas até o ponto onde sua lombar permanece 100% firme (se sentir a lombar afundar, diminua a amplitude).",
            demoImageStartUrl = img0("Ab_Roller"),
            demoImageEndUrl = img1("Ab_Roller"),
            shortVideoUrl = shortsUrl("rodinha abdominal ab wheel"),
            fallbackExerciseIds = listOf("hollow_body_hold")
        ),
        ExerciseDefinition(
            id = "pallof_press",
            name = "Pallof Press na Polia (Anti-Rotação)",
            muscleGroup = "Oblíquos e Transverso (Estabilidade no Vôlei)",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Anti-Rotação",
            requiredEquipmentIds = listOf("cable_crossover"),
            defaultSets = 3,
            defaultReps = "12/lado (pausa 2s)",
            restSeconds = 60,
            rirTarget = 2,
            coachingCue = "Estenda os braços à frente resistindo à rotação do cabo mantendo tronco imóvel.",
            setupHeightTip = "Regule a polia do Cross Over exatamente na altura do meio do seu peitoral.",
            positioningTip = "Fique de lado para a polia, dê um passo lateral para criar tensão, segure o puxador com as duas mãos no centro do peito e estenda à frente.",
            safetyCautions = "Não deixe o cabo girar seus ombros ou quadril; respire mantendo o abdômen firme.",
            demoImageStartUrl = img0("Pallof_Press"),
            demoImageEndUrl = img1("Pallof_Press"),
            shortVideoUrl = shortsUrl("pallof press polia"),
            fallbackExerciseIds = listOf("side_plank_reach")
        ),
        ExerciseDefinition(
            id = "cable_woodchopper_explosive",
            name = "Lenhador na Polia (Woodchopper)",
            muscleGroup = "Oblíquos e Rotação de Tronco",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Rotação",
            requiredEquipmentIds = listOf("cable_crossover"),
            defaultSets = 3,
            defaultReps = "10/lado",
            restSeconds = 60,
            rirTarget = 2,
            coachingCue = "Gire o tronco de forma potente e controle a volta com os oblíquos.",
            setupHeightTip = "Regule a polia no ponto mais alto (diagonal de cima para baixo) ou na altura do ombro.",
            positioningTip = "Pés afastados, braços semi-estendidos; gire o pé de trás acompanhando a rotação do tronco.",
            safetyCautions = "Evite puxar só com os braços e controle a fase de retorno para proteger a lombar.",
            demoImageStartUrl = img0("Pallof_Press"),
            demoImageEndUrl = img1("Pallof_Press"),
            shortVideoUrl = shortsUrl("abdominal lenhador na polia"),
            fallbackExerciseIds = listOf("side_plank_reach")
        ),
        ExerciseDefinition(
            id = "hollow_body_hold",
            name = "Prancha Canoinha (Hollow Body Hold)",
            muscleGroup = "Core Completo (Anti-Extensão)",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Anti-Extensão",
            requiredEquipmentIds = emptyList(),
            defaultSets = 3,
            defaultReps = "30–45 seg",
            restSeconds = 45,
            rirTarget = 1,
            coachingCue = "Lombar 100% colada no chão durante todo o tempo sob tensão.",
            setupHeightTip = "Execute em colchonete; se a lombar descolar, eleve um pouco mais as pernas.",
            positioningTip = "Ombros fora do chão, pernas estendidas e abdômen sugado para dentro.",
            safetyCautions = "Se a lombar arquear e sair do chão, pare ou dobre levemente os joelhos.",
            demoImageStartUrl = img0("Plank"),
            demoImageEndUrl = img1("Plank"),
            shortVideoUrl = shortsUrl("prancha canoinha hollow body"),
        ),
        ExerciseDefinition(
            id = "side_plank_reach",
            name = "Prancha Lateral Dinâmica",
            muscleGroup = "Oblíquos e Quadrado Lombar",
            category = WorkoutCategory.ABS_CORE,
            movementPattern = "Anti-Flexão Lateral",
            requiredEquipmentIds = emptyList(),
            defaultSets = 3,
            defaultReps = "30–40 seg/lado",
            restSeconds = 45,
            rirTarget = 1,
            coachingCue = "Alinhe ombro, quadril e tornozelo mantendo o quadril elevado.",
            setupHeightTip = "Use colchonete para apoiar o antebraço confortavelmente.",
            positioningTip = "Cotovelo exatamente abaixo do ombro, pés empilhados ou um à frente do outro.",
            safetyCautions = "Não deixe o ombro de apoio subir em direção à orelha nem o quadril cair para o chão.",
            demoImageStartUrl = img0("Side_Bridge"),
            demoImageEndUrl = img1("Side_Bridge"),
            shortVideoUrl = shortsUrl("prancha lateral abdominal"),
        )
    )

    private val exerciseById = exerciseBank.associateBy { it.id }

    fun getAdaptedWorkout(
        category: WorkoutCategory,
        availableEquipmentIds: Set<String>
    ): List<AdaptedExercise> {
        val baseIds = when (category) {
            WorkoutCategory.HYPERTROPHY -> listOf(
                "barbell_squat",
                "romanian_deadlift",
                "incline_db_press",
                "lat_pulldown_ex",
                "db_row",
                "lateral_raise_cable"
            )
            WorkoutCategory.VOLLEYBALL_JUMP -> listOf(
                "trap_bar_jump_complex",
                "depth_jump_box",
                "pogo_jumps",
                "cmj_approach"
            )
            WorkoutCategory.VOLLEYBALL_ATTACK -> listOf(
                "medball_rotational_throw",
                "medball_overhead_slam",
                "landmine_explosive_press",
                "band_spike_pull"
            )
            WorkoutCategory.ABS_CORE -> listOf(
                "cable_crunch",
                "ab_wheel_rollout",
                "pallof_press",
                "side_plank_reach"
            )
        }

        val usedIds = mutableSetOf<String>()
        return baseIds.mapNotNull { id ->
            val original = exerciseById[id] ?: return@mapNotNull null
            if (isSupported(original, availableEquipmentIds)) {
                usedIds.add(original.id)
                AdaptedExercise(exercise = original, isAdapted = false)
            } else {
                val missingNames = original.requiredEquipmentIds
                    .filter { it !in availableEquipmentIds }
                    .mapNotNull { equipmentById[it]?.name }
                    .joinToString(", ")

                val substitute = original.fallbackExerciseIds
                    .mapNotNull { exerciseById[it] }
                    .firstOrNull { isSupported(it, availableEquipmentIds) && it.id !in usedIds }
                    ?: exerciseBank.firstOrNull {
                        it.category == category && it.requiredEquipmentIds.isEmpty() && it.id !in usedIds
                    }
                    ?: original

                usedIds.add(substitute.id)
                AdaptedExercise(
                    exercise = substitute,
                    isAdapted = substitute.id != original.id,
                    originalExerciseName = original.name,
                    missingEquipmentNote = if (missingNames.isNotEmpty()) {
                        "Adaptado (sem $missingNames nesta academia)"
                    } else null
                )
            }
        }
    }

    private fun isSupported(exercise: ExerciseDefinition, available: Set<String>): Boolean {
        return exercise.requiredEquipmentIds.all { it in available }
    }
}
