package com.waterspirit.wear.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.waterspirit.wear.health.HealthServicesManager
import com.waterspirit.wear.sync.WearSurfaceUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootAndMidnightReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
                    HealthServicesManager.registerPassiveActivityListener(context)
                }
                WearSurfaceUpdater.requestImmediateRefresh(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

