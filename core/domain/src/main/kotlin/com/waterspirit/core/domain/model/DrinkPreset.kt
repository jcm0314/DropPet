package com.waterspirit.core.domain.model

import kotlin.math.roundToInt

enum class DrinkCategory {
    PURE_WATER,
    COFFEE_CAFFEINE,
    ZERO_SODA,
    PROTEIN_FITNESS,
    ENERGY_DRINK,
    TEA_BEVERAGE
}

/**
 * 한국형 음료 프리셋 및 실제 체내 수분 흡수율(Hydration Factor) 모델.
 * 원형 워치 화면에서 절대 잘리지 않도록 2글자 약어(shortLabelKo: 물, 아아, 콜라, 단백, 번개)를 기본 제공합니다.
 */
data class DrinkPreset(
    val id: String,
    val nameKo: String,
    val shortLabelKo: String,
    val category: DrinkCategory,
    val defaultVolumeMl: Int,
    val hydrationFactor: Double,
    val strictCaffeineFactor: Double = hydrationFactor,
    val caffeineMg: Int = 0,
    val accentColorHex: Long
) {
    fun calculateEffectiveMl(
        volumeMl: Int = defaultVolumeMl,
        strictCaffeineMode: Boolean = false
    ): Int {
        val factor = if (strictCaffeineMode) strictCaffeineFactor else hydrationFactor
        return (volumeMl * factor).roundToInt()
    }

    fun formattedFactorPercent(strictCaffeineMode: Boolean = false): String {
        val factor = if (strictCaffeineMode) strictCaffeineFactor else hydrationFactor
        val pct = (factor * 100.0).roundToInt()
        return "${pct}%"
    }

    companion object {
        val WATER_250 = DrinkPreset(
            id = "water_250",
            nameKo = "생수 한 컵",
            shortLabelKo = "물",
            category = DrinkCategory.PURE_WATER,
            defaultVolumeMl = 250,
            hydrationFactor = 1.00,
            accentColorHex = 0xFF38BDF8
        )

        val ICED_AMERICANO_355 = DrinkPreset(
            id = "iced_americano_355",
            nameKo = "아이스 아메리카노",
            shortLabelKo = "아아",
            category = DrinkCategory.COFFEE_CAFFEINE,
            defaultVolumeMl = 355,
            hydrationFactor = 0.80,
            strictCaffeineFactor = -0.15,
            caffeineMg = 150,
            accentColorHex = 0xFFD97706
        )

        val ZERO_COLA_355 = DrinkPreset(
            id = "zero_cola_355",
            nameKo = "제로 콜라",
            shortLabelKo = "콜라",
            category = DrinkCategory.ZERO_SODA,
            defaultVolumeMl = 355,
            hydrationFactor = 0.90,
            caffeineMg = 34,
            accentColorHex = 0xFFF43F5E
        )

        val PROTEIN_SHAKE_300 = DrinkPreset(
            id = "protein_shake_300",
            nameKo = "단백질 쉐이크",
            shortLabelKo = "단백",
            category = DrinkCategory.PROTEIN_FITNESS,
            defaultVolumeMl = 300,
            hydrationFactor = 0.85,
            accentColorHex = 0xFF10B981
        )

        val ENERGY_DRINK_250 = DrinkPreset(
            id = "energy_drink_250",
            nameKo = "에너지 드링크",
            shortLabelKo = "번개",
            category = DrinkCategory.ENERGY_DRINK,
            defaultVolumeMl = 250,
            hydrationFactor = 0.70,
            strictCaffeineFactor = -0.20,
            caffeineMg = 100,
            accentColorHex = 0xFFA855F7
        )

        val KOREAN_DEFAULT_PRESETS: List<DrinkPreset> = listOf(
            WATER_250,
            ICED_AMERICANO_355,
            ZERO_COLA_355,
            PROTEIN_SHAKE_300,
            ENERGY_DRINK_250
        )

        val TILE_QUICK_PRESETS: List<DrinkPreset> = listOf(
            WATER_250,
            ICED_AMERICANO_355,
            ZERO_COLA_355,
            PROTEIN_SHAKE_300
        )

        fun findById(id: String): DrinkPreset? =
            KOREAN_DEFAULT_PRESETS.firstOrNull { it.id == id }
    }
}
