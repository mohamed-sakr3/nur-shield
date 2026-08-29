package com.nurshield.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurshield.app.ui.theme.*

data class StatsUiState(
    val currentStreak: Int,
    val longestStreak: Int,
    val completionRatePercent: Int,
    /** true = يوم كان فيه تسجيل، null = يوم لسه ما جاش، false = يوم فات من غير تسجيل */
    val monthDays: List<Boolean?>,
    val todayMessage: String
)

@Composable
fun StatsScreen(state: StatsUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Text("رحلتك", style = MaterialTheme.typography.headlineMedium)
        Text("تابع تقدمك يوم بيوم", fontSize = 11.sp, color = TextMuted)

        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatBox("${state.currentStreak}", "يوم حالي", Modifier.weight(1f))
            StatBox("${state.longestStreak}", "أطول سلسلة", Modifier.weight(1f))
            StatBox("${state.completionRatePercent}%", "معدل الإنجاز", Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.height(160.dp)
        ) {
            items(state.monthDays.size) { index ->
                val done = state.monthDays[index]
                val bg = when (done) {
                    true -> Gold
                    false -> Color.White.copy(alpha = 0.04f)
                    null -> Color.White.copy(alpha = 0.04f)
                }
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${index + 1}", fontSize = 9.sp, color = if (done == true) BgDeep else TextMuted)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgPanel2)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📖", fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text(state.todayMessage, fontSize = 11.sp, color = GoldSoft, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgPanel2)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontSize = 18.sp, color = GoldSoft, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 10.sp, color = TextMuted)
    }
}
