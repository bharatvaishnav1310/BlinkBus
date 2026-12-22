package com.blinkbus.app.data.network

import com.blinkbus.app.data.model.ErrorResponse
import com.blinkbus.app.data.model.HandshakeCompleteRequest
import com.blinkbus.app.data.model.HandshakeCreateRequest
import com.blinkbus.app.data.model.HandshakeData
import com.blinkbus.app.data.model.HandshakeRespondRequest
import com.blinkbus.app.data.model.HealthResponse
import com.blinkbus.app.data.model.RiderSession
import com.blinkbus.app.data.model.RiderSessionCreateRequest
import com.blinkbus.app.data.model.RiderSessionUpdateRequest
import com.blinkbus.app.data.model.RoutesResponse
import com.blinkbus.app.data.model.TicketRequest
import com.blinkbus.app.data.model.TicketResponse
import com.blinkbus.app.data.model.TripInfo
import com.blinkbus.app.data.model.TripLocationRequest
import com.blinkbus.app.data.model.TripLocationResponse
import com.blinkbus.app.data.model.TripStartRequest
import com.blinkbus.app.data.model.TripStatusUpdateRequest
import com.blinkbus.app.data.model.VehicleMatchResponse
import com.blinkbus.app.data.model.WaitingResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class BlinkBusApiException(
    val statusCode: Int,
    val errorCode: String,
    override val message: String
) : Exception(message)

class ApiClient(
    private val apiConfig: ApiConfig,
    val httpClient: OkHttpClient = defaultOkHttpClient()
) {
    @OptIn(ExperimentalSerializationApi::class)
    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private suspend inline fun <reified T> execute(
        method: String,
        path: String,
        query: Map<String, String> = emptyMap(),
        bodyJson: String? = null,
        baseUrlOverride: String? = null
    ): Result<T> = withContext(Dispatchers.IO) {
        runCatching {
            val root = ApiConfig.normalizeBaseUrl(baseUrlOverride ?: apiConfig.baseUrl)
            val httpUrlBuilder = ("$root$path").toHttpUrlOrNull()?.newBuilder()
                ?: throw BlinkBusApiException(0, "INVALID_URL", "Invalid server URL: $root$path")
            query.forEach { (k, v) -> httpUrlBuilder.addQueryParameter(k, v) }

            val reqBuilder = Request.Builder().url(httpUrlBuilder.build())
            when (method) {
                "GET" -> reqBuilder.get()
                "POST" -> reqBuilder.post((bodyJson ?: "{}").toRequestBody(jsonMediaType))
                "PATCH" -> reqBuilder.patch((bodyJson ?: "{}").toRequestBody(jsonMediaType))
                else -> throw IllegalArgumentException("Unsupported method: $method")
            }

            httpClient.newCall(reqBuilder.build()).execute().use { response ->
                val rawBody = response.body.string()
                if (!response.isSuccessful) {
                    val parsed = runCatching {
                        json.decodeFromString<ErrorResponse>(rawBody)
                    }.getOrNull()
                    throw BlinkBusApiException(
                        statusCode = response.code,
                        errorCode = parsed?.errorCode ?: "HTTP_${response.code}",
                        message = parsed?.message ?: rawBody.ifBlank { "HTTP ${response.code}" }
                    )
                }
                json.decodeFromString<T>(rawBody)
            }
        }
    }

    suspend fun getHealth(baseUrlOverride: String? = null): Result<HealthResponse> =
        execute("GET", "/health", baseUrlOverride = baseUrlOverride)

    suspend fun getRoutes(): Result<RoutesResponse> =
        execute("GET", "/routes")

    suspend fun createRiderSession(
        displayName: String,
        pickupStopId: String,
        dropStopId: String
    ): Result<RiderSession> = execute(
        "POST",
        "/rider/session",
        bodyJson = json.encodeToString(
            RiderSessionCreateRequest(displayName, pickupStopId, dropStopId)
        )
    )

    suspend fun updateRiderSession(
        riderSessionId: String,
        pickupStopId: String? = null,
        dropStopId: String? = null,
        stillAtSpot: Boolean? = null,
        gotARide: Boolean? = null
    ): Result<RiderSession> = execute(
        "PATCH",
        "/rider/session/$riderSessionId",
        bodyJson = json.encodeToString(
            RiderSessionUpdateRequest(pickupStopId, dropStopId, stillAtSpot, gotARide)
        )
    )

    suspend fun matchVehicles(
        riderSessionId: String,
        includeFiltered: Boolean = false
    ): Result<VehicleMatchResponse> = execute(
        "GET",
        "/vehicles/match",
        query = mapOf(
            "rider_session_id" to riderSessionId,
            "include_filtered" to includeFiltered.toString()
        )
    )

    suspend fun startTrip(
        vehicleCode: String,
        vehicleType: String,
        operatorName: String,
        routeId: String,
        seatsAvailable: Boolean = true,
        gpsActive: Boolean = true
    ): Result<TripInfo> = execute(
        "POST",
        "/trip/start",
        bodyJson = json.encodeToString(
            TripStartRequest(vehicleCode, vehicleType, operatorName, routeId, seatsAvailable, gpsActive)
        )
    )

    suspend fun updateTripStatus(
        tripId: String,
        seatsAvailable: Boolean? = null,
        flipReturnRoute: Boolean? = null,
        endEarly: Boolean? = null,
        endTrip: Boolean? = null
    ): Result<TripInfo> = execute(
        "PATCH",
        "/trip/$tripId/status",
        bodyJson = json.encodeToString(
            TripStatusUpdateRequest(seatsAvailable, flipReturnRoute, endEarly, endTrip)
        )
    )

    suspend fun postLocation(
        tripId: String,
        lat: Double,
        lng: Double,
        speedKmh: Double
    ): Result<TripLocationResponse> = execute(
        "POST",
        "/trip/$tripId/location",
        bodyJson = json.encodeToString(TripLocationRequest(lat, lng, speedKmh))
    )

    suspend fun getWaiting(tripId: String): Result<WaitingResponse> =
        execute("GET", "/trip/$tripId/waiting")

    suspend fun recordTicket(
        tripId: String,
        fareInr: Int,
        paymentMode: String,
        count: Int = 1
    ): Result<TicketResponse> = execute(
        "POST",
        "/trip/$tripId/ticket",
        bodyJson = json.encodeToString(TicketRequest(fareInr, paymentMode, count))
    )

    suspend fun createHandshake(
        riderSessionId: String,
        tripId: String,
        initiatedBy: String
    ): Result<HandshakeData> = execute(
        "POST",
        "/handshake/create",
        bodyJson = json.encodeToString(
            HandshakeCreateRequest(riderSessionId, tripId, initiatedBy)
        )
    )

    suspend fun respondHandshake(
        handshakeId: String,
        actorRole: String,
        decision: String
    ): Result<HandshakeData> = execute(
        "POST",
        "/handshake/$handshakeId/respond",
        bodyJson = json.encodeToString(HandshakeRespondRequest(actorRole, decision))
    )

    suspend fun completeHandshake(
        handshakeId: String,
        outcome: String
    ): Result<HandshakeData> = execute(
        "POST",
        "/handshake/$handshakeId/complete",
        bodyJson = json.encodeToString(HandshakeCompleteRequest(outcome))
    )

    companion object {
        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .build()
    }
}
