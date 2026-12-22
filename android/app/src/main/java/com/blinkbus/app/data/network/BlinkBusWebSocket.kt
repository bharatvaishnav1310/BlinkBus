package com.blinkbus.app.data.network

import com.blinkbus.app.data.model.WsEnvelope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.time.Instant
import kotlin.math.min

enum class WsState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING
}

class BlinkBusWebSocket(
    private val apiConfig: ApiConfig,
    private val okHttpClient: OkHttpClient,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _events = MutableSharedFlow<WsEnvelope>(replay = 0, extraBufferCapacity = 64)
    val events: SharedFlow<WsEnvelope> = _events.asSharedFlow()

    private val _connectionState = MutableStateFlow(WsState.DISCONNECTED)
    val connectionState: StateFlow<WsState> = _connectionState.asStateFlow()

    private var activeSocket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var shouldStayConnected: Boolean = false
    private var currentRole: String? = null
    private var currentEntityId: String? = null
    private var attempt: Int = 0

    fun connect(role: String, entityId: String) {
        currentRole = role
        currentEntityId = entityId
        shouldStayConnected = true
        attempt = 0
        reconnectJob?.cancel()
        openSocket()
    }

    private fun openSocket() {
        val role = currentRole ?: return
        val entityId = currentEntityId ?: return
        if (!shouldStayConnected) return

        activeSocket?.cancel()
        _connectionState.value = if (attempt == 0) WsState.CONNECTING else WsState.RECONNECTING

        val url = "${apiConfig.wsUrl}?role=$role&id=$entityId"
        val request = Request.Builder().url(url).build()

        activeSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                attempt = 0
                _connectionState.value = WsState.CONNECTED
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching {
                    json.decodeFromString<WsEnvelope>(text)
                }.onSuccess { envelope ->
                    _events.tryEmit(envelope)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                scheduleReconnect()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (shouldStayConnected) {
                    scheduleReconnect()
                } else {
                    _connectionState.value = WsState.DISCONNECTED
                }
            }
        })
    }

    private fun scheduleReconnect() {
        if (!shouldStayConnected) {
            _connectionState.value = WsState.DISCONNECTED
            return
        }
        _connectionState.value = WsState.RECONNECTING
        val delayMs = min(15_000L, 1_000L shl attempt.coerceAtMost(4))
        attempt += 1
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(delayMs)
            openSocket()
        }
    }

    fun sendPing(): Boolean {
        val envelope = WsEnvelope(
            event = "ping",
            timestamp = Instant.now().toString(),
            data = JsonObject(emptyMap())
        )
        return activeSocket?.send(json.encodeToString(envelope)) ?: false
    }

    fun sendLocationTick(lat: Double, lng: Double, speedKmh: Double): Boolean {
        val tripId = currentEntityId ?: return false
        val envelope = WsEnvelope(
            event = "location.tick",
            timestamp = Instant.now().toString(),
            data = buildJsonObject {
                put("trip_id", tripId)
                put("lat", lat)
                put("lng", lng)
                put("speed_kmh", speedKmh)
            }
        )
        return activeSocket?.send(json.encodeToString(envelope)) ?: false
    }

    fun disconnect() {
        shouldStayConnected = false
        reconnectJob?.cancel()
        reconnectJob = null
        activeSocket?.close(1000, "client_disconnect")
        activeSocket = null
        _connectionState.value = WsState.DISCONNECTED
    }
}
