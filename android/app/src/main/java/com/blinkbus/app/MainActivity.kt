package com.blinkbus.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.blinkbus.app.ui.BlinkBusRoot
import com.blinkbus.app.ui.theme.BlinkBusLightTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val session = (application as BlinkBusApp).sessionHolder

        setContent {
            BlinkBusLightTheme {
                BlinkBusRoot(session = session)
            }
        }
    }
}
