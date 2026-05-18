package com.bova.Bovapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.screens.*
import com.bova.Bovapp.ui.screens.SummaryScreen
import com.bova.Bovapp.ui.theme.BovAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            BovAppTheme {
                BovAppNavigation()
            }
        }
    }
}

@Composable
fun BovAppNavigation() {
    val navController = rememberNavController()
    var currentScreen by remember { mutableStateOf("home") }

    // Observe route changes to update the active tab
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { backStackEntry ->
            currentScreen = backStackEntry.destination.route ?: "home"
        }
    }

    val tabs = remember {
        listOf(
            BovTab("home", "Inicio", "home"),
            BovTab("calendar", "Calendario", "calendar-days"),
            BovTab("mic", "Hablar", "mic", isCta = true),
            BovTab("dashboard", "Dashboard", "grid-3x3"),
            BovTab("summary", "Resumen", "bar-chart-3"),
        )
    }

    val showTabBar = currentScreen in listOf("home", "calendar", "dashboard", "summary")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "voice",
                modifier = Modifier.fillMaxSize(),
            ) {
            composable("home") {
                HomeScreen(
                    onNavigateToVoice = { navController.navigate("voice") },
                    onNavigateToTab = { route -> navController.navigate(route) },
                    onOpenBus = { navController.navigate("calendar") },
                    activeTab = "home",
                    paddingValues = innerPadding
                )
            }
            composable("calendar") {
                CalendarScreen(
                    onBack = { navController.popBackStack() },
                    onMic = { navController.navigate("voice") },
                    onTab = { route -> navController.navigate(route) },
                    activeTab = "calendar",
                    paddingValues = innerPadding
                )
            }
            composable("voice") {
                // Intercept hardware back to go to home instead of exiting
                BackHandler {
                    navController.navigate("home") {
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                VoiceScreen(
                    onClose = {
                        navController.navigate("home") {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onConfirm = {
                        navController.navigate("home") {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAdvancedChat = { navController.navigate("advancedchat") },
                )
            }
            composable("dashboard") {
                DashboardScreen(
                    onMic = { navController.navigate("voice") },
                    onTab = { route -> navController.navigate(route) },
                    activeTab = "dashboard",
                    paddingValues = innerPadding
                )
            }
            composable("summary") {
                SummaryScreen(
                    paddingValues = innerPadding
                )
            }

            composable("advancedchat") {
                AdvancedChatScreen(
                    onClose = { navController.popBackStack() },
                )
            }
        }
        }

        // Bottom bar OVERLAY — contenido scrolleable pasa detrás para efecto glass
        if (showTabBar) {
            BovTabBar(
                tabs = tabs,
                activeTab = currentScreen,
                onTabChange = { newRoute ->
                    navController.navigate(newRoute) {
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onMicClick = { navController.navigate("voice") },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
