package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.FeedbackDialog
import com.digitalsaathi.app.ui.theme.AccentOrange
import com.digitalsaathi.app.ui.theme.LockedGrey
import kotlinx.coroutines.launch

/** The guided formatting steps a student practices, in order. */
private enum class WordStep { TYPE_TEXT, MAKE_BOLD, MAKE_ITALIC, MAKE_UNDERLINE, CENTER_ALIGN, DONE }

/**
 * Module 6: Microsoft Word / Word Processing Basics.
 * A mini text editor: type a document, then apply Bold, Italic,
 * Underline, and Center alignment in sequence, with a live preview and
 * a Save button — matching the CEP brief's word processing basics.
 */
@Composable
fun WordProcessingScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(WordStep.TYPE_TEXT) }
    var documentText by remember { mutableStateOf("") }
    var isBold by remember { mutableStateOf(false) }
    var isItalic by remember { mutableStateOf(false) }
    var isUnderline by remember { mutableStateOf(false) }
    var isCentered by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var saved by remember { mutableStateOf(false) }

    val progressPercent = when (step) {
        WordStep.TYPE_TEXT -> 0
        WordStep.MAKE_BOLD -> 20
        WordStep.MAKE_ITALIC -> 40
        WordStep.MAKE_UNDERLINE -> 60
        WordStep.CENTER_ALIGN -> 80
        WordStep.DONE -> 100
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
            Text(text = "Word Processing", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Writing with a word processor",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A word processor lets you type letters, " +
                                "stories, and homework. You can make text " +
                                "Bold, Italic, or Underlined, and change how " +
                                "it lines up on the page. Let's create a " +
                                "small document!",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val instruction = when (step) {
                WordStep.TYPE_TEXT -> "Type a short sentence in the box below."
                WordStep.MAKE_BOLD -> "Tap the B button to make your text Bold."
                WordStep.MAKE_ITALIC -> "Tap the I button to make your text Italic."
                WordStep.MAKE_UNDERLINE -> "Tap the U button to Underline your text."
                WordStep.CENTER_ALIGN -> "Tap the align button to Center your text."
                WordStep.DONE -> "Now tap Save to save your document!"
            }
            Text(text = instruction, fontWeight = FontWeight.Bold, fontSize = 15.sp)

            Spacer(modifier = Modifier.height(12.dp))

            // Formatting toolbar
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolbarButton(
                    icon = Icons.Filled.FormatBold,
                    active = isBold,
                    enabled = step == WordStep.MAKE_BOLD,
                    onClick = {
                        isBold = true
                        feedback = true to "Great job! Your text is now Bold."
                    }
                )
                ToolbarButton(
                    icon = Icons.Filled.FormatItalic,
                    active = isItalic,
                    enabled = step == WordStep.MAKE_ITALIC,
                    onClick = {
                        isItalic = true
                        feedback = true to "Nice! Your text is now Italic."
                    }
                )
                ToolbarButton(
                    icon = Icons.Filled.FormatUnderlined,
                    active = isUnderline,
                    enabled = step == WordStep.MAKE_UNDERLINE,
                    onClick = {
                        isUnderline = true
                        feedback = true to "Good! Your text is now Underlined."
                    }
                )
                ToolbarButton(
                    icon = Icons.Filled.FormatAlignCenter,
                    active = isCentered,
                    enabled = step == WordStep.CENTER_ALIGN,
                    onClick = {
                        isCentered = true
                        feedback = true to "Perfect! Your text is now centered."
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Document area with live preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(androidx.compose.ui.graphics.Color.White)
                    .padding(16.dp)
            ) {
                if (step == WordStep.TYPE_TEXT) {
                    OutlinedTextField(
                        value = documentText,
                        onValueChange = { documentText = it },
                        placeholder = { Text("Type your sentence here...") },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = documentText.ifBlank { "Your document" },
                        fontSize = 18.sp,
                        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal,
                        textDecoration = if (isUnderline) TextDecoration.Underline else TextDecoration.None,
                        textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (step == WordStep.TYPE_TEXT) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (documentText.isNotBlank()) {
                            feedback = true to "Great start! Now let's format it."
                        } else {
                            feedback = false to "Try again! Type something first."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Next")
                }
            }

            if (step == WordStep.DONE && !saved) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        saved = true
                        feedback = true to "Document saved successfully!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("💾 Save Document")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            AppProgressBar(percent = progressPercent)
        }

        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.WORD_PROCESSING,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = step == WordStep.DONE && saved,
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
                if (isSuccess && step != WordStep.DONE) {
                    step = when (step) {
                        WordStep.TYPE_TEXT -> WordStep.MAKE_BOLD
                        WordStep.MAKE_BOLD -> WordStep.MAKE_ITALIC
                        WordStep.MAKE_ITALIC -> WordStep.MAKE_UNDERLINE
                        WordStep.MAKE_UNDERLINE -> WordStep.CENTER_ALIGN
                        WordStep.CENTER_ALIGN -> WordStep.DONE
                        WordStep.DONE -> WordStep.DONE
                    }
                }
            }
        )
    }
}

@Composable
private fun ToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) AccentOrange else LockedGrey)
    ) {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(icon, contentDescription = null)
        }
    }
}
