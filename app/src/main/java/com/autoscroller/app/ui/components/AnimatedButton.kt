package com.autoscroller.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.autoscroller.app.ui.theme.ElectricBlue
import com.autoscroller.app.ui.theme.ErrorRed

/**
 * Animated Start/Stop button with smooth color transitions.
 *
 * - **Not running**: Blue "START" button with play icon
 * - **Running/Paused**: Red "STOP" button with stop icon
 * - **Disabled** (permissions not granted): Dimmed appearance
 *
 * The color transition animates smoothly over 500ms when state changes.
 */
@Composable
fun AnimatedButton(
    isRunning: Boolean,
    isPaused: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isRunning || isPaused -> ErrorRed
            else -> ElectricBlue
        },
        animationSpec = tween(durationMillis = 500),
        label = "button_color"
    )

    val buttonText = if (isRunning || isPaused) "STOP" else "START"

    val buttonIcon = if (isRunning || isPaused) Icons.Filled.Stop else Icons.Filled.PlayArrow

    Button(
        onClick = { if (isRunning || isPaused) onStop() else onStart() },
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White,
            disabledContainerColor = backgroundColor.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = buttonIcon,
            contentDescription = null,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = buttonText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
