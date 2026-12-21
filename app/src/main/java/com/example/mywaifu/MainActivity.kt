package com.example.mywaifu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.mywaifu.ui.screen.AuthScreen
import com.example.mywaifu.ui.screen.BattleScreen
import com.example.mywaifu.ui.screen.WaifuMainScreen
import com.example.mywaifu.ui.theme.MywaifuTheme
import com.example.mywaifu.ui.viewmodel.WaifuViewModel

enum class Screen {
    Main, Battle
}

class MainActivity : ComponentActivity() {

    private val viewModel: WaifuViewModel by viewModels {
        WaifuViewModel.Factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MywaifuTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                    var currentScreen by remember { mutableStateOf(Screen.Main) }

                    if (!isLoggedIn) {
                        AuthScreen(viewModel = viewModel)
                    } else {
                        Crossfade(
                            targetState = currentScreen,
                            label = "ScreenTransition"
                        ) { screen ->
                            when (screen) {
                                Screen.Main -> WaifuMainScreen(
                                    viewModel = viewModel,
                                    onNavigateToBattle = { currentScreen = Screen.Battle }
                                )
                                Screen.Battle -> BattleScreen(
                                    viewModel = viewModel,
                                    onBack = { currentScreen = Screen.Main }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
