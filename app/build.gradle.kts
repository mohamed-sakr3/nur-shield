// app/build.gradle.kts
import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// بيقرا بيانات التوقيع من local.properties (للبناء المحلي من جهازك)
// أو من متغيرات البيئة (لما GitHub Actions يبني نسخة الـ Release تلقائي) —
// أيهما موجود بيتاخد، فمحتاجش تغيّر حاجة بين الاتنين.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) load(FileInputStream(f))
}
fun signingProp(key: String): String? =
    System.getenv(key) ?: localProps.getProperty(key)

android {
    namespace = "com.nurshield.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.nurshield.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            val storeFilePath = signingProp("RELEASE_STORE_FILE")
            if (storeFilePath != null) {
                storeFile = file(storeFilePath)
                storePassword = signingProp("RELEASE_STORE_PASSWORD")
                keyAlias = signingProp("RELEASE_KEY_ALIAS")
                keyPassword = signingProp("RELEASE_KEY_PASSWORD")
            }
            // لو مفيش أي بيانات توقيع لسه (أول مرة تفتح المشروع)، الـ config
            // بيفضل فاضي والـ debug build بيشتغل عادي من غيره — التوقيع
            // بيبقى مطلوب بس وقت bundleRelease/assembleRelease.
        }
    }

    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")

    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // تخزين محلي بسيط للاسم والـ streak (من غير أي Backend)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // جدولة الإشعارات الدورية (الآيات/الرسائل التحفيزية)
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}
