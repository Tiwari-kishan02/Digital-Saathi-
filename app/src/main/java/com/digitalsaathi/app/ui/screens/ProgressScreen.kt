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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.AppState
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.theme.AccentOrange
import com.digitalsaathi.app.ui.theme.PrimaryBlue
import com.digitalsaathi.app.ui.theme.SuccessGreen

/**
 * Progress screen: a hero summary card (level, XP, overall completion)
 * followed by a per-module breakdown list, each row using a colored icon
 * chip and its own progress bar so it's easy to scan at a glance.
 */
@Composable
fun ProgressScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val state by progressRepository.stateFlow.collectAsState(initial = AppState())

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Your Progress", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Hero summary card
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(AccentOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "${state.overallCompletionPercent}%", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Level ${state.currentLevel.levelNumber}: ${state.currentLevel.title}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "🔥 ${state.totalXp} XP earned", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Overall completion", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                AppProgressBar(percent = state.overallCompletionPercent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Module Breakdown",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ModuleId.values().toList()) { module ->
                val percent = state.progressFor(module)
                val complete = percent >= 100
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (complete) SuccessGreen.copy(alpha = 0.15f)
                                    else AccentOrange.copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(module.emoji, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(module.displayName, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(6.dp))
                            AppProgressBar(percent = percent, height = 6.dp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (complete) "✓" else "$percent%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (complete) SuccessGreen else Color.Gray
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
