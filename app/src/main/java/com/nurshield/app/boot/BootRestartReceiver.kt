package com.nurshield.app.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nurshield.app.data.UserPrefs
import com.nurshield.app.messages.MessageNotificationScheduler
import com.nurshield.app.vpn.VpnController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * VpnService (على عكس WorkManager) مبيرجعش يشتغل لوحده بعد إعادة تشغيل
 * الجهاز — لازم إحنا نعيد تشغيله يدوي. من غير الـ receiver ده، أي مستخدم
 * يعمل Restart لجهازه هيلاقي الحماية واقفة من غير ما يعرف.
 *
 * ملحوظة: مينفعش نشغّل VpnService.prepare() هنا لأن ده محتاج Activity context
 * عشان يطلّع الـ dialog — لكن بما إن المستخدم وافق قبل كده، establish()
 * جوه ProtectionVpnService هتنجح على طول من غير ما تحتاج موافقة تانية.
 */
class BootRestartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val appContext = context.applicationContext
        val prefs = UserPrefs(appContext)

        // لازم نستخدم goAsync() عشان الـ BroadcastReceiver ميتقفلش قبل ما الـ coroutine تخلص
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val wasEnabled = prefs.protectionEnabled.first()
                if (wasEnabled) {
                    VpnController.start(appContext)
                }

                val frequency = prefs.notificationFrequencyHours.first()
                MessageNotificationScheduler.schedule(appContext, frequency)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
