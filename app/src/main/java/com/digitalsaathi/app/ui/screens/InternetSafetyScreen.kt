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

/** A "what would you do?" safety scenario with a correct safe choice. */
private data class SafetyScenario(
    val situation: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private val SCENARIOS = listOf(
    SafetyScenario(
        situation = "A stranger online asks for your home address and school name.",
        choices = listOf("Share it, they seem friendly", "Don't share it and tell a trusted adult"),
        correctIndex = 1,
        explanation = "Never share personal information with strangers online."
    ),
    SafetyScenario(
        situation = "A pop-up says 'You won a free prize! Click here now!'",
        choices = listOf("Click it quickly before it disappears", "Don't click — it's likely a scam"),
        correctIndex = 1,
        explanation = "Suspicious links and too-good-to-be-true offers are usually scams."
    ),
    SafetyScenario(
        situation = "Someone online asks you to share your account password.",
        choices = listOf("Never share your password with anyone", "Share it only if they say they're a teacher"),
        correctIndex = 0,
        explanation = "Never share your password with anyone, even someone claiming to be a teacher or friend."
    ),
    SafetyScenario(
        situation = "A classmate is being teased and called names in a group chat.",
        choices = listOf("Join in, it's just a joke", "Tell a trusted adult — this is cyberbullying"),
        correctIndex = 1,
        explanation = "Cyberbullying is serious. Always tell a trusted adult when you see it happening."
    )
)

/**
 * Module 8: Internet Safety.
 * Short lesson on staying safe online, then a scenario-based "what would
 * you do?" mini-quiz covering passwords, strangers, scams, and
 * cyberbullying — matching the CEP brief's real-world-example approach.
 */
@Composable
fun InternetSafetyScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var scenarioIndex by remember { mutableStateOf(0) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var activityFinished by remember { mutableStateOf(false) }

    val currentScenario = SCENARIOS.getOrNull(scenarioIndex)
    val progressPercent = ((scenarioIndex.coerceAtMost(SCENARIOS.size)) * 100) / SCENARIOS.size

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Internet Safety", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Staying safe online",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "The internet is fun, but it's important " +
                                "to stay safe. Never share your password. " +
                                "Never share personal information with " +
                                "strangers. Don't click suspicious links. " +
                                "If something feels unsafe, always tell a " +
                                "teacher or parent. Let's practice with some " +
                                "real-life examples!",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!activityFinished && currentScenario != null) {
                Text(
                    text = "What would you do?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = currentScenario.situation,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                currentScenario.choices.forEachIndexed { index, choice ->
                    Button(
                        onClick = {
                            val isCorrect = index == currentScenario.correctIndex
                            feedback = isCorrect to
                                    if (isCorrect) "Great choice! ${currentScenario.explanation}"
                                    else "Try again! ${currentScenario.explanation}"
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(choice, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Scenario ${scenarioIndex + 1} of ${SCENARIOS.size}",
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                AppProgressBar(percent = progressPercent)

            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🔐🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You know how to stay safe online!",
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
                        module = ModuleId.INTERNET_SAFETY,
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
                    if (scenarioIndex < SCENARIOS.size - 1) {
                        scenarioIndex++
                    } else {
                        activityFinished = true
                    }
                }
                // Incorrect answers keep the same scenario so the student
                // can try the other choice.
            }
        )
    }
}
