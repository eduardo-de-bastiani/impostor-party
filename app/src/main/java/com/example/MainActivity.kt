package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.GameScreen
import com.example.ui.screens.*
import com.example.ui.theme.ImpostorTheme
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val gameViewModel: GameViewModel = viewModel()
            val settings by gameViewModel.settings.collectAsState()
            val currentScreen by gameViewModel.currentScreen.collectAsState()

            ImpostorTheme(themeMode = settings.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Crossfade(
                        targetState = currentScreen,
                        animationSpec = tween(durationMillis = 300),
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            GameScreen.HOME -> HomeScreen(viewModel = gameViewModel)
                            GameScreen.PLAYER_SETUP -> PlayerSetupScreen(viewModel = gameViewModel)
                            GameScreen.CATEGORY_SELECT -> CategorySelectScreen(viewModel = gameViewModel)
                            GameScreen.GAME_SETTINGS -> GameSettingsScreen(viewModel = gameViewModel)
                            GameScreen.ROLE_REVEAL -> RoleRevealScreen(viewModel = gameViewModel)
                            GameScreen.IN_GAME -> InGameScreen(viewModel = gameViewModel)
                            GameScreen.VOTING, GameScreen.RESULTS -> VotingResultScreen(viewModel = gameViewModel)
                        }
                    }
                }
            }
        }
    }
}
