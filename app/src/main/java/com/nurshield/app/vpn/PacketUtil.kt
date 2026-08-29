package com.nurshield.app.vpn

import java.net.InetAddress
import java.nio.ByteBuffer

/**
 * أدوات مساعدة لقراءة وبناء حزم IPv4 / UDP يدوياً.
 * محتاجينها لأن الـ VpnService بيدينا الحزم الخام (raw IP packets)
 * من غير أي معالجة، وإحنا اللي المفروض نفهمها ونعدّل عليها ونبعتها تاني.
 */
object PacketUtil {

    data class Ipv4Header(
        val version: Int,
        val ihl: Int,
        val protocol: Int,
        val sourceAddr: InetAddress,
        val destAddr: InetAddress,
        val headerLength: Int
    )

    data class UdpHeader(
        val sourcePort: Int,
        val destPort: Int,
        val length: Int
    )

    const val PROTOCOL_UDP = 17
    const val PROTOCOL_TCP = 6

    fun parseIpv4Header(buf: ByteBuffer): Ipv4Header {
        val start = buf.position()
        val versionAndIhl = buf.get(start).toInt() and 0xFF
        val version = versionAndIhl shr 4
        val ihl = versionAndIhl and 0x0F
        val headerLength = ihl * 4

        val protocol = buf.get(start + 9).toInt() and 0xFF

        val srcBytes = ByteArray(4)
        val dstBytes = ByteArray(4)
        for (i in 0 until 4) {
            srcBytes[i] = buf.get(start + 12 + i)
            dstBytes[i] = buf.get(start + 16 + i)
        }

        return Ipv4Header(
            version = version,
            ihl = ihl,
            protocol = protocol,
            sourceAddr = InetAddress.getByAddress(srcBytes),
            destAddr = InetAddress.getByAddress(dstBytes),
            headerLength = headerLength
        )
    }

    fun parseUdpHeader(buf: ByteBuffer, ipHeaderLength: Int): UdpHeader {
        val start = buf.position() + ipHeaderLength
        val srcPort = ((buf.get(start).toInt() and 0xFF) shl 8) or (buf.get(start + 1).toInt() and 0xFF)
        val dstPort = ((buf.get(start + 2).toInt() and 0xFF) shl 8) or (buf.get(start + 3).toInt() and 0xFF)
        val length = ((buf.get(start + 4).toInt() and 0xFF) shl 8) or (buf.get(start + 5).toInt() and 0xFF)
        return UdpHeader(srcPort, dstPort, length)
    }

    /** بيبني حزمة IPv4 + UDP كاملة (مع checksum صحيح) عشان نبعتها تاني جوه التونيل */
    fun buildUdpPacket(
        sourceAddr: InetAddress,
        sourcePort: Int,
        destAddr: InetAddress,
        destPort: Int,
        payload: ByteArray
    ): ByteArray {
        val udpLength = 8 + payload.size
        val totalLength = 20 + udpLength
        val packet = ByteArray(totalLength)
        val buf = ByteBuffer.wrap(packet)

        // ---- IPv4 header ----
        buf.put(0, (0x45).toByte())          // version=4, IHL=5
        buf.put(1, 0)                         // DSCP/ECN
        buf.putShort(2, totalLength.toShort())
        buf.putShort(4, 0)                    // identification
        buf.putShort(6, 0x4000.toShort())     // flags: don't fragment
        buf.put(8, 64)                        // TTL
        buf.put(9, PROTOCOL_UDP.toByte())
        buf.putShort(10, 0)                   // checksum placeholder
        buf.put(sourceAddr.address, 0, 4).position(0)
        System.arraycopy(sourceAddr.address, 0, packet, 12, 4)
        System.arraycopy(destAddr.address, 0, packet, 16, 4)

        val ipChecksum = checksum(packet, 0, 20)
        buf.putShort(10, ipChecksum.toShort())

        // ---- UDP header ----
        val udpStart = 20
        buf.putShort(udpStart, sourcePort.toShort())
        buf.putShort(udpStart + 2, destPort.toShort())
        buf.putShort(udpStart + 4, udpLength.toShort())
        buf.putShort(udpStart + 6, 0) // checksum optional for UDP over IPv4 -> 0 = disabled

        System.arraycopy(payload, 0, packet, udpStart + 8, payload.size)

        return packet
    }

    /** حساب الـ Internet checksum القياسي (بيستخدم في IPv4 header) */
    fun checksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0
        var i = offset
        val end = offset + length
        while (i < end - 1) {
            sum += ((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)
            i += 2
        }
        if (i < end) {
            sum += (data[i].toInt() and 0xFF) shl 8
        }
        while (sum shr 16 != 0) {
            sum = (sum and 0xFFFF) + (sum shr 16)
        }
        return sum.inv() and 0xFFFF
    }
}
