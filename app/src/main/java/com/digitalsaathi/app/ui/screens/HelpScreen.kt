package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.ui.theme.AccentOrange

private data class HelpItem(val emoji: String, val title: String, val description: String)

private val HELP_ITEMS = listOf(
    HelpItem("🏠", "Dashboard", "This is the main screen. Tap any colorful card to start that lesson."),
    HelpItem("📖", "Lessons", "Each module starts with a short lesson, then a fun activity or game."),
    HelpItem("✅", "Feedback", "After each answer, you'll see 'Great job!' or 'Try again!' right away."),
    HelpItem("🔥", "XP and Levels", "Finishing a module earns XP. Collect enough XP to reach a new level!"),
    HelpItem("📊", "Progress", "Tap 'Progress' on the Dashboard to see how much of the app you've completed."),
    HelpItem("🏆", "Achievements", "Tap 'Achievements' to see all the levels you've unlocked."),
    HelpItem("🔁", "Retry Anytime", "You can revisit any module to practice again, even after finishing it.")
)

/** A simple, always-available guide explaining how the app works. */
@Composable
fun HelpScreen(onBackClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Help", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "New here? This quick guide explains how Digital Saathi works.",
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(HELP_ITEMS) { item ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AccentOrange.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.emoji, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(item.description, fontSize = 13.sp)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
