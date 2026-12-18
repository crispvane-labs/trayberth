package com.crispvanelabs.trayberth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.crispvanelabs.trayberth.ui.FloorPlanScreen
import com.crispvanelabs.trayberth.ui.theme.TrayberthTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrayberthTheme {
                FloorPlanScreen()
            }
        }
    }
}
