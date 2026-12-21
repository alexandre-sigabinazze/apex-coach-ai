package com.apexcoach.ai.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.apexcoach.ai.data.model.BodyMeasurementEntity
import com.apexcoach.ai.data.model.DailySatietyLogEntity
import com.apexcoach.ai.data.model.ExerciseFeedbackEntity
import com.apexcoach.ai.data.model.ExecutionFeedbackLevel
import com.apexcoach.ai.data.model.ExperienceLevel
import com.apexcoach.ai.data.model.GymEntity
import com.apexcoach.ai.data.model.MealEntryEntity
import com.apexcoach.ai.data.model.MovementAnalysisEntity
import com.apexcoach.ai.data.model.PlannedWorkoutDayEntity
import com.apexcoach.ai.data.model.RpgClass
import com.apexcoach.ai.data.model.RpgXpEventEntity
import com.apexcoach.ai.data.model.SatietyLevel
import com.apexcoach.ai.data.model.SportType
import com.apexcoach.ai.data.model.TrainingGoal
import com.apexcoach.ai.data.model.UserGender
import com.apexcoach.ai.data.model.UserProfileEntity
import com.apexcoach.ai.data.model.VolleyballTestEntity
import com.apexcoach.ai.data.model.WeeklyScheduleEntryEntity
import com.apexcoach.ai.data.model.WorkoutCategory
import com.apexcoach.ai.data.model.WorkoutLogEntity
import com.apexcoach.ai.data.model.WorkoutSplit
import kotlinx.coroutines.flow.Flow

class ApexTypeConverters {
    @TypeConverter fun fromGoal(goal: TrainingGoal): String = goal.name
    @TypeConverter fun toGoal(value: String): TrainingGoal = TrainingGoal.valueOf(value)
    @TypeConverter fun fromSplit(split: WorkoutSplit): String = split.name
    @TypeConverter fun toSplit(value: String): WorkoutSplit = WorkoutSplit.valueOf(value)
    @TypeConverter fun fromWorkoutCategory(cat: WorkoutCategory): String = cat.name
    @TypeConverter fun toWorkoutCategory(value: String): WorkoutCategory = WorkoutCategory.valueOf(value)
    @TypeConverter fun fromGender(g: UserGender): String = g.name
    @TypeConverter fun toGender(value: String): UserGender = UserGender.valueOf(value)
    @TypeConverter fun fromRpgClass(c: RpgClass): String = c.name
    @TypeConverter fun toRpgClass(value: String): RpgClass = RpgClass.valueOf(value)
    @TypeConverter fun fromSatiety(s: SatietyLevel): String = s.name
    @TypeConverter fun toSatiety(value: String): SatietyLevel = SatietyLevel.valueOf(value)
    @TypeConverter fun fromSport(s: SportType): String = s.name
    @TypeConverter fun toSport(value: String): SportType = SportType.valueOf(value)
    @TypeConverter fun fromExp(e: ExperienceLevel): String = e.name
    @TypeConverter fun toExp(value: String): ExperienceLevel = ExperienceLevel.valueOf(value)
    @TypeConverter fun fromExecFeedback(f: ExecutionFeedbackLevel): String = f.name
    @TypeConverter fun toExecFeedback(value: String): ExecutionFeedbackLevel = ExecutionFeedbackLevel.valueOf(value)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_entries WHERE dateIso = :dateIso ORDER BY timestampMs DESC")
    fun observeMealsForDate(dateIso: String): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries ORDER BY timestampMs DESC LIMIT 30")
    fun observeRecentMeals(): Flow<List<MealEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: MealEntryEntity): Long

    @Delete
    suspend fun delete(meal: MealEntryEntity)

    @Query("DELETE FROM meal_entries")
    suspend fun deleteAll()
}

@Dao
interface GymDao {
    @Query("SELECT * FROM gyms ORDER BY id ASC")
    fun observeGyms(): Flow<List<GymEntity>>

    @Query("SELECT COUNT(*) FROM gyms")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(gym: GymEntity): Long

    @Delete
    suspend fun delete(gym: GymEntity)
}

@Dao
interface WorkoutLogDao {
    @Query("SELECT * FROM workout_logs ORDER BY timestampMs DESC LIMIT 100")
    fun observeRecentLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WorkoutLogEntity): Long

    @Query("DELETE FROM workout_logs")
    suspend fun deleteAll()
}

