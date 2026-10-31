package com.waterspirit.wear.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import com.waterspirit.core.domain.repository.HydrationRepository
import com.waterspirit.core.domain.usecase.RecordDrinkUseCase
import com.waterspirit.core.domain.usecase.UpdateDynamicGoalFromActivityUseCase
import com.waterspirit.wear.health.HydrationNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class HydrationViewModel(
    private val appContext: Context,
    private val repository: HydrationRepository
) : ViewModel() {

    private val recordDrinkUseCase = RecordDrinkUseCase(repository)
    private val updateDynamicGoalUseCase = UpdateDynamicGoalFromActivityUseCase(repository)

    val uiState: StateFlow<DailyHydrationSummary> = repository.observeTodaySummary()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DailyHydrationSummary(
                epochDay = LocalDate.now().toEpochDay(),
                grossIntakeMl = 0,
                effectiveIntakeMl = 0,
                baseGoalMl = 2_000,
                activityBonusMl = 0,
                todaySteps = 0,
                todayActiveCaloriesKcal = 0,
                strictCaffeineMode = false,
                recentLogs = emptyList()
            )
        )

    private val _feedbackBanner = MutableStateFlow<String?>(null)
    val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

    fun onDrinkClicked(preset: DrinkPreset) {
        viewModelScope.launch {
            val strict = uiState.value.strictCaffeineMode
            val effectiveMl = preset.calculateEffectiveMl(strictCaffeineMode = strict)
            val sign = if (effectiveMl >= 0) "+" else ""
            recordDrinkUseCase(preset)
            _feedbackBanner.value = "${preset.shortLabelKo} ${sign}${effectiveMl}ml"
        }
    }

    fun onUndoLastDrink() {
        viewModelScope.launch {
            val undone = repository.undoLastDrink()
            if (undone) {
                _feedbackBanner.value = "방금 기록 취소됨"
            }
        }
    }

    fun onToggleStrictCaffeineMode() {
        viewModelScope.launch {
            val nextMode = !uiState.value.strictCaffeineMode
            repository.setStrictCaffeineMode(nextMode)
            _feedbackBanner.value = if (nextMode) "카페인 차감 ON" else "카페인 80% 흡수"
        }
    }

    fun onAdjustBaseGoal(deltaMl: Int) {
        viewModelScope.launch {
            val nextGoal = (uiState.value.baseGoalMl + deltaMl).coerceIn(1_200, 3_500)
            repository.updateBaseGoalMl(nextGoal)
            _feedbackBanner.value = "기본 목표 ${nextGoal}ml"
        }
    }

    fun onSimulateSweatActivity() {
        viewModelScope.launch {
            val currentSteps = uiState.value.todaySteps
            val nextSteps = if (currentSteps < 8_000) 8_500 else 12_500
            val nextCalories = if (currentSteps < 8_000) 430 else 680
            val result = updateDynamicGoalUseCase(
                steps = nextSteps,
                activeCaloriesKcal = nextCalories
            )
            _feedbackBanner.value = "활동 목표 +${result.newBonusMl}ml 💦"
            if (result.shouldNotifyUser && result.notificationMessageKo != null) {
                HydrationNotificationHelper.sendDynamicGoalNotification(
                    context = appContext,
                    messageKo = result.notificationMessageKo!!,
                    bonusMl = result.newBonusMl
                )
            }
        }
    }

    companion object {
        fun provideFactory(
            appContext: Context,
            repository: HydrationRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HydrationViewModel(appContext.applicationContext, repository) as T
            }
        }
    }
}
