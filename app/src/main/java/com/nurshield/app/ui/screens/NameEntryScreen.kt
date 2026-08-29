package com.nurshield.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nurshield.app.ui.theme.BgPanel2
import com.nurshield.app.ui.theme.Gold
import com.nurshield.app.ui.theme.GoldSoft
import com.nurshield.app.ui.theme.LineColor
import com.nurshield.app.ui.theme.TextMuted

@Composable
fun NameEntryScreen(onDone: (String) -> Unit) {
    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("✨", fontSize = 44.sp)
        Spacer(Modifier.height(14.dp))
        Text("إزاي هنناديك؟", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "مفيش إيميل ولا باسورد — بس اسمك، وهيفضل محفوظ على جهازك بس.",
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("اكتب اسمك هنا...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = BgPanel2,
                focusedContainerColor = BgPanel2,
                focusedIndicatorColor = Gold,
                unfocusedIndicatorColor = LineColor,
                focusedTextColor = GoldSoft,
                unfocusedTextColor = GoldSoft
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Text("🔒 بياناتك متسجلش على أي سيرفر خارجي", fontSize = 11.sp, color = TextMuted)

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { if (name.isNotBlank()) onDone(name.trim()) },
            enabled = name.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF0B1D1A))
        ) {
            Text("ابدأ الحماية", fontWeight = FontWeight.Bold)
        }
    }
}