@Dao
interface BodyMeasurementDao {
    @Query("SELECT * FROM body_measurements ORDER BY timestampMs DESC LIMIT 30")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements")
    suspend fun deleteAll()
}

@Dao
interface MovementAnalysisDao {
    @Query("SELECT * FROM movement_analyses ORDER BY timestampMs DESC LIMIT 20")
    fun observeAnalyses(): Flow<List<MovementAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(analysis: MovementAnalysisEntity): Long

    @Query("DELETE FROM movement_analyses")
    suspend fun deleteAll()
}

@Dao
interface VolleyballTestDao {
    @Query("SELECT * FROM volleyball_tests ORDER BY timestampMs DESC LIMIT 20")
    fun observeTests(): Flow<List<VolleyballTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(test: VolleyballTestEntity): Long

    @Query("DELETE FROM volleyball_tests")
    suspend fun deleteAll()
}

@Dao
interface RpgXpEventDao {
    @Query("SELECT * FROM rpg_xp_events ORDER BY timestampMs DESC LIMIT 30")
    fun observeEvents(): Flow<List<RpgXpEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: RpgXpEventEntity): Long

    @Query("DELETE FROM rpg_xp_events")
    suspend fun deleteAll()
}

@Dao
interface DailySatietyDao {
    @Query("SELECT * FROM daily_satiety_logs WHERE dateIso = :dateIso LIMIT 1")
    fun observeForDate(dateIso: String): Flow<DailySatietyLogEntity?>

    @Query("SELECT * FROM daily_satiety_logs ORDER BY timestampMs DESC LIMIT 14")
    fun observeRecent(): Flow<List<DailySatietyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailySatietyLogEntity)

    @Query("DELETE FROM daily_satiety_logs")
    suspend fun deleteAll()
}

@Dao
interface WeeklyScheduleDao {
    @Query("SELECT * FROM weekly_schedule_entries ORDER BY dayOfWeek ASC, timeText ASC")
    fun observeAll(): Flow<List<WeeklyScheduleEntryEntity>>

    @Query("SELECT COUNT(*) FROM weekly_schedule_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WeeklyScheduleEntryEntity): Long

    @Delete
    suspend fun delete(entry: WeeklyScheduleEntryEntity)
}

@Dao
interface PlannedWorkoutDao {
    @Query("SELECT * FROM planned_workout_days ORDER BY dayOfWeek ASC")
    fun observeAll(): Flow<List<PlannedWorkoutDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(days: List<PlannedWorkoutDayEntity>)

    @Query("DELETE FROM planned_workout_days")
    suspend fun deleteAll()
}

@Dao
interface ExerciseFeedbackDao {
    @Query("SELECT * FROM exercise_feedbacks ORDER BY timestampMs DESC LIMIT 100")
    fun observeAll(): Flow<List<ExerciseFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feedback: ExerciseFeedbackEntity): Long

    @Query("DELETE FROM exercise_feedbacks")
    suspend fun deleteAll()
}

@Database(
    entities = [
        UserProfileEntity::class,
        MealEntryEntity::class,
        GymEntity::class,
        WorkoutLogEntity::class,
        BodyMeasurementEntity::class,
        MovementAnalysisEntity::class,
        VolleyballTestEntity::class,
        RpgXpEventEntity::class,
        DailySatietyLogEntity::class,
        WeeklyScheduleEntryEntity::class,
        PlannedWorkoutDayEntity::class,
        ExerciseFeedbackEntity::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(ApexTypeConverters::class)
abstract class ApexCoachDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun mealDao(): MealDao
    abstract fun gymDao(): GymDao
    abstract fun workoutLogDao(): WorkoutLogDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao
    abstract fun movementAnalysisDao(): MovementAnalysisDao
    abstract fun volleyballTestDao(): VolleyballTestDao
    abstract fun rpgXpEventDao(): RpgXpEventDao
    abstract fun dailySatietyDao(): DailySatietyDao
    abstract fun weeklyScheduleDao(): WeeklyScheduleDao
    abstract fun plannedWorkoutDao(): PlannedWorkoutDao
    abstract fun exerciseFeedbackDao(): ExerciseFeedbackDao

    companion object {
        @Volatile private var INSTANCE: ApexCoachDatabase? = null

        fun getInstance(context: Context): ApexCoachDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ApexCoachDatabase::class.java,
                    "apex_coach_ai.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
