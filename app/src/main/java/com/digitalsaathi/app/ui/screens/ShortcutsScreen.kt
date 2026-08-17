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

/** A single shortcut question: the key combo and its correct action. */
private data class ShortcutQuestion(val shortcut: String, val action: String)

private val SHORTCUTS = listOf(
    ShortcutQuestion("Ctrl + C", "Copy"),
    ShortcutQuestion("Ctrl + V", "Paste"),
    ShortcutQuestion("Ctrl + X", "Cut"),
    ShortcutQuestion("Ctrl + Z", "Undo"),
    ShortcutQuestion("Ctrl + S", "Save"),
    ShortcutQuestion("Ctrl + A", "Select All"),
    ShortcutQuestion("Alt + Tab", "Switch Windows")
)

/**
 * Module 9: Basic Computer Shortcuts.
 * Short lesson on common shortcuts, then a "match the shortcut to its
 * action" quiz — the app shows a shortcut and four possible actions, the
 * student taps the correct one, matching the CEP brief's shortcut list.
 */
@Composable
fun ShortcutsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var questionIndex by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var activityFinished by remember { mutableStateOf(false) }

    val currentQuestion = SHORTCUTS.getOrNull(questionIndex)
    val progressPercent = ((questionIndex.coerceAtMost(SHORTCUTS.size)) * 100) / SHORTCUTS.size

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Keyboard Shortcuts", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Useful keyboard shortcuts",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Shortcuts help you work faster by pressing " +
                                "keys together instead of using the mouse. " +
                                "For example, Ctrl + C copies something. " +
                                "Let's practice matching shortcuts to what " +
                                "they do!",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!activityFinished && currentQuestion != null) {
                Text(
                    text = "What does this shortcut do?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Card {
                        Text(
                            text = currentQuestion.shortcut,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                val choices = remember(questionIndex) {
                    val distractors = SHORTCUTS
                        .filter { it != currentQuestion }
                        .shuffled()
                        .take(3)
                    (distractors + currentQuestion).shuffled()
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
                                val isCorrect = choice.action == currentQuestion.action
                                feedback = isCorrect to
                                        if (isCorrect) "Correct! ${currentQuestion.shortcut} = ${currentQuestion.action}."
                                        else "Try again! This isn't the right action."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(choice.action, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Question ${questionIndex + 1} of ${SHORTCUTS.size}",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                AppProgressBar(percent = progressPercent)

            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "⚡🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You know your keyboard shortcuts!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.SHORTCUTS,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = activityFinished,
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
                if (isSuccess) {
                    if (questionIndex < SHORTCUTS.size - 1) {
                        questionIndex++
                    } else {
                        activityFinished = true
                    }
                }
            }
        )
    }
}
