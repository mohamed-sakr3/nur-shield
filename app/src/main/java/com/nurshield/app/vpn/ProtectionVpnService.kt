package com.nurshield.app.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramSocket
import java.nio.ByteBuffer
import kotlin.concurrent.thread

/**
 * VPN محلي 100% — مفيش أي سيرفر خارجي بتاعنا في النص.
 *
 * الفكرة المُصححة (الإصدار ده بيصلح مشكلة كانت في نسخة سابقة):
 * بدل ما نوجّه *كل* حركة الجهاز (0.0.0.0/0) للـ tun ونضطر نبني NAT كامل
 * لـ TCP بإيدينا (معقد جداً وخطر لو فيه خطأ فيه)، إحنا بنوجّه بس الحركة
 * الرايحة تحديداً لعناوين سيرفرات الـ DNS الفلترة (route ضيق /32).
 *
 * ده معناه:
 *  - استعلامات DNS بس هي اللي بتدخل الـ tun بتاعنا، وإحنا بنحوّلها
 *    لسيرفر الفلترة ونرجّع الرد.
 *  - أي حركة تانية (تصفح، تطبيقات، TCP بالكامل) بتفضل ماشية عادي على
 *    الشبكة الحقيقية للجهاز من غير ما تدخل الـ tun خالص — يعني مفيش
 *    أي احتمال إن الإنترنت يقف، ومفيش أي NAT محتاجين نكتبه أو نختبره.
 *  - ده نفس المبدأ اللي بتستخدمه تطبيقات "DNS Changer" المعروفة على
 *    جوجل بلاي، ومبني على سلوك موثّق لـ VpnService.Builder.addRoute:
 *    بس الحركة اللي بتطابق route متضاف بيتم توجيهها للـ tun.
 */
class ProtectionVpnService : VpnService() {

    private var tunInterface: ParcelFileDescriptor? = null
    private var isRunning = false

    companion object {
        private const val TAG = "ProtectionVpn"
        private const val CHANNEL_ID = "nur_shield_protection"
        private const val NOTIF_ID = 1001
        const val ACTION_START = "com.nurshield.app.vpn.START"
        const val ACTION_STOP = "com.nurshield.app.vpn.STOP"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopProtection()
                return START_NOT_STICKY
            }
            else -> startProtection()
        }
        return START_STICKY
    }

    private fun startProtection() {
        if (isRunning) return

        startForeground(NOTIF_ID, buildNotification())

        val builder = Builder()
            .setSession("Nur Shield")
            .addAddress("10.111.222.1", 32)          // عنوان وهمي للـ tun نفسه
            .addDnsServer(FilterDns.PRIMARY)          // ده اللي بيخلي أندرويد يستخدم DNS الفلترة
            .addDnsServer(FilterDns.SECONDARY)
            // Routes ضيقة /32 بس — ده الفرق الجوهري عن النسخة القديمة:
            // مفيش 0.0.0.0/0، يعني أي حركة تانية غير الموجّهة لسيرفري
            // الفلترة دول بتتسيب تماماً برا الـ tun.
            .addRoute(FilterDns.PRIMARY, 32)
            .addRoute(FilterDns.SECONDARY, 32)
            .setMtu(1500)
            .setBlocking(true)

        tunInterface = builder.establish()
        if (tunInterface == null) {
            Log.e(TAG, "فشل إنشاء الـ VPN interface")
            return
        }

        isRunning = true
        thread(name = "nur-shield-tun-loop") { runTunLoop() }
        Log.i(TAG, "الحماية اشتغلت")
    }

    private fun stopProtection() {
        isRunning = false
        tunInterface?.let { runCatching { it.close() } }
        tunInterface = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        Log.i(TAG, "الحماية اتوقفت")
    }

    private fun runTunLoop() {
        val fd = tunInterface ?: return
        val input = FileInputStream(fd.fileDescriptor)
        val output = FileOutputStream(fd.fileDescriptor)
        val packet = ByteArray(4096) // استعلامات DNS بس هتوصل هنا، فمحتاجينش buffer كبير

        while (isRunning) {
            val length = try {
                input.read(packet)
            } catch (e: Exception) {
                if (isRunning) Log.e(TAG, "read error", e)
                break
            }
            if (length <= 0) continue

            val buf = ByteBuffer.wrap(packet, 0, length)
            try {
                handlePacket(buf, output)
            } catch (e: Exception) {
                Log.w(TAG, "packet handling error: ${e.message}")
            }
        }
    }

    private fun handlePacket(buf: ByteBuffer, output: FileOutputStream) {
        val ipHeader = PacketUtil.parseIpv4Header(buf)
        if (ipHeader.version != 4) return // بنتعامل مع IPv4 بس في النسخة دي

        // بفضل الـ routing الضيق، مفروض إحنا مش هنستقبل هنا غير حركة UDP
        // رايحة لسيرفرات الفلترة — أي حاجة تانية بنتجاهلها بأمان.
        if (ipHeader.protocol != PacketUtil.PROTOCOL_UDP) return

        val udpHeader = PacketUtil.parseUdpHeader(buf, ipHeader.headerLength)
        if (udpHeader.destPort != 53) return

        val payloadStart = buf.position() + ipHeader.headerLength + 8
        val payloadLength = udpHeader.length - 8
        if (payloadLength <= 0 || payloadStart + payloadLength > buf.limit()) return

        val payload = ByteArray(payloadLength)
        buf.position(payloadStart)
        buf.get(payload)

        forwardDns(ipHeader, udpHeader, payload, output)
    }

    /** أي استعلام DNS بيتحول لسيرفر الفلترة، والرد بيرجع لصاحبه زي ما هو */
    private fun forwardDns(
        ipHeader: PacketUtil.Ipv4Header,
        udpHeader: PacketUtil.UdpHeader,
        query: ByteArray,
        output: FileOutputStream
    ) {
        thread(name = "nur-shield-dns-fwd") {
            try {
                val socket = DatagramSocket()
                protect(socket) // مهم جداً: يمنع الحلقة اللانهائية (الطلب ميرجعش داخل نفس الـ VPN)
                socket.soTimeout = 4000

                socket.send(java.net.DatagramPacket(query, query.size, ipHeader.destAddr, 53))

                val responseBuf = ByteArray(1024)
                val responsePacket = java.net.DatagramPacket(responseBuf, responseBuf.size)
                socket.receive(responsePacket)
                socket.close()

                val responsePayload = responsePacket.data.copyOf(responsePacket.length)

                val outPacket = PacketUtil.buildUdpPacket(
                    sourceAddr = ipHeader.destAddr,
                    sourcePort = 53,
                    destAddr = ipHeader.sourceAddr,
                    destPort = udpHeader.sourcePort,
                    payload = responsePayload
                )
                synchronized(output) { output.write(outPacket) }
            } catch (e: Exception) {
                Log.w(TAG, "DNS forward failed: ${e.message}")
            }
        }
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "الحماية", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(channel)
        }

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Nur Shield شغالة")
            .setContentText("الحماية مفعّلة — بتحميك بهدوء في الخلفية")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        stopProtection()
        super.onDestroy()
    }
}
