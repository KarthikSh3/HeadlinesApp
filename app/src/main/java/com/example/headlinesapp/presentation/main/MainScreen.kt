package com.example.headlinesapp.presentation.main

import Screen
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.headlinesapp.presentation.headlines.HeadlinesScreen
import com.example.headlinesapp.presentation.savedHeadlines.SavedScreen
import com.example.headlinesapp.presentation.sources.SourcesScreen
import com.example.headlinesapp.presentation.webview.WebViewScreen
import com.example.headlinesapp.ui.theme.Dimens
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * The primary entry point for the application's UI.
 * This component manages the [Scaffold] layout, provides the [BottomNavigationBar],
 * and hosts the navigation graph for switching between main features and the WebView.
 */
@Composable
fun MainScreen() {
    val navController = rememberNavController()

    // Observe the navigation backstack to track the active route for UI updates
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Visibility logic: Hide the bottom navigation bar when viewing an article in detail (WebView)
    val showBottomBar = remember(currentRoute) {
        currentRoute != null && !currentRoute.startsWith("webview")
    }

    // List of core feature destinations displayed in the bottom bar
    val navItems = remember {
        listOf(
            Screen.Headlines,
            Screen.Sources,
            Screen.Saved
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    items = navItems,
                    currentRoute = currentRoute,
                    onItemClick = { screen ->
                        navController.navigate(screen.route) {
                            // Standard BottomNav behavior: pop up to start destination to avoid stack accumulation
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        // Main Content Area containing the Navigation Host
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Headlines.route
            ) {
                // --- Top Level Tab Destinations ---
                composable(Screen.Headlines.route) {
                    HeadlinesScreen(navController = navController)
                }
                composable(Screen.Sources.route) {
                    SourcesScreen()
                }
                composable(Screen.Saved.route) {
                    SavedScreen(navController = navController)
                }

                // --- Secondary/Detail Destinations ---
                composable(
                    route = "webview/{url}",
                    arguments = listOf(navArgument("url") { type = NavType.StringType })
                ) { backStackEntry ->
                    val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""

                    // The Navigation component requires URL encoding for dynamic routes.
                    // We decode here before passing the URL to the WebView state.
                    val decodedUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())

                    WebViewScreen(
                        url = decodedUrl,
                        title = "Article",
                        navController = navController
                    )
                }
            }
        }
    }
}

/**
 * A custom implementation of Bottom Navigation using a [Row] layout.
 *
 * @param items List of [Screen] objects defining routes, labels, and icons.
 * @param currentRoute The active route string for highlighting the selected item.
 * @param onItemClick Callback triggered when a navigation item is selected.
 */
@Composable
private fun BottomNavigationBar(
    items: List<Screen>,
    currentRoute: String?,
    onItemClick: (Screen) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimens.x2),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEach { screen ->
            val isSelected = currentRoute == screen.route
            val tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

            // Resolve the label from string resources for localized UI
            val label = stringResource(id = screen.label)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onItemClick(screen) }
                    .padding(Dimens.x1_5)
            ) {
                Icon(
                    imageVector = screen.icon,
                    contentDescription = label,
                    tint = tint
                )
                Text(
                    text = label,
                    color = tint,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
