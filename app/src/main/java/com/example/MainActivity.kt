package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.WhotAdManager
import com.example.game.AppViewModel
import com.example.ui.navigation.WhotNavGraph
import com.example.ui.theme.VeNDollsWhotTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    WhotAdManager.initialize(this)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      VeNDollsWhotTheme {
        val appViewModel: AppViewModel = viewModel()
        WhotNavGraph(appViewModel = appViewModel)
      }
    }
  }
}
