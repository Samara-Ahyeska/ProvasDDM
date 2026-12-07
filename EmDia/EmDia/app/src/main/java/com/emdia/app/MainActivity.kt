package com.emdia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.emdia.app.ui.navigation.AppNavHost
import com.emdia.app.ui.theme.EmDiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmDiaTheme {
                AppNavHost()
            }
        }
    }
}
