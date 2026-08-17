package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.AppLevel
import com.digitalsaathi.app.data.AppState
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.BadgeChip
import com.digitalsaathi.app.ui.theme.PrimaryBlue

/** Emoji shown per level badge, matching the level's theme. */
private fun emojiFor(level: AppLevel): String = when (level.levelNumber) {
    1 -> "🧭"
    2 -> "🖱"
    3 -> "⌨"
    4 -> "📁"
    5 -> "🌐"
    6 -> "🔐"
    7 -> "🏆"
    else -> "⭐"
}

/**
 * Achievements screen: a summary card showing progress toward the next
 * level, then all 7 levels as badges — earned ones in full color, locked
 * ones greyed out with the XP still needed.
 */
@Composable
fun AchievementsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val state by progressRepository.stateFlow.collectAsState(initial = AppState())
    val totalLevels = AppLevel.values().size

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Achievements", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "🏆 ${state.currentLevel.levelNumber} of $totalLevels levels earned",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You're at Level ${state.currentLevel.levelNumber}: ${state.currentLevel.title}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
                val next = state.nextLevel
                if (next != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    AppProgressBar(percent = (state.levelProgressFraction * 100).toInt())
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${next.xpThreshold - state.totalXp} XP to Level ${next.levelNumber}: ${next.title}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "You've reached the top level! 🎉", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(AppLevel.values().toList()) { level ->
                val earned = state.totalXp >= level.xpThreshold
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BadgeChip(
                        emoji = emojiFor(level),
                        label = level.title,
                        earned = earned
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (earned) "Earned ✓" else "${level.xpThreshold} XP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (earned) Color(0xFF4CAF50) else Color.Gray
                    )
                }
            }
        }
    }
}
