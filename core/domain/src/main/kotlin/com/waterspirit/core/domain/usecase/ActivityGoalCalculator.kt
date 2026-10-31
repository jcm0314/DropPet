package com.waterspirit.core.domain.usecase

data class ActivityBonusCalculation(
    val bonusGoalMl: Int,
    val level: Int,
    val notificationMessageKo: String?
)

/**
 * Health Services API로부터 전달받은 오늘 걸음 수(STEPS_DAILY) 및
 * 활동 칼로리(CALORIES_DAILY)에 따라 일일 동적 목표 수분 보너스를 산출합니다.
 */
object ActivityGoalCalculator {
    const val LEVEL_1_STEPS_THRESHOLD = 8_000
    const val LEVEL_1_CALORIES_THRESHOLD = 400
    const val LEVEL_1_BONUS_ML = 300

    const val LEVEL_2_STEPS_THRESHOLD = 12_000
    const val LEVEL_2_CALORIES_THRESHOLD = 650
    const val LEVEL_2_BONUS_ML = 600

    fun calculateBonus(steps: Int, activeCaloriesKcal: Int): ActivityBonusCalculation {
        val safeSteps = steps.coerceAtLeast(0)
        val safeCalories = activeCaloriesKcal.coerceAtLeast(0)

        return when {
            safeSteps >= LEVEL_2_STEPS_THRESHOLD || safeCalories >= LEVEL_2_CALORIES_THRESHOLD -> {
                ActivityBonusCalculation(
                    bonusGoalMl = LEVEL_2_BONUS_ML,
                    level = 2,
                    notificationMessageKo = "오늘 운동량이 정말 많아요! 땀으로 배출된 수분을 위해 목표량을 +600ml로 늘렸어요 💦"
                )
            }
            safeSteps >= LEVEL_1_STEPS_THRESHOLD || safeCalories >= LEVEL_1_CALORIES_THRESHOLD -> {
                ActivityBonusCalculation(
                    bonusGoalMl = LEVEL_1_BONUS_ML,
                    level = 1,
                    notificationMessageKo = "오늘 땀을 많이 흘렸으니 300ml 더 마셔요! 💧"
                )
            }
            else -> {
                ActivityBonusCalculation(
                    bonusGoalMl = 0,
                    level = 0,
                    notificationMessageKo = null
                )
            }
        }
    }
}

