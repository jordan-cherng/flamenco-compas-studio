package com.flamencocompas.studio

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flamencocompas.studio.ui.MainScreen
import com.flamencocompas.studio.ui.theme.FlamencoCompasTheme
import com.flamencocompas.studio.viewmodel.CompasViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val vm: CompasViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            // Keep screen awake automatically during rhythm practice playback
            DisposableEffect(state.isPlaying) {
                if (state.isPlaying) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            FlamencoCompasTheme(darkThemeOverride = state.darkThemeOverride) {
                MainScreen(
                    state = state,
                    viewModel = vm
                )
            }
        }
    }
}
