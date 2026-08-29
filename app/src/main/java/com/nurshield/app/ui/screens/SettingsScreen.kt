package com.nurshield.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurshield.app.ui.theme.*

enum class MessageTone { RELIGIOUS, MOTIVATIONAL, BOTH }

data class SettingsUiState(
    val userName: String,
    val protectionEnabled: Boolean,
    val notificationFrequencyLabel: String,
    val messageTone: MessageTone
)

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onToggleProtection: (Boolean) -> Unit,
    onChangeFrequency: () -> Unit,
    onChangeTone: (MessageTone) -> Unit,
    onResetStreak: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        Text("الإعدادات", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(18.dp))

        SectionLabel("الحماية")
        SettingsRow(icon = "🛡️", label = "تفعيل الفلترة", trailing = {
            Switch(
                checked = state.protectionEnabled,
                onCheckedChange = onToggleProtection,
                colors = SwitchDefaults.colors(checkedTrackColor = Green)
            )
        })

        SectionLabel("الإشعارات")
        SettingsRow(icon = "⏰", label = "التكرار", sublabel = state.notificationFrequencyLabel, onClick = onChangeFrequency)

        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BgPanel2)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToneChip("ديني", state.messageTone == MessageTone.RELIGIOUS) { onChangeTone(MessageTone.RELIGIOUS) }
            ToneChip("تحفيزي", state.messageTone == MessageTone.MOTIVATIONAL) { onChangeTone(MessageTone.MOTIVATIONAL) }
            ToneChip("الاتنين", state.messageTone == MessageTone.BOTH) { onChangeTone(MessageTone.BOTH) }
        }

        SectionLabel("الحساب")
        SettingsRow(icon = "👤", label = "الاسم", sublabel = state.userName)
        SettingsRow(icon = "🔄", label = "إعادة تعيين السلسلة", onClick = onResetStreak)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontSize = 10.5.sp,
        color = Gold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 14.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: String,
    label: String,
    sublabel: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val base = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(BgPanel2)

    Row(
        modifier = if (onClick != null) base.clickable(onClick = onClick) else base,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(icon, fontSize = 15.sp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, fontSize = 12.sp)
                if (sublabel != null) {
                    Text(sublabel, fontSize = 9.5.sp, color = TextMuted)
                }
            }
        }
        Box(modifier = Modifier.padding(end = 14.dp)) {
            when {
                trailing != null -> trailing()
                onClick != null -> Text("‹", color = TextMuted, fontSize = 14.sp)
            }
        }
    }
    Spacer(Modifier.height(9.dp))
}

@Composable
private fun ToneChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) Gold else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 10.sp,
            color = if (active) BgDeep else TextMuted,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        )
    }
}
