package com.autoscroller.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.autoscroller.app.ui.theme.ElectricBlue
import com.autoscroller.app.ui.theme.ErrorRed
import com.autoscroller.app.ui.theme.SuccessGreen
import com.autoscroller.app.ui.theme.TextSecondary

/**
 * Reusable card displaying a permission's status with an action button.
 *
 * Shows a green checkmark when granted, a red warning icon with an
 * "Enable" button when denied.
 *
 * @param title       Permission name (e.g., "Accessibility Service").
 * @param description Brief explanation of why the permission is needed.
 * @param isGranted   Whether the permission is currently granted.
 * @param onAction    Callback invoked when the user taps "Enable".
 */
@Composable
fun PermissionCard(
    title: String,
    description: String,
    isGranted: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isGranted) {
                SuccessGreen.copy(alpha = 0.08f)
            } else {
                ErrorRed.copy(alpha = 0.08f)
            }
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isGranted) {
                SuccessGreen.copy(alpha = 0.3f)
            } else {
                ErrorRed.copy(alpha = 0.3f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isGranted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = if (isGranted) "Granted" else "Not granted",
                tint = if (isGranted) SuccessGreen else ErrorRed,
                modifier = Modifier.size(32.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (!isGranted) {
                FilledTonalButton(
                    onClick = onAction,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = ElectricBlue.copy(alpha = 0.15f),
                        contentColor = ElectricBlue
                    )
                ) {
                    Text("Enable")
                }
            }
        }
    }
}
