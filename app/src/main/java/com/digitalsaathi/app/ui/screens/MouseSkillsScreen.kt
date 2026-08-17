package com.digitalsaathi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.data.ModuleId
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.ui.components.AppProgressBar
import com.digitalsaathi.app.ui.components.FeedbackDialog
import com.digitalsaathi.app.ui.theme.AccentOrange
import com.digitalsaathi.app.ui.theme.LockedGrey
import com.digitalsaathi.app.ui.theme.SuccessGreen
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The three mini-activities that make up Module 2, in order. */
private enum class MouseStage { CLICK, DOUBLE_CLICK, DRAG_DROP, DONE }

/**
 * Module 2: Using a Mouse.
 * Three short interactive activities in sequence: single click, double
 * click, and drag-and-drop — matching the CEP brief's requirement for a
 * mini-game covering click, double click, and drag and drop.
 * Scroll is taught in the lesson text only, since a dedicated scroll
 * gesture game isn't meaningfully different to demo on a touchscreen.
 */
@Composable
fun MouseSkillsScreen(
    progressRepository: ProgressRepository,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var stage by remember { mutableStateOf(MouseStage.CLICK) }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val progressPercent = when (stage) {
        MouseStage.CLICK -> 0
        MouseStage.DOUBLE_CLICK -> 33
        MouseStage.DRAG_DROP -> 66
        MouseStage.DONE -> 100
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
            Text(text = "Mouse Skills", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Using a mouse (or your finger!)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "A mouse helps you point, select, and move " +
                                "things on the screen. You can click once to " +
                                "select, click twice quickly to open, and " +
                                "drag to move an object. On a touchscreen, a " +
                                "tap works like a click, and dragging your " +
                                "finger works like dragging the mouse. " +
                                "Scrolling moves the page up or down.",
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (stage) {
                MouseStage.CLICK -> ClickActivity {
                    feedback = true to "Great job! That was a click."
                }
                MouseStage.DOUBLE_CLICK -> DoubleClickActivity {
                    feedback = true to "Excellent! That was a double click."
                }
                MouseStage.DRAG_DROP -> DragDropActivity {
                    feedback = true to "Perfect! You dragged and dropped it."
                }
                MouseStage.DONE -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎉", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "You've mastered click, double click, and drag and drop!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            AppProgressBar(percent = progressPercent)
        }

        Button(
            onClick = {
                scope.launch {
                    progressRepository.markModuleComplete(
                        module = ModuleId.MOUSE_SKILLS,
                        xpReward = 20
                    )
                }
                onBackClick()
            },
            enabled = stage == MouseStage.DONE,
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
                stage = when (stage) {
                    MouseStage.CLICK -> MouseStage.DOUBLE_CLICK
                    MouseStage.DOUBLE_CLICK -> MouseStage.DRAG_DROP
                    MouseStage.DRAG_DROP -> MouseStage.DONE
                    MouseStage.DONE -> MouseStage.DONE
                }
            }
        )
    }
}

@Composable
private fun ClickActivity(onCorrectClick: () -> Unit) {
    Text(text = "Step 1: Tap the button once.", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    Spacer(modifier = Modifier.height(16.dp))
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Button(
            onClick = onCorrectClick,
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
            modifier = Modifier.size(120.dp)
        ) {
            Text("Click Me", fontSize = 16.sp)
        }
    }
}

@Composable
private fun DoubleClickActivity(onDoubleClick: () -> Unit) {
    Text(
        text = "Step 2: Tap the box twice, quickly — that's a double click.",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )
    Spacer(modifier = Modifier.height(16.dp))
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SuccessGreen)
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onDoubleClick() })
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Double\nTap Me",
                color = androidx.compose.ui.graphics.Color.White,
                fontSize = 16.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun DragDropActivity(onDropped: () -> Unit) {
    var boxPosition by remember { mutableStateOf(Offset.Zero) }
    var targetCenter by remember { mutableStateOf(Offset.Zero) }
    var targetRadius by remember { mutableStateOf(0f) }
    var dropped by remember { mutableStateOf(false) }

    Text(
        text = "Step 3: Drag the orange square into the green circle.",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )
    Spacer(modifier = Modifier.height(16.dp))

    Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {

        // Target circle
        Box(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.CenterEnd)
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInParent()
                    targetCenter = bounds.center
                    targetRadius = bounds.width / 2f
                }
                .clip(CircleShape)
                .background(if (dropped) SuccessGreen else LockedGrey),
            contentAlignment = Alignment.Center
        ) {
            Text(if (dropped) "✓" else "Target", fontSize = 14.sp)
        }

        // Draggable box
        Box(
            modifier = Modifier
                .offset { IntOffset(boxPosition.x.roundToInt(), boxPosition.y.roundToInt()) }
                .size(70.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AccentOrange)
                .pointerInput(dropped) {
                    if (!dropped) {
                        detectDragGestures(
                            onDrag = { change, dragAmount ->
                                change.consume()
                                boxPosition += dragAmount
                            },
                            onDragEnd = {
                                val boxCenter = boxPosition + Offset(105f, 105f) // approx half box size in px
                                val distance = (boxCenter - targetCenter).getDistance()
                                if (distance < targetRadius + 60f) {
                                    dropped = true
                                    onDropped()
                                }
                            }
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("Drag", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.White)
        }
    }
}
