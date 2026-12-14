package com.apep.todone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.apep.todone.ui.navigation.ToDoneApp
import com.apep.todone.ui.theme.ToDoneTheme

/** Single activity hosting the whole Compose UI. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToDoneTheme {
                ToDoneApp()
            }
        }
    }
}
