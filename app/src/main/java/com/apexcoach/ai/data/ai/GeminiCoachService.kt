package com.apexcoach.ai.data.ai

import android.graphics.Bitmap
import android.util.Base64
import com.apexcoach.ai.data.model.AnalyzedMealResult
import com.apexcoach.ai.data.model.BodyMeasurementEntity
import com.apexcoach.ai.data.model.CoachAdvice
import com.apexcoach.ai.data.model.HealthSnapshot
import com.apexcoach.ai.data.model.MealEntryEntity
import com.apexcoach.ai.data.model.MovementAnalysisEntity
import com.apexcoach.ai.data.model.SatietyLevel
import com.apexcoach.ai.data.model.UserProfileEntity
import com.apexcoach.ai.data.model.WorkoutLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * Serviço multimodal de IA usando a Gemini API (gemini-2.5-flash).
 * Cobre:
 * 1) Foto da refeição -> identificação automática de alimentos, calorias e macros.
 * 2) Frames do vídeo de treino + telemetria de postura -> feedback biomecânico de execução.
 * 3) Coach IA holístico -> cruza dieta, hipertrofia, vôlei, bioimpedância/adipômetro/fita,
 *    foto diária e dados do Health Connect (Samsung Health, Fitbit, Xiaomi).
 */
