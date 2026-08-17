package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.FeedbackDialog
import kotlinx.coroutines.launch

/** One part-identification question: an emoji/icon and its correct name. */
private data class ComputerPart(val emoji: String, val name: String)

private val ALL_PARTS = listOf(
    ComputerPart("🖥", "Monitor"),
    ComputerPart("⌨", "Keyboard"),
    ComputerPart("🖱", "Mouse"),
    ComputerPart("🔊", "Speakers"),
    ComputerPart("🖨", "Printer"),
    ComputerPart("📷", "Webcam"),
    ComputerPart("💾", "USB Drive")
)

/**
 * Module 1: Introduction to Computers.
 * Short lesson, then an interactive "tap the correct part" identification
 * activity covering the basic parts listed in the CEP brief, then instant
 * feedback and a Mark Complete button — the skeleton every later module
 * (Mouse, Keyboard, etc.) will reuse.
 */
@Composable
fun ComputerBasicsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var currentQuestionIndex by remember { mutableStateOf(0) }
    var correctCount by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var activityFinished by remember { mutableStateOf(false) }

    val currentPart = ALL_PARTS.getOrNull(currentQuestionIndex)
    val progressPercent = ((currentQuestionIndex.coerceAtMost(ALL_PARTS.size)) * 100) / ALL_PARTS.size

    Column(modifier = Modifier.fillMaxSize()) {

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Computer Basics", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {

            // Short lesson block
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "What is a computer?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A computer is a machine that helps us write, " +
                            "learn, play, and connect with others. It has " +
                            "several parts that each do a different job. " +
                            "Let's learn to identify them!",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!activityFinished && currentPart != null) {
                Text(
                    text = "Which part is this?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Large emoji representing the current part
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = currentPart.emoji, fontSize = 64.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Answer choices: correct part + 3 random distractors
                val choices = remember(currentQuestionIndex) {
                    val distractors = ALL_PARTS
                        .filter { it != currentPart }
                        .shuffled()
                        .take(3)
                    (distractors + currentPart).shuffled()
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(140.dp)
                ) {
                    items(choices) { choice ->
                        Button(
                            onClick = {
                                val isCorrect = choice.name == currentPart.name
                                if (isCorrect) correctCount++
                                feedback = isCorrect to
                                    if (isCorrect) "Great job! That's the ${currentPart.name}."
                                    else "Try again! This is the ${currentPart.name}."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(choice.name)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Question ${currentQuestionIndex + 1} of ${ALL_PARTS.size}",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                AppProgressBar(percent = progressPercent)

            } else {
                // Activity finished — summary
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You identified $correctCount of ${ALL_PARTS.size} parts correctly!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Mark Complete button — always available so a student can revisit
        // and re-complete for practice without losing prior XP (see
        // ProgressRepository.markModuleComplete).
        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.COMPUTER_BASICS,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = activityFinished,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp)
        ) {
            Text(text = "Mark Module Complete", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Feedback popup after each answer
    feedback?.let { (isSuccess, message) ->
        FeedbackDialog(
            isSuccess = isSuccess,
            message = message,
            onDismiss = {
                feedback = null
                if (isSuccess) {
                    if (currentQuestionIndex < ALL_PARTS.size - 1) {
                        currentQuestionIndex++
                    } else {
                        activityFinished = true
                    }
                }
                // On an incorrect answer, the dialog simply dismisses and
                // the same question stays on screen so the student can
                // try again — matching the CEP brief's "Try again!" flow.
            }
        )
    }
}
