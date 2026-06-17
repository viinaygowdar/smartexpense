package com.smartexpense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartexpense.presentation.SmartExpenseAppRoot
import com.smartexpense.presentation.theme.SmartExpenseTheme
import com.smartexpense.presentation.viewmodel.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val darkModeEnabled by themeViewModel.darkMode.collectAsState()
            val useDark = darkModeEnabled ?: isSystemInDarkTheme()

            SmartExpenseTheme(darkTheme = useDark, dynamicColor = false) {
                SmartExpenseAppRoot()
            }
        }
    }
}
