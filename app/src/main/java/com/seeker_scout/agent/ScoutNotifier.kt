package com.seeker_scout.agent

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat

object ScoutNotifier {
    private const val CHANNEL = "seeker_scout_briefs"
    fun notifyBrief(context: Context, brief: ScoutBrief) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!nm.areNotificationsEnabled()) return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Scout briefs", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Seeker Scout: ${brief.headline()}")
            .setContentText(brief.body())
            .setStyle(NotificationCompat.BigTextStyle().bigText(brief.body()))
            .setAutoCancel(true)
            .build()
        nm.notify(brief.candidate.poolAddress.hashCode(), n)
    }
}
