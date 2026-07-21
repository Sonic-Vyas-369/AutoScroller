@file:OptIn(ExperimentalMaterial3Api::class)

package com.autoscroller.app.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.autoscroller.app.core.constants.AppConstants
import com.autoscroller.app.core.extensions.formatDelay
import com.autoscroller.app.core.extensions.formatSpeed
import com.autoscroller.app.core.permissions.PermissionManager
import com.autoscroller.app.ui.components.AnimatedButton
import com.autoscroller.app.ui.components.PermissionCard
import com.autoscroller.app.ui.components.StatusIndicator
import com.autoscroller.app.ui.theme.DarkSurfaceVariant
import com.autoscroller.app.ui.theme.ElectricBlue
import com.autoscroller.app.ui.theme.SuccessGreen
import com.autoscroller.app.ui.theme.TextSecondary

/**
 * Main home screen displaying:
 * - Animated status indicator with gesture count and elapsed time
 * - Scroll delay slider
 * - Swipe speed slider
 * - Start / Stop button
 * - Accessibility permission card
 *
 * All state is observed from [HomeViewModel] via StateFlow,
 * ensuring the UI is always in sync with the current session.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToDeveloper: () -> Unit = {}
) {
    val sessionData by viewModel.sessionData.collectAsStateWithLifecycle()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsStateWithLifecycle()
    val swipeConfig by viewModel.swipeConfig.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(
                context, 
                "Notification permission denied. The persistent status notification will not be visible.", 
                Toast.LENGTH_LONG
            ).show()
        }
        viewModel.startAutoScroll()
    }

    // Handle one-shot UI events
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is HomeViewModel.UiEvent.ShowError -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is HomeViewModel.UiEvent.ShowPermissionRequired -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                    context.startActivity(PermissionManager.accessibilitySettingsIntent())
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "AutoScroller",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(onClick = onNavigateToDeveloper) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = "Developer Mode",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Dev Mode", color = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = DarkSurfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ── Status Display ────────────────────────────────────────
            StatusIndicator(
                state = sessionData.state,
                gestureCount = sessionData.gestureCount,
                elapsedTime = sessionData.elapsedTimeMs
            )

            // ── Current App ───────────────────────────────────────────
            CurrentAppCard(
                appName = sessionData.currentAppProfile?.displayName,
                isSupported = sessionData.currentAppProfile?.enabled == true
            )

            // ── Delay Configuration ───────────────────────────────────
            ConfigSliderCard(
                title = "Scroll Delay",
                value = swipeConfig.delayMs.toFloat(),
                valueRange = AppConstants.Defaults.MIN_DELAY_MS.toFloat()..AppConstants.Defaults.MAX_DELAY_MS.toFloat(),
                valueLabel = swipeConfig.delayMs.formatDelay(),
                onValueChange = { viewModel.updateDelay(it.toLong()) }
            )

            // ── Speed Configuration ───────────────────────────────────
            ConfigSliderCard(
                title = "Swipe Speed",
                value = swipeConfig.swipeSpeedMs.toFloat(),
                valueRange = AppConstants.Defaults.MIN_SWIPE_SPEED_MS.toFloat()..AppConstants.Defaults.MAX_SWIPE_SPEED_MS.toFloat(),
                valueLabel = swipeConfig.swipeSpeedMs.formatSpeed(),
                onValueChange = { viewModel.updateSwipeSpeed(it.toLong()) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ── Start / Stop Button ───────────────────────────────────
            AnimatedButton(
                isRunning = sessionData.state.isActive,
                isPaused = sessionData.state.isPaused,
                onStart = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val isGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                        if (!isGranted) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.startAutoScroll()
                        }
                    } else {
                        viewModel.startAutoScroll()
                    }
                },
                onStop = viewModel::stopAutoScroll,
                enabled = isAccessibilityEnabled
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ── Permissions ───────────────────────────────────────────
            PermissionCard(
                title = "Accessibility Service",
                description = "Required to perform automatic swipe gestures",
                isGranted = isAccessibilityEnabled,
                onAction = {
                    context.startActivity(PermissionManager.accessibilitySettingsIntent())
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Private Components ────────────────────────────────────────────────

@Composable
private fun CurrentAppCard(
    appName: String?,
    isSupported: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Current Application",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = appName ?: "Waiting for supported app...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            if (isSupported) {
                Text(
                    text = "Supported",
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "Unsupported",
                    color = Color.Red.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/**
 * Configuration slider with a title and live value label.
 */
@Composable
private fun ConfigSliderCard(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricBlue,
                    fontWeight = FontWeight.Medium
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = ElectricBlue,
                    activeTrackColor = ElectricBlue,
                    inactiveTrackColor = Color.DarkGray
                )
            )
        }
    }
}
