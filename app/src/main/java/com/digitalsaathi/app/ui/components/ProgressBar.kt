package com.digitalsaathi.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.digitalsaathi.app.ui.theme.AccentOrange
import com.digitalsaathi.app.ui.theme.LockedGrey

/**
 * A large, animated progress bar — used for the level bar on the Dashboard
 * and the overall completion bar on the Progress screen.
 */
@Composable
fun AppProgressBar(
    percent: Int,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 14.dp
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100)) / 100f,
        animationSpec = tween(durationMillis = 600),
        label = "progressBarAnimation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(LockedGrey)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = animatedFraction)
                .clip(RoundedCornerShape(50))
                .background(AccentOrange)
        )
    }
}
