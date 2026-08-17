package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.FeedbackDialog
import com.digitalsaathi.app.ui.theme.PrimaryBlue
import kotlinx.coroutines.launch

/** The guided steps a student must complete on the simulated desktop. */
private enum class DesktopStep { OPEN_ICON, MAXIMIZE, MINIMIZE, CLOSE, DONE }

/**
 * Module 4: Basic Desktop Skills.
 * A simulated desktop (icons, taskbar, a window that can be opened,
 * minimized, maximized, and closed) so students practice these actions
 * without needing a real computer.
 */
@Composable
fun DesktopSkillsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var step by remember { mutableStateOf(DesktopStep.OPEN_ICON) }
    var windowOpen by remember { mutableStateOf(false) }
    var windowMaximized by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val progressPercent = when (step) {
        DesktopStep.OPEN_ICON -> 0
        DesktopStep.MAXIMIZE -> 25
        DesktopStep.MINIMIZE -> 50
        DesktopStep.CLOSE -> 75
        DesktopStep.DONE -> 100
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Desktop Skills", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "What is the desktop?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "The desktop is the main screen you see when " +
                                "a computer starts. It has icons for opening " +
                                "apps, and a taskbar at the bottom. Let's " +
                                "practice opening, maximizing, minimizing, " +
                                "and closing a window.",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val instruction = when (step) {
                DesktopStep.OPEN_ICON -> "Tap the 📄 Notes icon to open the app."
                DesktopStep.MAXIMIZE -> "Tap the ▢ button to maximize the window."
                DesktopStep.MINIMIZE -> "Tap the ➖ button to minimize the window."
                DesktopStep.CLOSE -> "Tap the ✕ button to close the window."
                DesktopStep.DONE -> "You've completed all desktop actions!"
            }
            Text(text = instruction, fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated desktop area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryBlue.copy(alpha = 0.15f))
            ) {
                // Desktop icon
                if (!windowOpen) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .clickable {
                                if (step == DesktopStep.OPEN_ICON) {
                                    windowOpen = true
                                    feedback = true to "Great job! The app opened."
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📄", fontSize = 32.sp)
                        Text("Notes", fontSize = 12.sp)
                    }
                }

                // Simulated window
                if (windowOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (windowMaximized) 1f else 0.75f)
                            .fillMaxHeight(if (windowMaximized) 1f else 0.7f)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Title bar with window controls
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PrimaryBlue)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Notes", color = Color.White, fontSize = 13.sp)
                                Row {
                                    IconButton(
                                        onClick = {
                                            if (step == DesktopStep.MAXIMIZE) {
                                                windowMaximized = true
                                                feedback = true to "Nice! You maximized the window."
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Filled.CropSquare, contentDescription = "Maximize", tint = Color.White)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (step == DesktopStep.MINIMIZE) {
                                                windowOpen = false
                                                feedback = true to "Good! You minimized the window."
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Minimize", tint = Color.White)
                                    }
                                    IconButton(
                                        onClick = {
                                            if (step == DesktopStep.CLOSE) {
                                                windowOpen = false
                                                feedback = true to "You closed the window."
                                            }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                Text("This is a simple Notes window.", fontSize = 14.sp)
                            }
                        }
                    }
                }

                // Taskbar
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(PrimaryBlue.copy(alpha = 0.9f))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (windowOpen || step == DesktopStep.MINIMIZE && !windowOpen) "🗂 Notes" else "Taskbar",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            AppProgressBar(percent = progressPercent)
        }

        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.DESKTOP_SKILLS,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = step == DesktopStep.DONE,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
        ) {
            Text(text = "Mark Module Complete", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    feedback?.let { (isSuccess, message) ->
        FeedbackDialog(
            isSuccess = isSuccess,
            message = message,
            onDismiss = {
                feedback = null
                step = when (step) {
                    DesktopStep.OPEN_ICON -> DesktopStep.MAXIMIZE
                    DesktopStep.MAXIMIZE -> {
                        windowOpen = true // re-show window for the next step
                        DesktopStep.MINIMIZE
                    }
                    DesktopStep.MINIMIZE -> {
                        windowOpen = true // reopen so it can be closed next
                        DesktopStep.CLOSE
                    }
                    DesktopStep.CLOSE -> DesktopStep.DONE
                    DesktopStep.DONE -> DesktopStep.DONE
                }
            }
        )
    }
}
