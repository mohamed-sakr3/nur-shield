# خدمة الحجب — Local VPN + DNS Filtering

## الفكرة باختصار
التطبيق بينشئ VPN محلي بالكامل (مفيش سيرفر خارجي بتاعنا في النص). أي جهاز
يفعّل الحماية، كل استعلامات الـ DNS بتتحول تلقائي لسيرفر **CleanBrowsing
Family Filter**، اللي بيرجع NXDOMAIN أو IP محجوب لأي موقع إباحي — بغض النظر
عن المتصفح أو التطبيق المستخدم.

## الملفات
| الملف | الوظيفة |
|---|---|
| `FilterDns.kt` | عناوين سيرفرات DNS الآمنة |
| `PacketUtil.kt` | قراءة/بناء حزم IPv4 و UDP يدوياً |
| `ProtectionVpnService.kt` | الخدمة الأساسية: بتنشئ الـ tun، تعترض DNS، وتعمل NAT بسيط لباقي UDP |
| `VpnController.kt` | Helper لتشغيل/إيقاف الخدمة من الواجهة |

## خطوات التشغيل من الـ UI
```kotlin
val launcher = rememberLauncherForActivityResult(
    ActivityResultContracts.StartActivityForResult()
) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
        VpnController.start(context)
    }
}

Button(onClick = {
    val intent = VpnController.prepareIntent(context)
    if (intent != null) launcher.launch(intent) else VpnController.start(context)
}) {
    Text("فعّل الحماية")
}
```

أول مرة، أندرويد هيطلّع Dialog نظامي (مش من التطبيق) بيقول "هل تسمح لـ Nur
Shield بإعداد اتصال VPN؟" — ده جزء أساسي من نظام أندرويد ومينفعش يتخطى، وده
كمان بيريح جوجل وقت المراجعة لأنه شفاف 100% قدام المستخدم.

## تحديث مهم: إزاي بنتجنب مشكلة "الإنترنت بيقف"
النسخة الأولى من الكود كانت بتوجّه *كل* حركة الجهاز (0.0.0.0/0) للـ tun،
وده كان بيحتاج نبني NAT كامل لـ TCP بإيدنا — وده معقد جداً وخطر (أي خطأ
بسيط فيه بيوقف الإنترنت بالكامل، وكتابته من غير اختبار حقيقي على جهاز
مش حاجة نقدر نضمنها).

**الحل الصح اللي الكود دلوقتي بيستخدمه:** بدل التوجيه الشامل، بنوجّه
Routes ضيقة (`/32`) بس لعناوين سيرفرات الفلترة نفسها (`FilterDns.PRIMARY`
و`FilterDns.SECONDARY`). النتيجة:
- استعلامات DNS بس هي اللي بتدخل الـ tun بتاعنا وتتحول لسيرفر الفلترة.
- أي حركة تانية (تصفح، تطبيقات، TCP بالكامل) بتفضل ماشية عادي على الشبكة
  الحقيقية من غير ما تلمس الـ tun خالص — **الإنترنت ميقفش أبداً**، ومفيش
  أي NAT محتاجين نكتبه أو نختبره.
- ده نفس المبدأ اللي بتستخدمه تطبيقات "DNS Changer" المعروفة على جوجل بلاي،
  ومبني على سلوك موثّق لـ `VpnService.Builder.addRoute` (بس الحركة اللي
  بتطابق route متضاف هي اللي بتتوجّه للـ tun).

**حدود الطريقة دي (بصراحة):** أي تطبيق بيستخدم DNS-over-HTTPS (زي كروم لو
فعّلها المستخدم يدوي) أو IP مباشر بدل الدومين هيتخطى الفلترة، لأنه مش
بيعدي على استعلام DNS عادي. ده قيد معروف وموجود في كل تطبيقات فلترة الـ
DNS تقريباً — الحل الكامل ليه محتاج مكتبة NAT كاملة زي tun2socks اللي
بتتطلب بناء native (NDK/Go) مش حاجة تتضاف بسطر Gradle واحد، فمش حطيناها
في النسخة دي عشان منديكش كود مش مضمون شغله.

## بنية تطبيق الـ Compose

```
app/src/main/java/com/nurshield/app/
├── MainActivity.kt              نقطة الدخول — بيحمّل الـ Theme والـ NavGraph
├── data/
│   └── UserPrefs.kt             تخزين محلي (DataStore): الاسم، الـ streak، حالة الحماية
├── nav/
│   └── NavGraph.kt              التنقل بين الشاشات + ربطها بـ UserPrefs
├── ui/
│   ├── theme/                   الألوان (Color.kt) والخطوط (Type.kt) والـ Theme
│   ├── components/
│   │   └── NurRing.kt           العنصر البصري المميز (حلقة النور) المستخدم في كل مكان
│   └── screens/
│       ├── OnboardingScreen.kt
│       ├── NameEntryScreen.kt
│       ├── HomeScreen.kt
│       ├── StatsScreen.kt
│       └── SettingsScreen.kt
└── vpn/                         خدمة الحجب (راجع الجزء الأول من الملف ده)
```

