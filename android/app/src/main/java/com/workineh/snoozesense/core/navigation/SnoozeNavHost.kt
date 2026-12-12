package com.workineh.snoozesense.core.navigation

import com.workineh.snoozesense.monitoring.MicrophonePermissionScreen
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.workineh.snoozesense.analysis.ReportScreen
import com.workineh.snoozesense.dashboard.DashboardScreen
import com.workineh.snoozesense.history.HistoryScreen
import com.workineh.snoozesense.settings.SettingsScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.workineh.snoozesense.core.ui.ScaffoldScreen
import com.workineh.snoozesense.core.ui.SplashScreen

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.DASHBOARD, "Home", Icons.Filled.Home),
    BottomItem(Routes.HISTORY, "History", Icons.Filled.History),
    BottomItem(Routes.REPORTS, "Reports", Icons.Filled.BarChart),
    BottomItem(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
)

@Composable
fun SnoozeNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(onFinished = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                })
            }
            composable(Routes.ONBOARDING) { ScaffoldScreen("Onboarding", "Phase 9") }
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onStartMonitoring = { navController.navigate(Routes.MONITORING) },
                    onOpenReport = { navController.navigate(Routes.reportDetail(it)) }
                )
            }
            composable(Routes.MONITORING) {
                MicrophonePermissionScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onOpenReport = { navController.navigate(Routes.reportDetail(it)) })
            }
            composable(Routes.REPORTS) { ReportScreen(showBack = false, onBack = {}) }
            composable(
                Routes.REPORT_DETAIL,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { ReportScreen(showBack = true, onBack = { navController.popBackStack() }) }
            composable(Routes.SETTINGS) { SettingsScreen() }
        }
    }
}
