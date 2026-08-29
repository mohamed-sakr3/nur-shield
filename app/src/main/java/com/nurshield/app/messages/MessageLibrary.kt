package com.nurshield.app.messages

/**
 * مكتبة محتوى محلية بالكامل (مفيش API خارجي) — بتتحمّل مرة واحدة مع التطبيق.
 * كل حاجة هنا نصوص عامة (آيات قرآنية — نص ديني عام، وحكم/رسائل تحفيزية عامة)
 * مفيش فيها أي حقوق ملكية لمؤلف حي.
 */
enum class MessageCategory { RELIGIOUS, MOTIVATIONAL }

data class LibraryMessage(
    val category: MessageCategory,
    val text: String,
    val reference: String? = null // مثال: "سورة النور، آية 30"
)

object MessageLibrary {

    val religious: List<LibraryMessage> = listOf(
        LibraryMessage(MessageCategory.RELIGIOUS, "قُلْ لِّلْمُؤْمِنِينَ يَغُضُّوا مِنْ أَبْصَارِهِمْ وَيَحْفَظُوا فُرُوجَهُمْ ۚ ذَٰلِكَ أَزْكَىٰ لَهُمْ", "سورة النور، آية 30"),
        LibraryMessage(MessageCategory.RELIGIOUS, "وَالَّذِينَ إِذَا فَعَلُوا فَاحِشَةً أَوْ ظَلَمُوا أَنفُسَهُمْ ذَكَرُوا اللَّهَ فَاسْتَغْفَرُوا لِذُنُوبِهِمْ", "سورة آل عمران، آية 135"),
        LibraryMessage(MessageCategory.RELIGIOUS, "إِنَّ اللَّهَ يُحِبُّ التَّوَّابِينَ وَيُحِبُّ الْمُتَطَهِّرِينَ", "سورة البقرة، آية 222"),
        LibraryMessage(MessageCategory.RELIGIOUS, "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّهَا لَكَبِيرَةٌ إِلَّا عَلَى الْخَاشِعِينَ", "سورة البقرة، آية 45"),
        LibraryMessage(MessageCategory.RELIGIOUS, "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ", "سورة الزمر، آية 53"),
        LibraryMessage(MessageCategory.RELIGIOUS, "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا", "سورة الطلاق، آية 2"),
        LibraryMessage(MessageCategory.RELIGIOUS, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "سورة الشرح، آية 6")
    )

    val motivational: List<LibraryMessage> = listOf(
        LibraryMessage(MessageCategory.MOTIVATIONAL, "كل يوم بتصمد فيه، بتبني عادة جديدة. الاستمرارية أهم من الكمال."),
        LibraryMessage(MessageCategory.MOTIVATIONAL, "الانتكاسة مش نهاية الطريق — المهم ترجع تكمل من غير ما تحاسب نفسك بقسوة."),
        LibraryMessage(MessageCategory.MOTIVATIONAL, "قوتك مش في إنك ماتقعش، قوتك في إنك تقوم تاني."),
        LibraryMessage(MessageCategory.MOTIVATIONAL, "كل لحظة بتقاوم فيها، بتقوّي إرادتك أكتر من اللي فاتت."),
        LibraryMessage(MessageCategory.MOTIVATIONAL, "الوقت اللي بتوفره من عادة سلبية، بيتحول لطاقة تقدر توجهها لحاجة بتفيدك."),
        LibraryMessage(MessageCategory.MOTIVATIONAL, "أنت مش لوحدك في الرحلة دي — ملايين بيمروا بنفس التحدي وبينجحوا."),
        LibraryMessage(MessageCategory.MOTIVATIONAL, "التقدم مش خط مستقيم، وده طبيعي. استمر.")
    )

    fun forTone(tone: String): List<LibraryMessage> = when (tone) {
        "RELIGIOUS" -> religious
        "MOTIVATIONAL" -> motivational
        else -> religious + motivational // "BOTH"
    }

    fun randomFor(tone: String): LibraryMessage = forTone(tone).random()

    /** رسالة ثابتة طول اليوم (مش بتتغير كل ما الشاشة تتفتح) — بتتحدد حسب رقم اليوم */
    fun messageOfDay(tone: String, epochDay: Long): LibraryMessage {
        val list = forTone(tone)
        val index = (epochDay % list.size).toInt().let { if (it < 0) it + list.size else it }
        return list[index]
    }
}
