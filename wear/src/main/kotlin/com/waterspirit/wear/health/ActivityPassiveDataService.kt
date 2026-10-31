package com.waterspirit.wear.health

import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import com.waterspirit.core.data.repository.HydrationRepositoryImpl
import com.waterspirit.core.domain.usecase.UpdateDynamicGoalFromActivityUseCase
import com.waterspirit.wear.sync.WearSurfaceUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Health Services API의 PassiveMonitoringClient로부터 일일 걸음 수(STEPS_DAILY)와
 * 일일 소모 칼로리(CALORIES_DAILY)를 백그라운드 수신하여 동적 목표치를 자동 조정합니다.
 */
class ActivityPassiveDataService : PassiveListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
        super.onNewDataPointsReceived(dataPoints)

        val latestSteps = dataPoints.getData(DataType.STEPS_DAILY)
            .maxOfOrNull { it.value.toInt() } ?: 0

        val latestCalories = dataPoints.getData(DataType.CALORIES_DAILY)
            .maxOfOrNull { it.value.roundToInt() } ?: 0

        if (latestSteps <= 0 && latestCalories <= 0) return

        serviceScope.launch {
            val repository = HydrationRepositoryImpl.getInstance(applicationContext) {
                WearSurfaceUpdater.requestImmediateRefresh(applicationContext)
            }
            val current = repository.getTodaySummarySnapshot()
            val mergedSteps = maxOf(current.todaySteps, latestSteps)
            val mergedCalories = maxOf(current.todayActiveCaloriesKcal, latestCalories)

            val useCase = UpdateDynamicGoalFromActivityUseCase(repository)
            val result = useCase(
                steps = mergedSteps,
                activeCaloriesKcal = mergedCalories
            )

            if (result.shouldNotifyUser && result.notificationMessageKo != null) {
                HydrationNotificationHelper.sendDynamicGoalNotification(
                    context = applicationContext,
                    messageKo = result.notificationMessageKo!!,
                    bonusMl = result.newBonusMl
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}

