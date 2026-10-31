package com.waterspirit.wear.complication

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.RangedValueComplicationData
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.SmallImage
import androidx.wear.watchface.complications.data.SmallImageComplicationData
import androidx.wear.watchface.complications.data.SmallImageType
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.waterspirit.core.data.repository.HydrationRepositoryImpl
import com.waterspirit.core.domain.model.SpiritStage
import com.waterspirit.wear.presentation.MainActivity
import com.waterspirit.wear.sync.WearSurfaceUpdater

/**
 * 워치 페이스 다마고치(물방울/식물 정령) 컴플리케이션 서비스.
 * 수분 달성률에 따라 5단계 정령 아이콘(시듦 -> 새싹 -> 생기 -> 봉오리 -> 만개)과
 * 프로그레스 바를 워치 페이스에 실시간 제공합니다.
 */
class SpiritComplicationService : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return createComplicationData(
            type = type,
            effectiveMl = 1_450,
            totalGoalMl = 2_000,
            stage = SpiritStage.LIVELY_STEM,
            tapIntent = null
        )
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val repository = HydrationRepositoryImpl.getInstance(applicationContext) {
            WearSurfaceUpdater.requestImmediateRefresh(applicationContext)
        }
        val summary = repository.getTodaySummarySnapshot()

        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPendingIntent = PendingIntent.getActivity(
            applicationContext,
            request.complicationInstanceId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return createComplicationData(
            type = request.complicationType,
            effectiveMl = summary.clampedEffectiveIntakeMl,
            totalGoalMl = summary.totalGoalMl,
            stage = summary.spiritStage,
            tapIntent = tapPendingIntent
        )
    }

    private fun createComplicationData(
        type: ComplicationType,
        effectiveMl: Int,
        totalGoalMl: Int,
        stage: SpiritStage,
        tapIntent: PendingIntent?
    ): ComplicationData? {
        val safeGoal = totalGoalMl.coerceAtLeast(500)
        val clampedValue = effectiveMl.coerceIn(0, safeGoal).toFloat()
        val percent = ((effectiveMl.toFloat() / safeGoal.toFloat()) * 100f).toInt().coerceAtLeast(0)

        val spiritIcon = Icon.createWithResource(applicationContext, stage.toDrawableRes())
        val monoImage = MonochromaticImage.Builder(spiritIcon)
            .setAmbientImage(spiritIcon)
            .build()
        val smallImage = SmallImage.Builder(spiritIcon, SmallImageType.ICON)
            .setAmbientImage(spiritIcon)
            .build()

        val contentDescription = PlainComplicationText.Builder(
            "${stage.titleKo}: 수분 ${effectiveMl}ml / 목표 ${safeGoal}ml (${percent}%)"
        ).build()

        return when (type) {
            ComplicationType.RANGED_VALUE -> {
                RangedValueComplicationData.Builder(
                    value = clampedValue,
                    min = 0f,
                    max = safeGoal.toFloat(),
                    contentDescription = contentDescription
                )
                    .setText(PlainComplicationText.Builder("${percent}%").build())
                    .setTitle(PlainComplicationText.Builder(stage.shortBadgeKo).build())
                    .setMonochromaticImage(monoImage)
                    .setSmallImage(smallImage)
                    .setTapAction(tapIntent)
                    .build()
            }

            ComplicationType.SHORT_TEXT -> {
                ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("${percent}%").build(),
                    contentDescription = contentDescription
                )
                    .setTitle(PlainComplicationText.Builder(stage.shortBadgeKo).build())
                    .setMonochromaticImage(monoImage)
                    .setSmallImage(smallImage)
                    .setTapAction(tapIntent)
                    .build()
            }

            ComplicationType.SMALL_IMAGE -> {
                SmallImageComplicationData.Builder(
                    smallImage = smallImage,
                    contentDescription = contentDescription
                )
                    .setTapAction(tapIntent)
                    .build()
            }

            else -> null
        }
    }
}

