package com.waterspirit.wear.complication

import androidx.annotation.DrawableRes
import com.waterspirit.core.domain.model.SpiritStage
import com.waterspirit.wear.R

@DrawableRes
fun SpiritStage.toDrawableRes(): Int = when (this) {
    SpiritStage.WITHERED -> R.drawable.ic_spirit_stage_1_withered
    SpiritStage.DROOPY_SPROUT -> R.drawable.ic_spirit_stage_2_sprout
    SpiritStage.LIVELY_STEM -> R.drawable.ic_spirit_stage_3_stem
    SpiritStage.DEWY_BUD -> R.drawable.ic_spirit_stage_4_bud
    SpiritStage.FULL_BLOOM -> R.drawable.ic_spirit_stage_5_bloom
}

