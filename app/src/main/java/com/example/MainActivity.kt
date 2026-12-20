package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.SaiApp
import com.example.ui.SaiViewModel
import com.example.ui.theme.SaiComputersTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SaiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = state.darkThemeOverride ?: true
            SaiComputersTheme(darkTheme = darkTheme) {
                SaiApp(
                    state = state,
                    viewModel = viewModel,
                    isDarkTheme = darkTheme
                )
            }
        }
    }
}