class GeminiCoachService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val modelName = "gemini-2.5-flash"

    suspend fun analyzeMealPhoto(
        apiKey: String,
        bitmap: Bitmap,
        mealType: String
    ): AnalyzedMealResult = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext AnalyzedMealResult(
                description = "$mealType estimado (configure sua Gemini API Key para visão real)",
                calories = 540,
                proteinG = 38,
                carbsG = 56,
                fatG = 16,
                confidenceNote = "Modo demonstração — adicione a Gemini API Key em Configurações"
            )
        }

        val prompt = """
            Você é um nutricionista esportivo. Analise esta foto de refeição ($mealType) e estime os alimentos e macronutrientes totais.
            Responda APENAS com um JSON válido no formato:
            {
              "description": "lista resumida dos alimentos e porções estimadas em português",
              "calories": 550,
              "proteinG": 40,
              "carbsG": 55,
              "fatG": 15,
              "confidenceNote": "breve observação sobre a estimativa"
            }
        """.trimIndent()

        val raw = callGeminiMultimodal(apiKey, prompt, listOf(bitmap))
        parseJsonObject(raw)?.let { obj ->
            AnalyzedMealResult(
                description = obj.optString("description", "Refeição analisada por IA"),
                calories = obj.optInt("calories", 500),
                proteinG = obj.optInt("proteinG", 32),
                carbsG = obj.optInt("carbsG", 52),
                fatG = obj.optInt("fatG", 15),
                confidenceNote = obj.optString("confidenceNote", "Estimado por Gemini Vision")
            )
        } ?: AnalyzedMealResult(
            description = "Refeição fotografada ($mealType)",
            calories = 500,
            proteinG = 35,
            carbsG = 50,
            fatG = 15,
            confidenceNote = "Não foi possível ler JSON completo; revise os valores."
        )
    }

    suspend fun analyzeExerciseMovement(
        apiKey: String,
        exerciseName: String,
        frames: List<Bitmap>,
        poseSummary: PoseTelemetrySummary,
        videoPath: String?
    ): MovementAnalysisEntity = withContext(Dispatchers.IO) {
        val today = LocalDate.now().toString()
        if (apiKey.isBlank()) {
            return@withContext MovementAnalysisEntity(
                dateIso = today,
                exerciseName = exerciseName,
                score = poseSummary.estimatedScore,
                isFormCorrect = poseSummary.estimatedScore >= 75,
                summary = "Análise biomecânica local concluída (${poseSummary.framesAnalyzed} quadros). Configure sua Gemini API Key para feedback detalhado por visão computacional.",
                positivesCsv = poseSummary.positives.joinToString("|"),
                correctionsCsv = poseSummary.corrections.joinToString("|"),
                videoPath = videoPath
            )
        }

        val prompt = """
            Você é um treinador de força e biomecânica especialista em hipertrofia e vôlei.
            Analise estes quadros sequenciais da execução de "$exerciseName".
            Dados biomecânicos locais detectados:
            - Quadros analisados: ${poseSummary.framesAnalyzed}
            - Pontos positivos iniciais: ${poseSummary.positives.joinToString("; ")}
            - Alertas iniciais: ${poseSummary.corrections.joinToString("; ")}

            Avalie postura, amplitude de movimento, alinhamento articular (joelhos, quadril, coluna, ombros) e controle excêntrico.
            Responda APENAS com JSON válido:
            {
              "score": 84,
              "isFormCorrect": true,
              "summary": "resumo direto em 2 frases em português",
              "positives": ["acerto 1", "acerto 2"],
              "corrections": ["ajuste prático 1", "ajuste prático 2"]
            }
        """.trimIndent()

        val raw = callGeminiMultimodal(apiKey, prompt, frames.take(4))
        val parsed = parseJsonObject(raw)
        if (parsed != null) {
            val positives = parsed.optJSONArray("positives")?.toStringList().orEmpty()
            val corrections = parsed.optJSONArray("corrections")?.toStringList().orEmpty()
            MovementAnalysisEntity(
                dateIso = today,
                exerciseName = exerciseName,
                score = parsed.optInt("score", poseSummary.estimatedScore).coerceIn(0, 100),
                isFormCorrect = parsed.optBoolean("isFormCorrect", true),
                summary = parsed.optString("summary", "Execução analisada pela IA."),
                positivesCsv = positives.joinToString("|"),
                correctionsCsv = corrections.joinToString("|"),
                videoPath = videoPath
            )
        } else {
            MovementAnalysisEntity(
                dateIso = today,
                exerciseName = exerciseName,
                score = poseSummary.estimatedScore,
                isFormCorrect = poseSummary.estimatedScore >= 75,
                summary = "Execução analisada com base na telemetria local de postura.",
                positivesCsv = poseSummary.positives.joinToString("|"),
                correctionsCsv = poseSummary.corrections.joinToString("|"),
                videoPath = videoPath
            )
        }
    }

    suspend fun generateHolisticCoachAdvice(
        apiKey: String,
        profile: UserProfileEntity,
        todayMeals: List<MealEntryEntity>,
        recentWorkouts: List<WorkoutLogEntity>,
        latestMeasurements: List<BodyMeasurementEntity>,
        health: HealthSnapshot,
        dailyPhotoBitmap: Bitmap?,
        todaySatiety: SatietyLevel? = null
    ): CoachAdvice = withContext(Dispatchers.IO) {
        val nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val kcalToday = todayMeals.sumOf { it.calories }
        val proteinToday = todayMeals.sumOf { it.proteinG }
        val latest = latestMeasurements.firstOrNull()

        if (apiKey.isBlank()) {
            val sleepNote = if (health.sleepHoursLastNight in 0.1..6.4) {
                "Sono abaixo de 6h30 (${health.sleepHoursLastNight}h): reduza 1 série nos compostos e priorize recuperação."
            } else {
                "Prontidão boa para combinar hipertrofia com pliometria de vôlei. Mantenha aquecimento de manguito e tornozelos."
            }
            val kcalDiff = profile.calorieTarget - kcalToday
            val satietyText = todaySatiety?.coachGuidance ?: ""
            return@withContext CoachAdvice(
                headline = "Plano do dia calibrado para ${profile.goal.label}",
                readinessScore = if (health.sleepHoursLastNight in 0.1..6.0) 68 else 86,
                nutritionAdjustment = (if (kcalDiff > 0) {
                    "Faltam ~$kcalDiff kcal e ${(profile.proteinTargetG - proteinToday).coerceAtLeast(0)}g de proteína hoje (treino às ${profile.gymWorkoutTime}). "
                } else {
                    "Meta calórica atingida ($kcalToday kcal). "
                }) + satietyText,
                hypertrophyAdjustment = "Mantenha RIR 1–2 nos exercícios principais (${profile.split.label}) e busque +2 kg onde completou 12 reps com folga.",
                volleyballAndRecoveryNote = sleepNote,
                bodyCompositionTrend = latest?.let {
                    "Peso: ${it.weightKg ?: "-"} kg | Bioimpedância: ${it.bioBodyFatPercent ?: "-"}% | Adipômetro: ${it.caliperBodyFatPercent ?: "-"}% | Cintura: ${it.waistCm ?: "-"} cm."
                } ?: "Registre bioimpedância, adipômetro, fita métrica e sua foto diária para o Coach acompanhar sua tendência.",
                generatedAt = nowTime
            )
        }

        val prompt = """
            Você é o Coach IA pessoal de um atleta de hipertrofia + vôlei.
            Analise TODOS os indicadores abaixo (e a foto diária, se anexada) e gere ajustes objetivos para hoje:

            - Perfil: ${profile.name}, ${profile.age} anos, ${profile.heightCm} cm, ${profile.weightKg} kg, objetivo: ${profile.goal.label}, divisão: ${profile.split.label}
            - Horários de treino: Academia ${profile.gymWorkoutTime} | Vôlei ${profile.volleyballTime.ifBlank { "não informado" }}
            - Saciedade relatada hoje: ${todaySatiety?.label ?: "não registrada"} | Não come: ${profile.dislikedIngredientsCsv.ifBlank { "sem restrições" }} | Suplementos: ${profile.selectedSupplementsCsv}
            - Meta diária: ${profile.calorieTarget} kcal (P: ${profile.proteinTargetG}g, C: ${profile.carbsTargetG}g, G: ${profile.fatTargetG}g)
            - Ingerido hoje: $kcalToday kcal (P: ${proteinToday}g, C: ${todayMeals.sumOf { it.carbsG }}g, G: ${todayMeals.sumOf { it.fatG }}g)
            - Health Connect (Samsung/Fitbit/Xiaomi): ${health.stepsToday} passos, ${health.activeCaloriesToday} kcal ativas, FC média ${health.avgHeartRateBpm} bpm, sono ${health.sleepHoursLastNight}h, vôlei na semana: ${health.volleyballSessionsThisWeek}
            - Últimas medições (Bioimpedância / Adipômetro / Fita): peso=${latest?.weightKg}, bioBF=${latest?.bioBodyFatPercent}%, massaMuscular=${latest?.skeletalMuscleKg}kg, adipometroBF=${latest?.caliperBodyFatPercent}%, cintura=${latest?.waistCm}cm, braco=${latest?.armCm}cm, coxa=${latest?.thighCm}cm
            - Séries registradas recentemente: ${recentWorkouts.take(8).joinToString { "${it.exerciseName} ${it.weightKg}kg x${it.reps} (RIR ${it.rir})" }}

            Responda APENAS com JSON válido:
            {
              "headline": "título motivador e técnico em 1 frase",
              "readinessScore": 85,
              "nutritionAdjustment": "ajuste direto de alimentação para hoje",
              "hypertrophyAdjustment": "ajuste de carga/volume na academia",
              "volleyballAndRecoveryNote": "orientação sobre impulsão/ataque no vôlei e recuperação",
              "bodyCompositionTrend": "leitura integrada da bioimpedância, adipômetro, fita e foto diária"
            }
        """.trimIndent()

        val images = if (dailyPhotoBitmap != null) listOf(dailyPhotoBitmap) else emptyList()
        val raw = callGeminiMultimodal(apiKey, prompt, images)
        val parsed = parseJsonObject(raw)

        CoachAdvice(
            headline = parsed?.optString("headline") ?: "Acompanhamento atualizado pelo Coach IA",
            readinessScore = parsed?.optInt("readinessScore", 82)?.coerceIn(0, 100) ?: 82,
            nutritionAdjustment = parsed?.optString("nutritionAdjustment")
                ?: "Mantenha a meta de ${profile.proteinTargetG}g de proteína e ajuste carboidratos conforme o gasto do vôlei.",
            hypertrophyAdjustment = parsed?.optString("hypertrophyAdjustment")
                ?: "Foque na progressão controlada com RIR 1–2 nos exercícios principais.",
            volleyballAndRecoveryNote = parsed?.optString("volleyballAndRecoveryNote")
                ?: "Priorize saltos de alta qualidade quando descansado e faça pré-hab de ombro.",
            bodyCompositionTrend = parsed?.optString("bodyCompositionTrend")
                ?: "Continue registrando bioimpedância, adipômetro, fita métrica e foto diária.",
            generatedAt = nowTime
        )
    }

    private fun callGeminiMultimodal(apiKey: String, prompt: String, bitmaps: List<Bitmap>): String {
        val parts = JSONArray().apply {
            put(JSONObject().put("text", prompt))
            bitmaps.forEach { bmp ->
                put(
                    JSONObject().put(
                        "inline_data",
                        JSONObject()
                            .put("mime_type", "image/jpeg")
                            .put("data", bitmapToBase64(bmp))
                    )
                )
            }
        }

        val bodyJson = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", parts)
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.3)
                    .put("responseMimeType", "application/json")
            )

        val isVertexExpress = apiKey.startsWith("AQ.")
        val url = if (isVertexExpress) {
            "https://aiplatform.googleapis.com/v1/publishers/google/models/$modelName:generateContent"
        } else {
            "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
        }
        val requestBuilder = Request.Builder()
            .url(url)
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
        if (isVertexExpress) {
            requestBuilder.addHeader("x-goog-api-key", apiKey)
        }
        val request = requestBuilder.build()

        return runCatching {
            client.newCall(request).execute().use { response ->
                val respStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@use ""
                val root = JSONObject(respStr)
                root.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                    .orEmpty()
            }
        }.getOrDefault("")
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val scaled = if (bitmap.width > 960) {
            val ratio = 960f / bitmap.width
            Bitmap.createScaledBitmap(bitmap, 960, (bitmap.height * ratio).toInt(), true)
        } else {
            bitmap
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    private fun parseJsonObject(raw: String): JSONObject? {
        if (raw.isBlank()) return null
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start == -1 || end <= start) return null
        return runCatching { JSONObject(cleaned.substring(start, end + 1)) }.getOrNull()
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }
}
