package com.nurshield.app.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nurshield.app.data.UserPrefs
import com.nurshield.app.messages.MessageLibrary
import com.nurshield.app.messages.MessageNotificationScheduler
import com.nurshield.app.ui.screens.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

private object Routes {
    const val ONBOARDING = "onboarding"
    const val NAME_ENTRY = "name_entry"
    const val HOME = "home"
    const val STATS = "stats"
    const val SETTINGS = "settings"
}

@Composable
fun NurShieldNavGraph() {
    val context = LocalContext.current
    val prefs = remember { UserPrefs(context) }
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val onboardingDone = prefs.onboardingDone.first()
        val name = prefs.name.first()
        startDestination = when {
            !onboardingDone -> Routes.ONBOARDING
            name.isBlank() -> Routes.NAME_ENTRY
            else -> Routes.HOME
        }

        // نظبط جدول الإشعارات على أول ما التطبيق يفتح، حسب آخر تفضيل محفوظ
        // (لو أول مرة، القيمة الافتراضية هتبقى كل 6 ساعات)
        val savedFrequency = prefs.notificationFrequencyHours.first()
        MessageNotificationScheduler.schedule(context, savedFrequency)
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in listOf(Routes.HOME, Routes.STATS, Routes.SETTINGS)) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = { navController.navigate(Routes.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("الرئيسية") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.STATS,
                        onClick = { navController.navigate(Routes.STATS) },
                        icon = { Icon(Icons.Default.Info, contentDescription = null) },
                        label = { Text("رحلتك") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = { navController.navigate(Routes.SETTINGS) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("الإعدادات") }
                    )
                }
            }
        }
    ) { padding ->
        if (startDestination == null) return@Scaffold // لسه بنقرا الحالة المحفوظة

        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(onFinish = {
                    scope.launch {
                        prefs.setOnboardingDone()
                        navController.navigate(Routes.NAME_ENTRY) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                })
            }

            composable(Routes.NAME_ENTRY) {
                NameEntryScreen(onDone = { name ->
                    scope.launch {
                        prefs.saveName(name)
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.NAME_ENTRY) { inclusive = true }
                        }
                    }
                })
            }

            composable(Routes.HOME) {
                HomeRoute(prefs = prefs, onOpenSettings = { navController.navigate(Routes.SETTINGS) })
            }

            composable(Routes.STATS) {
                StatsRoute(prefs = prefs)
            }

            composable(Routes.SETTINGS) {
                SettingsRoute(prefs = prefs)
            }
        }
    }
}

/**
 * كل Route هنا بتربط الشاشة (اللي مالهاش أي منطق جوه) بالـ UserPrefs
 * (مصدر الحقيقة المحلي). الأمثلة دي مبسّطة — في مشروع حقيقي تتحول
 * لـ ViewModel لكل شاشة بدل ما تتحط جوه الـ NavGraph مباشرة.
 */
@Composable
private fun HomeRoute(prefs: UserPrefs, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val name by prefs.name.collectAsState(initial = "")
    val streak by prefs.streak.collectAsState(initial = 0)
    val protectionEnabled by prefs.protectionEnabled.collectAsState(initial = true)
    val checkedInToday by prefs.alreadyCheckedInToday.collectAsState(initial = false)
    val tone by prefs.messageTone.collectAsState(initial = "RELIGIOUS")
    val scope = rememberCoroutineScope()

    val todayEpoch = remember { LocalDate.now(ZoneOffset.UTC).toEpochDay() }
    val todayMessage = remember(tone, todayEpoch) {
        val msg = MessageLibrary.messageOfDay(tone, todayEpoch)
        if (msg.reference != null) "${msg.text} — ${msg.reference}" else msg.text
    }

    HomeScreen(
        state = HomeUiState(
            userName = name,
            streak = streak,
            protectionEnabled = protectionEnabled,
            todayMessage = todayMessage,
            alreadyCheckedInToday = checkedInToday
        ),
        onCheckIn = { scope.launch { prefs.checkInToday() } },
        onToggleProtection = { enabled ->
            scope.launch { prefs.setProtectionEnabled(enabled) }
            // ملحوظة: تشغيل الـ VPN الفعلي محتاج إذن النظام (VpnService.prepare) الأول —
            // راجع VpnController.kt وREADME الخاص بخدمة الحجب لتفاصيل شاشة الموافقة.
            if (enabled) com.nurshield.app.vpn.VpnController.start(context)
            else com.nurshield.app.vpn.VpnController.stop(context)
        },
        onOpenSettings = onOpenSettings
    )
}

