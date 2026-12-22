package com.blinkbus.app.data.repository

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.data.network.ApiClient
import com.blinkbus.app.data.network.ApiConfig
import com.blinkbus.app.data.network.BlinkBusWebSocket

enum class AppRole {
    RIDER,
    BUS,
    CAB
}

class AppSessionHolder(context: Context) {
    val apiConfig: ApiConfig = ApiConfig(context.applicationContext)
    val apiClient: ApiClient = ApiClient(apiConfig)
    val wsClient: BlinkBusWebSocket = BlinkBusWebSocket(apiConfig, apiClient.httpClient, apiClient.json)

    var displayName by mutableStateOf("Aarav")
    var selectedRole by mutableStateOf<AppRole?>(null)
    var language by mutableStateOf("en") // "en" | "hi"
    var routes by mutableStateOf<List<RouteInfo>>(emptyList())
    var serverReachable by mutableStateOf<Boolean?>(null)
    var serverStatusDetail by mutableStateOf("")
}
