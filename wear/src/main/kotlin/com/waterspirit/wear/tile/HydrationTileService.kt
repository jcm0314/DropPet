package com.waterspirit.wear.tile

import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.DimensionBuilders.sp
import androidx.wear.protolayout.DimensionBuilders.wrap
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.Text
import androidx.wear.protolayout.ModifiersBuilders.Background
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ModifiersBuilders.Corner
import androidx.wear.protolayout.ModifiersBuilders.Modifiers
import androidx.wear.protolayout.ModifiersBuilders.Padding
import androidx.wear.protolayout.ResourceBuilders.AndroidImageResourceByResId
import androidx.wear.protolayout.ResourceBuilders.ImageResource
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture
import com.waterspirit.core.data.repository.HydrationRepositoryImpl
import com.waterspirit.core.domain.model.DailyHydrationSummary
import com.waterspirit.core.domain.model.DrinkPreset
import com.waterspirit.wear.complication.toDrawableRes
import com.waterspirit.wear.presentation.MainActivity
import com.waterspirit.wear.sync.WearSurfaceUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.guava.future

/**
 * 갤럭시 워치 원터치 수분 섭취 타일 (TileService).
 * 원형 버튼(Circle) + 2글자 약어('물', '아아', '콜라', '단백')로만 구성하여
 * 어떤 워치 해상도에서도 잘림 없이 직관적으로 동작합니다.
 */
class HydrationTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val RESOURCES_VERSION = "spirit_tile_v3"
        private const val RES_SPIRIT_ICON = "res_spirit_icon"
        private const val ACTION_PREFIX_ADD = "tile_add_"
        private const val ACTION_OPEN_APP = "tile_open_app"
    }

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest
    ): ListenableFuture<Tile> = serviceScope.future {
        val repository = HydrationRepositoryImpl.getInstance(applicationContext) {
            WearSurfaceUpdater.requestImmediateRefresh(applicationContext)
        }

        val lastClickableId = requestParams.currentState.lastClickableId
        val summary = if (lastClickableId.startsWith(ACTION_PREFIX_ADD)) {
            val presetId = lastClickableId.removePrefix(ACTION_PREFIX_ADD)
            val preset = DrinkPreset.findById(presetId)
            if (preset != null) {
                repository.recordDrink(preset)
            } else {
                repository.getTodaySummarySnapshot()
            }
        } else {
            repository.getTodaySummarySnapshot()
        }

        Tile.Builder()
            .setResourcesVersion("${RESOURCES_VERSION}_${summary.spiritStage.level}")
            .setFreshnessIntervalMillis(30 * 60 * 1000L)
            .setTileTimeline(
                Timeline.Builder()
                    .addTimelineEntry(
                        TimelineEntry.Builder()
                            .setLayout(
                                Layout.Builder()
                                    .setRoot(buildTileLayout(summary))
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<Resources> = serviceScope.future {
        val repository = HydrationRepositoryImpl.getInstance(applicationContext)
        val summary = repository.getTodaySummarySnapshot()

        Resources.Builder()
            .setVersion(requestParams.version)
            .addIdToImageMapping(
                RES_SPIRIT_ICON,
                ImageResource.Builder()
                    .setAndroidResourceByResId(
                        AndroidImageResourceByResId.Builder()
                            .setResourceId(summary.spiritStage.toDrawableRes())
                            .build()
                    )
                    .build()
            )
            .build()
    }

    private fun buildTileLayout(summary: DailyHydrationSummary): LayoutElementBuilders.LayoutElement {
        val presets = DrinkPreset.TILE_QUICK_PRESETS

        val openAppClickable = Clickable.Builder()
            .setId(ACTION_OPEN_APP)
            .setOnClick(
                ActionBuilders.LaunchAction.Builder()
                    .setAndroidActivity(
                        ActionBuilders.AndroidActivity.Builder()
                            .setPackageName(packageName)
                            .setClassName(MainActivity::class.java.name)
                            .build()
                    )
                    .build()
            )
            .build()

        return Box.Builder()
            .setWidth(expand())
            .setHeight(expand())
            .setModifiers(
                Modifiers.Builder()
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(0xFF0B1120.toInt()))
                            .build()
                    )
                    .setPadding(Padding.Builder().setAll(dp(16f)).build())
                    .build()
            )
            .addContent(
                Column.Builder()
                    .setWidth(wrap())
                    .setHeight(wrap())
                    .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                    // 1. 상단 정령 아이콘 + 퍼센트
                    .addContent(
                        Row.Builder()
                            .setWidth(wrap())
                            .setHeight(wrap())
                            .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
                            .setModifiers(
                                Modifiers.Builder()
                                    .setClickable(openAppClickable)
                                    .setPadding(Padding.Builder().setBottom(dp(6f)).build())
                                    .build()
                            )
                            .addContent(
                                LayoutElementBuilders.Image.Builder()
                                    .setResourceId(RES_SPIRIT_ICON)
                                    .setWidth(dp(26f))
                                    .setHeight(dp(26f))
                                    .build()
                            )
                            .addContent(Spacer.Builder().setWidth(dp(5f)).build())
                            .addContent(
                                Text.Builder()
                                    .setText("${summary.progressPercent}% (${summary.clampedEffectiveIntakeMl}ml)")
                                    .setFontStyle(
                                        LayoutElementBuilders.FontStyle.Builder()
                                            .setSize(sp(12f))
                                            .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                            .setColor(argb(0xFF38BDF8.toInt()))
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    // 2. 원형 2글자 버튼 2x2 (물, 아아 / 콜라, 단백)
                    .addContent(
                        Row.Builder()
                            .setWidth(wrap())
                            .setHeight(wrap())
                            .addContent(buildCircleDrinkChip(presets[0], summary.strictCaffeineMode))
                            .addContent(Spacer.Builder().setWidth(dp(8f)).build())
                            .addContent(buildCircleDrinkChip(presets[1], summary.strictCaffeineMode))
                            .build()
                    )
                    .addContent(Spacer.Builder().setHeight(dp(6f)).build())
                    .addContent(
                        Row.Builder()
                            .setWidth(wrap())
                            .setHeight(wrap())
                            .addContent(buildCircleDrinkChip(presets[2], summary.strictCaffeineMode))
                            .addContent(Spacer.Builder().setWidth(dp(8f)).build())
                            .addContent(buildCircleDrinkChip(presets[3], summary.strictCaffeineMode))
                            .build()
                    )
                    .build()
            )
            .build()
    }

    private fun buildCircleDrinkChip(
        preset: DrinkPreset,
        strictCaffeineMode: Boolean
    ): LayoutElementBuilders.LayoutElement {
        val effectiveMl = preset.calculateEffectiveMl(strictCaffeineMode = strictCaffeineMode)
        val sign = if (effectiveMl >= 0) "+" else ""
        val clickable = Clickable.Builder()
            .setId("$ACTION_PREFIX_ADD${preset.id}")
            .setOnClick(ActionBuilders.LoadAction.Builder().build())
            .build()

        return Box.Builder()
            .setWidth(dp(56f))
            .setHeight(dp(42f))
            .setModifiers(
                Modifiers.Builder()
                    .setClickable(clickable)
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(0xFF162032.toInt()))
                            .setCorner(Corner.Builder().setRadius(dp(21f)).build())
                            .build()
                    )
                    .build()
            )
            .addContent(
                Column.Builder()
                    .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                    .addContent(
                        Text.Builder()
                            .setText(preset.shortLabelKo)
                            .setFontStyle(
                                LayoutElementBuilders.FontStyle.Builder()
                                    .setSize(sp(12f))
                                    .setWeight(LayoutElementBuilders.FONT_WEIGHT_BOLD)
                                    .setColor(argb(0xFFF8FAFC.toInt()))
                                    .build()
                            )
                            .build()
                    )
                    .addContent(
                        Text.Builder()
                            .setText("${sign}${effectiveMl}")
                            .setFontStyle(
                                LayoutElementBuilders.FontStyle.Builder()
                                    .setSize(sp(9f))
                                    .setColor(argb(preset.accentColorHex.toInt()))
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
