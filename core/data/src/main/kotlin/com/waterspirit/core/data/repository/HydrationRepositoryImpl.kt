package com.waterspirit.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.waterspirit.core.data.local.DailyActivityGoalEntity
import com.waterspirit.core.data.local.HydrationDao
import com.waterspirit.core.data.local.HydrationDatabase
import com.waterspirit.core.data.local.IntakeLogEntity
import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import com.waterspirit.core.domain.repository.ActivityGoalUpdateResult
import com.waterspirit.core.domain.repository.HydrationRepository
import com.waterspirit.core.domain.usecase.ActivityGoalCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate

private val Context.hydrationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "water_spirit_settings"
)

class HydrationRepositoryImpl(
    private val context: Context,
    private val dao: HydrationDao,
    private val onDataChanged: (suspend () -> Unit)? = null
) : HydrationRepository {

    companion object {
        private val KEY_BASE_GOAL_ML = intPreferencesKey("base_goal_ml")
        private val KEY_STRICT_CAFFEINE_MODE = booleanPreferencesKey("strict_caffeine_mode")
        const val DEFAULT_BASE_GOAL_ML = 2_000

        @Volatile
        private var INSTANCE: HydrationRepositoryImpl? = null

        fun getInstance(
            context: Context,
            onDataChanged: (suspend () -> Unit)? = null
        ): HydrationRepositoryImpl {
            return INSTANCE ?: synchronized(this) {
                val appContext = context.applicationContext
                val db = HydrationDatabase.getInstance(appContext)
                INSTANCE ?: HydrationRepositoryImpl(
                    context = appContext,
                    dao = db.hydrationDao(),
                    onDataChanged = onDataChanged
                ).also { INSTANCE = it }
            }
        }
    }

    private fun currentEpochDay(): Long = LocalDate.now().toEpochDay()

    override fun observeTodaySummary(): Flow<DailyHydrationSummary> {
        val today = currentEpochDay()
        return combine(
            dao.observeLogsForDay(today),
            dao.observeActivityGoalForDay(today),
            context.hydrationDataStore.data
        ) { logs, activityGoal, prefs ->
            val baseGoal = prefs[KEY_BASE_GOAL_ML] ?: DEFAULT_BASE_GOAL_ML
            val strictCaffeine = prefs[KEY_STRICT_CAFFEINE_MODE] ?: false
            buildSummary(
                epochDay = today,
                logs = logs,
                activityGoal = activityGoal,
                baseGoalMl = baseGoal,
                strictCaffeineMode = strictCaffeine
            )
        }
    }

    override suspend fun getTodaySummarySnapshot(): DailyHydrationSummary {
        val today = currentEpochDay()
        val logs = dao.getLogsForDay(today)
        val activityGoal = dao.getActivityGoalForDay(today)
        val prefs = context.hydrationDataStore.data.first()
        val baseGoal = prefs[KEY_BASE_GOAL_ML] ?: DEFAULT_BASE_GOAL_ML
        val strictCaffeine = prefs[KEY_STRICT_CAFFEINE_MODE] ?: false
        return buildSummary(
            epochDay = today,
            logs = logs,
            activityGoal = activityGoal,
            baseGoalMl = baseGoal,
            strictCaffeineMode = strictCaffeine
        )
    }

    override suspend fun recordDrink(
        preset: DrinkPreset,
        customVolumeMl: Int?
    ): DailyHydrationSummary {
        val today = currentEpochDay()
        val prefs = context.hydrationDataStore.data.first()
        val strictCaffeine = prefs[KEY_STRICT_CAFFEINE_MODE] ?: false
        val volumeMl = (customVolumeMl ?: preset.defaultVolumeMl).coerceAtLeast(10)
        val effectiveMl = preset.calculateEffectiveMl(
            volumeMl = volumeMl,
            strictCaffeineMode = strictCaffeine
        )
        val usedFactor = if (strictCaffeine) preset.strictCaffeineFactor else preset.hydrationFactor

        dao.insertLog(
            IntakeLogEntity(
                epochDay = today,
                timestampMillis = System.currentTimeMillis(),
                presetId = preset.id,
                drinkNameKo = preset.nameKo,
                grossVolumeMl = volumeMl,
                effectiveVolumeMl = effectiveMl,
                hydrationFactor = usedFactor
            )
        )
        onDataChanged?.invoke()
        return getTodaySummarySnapshot()
    }

    override suspend fun undoLastDrink(): Boolean {
        val deletedRows = dao.deleteLatestLogForDay(currentEpochDay())
        if (deletedRows > 0) {
            onDataChanged?.invoke()
            return true
        }
        return false
    }

    override suspend fun updateBaseGoalMl(baseGoalMl: Int) {
        val clamped = baseGoalMl.coerceIn(1_000, 4_000)
        context.hydrationDataStore.edit { prefs ->
            prefs[KEY_BASE_GOAL_ML] = clamped
        }
        onDataChanged?.invoke()
    }

    override suspend fun setStrictCaffeineMode(enabled: Boolean) {
        context.hydrationDataStore.edit { prefs ->
            prefs[KEY_STRICT_CAFFEINE_MODE] = enabled
        }
        onDataChanged?.invoke()
    }

    override suspend fun updateActivityMetrics(
        steps: Int,
        activeCaloriesKcal: Int,
        bonusGoalMl: Int
    ): ActivityGoalUpdateResult {
        val today = currentEpochDay()
        val existing = dao.getActivityGoalForDay(today)
        val prevBonus = existing?.bonusGoalMl ?: 0
        val prevNotified = existing?.notifiedBonusMl ?: 0

        // 하루 중 달성한 최대 활동 보너스는 줄어들지 않도록 유지
        val effectiveBonus = maxOf(prevBonus, bonusGoalMl)
        val shouldNotify = effectiveBonus > prevNotified && effectiveBonus > 0
        val calc = ActivityGoalCalculator.calculateBonus(steps, activeCaloriesKcal)

        dao.upsertActivityGoal(
            DailyActivityGoalEntity(
                epochDay = today,
                steps = maxOf(existing?.steps ?: 0, steps),
                activeCaloriesKcal = maxOf(existing?.activeCaloriesKcal ?: 0, activeCaloriesKcal),
                bonusGoalMl = effectiveBonus,
                notifiedBonusMl = if (shouldNotify) effectiveBonus else prevNotified
            )
        )

        if (effectiveBonus != prevBonus || steps != (existing?.steps ?: 0)) {
            onDataChanged?.invoke()
        }

        return ActivityGoalUpdateResult(
            previousBonusMl = prevBonus,
            newBonusMl = effectiveBonus,
            shouldNotifyUser = shouldNotify,
            notificationMessageKo = if (shouldNotify) calc.notificationMessageKo else null
        )
    }

    private fun buildSummary(
        epochDay: Long,
        logs: List<IntakeLogEntity>,
        activityGoal: DailyActivityGoalEntity?,
        baseGoalMl: Int,
        strictCaffeineMode: Boolean
    ): DailyHydrationSummary {
        val grossTotal = logs.sumOf { it.grossVolumeMl }
        val effectiveTotal = logs.sumOf { it.effectiveVolumeMl }
        return DailyHydrationSummary(
            epochDay = epochDay,
            grossIntakeMl = grossTotal,
            effectiveIntakeMl = effectiveTotal,
            baseGoalMl = baseGoalMl,
            activityBonusMl = activityGoal?.bonusGoalMl ?: 0,
            todaySteps = activityGoal?.steps ?: 0,
            todayActiveCaloriesKcal = activityGoal?.activeCaloriesKcal ?: 0,
            strictCaffeineMode = strictCaffeineMode,
            recentLogs = logs.map { it.toDomain() }
        )
    }
}

