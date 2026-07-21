package com.autoscroller.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.autoscroller.app.core.extensions.formatDuration
import com.autoscroller.app.domain.model.ScrollState
import com.autoscroller.app.ui.theme.DarkSurfaceVariant
import com.autoscroller.app.ui.theme.ElectricBlue
import com.autoscroller.app.ui.theme.TextPrimary
import com.autoscroller.app.ui.theme.TextSecondary
import com.autoscroller.app.ui.theme.TextTertiary
import com.autoscroller.app.ui.theme.WarningAmber

/**
 * Animated status display showing the current scroll state.
 *
 * Visual design:
 * - **Idle/Stopped**: Gray static circle
 * - **Running**: Pulsing electric-blue circle with glow effect
 * - **Paused**: Amber circle (static)
 *
 * When active or paused, displays gesture count and elapsed time stats.
 */
@Composable
fun StatusIndicator(
    state: ScrollState,
    gestureCount: Int,
    elapsedTime: Long,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val statusColor = when (state) {
        is ScrollState.Running -> ElectricBlue
        is ScrollState.Paused -> WarningAmber
        else -> TextTertiary
    }

    val statusText = when (state) {
        is ScrollState.Idle -> "IDLE"
        is ScrollState.Running -> "RUNNING"
        is ScrollState.Paused -> "PAUSED"
        is ScrollState.Stopped -> "STOPPED"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Animated Circle ───────────────────────────────────────
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer glow ring (visible only when Running)
                if (state.isActive) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        drawCircle(
                            color = statusColor.copy(alpha = pulseAlpha * 0.25f),
                            radius = size.minDimension / 2
                        )
                    }
                }

                // Middle ring
                Canvas(modifier = Modifier.size(80.dp)) {
                    drawCircle(
                        color = statusColor.copy(
                            alpha = if (state.isActive) pulseAlpha else 0.4f
                        ),
                        radius = size.minDimension / 2
                    )
                }

                // Inner solid dot
                Canvas(modifier = Modifier.size(24.dp)) {
                    drawCircle(
                        color = statusColor,
                        radius = size.minDimension / 2
                    )
                }
            }

            // ── Status Label ──────────────────────────────────────────
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleLarge,
                color = statusColor,
                fontWeight = FontWeight.Bold
            )

            // ── Stats Row (visible when active or paused) ────────────
            if (state.isActive || state.isPaused) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(label = "Gestures", value = gestureCount.toString())
                    StatItem(label = "Elapsed", value = elapsedTime.formatDuration())
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}
