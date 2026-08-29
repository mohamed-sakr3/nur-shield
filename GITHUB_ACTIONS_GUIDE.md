# من الكود لتطبيق حقيقي على جوالك — عن طريق GitHub Actions

مبنيش الـ APK بنفسي هنا لأن بيئة التنفيذ بتاعتي مالهاش Android SDK ولا
اتصال إنترنت. لكن ظبطتلك أتمتة (GitHub Actions) بتبني التطبيق تلقائياً
على سيرفرات جوجل المجانية، وانت بس بتنزّل الملف الجاهز. نفس الطريقة اللي
استخدمناها قبل كده في مشروع Block Blast Pro Max.

## المرحلة 1: تطبيق تجريبي على جوالك (خلال 5 دقايق، من غير أي مفتاح توقيع)

### 1) اعمل حساب GitHub (لو مالكش واحد)
https://github.com/signup

### 2) اعمل Repository جديد
- من github.com دوس **New repository**
- اسمه أي حاجة (مثلاً `nur-shield`)، خليه **Private** لو عايز، ودوس Create

### 3) ارفع المشروع
من جهازك (فك الـ zip الأول)، افتح Terminal جوه مجلد `nur-shield-app/` وشغّل:

```bash
git init
git add .
git commit -m "أول نسخة من Nur Shield"
git branch -M main
git remote add origin https://github.com/USERNAME/nur-shield.git
git push -u origin main
```

(استبدل `USERNAME` باسم حسابك، و GitHub هيديك رابط الـ repo بالظبط بعد
ما تعمله في خطوة 2)

### 4) استنى الـ Build يخلص
- روح لصفحة الـ repo بتاعك على GitHub → تاب **Actions**
- هتلاقي "Build Debug APK" شغّال لوحده (بياخد 3-5 دقايق أول مرة)
- لما يخلص وييجي ✅ أخضر، دوس عليه → هتلاقي في الآخر **Artifacts** →
  حمّل `nur-shield-debug-apk`

### 5) ثبّته على جوالك
- الملف اللي نزلته zip فيه `app-debug.apk` — انقله لجوالك (واتساب لنفسك،
  Google Drive، كابل USB... أي طريقة)
- على الجوال: افتح الملف ودوس تثبيت (Install)
- أندرويد هيقولك "من مصدر غير معروف" — سيبه، دوس **السماح بهذه المرة**
  (ده طبيعي لأي APK مش من Google Play)

**التطبيق دلوقتي شغال على جوالك فعلياً.** ده نسخة "debug" يعني مش موقّعة
بمفتاحك الرسمي، بس بتشتغل بنفس الوظائف 100% وكفاية للتجربة.

## المرحلة 2: النسخة الرسمية الموقّعة (لما تكون جاهز ترفع على Play Store)

### 1) اعمل مفتاح التوقيع
اتبع `SIGNING_KEY_STEPS.md` بالظبط (خطوة `keytool` اللي فيه)

### 2) حوّل الـ keystore لـ base64
```bash
base64 -i nur-shield-release.keystore -o keystore_base64.txt
```
(على ويندوز: `certutil -encode nur-shield-release.keystore keystore_base64.txt`)

### 3) ضيف الأسرار دي في GitHub
من صفحة الـ repo → **Settings → Secrets and variables → Actions → New
repository secret**، وضيف الأربعة دول واحد واحد:

| الاسم بالظبط | القيمة |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | محتوى ملف `keystore_base64.txt` كامل |
| `RELEASE_STORE_PASSWORD` | باسورد الـ keystore اللي اخترته |
| `RELEASE_KEY_ALIAS` | `nur_shield_key` (لو مغيرتوش) |
| `RELEASE_KEY_PASSWORD` | باسورد المفتاح اللي اخترته |

### 4) اعمل Tag وادفعه
```bash
git tag v1.0.0
git push origin v1.0.0
```

### 5) نزّل الـ AAB الموقّع
نفس فكرة المرحلة 1 — روح تاب **Actions**، هتلاقي "Build Signed Release
AAB" شغّال، ولما يخلص حمّل `nur-shield-release-aab` من الـ Artifacts.

الملف ده (`app-release.aab`) هو بالظبط اللي بترفعه في Google Play
Console → Production (أو Internal Testing الأول لو عايز تجرب قبل النشر
العام).

## لو الـ Build فشل
افتح تاب Actions → دوس على الـ run اللي فيه ❌ → هتلاقي الـ log بالظبط
فين المشكلة (غالباً بيكون خطوط ناقصة أو خطأ إملائي في الكود). ابعتلي
رسالة الخطأ وهساعدك أحلها.
