package com.nurshield.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurshield.app.ui.components.NurRing
import com.nurshield.app.ui.theme.*

data class HomeUiState(
    val userName: String,
    val streak: Int,
    val protectionEnabled: Boolean,
    val todayMessage: String,
    val alreadyCheckedInToday: Boolean
)

@Composable
fun HomeScreen(
    state: HomeUiState,
    onCheckIn: () -> Unit,
    onToggleProtection: (Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "أهلاً، ${state.userName} 👋",
                style = MaterialTheme.typography.titleMedium
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(BgPanel2)
                    .then(Modifier),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onOpenSettings) {
                    Text("🛡️", fontSize = 16.sp)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // بطاقة الـ streak
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(BgPanel2)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NurRing(progress = (state.streak % 30) / 30f, size = 118.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.streak}", style = MaterialTheme.typography.headlineLarge, color = GoldSoft)
                    Text("يوم متتالي", fontSize = 10.sp, color = TextMuted)
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onCheckIn,
                enabled = !state.alreadyCheckedInToday,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color(0xFF08150F))
            ) {
                Text(
                    if (state.alreadyCheckedInToday) "✓ اتسجل النهاردة" else "✓ سجّل يومك",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // حالة الحماية
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgPanel2)
                .padding(horizontal = 15.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.protectionEnabled) Green else TextMuted)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    if (state.protectionEnabled) "الحماية شغالة" else "الحماية متوقفة",
                    fontSize = 13.sp
                )
            }
            Switch(
                checked = state.protectionEnabled,
                onCheckedChange = onToggleProtection,
                colors = SwitchDefaults.colors(checkedTrackColor = Green)
            )
        }

        Spacer(Modifier.height(14.dp))

        // رسالة اليوم
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgPanel2)
                .padding(15.dp)
        ) {
            Text("💬", fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("رسالة اليوم", style = MaterialTheme.typography.titleMedium, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(state.todayMessage, fontSize = 11.sp, color = TextMuted, lineHeight = 17.sp)
            }
        }
    }
}
