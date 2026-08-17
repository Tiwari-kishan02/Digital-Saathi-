package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.AppState
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.ModuleCard
import com.digitalsaathi.app.ui.theme.AccentOrange

@Composable
fun DashboardScreen(
    progressRepository: ProgressRepository,
    onModuleClick: (String) -> Unit,
    onProgressClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onHelpClick: () -> Unit
) {
    val state by progressRepository.stateFlow.collectAsState(initial = AppState())

    Scaffold(
        bottomBar = {
            // A real Material3 NavigationBar instead of a cramped TextButton
            // row -- fixes layout wrapping and looks like a proper app.
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = onProgressClick,
                    icon = { Icon(Icons.Filled.Insights, contentDescription = null) },
                    label = { Text("Progress") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onAchievementsClick,
                    icon = { Icon(Icons.Filled.EmojiEvents, contentDescription = null) },
                    label = { Text("Achievements") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onHelpClick,
                    icon = { Icon(Icons.Filled.HelpOutline, contentDescription = null) },
                    label = { Text("Help") }
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {

            // Top bar: logo + XP counter
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Digital Saathi", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Surface(
                    color = AccentOrange.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "🔥 ${state.totalXp} XP",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Current level card + progress toward next level
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val current = state.currentLevel
                    val next = state.nextLevel
                    Text(
                        text = "Level ${current.levelNumber}: ${current.title}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AppProgressBar(percent = (state.levelProgressFraction * 100).toInt())
                    if (next != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${next.xpThreshold - state.totalXp} XP to Level ${next.levelNumber}: ${next.title}",
                            fontSize = 12.sp
                        )
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Max level reached! 🎉", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Module grid — 2 columns, all 10 modules from AppState.ModuleId
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(ModuleId.values().toList()) { module ->
                    ModuleCard(
                        emoji = module.emoji,
                        title = module.displayName,
                        progressPercent = state.progressFor(module),
                        locked = false, // free exploration — see NavGraph comment
                        onClick = { onModuleClick(module.id) }
                    )
                }
            }
        }
    }
}
