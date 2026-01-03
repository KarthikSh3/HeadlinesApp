package com.example.headlinesapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.headlinesapp.presentation.main.MainScreen
import com.example.headlinesapp.ui.theme.HeadlinesAppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * The main entry point of the application.
 * Annotated with @AndroidEntryPoint to enable Hilt dependency injection.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enables edge-to-edge display, allowing content to flow behind status and navigation bars
        enableEdgeToEdge()

        setContent {
            HeadlinesAppTheme {
                // MainScreen acts as the primary host for navigation and bottom bar
                MainScreen()
            }
        }
    }
}
