package com.autoscroller.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.autoscroller.app.ui.navigation.AppNavHost
import com.autoscroller.app.ui.theme.AutoScrollerTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity entry point for the application.
 *
 * Uses edge-to-edge display and delegates all UI to Jetpack Compose
 * via [AppNavHost]. Hilt provides ViewModel injection support.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoScrollerTheme {
                val navController = rememberNavController()
                AppNavHost(navController = navController)
            }
        }
    }
}
