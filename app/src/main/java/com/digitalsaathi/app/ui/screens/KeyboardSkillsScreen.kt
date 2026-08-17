package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.layout.*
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

/** Words used in the typing practice game, in order. */
private val PRACTICE_WORDS = listOf("CAT", "BOOK", "SCHOOL", "COMPUTER", "KEYBOARD")

/**
 * Module 3: Keyboard Skills.
 * Short lesson on key groups, then a typing practice game: the app shows
 * a word, the student types it using the on-screen keyboard, and gets
 * instant feedback — matching the CEP brief's "type COMPUTER" example.
 */
@Composable
fun KeyboardSkillsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var wordIndex by remember { mutableStateOf(0) }
    var typedText by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var activityFinished by remember { mutableStateOf(false) }

    val currentWord = PRACTICE_WORDS.getOrNull(wordIndex)
    val progressPercent = ((wordIndex.coerceAtMost(PRACTICE_WORDS.size)) * 100) / PRACTICE_WORDS.size

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Keyboard Skills", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Getting to know the keyboard",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "The keyboard has letter keys, number keys, " +
                                "and special keys. Spacebar adds a space. " +
                                "Enter starts a new line. Backspace deletes " +
                                "the letter before your cursor. Shift and " +
                                "Caps Lock make capital letters. Let's " +
                                "practice by typing some words!",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!activityFinished && currentWord != null) {
                Text(
                    text = "Type this word:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = currentWord,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = typedText,
                    onValueChange = { newValue ->
                        // Practice words are uppercase, so normalize input
                        // the same way — keeps matching simple for a
                        // first-time typist.
                        typedText = newValue.uppercase()
                    },
                    label = { Text("Type here") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val isCorrect = typedText.trim() == currentWord
                        feedback = isCorrect to
                                if (isCorrect) "Great job! You typed it correctly."
                                else "Try again! Check your spelling."
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Check", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Word ${wordIndex + 1} of ${PRACTICE_WORDS.size}",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                AppProgressBar(percent = progressPercent)

            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "⌨️🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You typed all ${PRACTICE_WORDS.size} words! Great typing practice.",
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
                        module = ModuleId.KEYBOARD_SKILLS,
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
                    typedText = ""
                    if (wordIndex < PRACTICE_WORDS.size - 1) {
                        wordIndex++
                    } else {
                        activityFinished = true
                    }
                }
                // Incorrect answers keep the same word on screen and clear
                // nothing, so the student can see their mistake and retry.
            }
        )
    }
}
