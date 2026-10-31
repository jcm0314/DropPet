package com.waterspirit.core.domain.usecase

import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import com.waterspirit.core.domain.repository.HydrationRepository

class RecordDrinkUseCase(
    private val repository: HydrationRepository
) {
    suspend operator fun invoke(
        preset: DrinkPreset,
        customVolumeMl: Int? = null
    ): DailyHydrationSummary {
        return repository.recordDrink(preset, customVolumeMl)
    }

    suspend fun recordByPresetId(presetId: String): DailyHydrationSummary? {
        val preset = DrinkPreset.findById(presetId) ?: return null
        return repository.recordDrink(preset)
    }
}

