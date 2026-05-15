package com.bova.Bovapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.screens.*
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
    var currentScreen by remember { mutableStateOf("home") }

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

    Scaffold(
        bottomBar = {
            if (showTabBar) {
                BovTabBar(
                    tabs = tabs,
                    activeTab = currentScreen,
                    onTabChange = { currentScreen = it },
                    onMicClick = { currentScreen = "voice" }
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                "home" -> HomeScreen(
                    onNavigateToVoice = { currentScreen = "voice" },
                    onNavigateToTab = { currentScreen = it },
                    onOpenBus = { currentScreen = "calendar" },
                    activeTab = "home",
                    paddingValues = innerPadding
                )

                "calendar" -> CalendarScreen(
                    onBack = { currentScreen = "home" },
                    onMic = { currentScreen = "voice" },
                    onTab = { currentScreen = it },
                    activeTab = "calendar",
                    paddingValues = innerPadding
                )

                "voice" -> VoiceScreen(
                    onClose = { currentScreen = "home" },
                    onConfirm = { currentScreen = "home" },
                    onAdvancedChat = { currentScreen = "advancedchat" },
                )

                "dashboard" -> DashboardScreen(
                    onMic = { currentScreen = "voice" },
                    onTab = { currentScreen = it },
                    activeTab = "dashboard",
                    paddingValues = innerPadding
                )

                "summary" -> DashboardScreen(
                    onMic = { currentScreen = "voice" },
                    onTab = { currentScreen = it },
                    activeTab = "summary",
                    paddingValues = innerPadding
                )

                "advancedchat" -> AdvancedChatScreen(
                    onClose = { currentScreen = "voice" },
                )
            }
        }
    }
}
