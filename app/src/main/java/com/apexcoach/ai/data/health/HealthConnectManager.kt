package com.apexcoach.ai.data.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.BodyFatRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.apexcoach.ai.data.model.HealthSnapshot
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Gerencia a sincronização unificada com Samsung Health, Google Health (Health Connect),
 * Fitbit e Xiaomi (Mi Fitness) através da API oficial Android Health Connect.
 */
class HealthConnectManager(private val context: Context) {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getReadPermission(BodyFatRecord::class)
    )

    fun sdkStatus(): Int = HealthConnectClient.getSdkStatus(context)

    fun isAvailable(): Boolean = sdkStatus() == HealthConnectClient.SDK_AVAILABLE

    fun needsInstallOrUpdate(): Boolean = sdkStatus() == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED

    fun openHealthConnectSettingsOrStore() {
        val openedSettings = runCatching {
            val intent = Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess

        if (!openedSettings) {
            runCatching {
                val playIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=com.google.android.apps.healthdata")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(playIntent)
            }
        }
    }

    private fun clientOrNull(): HealthConnectClient? {
        return if (isAvailable()) HealthConnectClient.getOrCreate(context) else null
    }

    suspend fun getGrantedPermissions(): Set<String> {
        val client = clientOrNull() ?: return emptySet()
        return runCatching { client.permissionController.getGrantedPermissions() }.getOrDefault(emptySet())
    }

    suspend fun hasAnyPermission(): Boolean {
        val granted = getGrantedPermissions()
        return granted.any { it in requiredPermissions }
    }

    suspend fun readTodaySnapshot(): HealthSnapshot {
        val status = sdkStatus()
        if (status == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
            return HealthSnapshot(
                isConnected = false,
                lastSyncedLabel = "Instale ou atualize o Health Connect na Play Store"
            )
        }
        val client = clientOrNull() ?: return HealthSnapshot(
            isConnected = false,
            lastSyncedLabel = "Health Connect indisponível neste aparelho"
        )

        val granted = getGrantedPermissions()
        if (granted.none { it in requiredPermissions }) {
            return HealthSnapshot(
                isConnected = false,
                lastSyncedLabel = "Toque para autorizar no Health Connect"
            )
        }

        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val startOfDay = LocalDate.now().atStartOfDay(zone).toInstant()
        val last24h = now.minus(Duration.ofHours(24))
        val last7Days = now.minus(Duration.ofDays(7))

        val steps = if (HealthPermission.getReadPermission(StepsRecord::class) in granted) {
            runCatching {
                client.readRecords(
                    ReadRecordsRequest(StepsRecord::class, TimeRangeFilter.between(startOfDay, now))
                ).records.sumOf { it.count }
            }.getOrDefault(0L)
        } else 0L

        val activeKcal = if (HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class) in granted) {
            runCatching {
                client.readRecords(
                    ReadRecordsRequest(ActiveCaloriesBurnedRecord::class, TimeRangeFilter.between(startOfDay, now))
                ).records.sumOf { it.energy.inKilocalories }.roundToInt()
            }.getOrDefault(0)
        } else 0

        val avgHr = if (HealthPermission.getReadPermission(HeartRateRecord::class) in granted) {
            runCatching {
                val samples = client.readRecords(
                    ReadRecordsRequest(HeartRateRecord::class, TimeRangeFilter.between(startOfDay, now))
                ).records.flatMap { it.samples }
                if (samples.isEmpty()) 0 else samples.map { it.beatsPerMinute }.average().roundToInt()
            }.getOrDefault(0)
        } else 0

        val sleepHours = if (HealthPermission.getReadPermission(SleepSessionRecord::class) in granted) {
            runCatching {
                val sessions = client.readRecords(
                    ReadRecordsRequest(SleepSessionRecord::class, TimeRangeFilter.between(last24h, now))
                ).records
                val totalMinutes = sessions.sumOf { Duration.between(it.startTime, it.endTime).toMinutes() }
                (totalMinutes / 6.0).roundToInt() / 10.0
            }.getOrDefault(0.0)
        } else 0.0

        val volleyballSessions = if (HealthPermission.getReadPermission(ExerciseSessionRecord::class) in granted) {
            runCatching {
                val exercises = client.readRecords(
                    ReadRecordsRequest(ExerciseSessionRecord::class, TimeRangeFilter.between(last7Days, now))
                ).records
                exercises.count {
                    it.exerciseType == ExerciseSessionRecord.EXERCISE_TYPE_VOLLEYBALL ||
                        (it.title?.contains("vôlei", ignoreCase = true) == true) ||
                        (it.title?.contains("volei", ignoreCase = true) == true)
                }
            }.getOrDefault(0)
        } else 0

        val timeLabel = DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(now)
        return HealthSnapshot(
            isConnected = true,
            stepsToday = steps,
            activeCaloriesToday = activeKcal,
            avgHeartRateBpm = avgHr,
            sleepHoursLastNight = sleepHours,
            volleyballSessionsThisWeek = volleyballSessions,
            lastSyncedLabel = "Sincronizado às $timeLabel (${granted.size} permissões)"
        )
    }
}
