package com.nurshield.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurshield.app.ui.components.NurRing
import com.nurshield.app.ui.theme.Gold
import com.nurshield.app.ui.theme.TextMuted
import kotlinx.coroutines.launch

private data class OnbSlide(val emoji: String, val title: String, val text: String)

private val slides = listOf(
    OnbSlide("🛡️", "ابدأ رحلتك نحو وضوح أكتر", "حماية هادئة تشتغل في الخلفية، من غير تعقيد ومن غير ما حد يحس."),
    OnbSlide("🔔", "تذكير يومي، مش وعظ", "رسائل قصيرة بتفكّرك بالفايدة، مش بتحاسبك."),
    OnbSlide("📈", "تابع تقدمك", "كل يوم بتصمد فيه بيضيف لسلسلتك — وبيقرّبك من نسخة أوضح منك.")
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val slide = slides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NurRing(progress = 0.7f, size = 120.dp) {
                    Text(slide.emoji, fontSize = 38.sp)
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    slide.title,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    slide.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(vertical = 20.dp)
        ) {
            repeat(slides.size) { i ->
                val active = pagerState.currentPage == i
                Box(
                    modifier = Modifier
                        .height(7.dp)
                        .width(if (active) 20.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (active) Gold else Gold.copy(alpha = 0.25f))
                )
            }
        }

        Button(
            onClick = {
                if (pagerState.currentPage < slides.lastIndex) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    onFinish()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF0B1D1A))
        ) {
            Text(
                if (pagerState.currentPage < slides.lastIndex) "التالي" else "ابدأ",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(onClick = onFinish) {
            Text("تخطي", color = TextMuted, fontSize = 12.sp)
        }
    }
}
