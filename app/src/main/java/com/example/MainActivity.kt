package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.core.database.entity.ChannelEntity
import com.example.feature.content.ContentScreen
import com.example.feature.dashboard.DashboardScreen
import com.example.feature.dashboard.DashboardViewModel
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.player.PlayerScreen
import com.example.feature.settings.SettingsScreen
import com.example.feature.settings.SettingsViewModel
import com.example.ui.theme.MyApplicationTheme

enum class Screen {
    Dashboard,
    Content,
    Settings
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F1115) // Luxury dark slate theme background
                ) {
                    var currentScreen by remember { mutableStateOf(Screen.Dashboard) }
                    var activeChannel by remember { mutableStateOf<ChannelEntity?>(null) }
                    val app = LocalContext.current.applicationContext as IPTVApplication
                    
                    val dashboardViewModel = remember { DashboardViewModel(app.container.channelRepository) }
                    val settingsViewModel = remember { 
                        SettingsViewModel(
                            app.container.settingsRepository, 
                            app.container.channelRepository
                        ) 
                    }

                    val subscriptions by settingsViewModel.subscriptions.collectAsState()

                    if (subscriptions.isEmpty()) {
                        OnboardingScreen(viewModel = settingsViewModel)
                    } else if (activeChannel != null) {
                        PlayerScreen(
                            streamUrl = activeChannel!!.streamUrl,
                            channelName = activeChannel!!.name,
                            channelId = activeChannel!!.id,
                            initialIsFavorite = activeChannel!!.isFavorite,
                            onBack = { activeChannel = null }
                        )
                    } else {
                        when (currentScreen) {
                            Screen.Dashboard -> {
                                DashboardScreen(
                                    viewModel = dashboardViewModel,
                                    onChannelSelected = { activeChannel = it },
                                    onSettingsClick = { currentScreen = Screen.Settings },
                                    onCategorySelected = { category ->
                                        currentScreen = Screen.Content
                                    }
                                )
                            }
                            Screen.Content -> {
                                ContentScreen(
                                    viewModel = dashboardViewModel,
                                    onChannelSelected = { activeChannel = it },
                                    onBack = { currentScreen = Screen.Dashboard }
                                )
                            }
                            Screen.Settings -> {
                                SettingsScreen(
                                    viewModel = settingsViewModel,
                                    onBack = { currentScreen = Screen.Dashboard }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
