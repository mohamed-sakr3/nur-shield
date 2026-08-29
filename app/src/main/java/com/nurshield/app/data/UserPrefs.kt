package com.nurshield.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneOffset

private val Context.dataStore by preferencesDataStore(name = "nur_shield_prefs")

/**
 * كل بيانات المستخدم متخزنة محلياً بس على الجهاز (DataStore) —
 * مفيش أي حساب، مفيش إيميل، مفيش سيرفر بيتبعت له حاجة.
 *
 * التاريخ بيتحسب دايماً بتوقيت UTC عشان يوم التسجيل يفضل ثابت
 * حتى لو المستخدم غيّر التايم زون بتاع الجهاز.
 */
class UserPrefs(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val STREAK = intPreferencesKey("streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val LAST_CHECKIN_EPOCH_DAY = longPreferencesKey("last_checkin_epoch_day")
        val FIRST_USE_EPOCH_DAY = longPreferencesKey("first_use_epoch_day")
        // كل الأيام اللي اتسجل فيها check-in، متخزنة كـ epoch day (نص) — مصدر الحقيقة لشاشة الإحصائيات
        val CHECKIN_DAYS = stringSetPreferencesKey("checkin_days")
        val PROTECTION_ENABLED = stringPreferencesKey("protection_enabled") // "1" / "0"
        val ONBOARDING_DONE = stringPreferencesKey("onboarding_done")
        val MESSAGE_TONE = stringPreferencesKey("message_tone") // "RELIGIOUS" / "MOTIVATIONAL" / "BOTH"
        val NOTIFICATION_FREQUENCY_HOURS = intPreferencesKey("notification_frequency_hours")
    }

    private fun todayEpochDay(): Long = LocalDate.now(ZoneOffset.UTC).toEpochDay()

    val name: Flow<String> = context.dataStore.data.map { it[Keys.NAME] ?: "" }
    val streak: Flow<Int> = context.dataStore.data.map { it[Keys.STREAK] ?: 0 }
    val longestStreak: Flow<Int> = context.dataStore.data.map { it[Keys.LONGEST_STREAK] ?: 0 }
    val protectionEnabled: Flow<Boolean> = context.dataStore.data.map { (it[Keys.PROTECTION_ENABLED] ?: "1") == "1" }
    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { (it[Keys.ONBOARDING_DONE] ?: "0") == "1" }

    /** كل الأيام اللي اتسجل فيها المستخدم، كـ Set<Long> من epoch days */
    val checkedInDays: Flow<Set<Long>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.CHECKIN_DAYS] ?: emptySet()).mapNotNull { it.toLongOrNull() }.toSet()
    }

    val alreadyCheckedInToday: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_CHECKIN_EPOCH_DAY] == todayEpochDay()
    }

    /** أول يوم استخدم فيه المستخدم التطبيق — أساس حساب معدل الإنجاز الحقيقي */
    val firstUseEpochDay: Flow<Long?> = context.dataStore.data.map { it[Keys.FIRST_USE_EPOCH_DAY] }

    val messageTone: Flow<String> = context.dataStore.data.map { it[Keys.MESSAGE_TONE] ?: "RELIGIOUS" }
    val notificationFrequencyHours: Flow<Int> = context.dataStore.data.map { it[Keys.NOTIFICATION_FREQUENCY_HOURS] ?: 6 }

    suspend fun setMessageTone(tone: String) {
        context.dataStore.edit { it[Keys.MESSAGE_TONE] = tone }
    }

    suspend fun setNotificationFrequencyHours(hours: Int) {
        context.dataStore.edit { it[Keys.NOTIFICATION_FREQUENCY_HOURS] = hours }
    }

    suspend fun saveName(name: String) {
        context.dataStore.edit { it[Keys.NAME] = name }
    }

    suspend fun setOnboardingDone() {
        val today = todayEpochDay()
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = "1"
            if (prefs[Keys.FIRST_USE_EPOCH_DAY] == null) {
                prefs[Keys.FIRST_USE_EPOCH_DAY] = today
            }
        }
    }

    suspend fun setProtectionEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PROTECTION_ENABLED] = if (enabled) "1" else "0" }
    }

    /** بيتسجل مرة واحدة يومياً بس — لو المستخدم دوس تاني في نفس اليوم منغيرش حاجة */
    suspend fun checkInToday() {
        val today = todayEpochDay()
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_CHECKIN_EPOCH_DAY]
            if (lastDay == today) return@edit // اتسجل النهاردة خلاص

            val currentStreak = prefs[Keys.STREAK] ?: 0
            val newStreak = if (lastDay != null && lastDay == today - 1) currentStreak + 1 else 1
            val longest = prefs[Keys.LONGEST_STREAK] ?: 0

            prefs[Keys.STREAK] = newStreak
            prefs[Keys.LONGEST_STREAK] = maxOf(longest, newStreak)
            prefs[Keys.LAST_CHECKIN_EPOCH_DAY] = today

            val days = (prefs[Keys.CHECKIN_DAYS] ?: emptySet()).toMutableSet()
            days += today.toString()
            prefs[Keys.CHECKIN_DAYS] = days

            if (prefs[Keys.FIRST_USE_EPOCH_DAY] == null) {
                prefs[Keys.FIRST_USE_EPOCH_DAY] = today
            }
        }
    }

    suspend fun resetStreak() {
        context.dataStore.edit {
            it[Keys.STREAK] = 0
            it.remove(Keys.LAST_CHECKIN_EPOCH_DAY)
            // ملحوظة: سجل checkin_days التاريخي بيفضل زي ما هو — إعادة التعيين
            // بتصفّر السلسلة الحالية بس، مش تاريخ الإنجاز كله
        }
    }
}
