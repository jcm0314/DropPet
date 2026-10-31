package com.waterspirit.wear.health

import android.content.Context
import android.util.Log
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.PassiveListenerConfig
import kotlinx.coroutines.guava.await

object HealthServicesManager {
    private const val TAG = "HealthServicesManager"

    suspend fun registerPassiveActivityListener(context: Context): Boolean {
        return runCatching {
            val passiveClient = HealthServices.getClient(context.applicationContext)
                .passiveMonitoringClient
            val capabilities = passiveClient.getCapabilitiesAsync().await()

            val desiredTypes = buildSet {
                if (DataType.STEPS_DAILY in capabilities.supportedDataTypesPassiveMonitoring) {
                    add(DataType.STEPS_DAILY)
                }
                if (DataType.CALORIES_DAILY in capabilities.supportedDataTypesPassiveMonitoring) {
                    add(DataType.CALORIES_DAILY)
                }
            }

            if (desiredTypes.isEmpty()) {
                Log.i(TAG, "Passive monitoring data types not supported on this device/emulator")
                return false
            }

            val config = PassiveListenerConfig.builder()
                .setDataTypes(desiredTypes)
                .build()

            passiveClient.setPassiveListenerServiceAsync(
                ActivityPassiveDataService::class.java,
                config
            ).await()
            true
        }.onFailure { e ->
            Log.w(TAG, "Failed to register Health Services passive listener: ${e.message}")
        }.getOrDefault(false)
    }
}

