package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.domain.DisplayCurrencyManager
import com.example.domain.model.AppSettings
import com.example.ui.navigation.FintechApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val container = (applicationContext as MyApplication).container
        DisplayCurrencyManager.attachRepository(container.exchangeRateRepository)
        
        setContent {
            val settingsState by container.settingsRepository.observeSettings()
                .collectAsState(initial = AppSettings())
            
            LaunchedEffect(Unit) {
                container.exchangeRateRepository.refreshRates()
            }

            LaunchedEffect(settingsState.displayCurrency) {
                DisplayCurrencyManager.setDisplayCurrency(settingsState.displayCurrency)
            }
            
            val isDarkTheme = when (settingsState.theme) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                FintechApp()
            }
        }
    }
}
