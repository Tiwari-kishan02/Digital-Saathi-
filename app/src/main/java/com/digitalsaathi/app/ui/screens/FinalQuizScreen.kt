package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import kotlinx.coroutines.launch

/** A single final-quiz question with one correct answer among the choices. */
private data class QuizQuestion(
    val category: String,
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int
)

/**
 * Mixed question bank covering every module: multiple-choice, image/emoji-
 * based, keyboard, mouse, and internet safety questions, per the CEP
 * brief's Module 10 requirement.
 */
private val QUIZ_QUESTIONS = listOf(
    QuizQuestion(
        category = "Computer Basics",
        prompt = "Which part do you use to see what's on the screen?",
        choices = listOf("🖥 Monitor", "⌨ Keyboard", "🔊 Speakers", "🖨 Printer"),
        correctIndex = 0
    ),
    QuizQuestion(
        category = "Mouse Skills",
        prompt = "What do you call clicking a button quickly two times?",
        choices = listOf("Drag", "Double click", "Scroll", "Right click"),
        correctIndex = 1
    ),
    QuizQuestion(
        category = "Keyboard Skills",
        prompt = "Which key deletes the letter before your cursor?",
        choices = listOf("Enter", "Shift", "Backspace", "Caps Lock"),
        correctIndex = 2
    ),
    QuizQuestion(
        category = "Desktop Skills",
        prompt = "Where do you usually see open app icons at the bottom of the screen?",
        choices = listOf("Desktop", "Taskbar", "Start Menu", "Folder"),
        correctIndex = 1
    ),
    QuizQuestion(
        category = "Files & Folders",
        prompt = "What do you call a container that holds files?",
        choices = listOf("A file", "A folder", "A window", "A browser"),
        correctIndex = 1
    ),
    QuizQuestion(
        category = "Word Processing",
        prompt = "Which formatting makes text look like this: **bold**?",
        choices = listOf("Italic", "Underline", "Bold", "Align Center"),
        correctIndex = 2
    ),
    QuizQuestion(
        category = "Internet Basics",
        prompt = "What app do you use to visit websites?",
        choices = listOf("A browser", "A folder", "A keyboard", "A printer"),
        correctIndex = 0
    ),
    QuizQuestion(
        category = "Internet Safety",
        prompt = "A stranger online asks for your home address. What should you do?",
        choices = listOf("Share it", "Ignore and tell a trusted adult", "Ask them why", "Share your school name too"),
        correctIndex = 1
    ),
    QuizQuestion(
        category = "Shortcuts",
        prompt = "Which shortcut copies selected text?",
        choices = listOf("Ctrl + V", "Ctrl + C", "Ctrl + Z", "Ctrl + S"),
        correctIndex = 1
    ),
    QuizQuestion(
        category = "Internet Safety",
        prompt = "Is it safe to click a pop-up that says 'You won a free prize'?",
        choices = listOf("Yes, click it fast", "No, it's likely a scam", "Only on weekends", "Yes, if it's colorful"),
        correctIndex = 1
    )
)

/**
 * Module 10: Final Quiz.
 * A mixed question bank across every module, scored at the end with
 * percentage, correct/incorrect counts, and a tiered performance message,
 * matching the CEP brief's scoring scheme exactly.
 */
@Composable
fun FinalQuizScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var questionIndex by remember { mutableStateOf(0) }
    var correctCount by remember { mutableStateOf(0) }
    var incorrectCount by remember { mutableStateOf(0) }
    var selectedChoice by remember { mutableStateOf<Int?>(null) }
    var quizFinished by remember { mutableStateOf(false) }
    var resultSaved by remember { mutableStateOf(false) }

    val currentQuestion = QUIZ_QUESTIONS.getOrNull(questionIndex)
    val progressPercent = (questionIndex.coerceAtMost(QUIZ_QUESTIONS.size) * 100) / QUIZ_QUESTIONS.size

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "🏆 Final Quiz", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (!quizFinished && currentQuestion != null) {
                Text(
                    text = currentQuestion.category,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = currentQuestion.prompt,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                currentQuestion.choices.forEachIndexed { index, choice ->
                    val isThisSelected = selectedChoice == index
                    val isCorrectChoice = index == currentQuestion.correctIndex
                    val colors = when {
                        selectedChoice == null -> ButtonDefaults.buttonColors()
                        isThisSelected && isCorrectChoice -> ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
                        )
                        isThisSelected && !isCorrectChoice -> ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFFE85D4E)
                        )
                        else -> ButtonDefaults.buttonColors()
                    }
                    Button(
                        onClick = {
                            if (selectedChoice == null) {
                                selectedChoice = index
                                if (isCorrectChoice) correctCount++ else incorrectCount++
                            }
                        },
                        colors = colors,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(choice, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedChoice != null) {
                    Button(
                        onClick = {
                            selectedChoice = null
                            if (questionIndex < QUIZ_QUESTIONS.size - 1) {
                                questionIndex++
                            } else {
                                quizFinished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            if (questionIndex < QUIZ_QUESTIONS.size - 1) "Next Question" else "See My Score",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Question ${questionIndex + 1} of ${QUIZ_QUESTIONS.size}", fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                AppProgressBar(percent = progressPercent)

            } else {
                // Results screen
                val total = QUIZ_QUESTIONS.size
                val percent = if (total == 0) 0 else (correctCount * 100) / total
                val message = when {
                    percent >= 90 -> "Computer Champion! 🏆"
                    percent >= 70 -> "Great Work! ⭐"
                    percent >= 50 -> "Good Start! Keep Practicing!"
                    else -> "Don't Give Up! Try Again!"
                }

                LaunchedEffect(quizFinished) {
                    if (quizFinished && !resultSaved) {
                        resultSaved = true
                        scope.launch {
                            progressRepository.recordFinalQuizScore(percent)
                            progressRepository.markModuleComplete(
                                module = ModuleId.FINAL_QUIZ,
                                xpReward = 50
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "🎉", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$percent%",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$correctCount", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Correct", fontSize = 13.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$incorrectCount", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Incorrect", fontSize = 13.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$total", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("Total", fontSize = 13.sp)
                    }
                }
            }
        }

        if (quizFinished) {
            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
            ) {
                Text(text = "Back to Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
