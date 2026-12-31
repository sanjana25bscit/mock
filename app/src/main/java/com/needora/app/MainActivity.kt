package com.needora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.needora.app.ui.navigation.NeedoraApp
import com.needora.app.ui.theme.NeedoraTheme
import com.needora.app.ui.viewmodel.NeedoraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NeedoraViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            NeedoraTheme(darkTheme = uiState.isDarkTheme) {
                NeedoraApp(viewModel = viewModel)
            }
        }
    }
}
