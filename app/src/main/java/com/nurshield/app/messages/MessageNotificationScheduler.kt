package com.nurshield.app.messages

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * الاستخدام: بينادى مرة أول ما التطبيق يفتح، وتاني مرة كل ما المستخدم
 * يغيّر تكرار الإشعارات من شاشة الإعدادات.
 */
object MessageNotificationScheduler {
    private const val WORK_NAME = "nur_shield_periodic_message"

    /** أقل تكرار مسموح بيه WorkManager نفسه هو 15 دقيقة — إحنا بنستخدم ساعات على أي حال */
    fun schedule(context: Context, frequencyHours: Int) {
        val safeHours = frequencyHours.coerceAtLeast(1)
        val request = PeriodicWorkRequestBuilder<MessageNotificationWorker>(
            safeHours.toLong(), TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE, // بيحدّث التكرار من غير ما يعمل duplicate
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
