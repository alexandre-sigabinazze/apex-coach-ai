package com.apexcoach.ai.data.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.apexcoach.ai.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed class UpdateUiState {
    data object Idle : UpdateUiState()
    data object Checking : UpdateUiState()
    data class UpToDate(val currentVersion: String) : UpdateUiState()
    data class Available(
        val latestVersion: String,
        val releaseNotes: String,
        val apkDownloadUrl: String
    ) : UpdateUiState()
    data class Downloading(val progressPercent: Int) : UpdateUiState()
    data class ReadyToInstall(val latestVersion: String) : UpdateUiState()
    data class Error(val message: String) : UpdateUiState()
}

/**
 * Gerenciador de auto-atualização do ApexCoach AI via GitHub Releases
 * do repositório pessoal alexandre-sigabinazze/apex-coach-ai.
 */
class AppUpdateManager(private val context: Context) {

    companion object {
        const val GITHUB_OWNER = "alexandre-sigabinazze"
        const val GITHUB_REPO = "apex-coach-ai"
        const val LATEST_RELEASE_API = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun checkLatestRelease(): UpdateUiState = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "ApexCoachAI/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateUiState.Error("Erro HTTP ${response.code} ao verificar atualizações.")
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "").removePrefix("v").trim()
                val notes = json.optString("body", "Nova versão disponível com melhorias.")
                val assets = json.optJSONArray("assets")

                var apkUrl = ""
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }

                if (tag.isBlank() || apkUrl.isBlank()) {
                    return@withContext UpdateUiState.UpToDate(BuildConfig.VERSION_NAME)
                }

                if (isNewerVersion(tag, BuildConfig.VERSION_NAME)) {
                    UpdateUiState.Available(
                        latestVersion = tag,
                        releaseNotes = notes.take(260),
                        apkDownloadUrl = apkUrl
                    )
                } else {
                    UpdateUiState.UpToDate(BuildConfig.VERSION_NAME)
                }
            }
        }.getOrElse {
            UpdateUiState.Error("Sem conexão ou erro ao buscar atualização: ${it.message}")
        }
    }

    suspend fun downloadAndLaunchInstaller(
        apkUrl: String,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(apkUrl)
                .header("User-Agent", "ApexCoachAI/${BuildConfig.VERSION_NAME}")
                .build()

            val updateDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updateDir, "ApexCoachAI-latest.apk")

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Falha ao baixar APK (HTTP ${response.code})")
                val body = response.body ?: error("Resposta vazia ao baixar APK")
                val totalBytes = body.contentLength()
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(apkFile).use { output ->
                        val buffer = ByteArray(8192)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                onProgress(((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(installIntent)
            }
        }
    }

    private fun isNewerVersion(remote: String, local: String): Boolean {
        val rParts = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val lParts = local.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, lParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val l = lParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