### خطوة لازم تعملها قبل أول build
حمّل خطوط **Tajawal** (Bold + Black) و**Cairo** (Regular + Medium) من Google
Fonts وحطهم في `app/src/main/res/font/` بالأسماء دي بالظبط:
`tajawal_bold.ttf` · `tajawal_black.ttf` · `cairo_regular.ttf` · `cairo_medium.ttf`
(بدون الخطوات دي الكود مش هيعمل build لأنه بيشاور على `R.font.tajawal_bold` ...إلخ).

### حالة كل شاشة دلوقتي
- **Onboarding / تسجيل الاسم / الرئيسية / الإحصائيات / الإعدادات**: شغالين بالكامل ومتصلين بـ `UserPrefs`، كل حاجة بتواريخ حقيقية.
- **الآيات والرسائل التحفيزية**: مكتبة محلية كاملة (`messages/MessageLibrary.kt`) — مفيش أي API خارجي.

## نظام الآيات والرسائل + الإشعارات

| الملف | الوظيفة |
|---|---|
| `messages/MessageLibrary.kt` | مكتبة محلية بالآيات القرآنية والرسائل التحفيزية |
| `messages/MessageNotificationWorker.kt` | WorkManager Worker بيختار رسالة ويطلّع إشعار بيها |
| `messages/MessageNotificationScheduler.kt` | بيجدول/يعيد جدولة الإشعار حسب التكرار المختار |

- **الرسالة بتتغير حسب اليوم مش عشوائي كل مرة** — `messageOfDay()` بتحدد نفس
  الرسالة طول اليوم في الشاشة الرئيسية وشاشة الإحصائيات، وبعدين يوم جديد
  يجيب رسالة تانية. الإشعار نفسه (`MessageNotificationWorker`) بيختار
  رسالة عشوائية في كل تشغيل — ده مقصود عشان ميبقاش متطابق مع اللي في الشاشة بالظبط.
- **النبرة (ديني/تحفيزي/الاتنين)** والـ **تكرار الإشعار** بيتسجلوا في
  `UserPrefs` وبيتعاد جدولة الـ WorkManager تلقائي أول ما المستخدم يغيّرهم
  من شاشة الإعدادات.
- **صلاحية الإشعارات على أندرويد 13+**: `MainActivity` بيطلبها Runtime
  تلقائي أول ما التطبيق يفتح (مش بس سطر في الـ Manifest، لأن ده لوحده مبيكفيش
  من API 33).
- **لو الحماية (VPN) اتقفلت**: نظام الإشعارات ده منفصل تماماً عنها ومستمر
  في الشغل حتى لو المستخدم قفل الفلترة مؤقتاً — وده مقصود لأن التذكير
  والتحفيز مفيدين بغض النظر عن حالة الحجب.

## قبل ما ترفعه على جوجل — Checklist نهائي

المشروع دلوقتي كامل تقنياً (VPN + الشاشات + الـ streak + الإشعارات +
Manifest حقيقي + BootReceiver + أيقونة). الحاجات الباقية دي مش كود —
دي خطوات لازم تعملها إنت بنفسك:

1. **خطوط Tajawal/Cairo**: نزّلهم وحطهم في `res/font/` (تفاصيل فوق).
2. **أيقونة التطبيق**: عملنا نسخة Vector بسيطة (`ic_launcher_foreground/background.xml`)
   تكفي للتجربة، لكن للنشر الرسمي الأفضل تستخدم Image Asset Studio جوه
   Android Studio (Right-click على `res` → New → Image Asset) عشان يولّد
   كل الأحجام (mipmap-hdpi, xhdpi...) بجودة أعلى.
3. **سياسة الخصوصية**: مسودة كاملة في `PRIVACY_POLICY.md` — لازم ترفعها
   على رابط عام (GitHub Pages مجاني وسهل) وتحطه في Google Play Console.
   **جوجل بيرفض أي تطبيق فيه VpnService من غير الرابط ده.**
4. **مفتاح التوقيع (Signing Key)**: لسه محتاج تعمل `keystore` بتاعك
   وتربطه بـ `app/build.gradle.kts` (`signingConfigs`) قبل أي Release build —
   ده حاجة شخصية لازم تتعمل من عندك (Android Studio → Build → Generate
   Signed Bundle).
5. **نموذج إفصاح الـ VPN عند جوجل**: Play Console بيطلب استبيان إضافي
   لأي تطبيق بيستخدم `VpnService` (Data Safety section + VPN policy
   declaration) — هتلاقيه وقت رفع التطبيق.
6. **اختبار حقيقي على جهاز**: خصوصاً موافقة الـ VPN Dialog، وسلوك
   BootReceiver بعد إعادة تشغيل فعلية للجهاز — الاتنين مينفعش يتجربوا
   على المحاكي بسهولة زي الجهاز الحقيقي.

## ليه الطريقة دي هتعدي عند جوجل بسهولة؟
- مفيش أي بيانات تصفح بتتبعت لسيرفر بتاعنا — كل حاجة بتتوجه مباشرة من
  الجهاز لسيرفر DNS معروف وموثوق.
- الـ VPN permission واضح والغرض منه معلن (Family/Content Filter)، وده أحد
  الاستخدامات المسموحة رسمياً لـ `VpnService` في Google Play Policy.
- لو حبيت تزود شفافية أكتر قدام جوجل، تقدر تضيف في وصف التطبيق إنه
  "Parental Control / Content Filter" بشكل واضح.
