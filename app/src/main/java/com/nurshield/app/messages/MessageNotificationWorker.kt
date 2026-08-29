package com.nurshield.app.messages

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nurshield.app.R
import com.nurshield.app.data.UserPrefs
import kotlinx.coroutines.flow.first

/**
 * بيشتغل في الخلفية حسب الجدول اللي حدده المستخدم في الإعدادات،
 * وبيختار رسالة (آية أو رسالة تحفيزية) حسب النبرة اللي مفضّلها ويطلّع إشعار بيها.
 */
class MessageNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "nur_shield_messages"
        private const val NOTIF_ID = 2001
    }

    override suspend fun doWork(): Result {
        val prefs = UserPrefs(applicationContext)
        val tone = prefs.messageTone.first()
        val message = MessageLibrary.randomFor(tone)

        showNotification(message)
        return Result.success()
    }

    private fun showNotification(message: LibraryMessage) {
        val nm = applicationContext.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "الرسائل اليومية",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }

        val title = when (message.category) {
            MessageCategory.RELIGIOUS -> "آية اليوم"
            MessageCategory.MOTIVATIONAL -> "رسالة اليوم"
        }
        val body = if (message.reference != null) "${message.text} — ${message.reference}" else message.text

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()

        // POST_NOTIFICATIONS runtime permission لازم يكون اتاخد من المستخدم قبل كده (أندرويد 13+)
        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(NOTIF_ID, notification)
        }
    }
}
