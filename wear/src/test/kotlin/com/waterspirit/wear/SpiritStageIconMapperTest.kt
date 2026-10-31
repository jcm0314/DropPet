package com.waterspirit.wear

import com.waterspirit.core.domain.model.SpiritStage
import com.waterspirit.wear.complication.toDrawableRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SpiritStageIconMapperTest {

    @Test
    fun `each spirit stage maps to a distinct watch face complication icon resource`() {
        val icons = SpiritStage.entries.map { it.toDrawableRes() }
        assertEquals(5, icons.distinct().size)
        assertNotEquals(0, SpiritStage.WITHERED.toDrawableRes())
        assertNotEquals(0, SpiritStage.FULL_BLOOM.toDrawableRes())
    }
}

