package com.waterspirit.core.domain

import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import com.waterspirit.core.domain.model.SpiritStage
import com.waterspirit.core.domain.usecase.ActivityGoalCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HydrationDomainTest {

    @Test
    fun `korean presets calculate effective hydration ml accurately`() {
        // 생수 250ml -> 100% -> 250ml
        assertEquals(250, DrinkPreset.WATER_250.calculateEffectiveMl())

        // 아이스 아메리카노 355ml -> 기본 80% -> 284ml
        assertEquals(284, DrinkPreset.ICED_AMERICANO_355.calculateEffectiveMl(strictCaffeineMode = false))

        // 아이스 아메리카노 355ml -> 카페인 엄격 모드 (-15%) -> -53ml
        assertEquals(-53, DrinkPreset.ICED_AMERICANO_355.calculateEffectiveMl(strictCaffeineMode = true))

        // 제로 콜라 355ml -> 90% -> 320ml
        assertEquals(320, DrinkPreset.ZERO_COLA_355.calculateEffectiveMl())

        // 단백질 쉐이크 300ml -> 85% -> 255ml
        assertEquals(255, DrinkPreset.PROTEIN_SHAKE_300.calculateEffectiveMl())

        // 에너지 드링크 250ml -> 기본 70% -> 175ml, 엄격 모드(-20%) -> -50ml
        assertEquals(175, DrinkPreset.ENERGY_DRINK_250.calculateEffectiveMl(strictCaffeineMode = false))
        assertEquals(-50, DrinkPreset.ENERGY_DRINK_250.calculateEffectiveMl(strictCaffeineMode = true))
    }

    @Test
    fun `spirit stage evolves across 5 levels based on hydration progress`() {
        assertEquals(SpiritStage.WITHERED, SpiritStage.fromProgressRatio(0.0f))
        assertEquals(SpiritStage.WITHERED, SpiritStage.fromProgressRatio(0.19f))
        assertEquals(SpiritStage.DROOPY_SPROUT, SpiritStage.fromProgressRatio(0.20f))
        assertEquals(SpiritStage.DROOPY_SPROUT, SpiritStage.fromProgressRatio(0.49f))
        assertEquals(SpiritStage.LIVELY_STEM, SpiritStage.fromProgressRatio(0.50f))
        assertEquals(SpiritStage.LIVELY_STEM, SpiritStage.fromProgressRatio(0.79f))
        assertEquals(SpiritStage.DEWY_BUD, SpiritStage.fromProgressRatio(0.80f))
        assertEquals(SpiritStage.DEWY_BUD, SpiritStage.fromProgressRatio(0.99f))
        assertEquals(SpiritStage.FULL_BLOOM, SpiritStage.fromProgressRatio(1.00f))
        assertEquals(SpiritStage.FULL_BLOOM, SpiritStage.fromProgressRatio(1.35f))
    }

    @Test
    fun `activity goal calculator adds 300ml or 600ml when steps or calories exceed threshold`() {
        val lowActivity = ActivityGoalCalculator.calculateBonus(steps = 5_200, activeCaloriesKcal = 250)
        assertEquals(0, lowActivity.bonusGoalMl)
        assertEquals(0, lowActivity.level)
        assertNull(lowActivity.notificationMessageKo)

        val stepsLevel1 = ActivityGoalCalculator.calculateBonus(steps = 8_000, activeCaloriesKcal = 200)
        assertEquals(300, stepsLevel1.bonusGoalMl)
        assertEquals(1, stepsLevel1.level)
        assertTrue(stepsLevel1.notificationMessageKo!!.contains("300ml"))

        val caloriesLevel1 = ActivityGoalCalculator.calculateBonus(steps = 4_000, activeCaloriesKcal = 410)
        assertEquals(300, caloriesLevel1.bonusGoalMl)
        assertEquals(1, caloriesLevel1.level)

        val highIntensity = ActivityGoalCalculator.calculateBonus(steps = 12_500, activeCaloriesKcal = 500)
        assertEquals(600, highIntensity.bonusGoalMl)
        assertEquals(2, highIntensity.level)
        assertTrue(highIntensity.notificationMessageKo!!.contains("600ml"))
    }

    @Test
    fun `daily hydration summary computes dynamic total goal and spirit stage`() {
        val summary = DailyHydrationSummary(
            epochDay = 20758L,
            grossIntakeMl = 1500,
            effectiveIntakeMl = 1200,
            baseGoalMl = 2000,
            activityBonusMl = 300,
            todaySteps = 8500,
            todayActiveCaloriesKcal = 420,
            strictCaffeineMode = false,
            recentLogs = emptyList()
        )
        assertEquals(2300, summary.totalGoalMl)
        assertEquals(1100, summary.remainingMl)
        assertEquals(52, summary.progressPercent)
        assertEquals(SpiritStage.LIVELY_STEM, summary.spiritStage)
    }
}

