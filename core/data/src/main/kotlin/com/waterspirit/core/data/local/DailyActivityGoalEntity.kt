package com.waterspirit.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_activity_goals")
data class DailyActivityGoalEntity(
    @PrimaryKey
    val epochDay: Long,
    val steps: Int,
    val activeCaloriesKcal: Int,
    val bonusGoalMl: Int,
    val notifiedBonusMl: Int
)

