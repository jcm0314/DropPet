package com.waterspirit.wear.health

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.waterspirit.wear.R
import com.waterspirit.wear.presentation.MainActivity

object HydrationNotificationHelper {
    private const val CHANNEL_ID = "water_spirit_activity_goal"
    private const val NOTIFICATION_ID_DYNAMIC_GOAL = 2001

    fun ensureChannelCreated(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "활동량 연동 수분 목표 알림",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "걸음 수나 소모 칼로리가 높을 때 추가 수분 섭취 목표를 안내합니다."
        }
        manager.createNotificationChannel(channel)
    }

    fun sendDynamicGoalNotification(
        context: Context,
        messageKo: String,
        bonusMl: Int
    ) {
        ensureChannelCreated(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_spirit_stage_3_stem)
            .setContentTitle("동적 수분 목표 +${bonusMl}ml 상향")
            .setContentText(messageKo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageKo))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_DYNAMIC_GOAL, notification)
        }
    }
}

