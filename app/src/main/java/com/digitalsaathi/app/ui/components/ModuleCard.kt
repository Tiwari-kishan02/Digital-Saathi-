package com.digitalsaathi.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitalsaathi.app.ui.theme.LockedGrey
import com.digitalsaathi.app.ui.theme.SuccessGreen
import com.digitalsaathi.app.ui.theme.TextGrey

/**
 * A single module tile on the Dashboard grid.
 * @param locked when true, shows a lock icon and dims the card, and taps
 *   are ignored — used only if sequential progression is turned on later.
 *   Free exploration (locked = false everywhere) is the current default,
 *   since it's the safer choice for a live demo.
 */
@Composable
fun ModuleCard(
    emoji: String,
    title: String,
    progressPercent: Int,
    locked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(enabled = !locked) { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (locked) LockedGrey else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = TextGrey
                )
            } else {
                Text(text = emoji, fontSize = 36.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!locked) {
                MiniProgressBar(percent = progressPercent)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (progressPercent >= 100) "✓ Complete" else "$progressPercent%",
                    fontSize = 12.sp,
                    color = if (progressPercent >= 100) SuccessGreen else TextGrey
                )
            }
        }
    }
}

@Composable
private fun MiniProgressBar(percent: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(LockedGrey)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = (percent.coerceIn(0, 100)) / 100f)
                .clip(RoundedCornerShape(3.dp))
                .background(SuccessGreen)
        )
    }
}
