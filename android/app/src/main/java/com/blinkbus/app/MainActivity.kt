package com.blinkbus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.blinkbus.app.data.repository.AppRole
import com.blinkbus.app.ui.cab.CabDriverScreen
import com.blinkbus.app.ui.common.RolePickerScreen
import com.blinkbus.app.ui.conductor.ConductorScreen
import com.blinkbus.app.ui.rider.RiderScreen
import com.blinkbus.app.ui.theme.BlinkBusLightTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val session = (application as BlinkBusApp).sessionHolder

        setContent {
            BlinkBusLightTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "role_picker"
                ) {
                    composable("role_picker") {
                        RolePickerScreen(
                            session = session,
                            onSelectRole = { role ->
                                when (role) {
                                    AppRole.RIDER -> navController.navigate("rider")
                                    AppRole.BUS -> navController.navigate("conductor")
                                    AppRole.CAB -> navController.navigate("cab")
                                }
                            }
                        )
                    }
                    composable("rider") {
                        RiderScreen(
                            session = session,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("conductor") {
                        ConductorScreen(
                            session = session,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("cab") {
                        CabDriverScreen(
                            session = session,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
