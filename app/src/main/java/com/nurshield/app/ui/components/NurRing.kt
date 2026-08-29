package com.nurshield.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nurshield.app.ui.theme.BgDeep
import com.nurshield.app.ui.theme.Gold
import com.nurshield.app.ui.theme.GoldSoft

/**
 * حلقة النور — العنصر البصري المميز اللي بيتكرر في كل الشاشات
 * (أيقونة الحماية، عداد الـ streak). كل ما progress يزيد، الحلقة "بتنور" أكتر.
 *
 * @param progress من 0f (فاضية) لـ 1f (مكتملة بالكامل)
 */
@Composable
fun NurRing(
    progress: Float,
    size: Dp = 120.dp,
    ringWidth: Dp = 7.dp,
    content: @Composable () -> Unit
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    0f to Gold,
                    clamped to GoldSoft,
                    clamped to Color.White.copy(alpha = 0.06f),
                    1f to Color.White.copy(alpha = 0.06f)
                )
            )
            .padding(ringWidth),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(BgDeep),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
