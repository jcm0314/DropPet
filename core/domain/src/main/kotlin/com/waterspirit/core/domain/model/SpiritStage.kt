package com.waterspirit.core.domain.model

/**
 * 일일 수분 달성률에 따라 진화하는 물방울/식물 정령(다마고치)의 5단계 상태.
 * 원형 워치 화면에서 잘리지 않도록 간결하고 직관적인 짧은 문구를 사용합니다.
 */
enum class SpiritStage(
    val level: Int,
    val titleKo: String,
    val shortBadgeKo: String,
    val statusMessageKo: String,
    val minProgressPercent: Int
) {
    WITHERED(
        level = 1,
        titleKo = "메마른 씨앗",
        shortBadgeKo = "시듦",
        statusMessageKo = "물이 필요해요 💧",
        minProgressPercent = 0
    ),
    DROOPY_SPROUT(
        level = 2,
        titleKo = "물방울 새싹",
        shortBadgeKo = "새싹",
        statusMessageKo = "조금씩 자라요 🌱",
        minProgressPercent = 20
    ),
    LIVELY_STEM(
        level = 3,
        titleKo = "생기 잎사귀",
        shortBadgeKo = "생기",
        statusMessageKo = "파릇파릇해요 ✨",
        minProgressPercent = 50
    ),
    DEWY_BUD(
        level = 4,
        titleKo = "수분 꽃봉오리",
        shortBadgeKo = "봉오리",
        statusMessageKo = "곧 꽃이 펴요 🌷",
        minProgressPercent = 80
    ),
    FULL_BLOOM(
        level = 5,
        titleKo = "만개한 정령",
        shortBadgeKo = "만개",
        statusMessageKo = "오늘 목표 달성! 🌸",
        minProgressPercent = 100
    );

    companion object {
        fun fromProgressRatio(ratio: Float): SpiritStage {
            val pct = (ratio * 100f).toInt()
            return when {
                pct >= 100 -> FULL_BLOOM
                pct >= 80 -> DEWY_BUD
                pct >= 50 -> LIVELY_STEM
                pct >= 20 -> DROOPY_SPROUT
                else -> WITHERED
            }
        }
    }
}
