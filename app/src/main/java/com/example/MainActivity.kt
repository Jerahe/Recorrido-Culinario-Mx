package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.RecorridoDatabase
import com.example.data.model.ThemePreference
import com.example.data.repository.RestaurantRepository
import com.example.ui.navigation.RecorridoApp
import com.example.ui.state.RecorridoViewModel
import com.example.ui.theme.MesaVivaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: RecorridoViewModel by viewModels {
        val db = RecorridoDatabase.getInstance(applicationContext)
        val repository = RestaurantRepository(db.recorridoDao())
        RecorridoViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (uiState.preferences.themePreference) {
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }
            MesaVivaTheme(darkTheme = darkTheme) {
                RecorridoApp(viewModel = viewModel)
            }
        }
    }
}
