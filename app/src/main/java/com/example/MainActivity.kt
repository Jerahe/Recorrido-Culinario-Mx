package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LanguageStore
import com.example.data.local.RecorridoDatabase
import com.example.data.model.ThemePreference
import com.example.data.repository.RestaurantRepository
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.createLocalizedContext
import com.example.ui.navigation.RecorridoApp
import com.example.ui.state.RecorridoViewModel
import com.example.ui.theme.MesaVivaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: RecorridoViewModel by viewModels {
        val db = RecorridoDatabase.getInstance(applicationContext)
        val repository = RestaurantRepository(db.recorridoDao())
        val languageStore = LanguageStore(applicationContext)
        RecorridoViewModel.Factory(repository, languageStore)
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
            val baseContext = LocalContext.current
            val (localizedContext, localizedConfig) = remember(baseContext, uiState.language) {
                createLocalizedContext(baseContext, uiState.language)
            }
            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig,
                LocalAppLanguage provides uiState.language,
            ) {
                MesaVivaTheme(darkTheme = darkTheme) {
                    RecorridoApp(viewModel = viewModel)
                }
            }
        }
    }
}