@Composable
private fun StatsRoute(prefs: UserPrefs) {
    val streak by prefs.streak.collectAsState(initial = 0)
    val longest by prefs.longestStreak.collectAsState(initial = 0)
    val checkedInDays by prefs.checkedInDays.collectAsState(initial = emptySet())
    val firstUseDay by prefs.firstUseEpochDay.collectAsState(initial = null)
    val tone by prefs.messageTone.collectAsState(initial = "RELIGIOUS")

    val today = LocalDate.now(ZoneOffset.UTC)
    val todayEpoch = today.toEpochDay()
    val yearMonth = YearMonth.from(today)

    val monthDays: List<Boolean?> = (1..yearMonth.lengthOfMonth()).map { day ->
        val epoch = yearMonth.atDay(day).toEpochDay()
        when {
            epoch > todayEpoch -> null // يوم لسه ما جاش
            checkedInDays.contains(epoch) -> true
            else -> false
        }
    }

    val totalDaysTracked = firstUseDay?.let { (todayEpoch - it + 1).coerceAtLeast(1) } ?: 1
    val completionRate = ((checkedInDays.size * 100) / totalDaysTracked).coerceIn(0, 100)

    val todayMessage = remember(tone, todayEpoch) {
        val msg = MessageLibrary.messageOfDay(tone, todayEpoch)
        if (msg.reference != null) "${msg.text} — ${msg.reference}" else msg.text
    }

    StatsScreen(
        state = StatsUiState(
            currentStreak = streak,
            longestStreak = longest,
            completionRatePercent = completionRate,
            monthDays = monthDays,
            todayMessage = todayMessage
        )
    )
}

@Composable
private fun SettingsRoute(prefs: UserPrefs) {
    val context = LocalContext.current
    val name by prefs.name.collectAsState(initial = "")
    val protectionEnabled by prefs.protectionEnabled.collectAsState(initial = true)
    val toneRaw by prefs.messageTone.collectAsState(initial = "RELIGIOUS")
    val frequencyHours by prefs.notificationFrequencyHours.collectAsState(initial = 6)
    val scope = rememberCoroutineScope()

    val tone = when (toneRaw) {
        "MOTIVATIONAL" -> MessageTone.MOTIVATIONAL
        "BOTH" -> MessageTone.BOTH
        else -> MessageTone.RELIGIOUS
    }

    SettingsScreen(
        state = SettingsUiState(
            userName = name,
            protectionEnabled = protectionEnabled,
            notificationFrequencyLabel = "كل $frequencyHours ساعات",
            messageTone = tone
        ),
        onToggleProtection = { enabled -> scope.launch { prefs.setProtectionEnabled(enabled) } },
        onChangeFrequency = {
            // بتلف بين 3 خيارات بسيطة كل ما المستخدم يدوس — من غير Picker إضافي
            val next = when (frequencyHours) {
                6 -> 12
                12 -> 24
                else -> 6
            }
            scope.launch { prefs.setNotificationFrequencyHours(next) }
            MessageNotificationScheduler.schedule(context, next)
        },
        onChangeTone = { newTone ->
            val toneStr = when (newTone) {
                MessageTone.RELIGIOUS -> "RELIGIOUS"
                MessageTone.MOTIVATIONAL -> "MOTIVATIONAL"
                MessageTone.BOTH -> "BOTH"
            }
            scope.launch { prefs.setMessageTone(toneStr) }
        },
        onResetStreak = { scope.launch { prefs.resetStreak() } }
    )
}
