package com.waterspirit.wear.sync

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.waterspirit.wear.complication.SpiritComplicationService
import com.waterspirit.wear.tile.HydrationTileService

/**
 * 음료 섭취 기록이나 동적 목표 변경 시 워치 페이스 컴플리케이션과 원터치 타일을
 * 즉시 갱신합니다.
 */
object WearSurfaceUpdater {
    private const val TAG = "WearSurfaceUpdater"

    fun requestImmediateRefresh(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            val complicationRequester = ComplicationDataSourceUpdateRequester.create(
                context = appContext,
                complicationDataSourceComponent = ComponentName(
                    appContext,
                    SpiritComplicationService::class.java
                )
            )
            complicationRequester.requestUpdateAll()
        }.onFailure { e ->
            Log.w(TAG, "Complication update request skipped: ${e.message}")
        }

        runCatching {
            TileService.getUpdater(appContext)
                .requestUpdate(HydrationTileService::class.java)
        }.onFailure { e ->
            Log.w(TAG, "Tile update request skipped: ${e.message}")
        }
    }
}

