package com.nurshield.app.vpn

/**
 * سيرفرات DNS جاهزة بتعمل فلترة للمحتوى الإباحي على مستوى الشبكة.
 * الفلترة نفسها بتحصل عند مزوّد الـ DNS (مش إحنا بنعمل blocklist محلي) —
 * ده بيخلي شغلنا بسيط جداً: إحنا بس بنجبر كل طلبات الـ DNS إنها تعدي
 * على السيرفرات دي بدل السيرفر الافتراضي بتاع الشبكة.
 */
object FilterDns {
    // CleanBrowsing – Family Filter (بيحجب إباحي + يفعّل SafeSearch تلقائي)
    const val PRIMARY = "185.228.168.168"
    const val SECONDARY = "185.228.169.168"

    // بديل: AdGuard Family Protection DNS
    // const val PRIMARY = "94.140.14.15"
    // const val SECONDARY = "94.140.15.16"
}
