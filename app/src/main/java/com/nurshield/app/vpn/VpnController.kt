package com.nurshield.app.vpn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.VpnService

/**
 * الاستخدام من أي Activity أو Composable:
 *
 *   val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
 *       if (result.resultCode == Activity.RESULT_OK) VpnController.start(context)
 *   }
 *
 *   VpnController.requestPermissionOrStart(context, launcher)
 */
object VpnController {

    /** لازم تتنادى قبل أول تشغيل — أندرويد بيطلع Dialog نظامي يوافق عليه المستخدم مرة واحدة بس */
    fun prepareIntent(context: Context): Intent? = VpnService.prepare(context)

    fun start(context: Context) {
        val intent = Intent(context, ProtectionVpnService::class.java).apply {
            action = ProtectionVpnService.ACTION_START
        }
        context.startForegroundService(intent)
    }

    fun stop(context: Context) {
        val intent = Intent(context, ProtectionVpnService::class.java).apply {
            action = ProtectionVpnService.ACTION_STOP
        }
        context.startService(intent)
    }
}
