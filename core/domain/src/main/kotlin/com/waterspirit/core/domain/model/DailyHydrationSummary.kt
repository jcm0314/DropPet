package com.waterspirit.core.domain.model

data class IntakeLogItem(
    val id: Long,
    val epochDay: Long,
    val timestampMillis: Long,
    val presetId: String,
    val drinkNameKo: String,
    val grossVolumeMl: Int,
    val effectiveVolumeMl: Int,
    val hydrationFactor: Double
)

data class DailyHydrationSummary(
    val epochDay: Long,
    val grossIntakeMl: Int,
    val effectiveIntakeMl: Int,
    val baseGoalMl: Int,
    val activityBonusMl: Int,
    val todaySteps: Int,
    val todayActiveCaloriesKcal: Int,
    val strictCaffeineMode: Boolean,
    val recentLogs: List<IntakeLogItem>
) {
    val totalGoalMl: Int
        get() = (baseGoalMl + activityBonusMl).coerceAtLeast(500)

    val clampedEffectiveIntakeMl: Int
        get() = effectiveIntakeMl.coerceAtLeast(0)

    val progressRatio: Float
        get() = (clampedEffectiveIntakeMl.toFloat() / totalGoalMl.toFloat()).coerceAtLeast(0f)

    val progressPercent: Int
        get() = (progressRatio * 100f).toInt()

    val remainingMl: Int
        get() = (totalGoalMl - clampedEffectiveIntakeMl).coerceAtLeast(0)

    val spiritStage: SpiritStage
        get() = SpiritStage.fromProgressRatio(progressRatio)
}

