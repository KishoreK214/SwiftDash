package com.smartspend.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartspend.ai.ui.navigation.SmartSpendNavHost
import com.smartspend.ai.ui.theme.SmartSpendTheme
import com.smartspend.ai.viewmodel.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val followSystem by themeViewModel.followSystemTheme.collectAsState()
            val savedDarkTheme by themeViewModel.isDarkTheme.collectAsState()
            
            val isDarkTheme = if (followSystem) isSystemInDarkTheme() else (savedDarkTheme ?: isSystemInDarkTheme())

            SmartSpendTheme(darkTheme = isDarkTheme) {
                SmartSpendNavHost()
            }
        }
    }
}
