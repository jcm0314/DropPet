package com.waterspirit.core.domain.repository

import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import kotlinx.coroutines.flow.Flow

interface HydrationRepository {
    fun observeTodaySummary(): Flow<DailyHydrationSummary>
    suspend fun getTodaySummarySnapshot(): DailyHydrationSummary
    suspend fun recordDrink(preset: DrinkPreset, customVolumeMl: Int? = null): DailyHydrationSummary
    suspend fun undoLastDrink(): Boolean
    suspend fun updateBaseGoalMl(baseGoalMl: Int)
    suspend fun setStrictCaffeineMode(enabled: Boolean)
    suspend fun updateActivityMetrics(
        steps: Int,
        activeCaloriesKcal: Int,
        bonusGoalMl: Int
    ): ActivityGoalUpdateResult
}

data class ActivityGoalUpdateResult(
    val previousBonusMl: Int,
    val newBonusMl: Int,
    val shouldNotifyUser: Boolean,
    val notificationMessageKo: String?
)

