package com.waterspirit.core.domain.usecase

import com.waterspirit.core.domain.repository.ActivityGoalUpdateResult
import com.waterspirit.core.domain.repository.HydrationRepository

class UpdateDynamicGoalFromActivityUseCase(
    private val repository: HydrationRepository
) {
    suspend operator fun invoke(
        steps: Int,
        activeCaloriesKcal: Int
    ): ActivityGoalUpdateResult {
        val calculation = ActivityGoalCalculator.calculateBonus(
            steps = steps,
            activeCaloriesKcal = activeCaloriesKcal
        )
        return repository.updateActivityMetrics(
            steps = steps,
            activeCaloriesKcal = activeCaloriesKcal,
            bonusGoalMl = calculation.bonusGoalMl
        )
    }
}

