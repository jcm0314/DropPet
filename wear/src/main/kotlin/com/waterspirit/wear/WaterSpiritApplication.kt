package com.waterspirit.wear

import android.app.Application
import com.waterspirit.core.data.repository.HydrationRepositoryImpl
import com.waterspirit.core.domain.repository.HydrationRepository
import com.waterspirit.wear.health.HydrationNotificationHelper
import com.waterspirit.wear.sync.WearSurfaceUpdater

class WaterSpiritApplication : Application() {

    val repository: HydrationRepository by lazy {
        HydrationRepositoryImpl.getInstance(this) {
            WearSurfaceUpdater.requestImmediateRefresh(this@WaterSpiritApplication)
        }
    }

    override fun onCreate() {
        super.onCreate()
        // 초기화 시 Repository 콜백 연결 및 알림 채널 생성
        repository
        HydrationNotificationHelper.ensureChannelCreated(this)
    }
}

