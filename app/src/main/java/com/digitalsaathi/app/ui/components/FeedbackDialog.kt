package com.digitalsaathi.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.digitalsaathi.app.ui.theme.ErrorRed
import com.digitalsaathi.app.ui.theme.SuccessGreen

/**
 * Immediate feedback popup used across the mouse, keyboard, and quiz
 * activities — e.g. "Great job!" / "Try again!".
 */
@Composable
fun FeedbackDialog(
    isSuccess: Boolean,
    message: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20)) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isSuccess) "✅" else "❌",
                    fontSize = 48.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSuccess) SuccessGreen else ErrorRed
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onDismiss) {
                    Text("Continue")
                }
            }
        }
    }
}

private fun RoundedCornerShape(dp: Int) =
    androidx.compose.foundation.shape.RoundedCornerShape(dp.dp)
