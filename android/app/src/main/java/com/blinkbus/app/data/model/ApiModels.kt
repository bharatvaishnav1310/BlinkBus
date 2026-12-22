package com.blinkbus.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class ErrorResponse(
    @SerialName("error_code") val errorCode: String = "UNKNOWN_ERROR",
    val message: String = "Request failed"
)

@Serializable
data class HealthResponse(
    val status: String = "ok",
    val service: String = "blinkbus-backend",
    val timestamp: String = "",
    @SerialName("active_trips") val activeTrips: Int = 0,
    @SerialName("active_riders") val activeRiders: Int = 0,
    @SerialName("active_handshakes") val activeHandshakes: Int = 0,
    @SerialName("ws_connections") val wsConnections: Int = 0
)

@Serializable
data class StopInfo(
    @SerialName("stop_id") val stopId: String,
    val name: String,
    @SerialName("name_hi") val nameHi: String = "",
    val lat: Double,
    val lng: Double,
    @SerialName("order_index") val orderIndex: Int = 0,
    @SerialName("is_bypass") val isBypass: Boolean = false
)

@Serializable
data class RouteInfo(
    @SerialName("route_id") val routeId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("display_name_hi") val displayNameHi: String = "",
    @SerialName("variant_label") val variantLabel: String = "",
    @SerialName("is_bypass_route") val isBypassRoute: Boolean = false,
    @SerialName("reverse_route_id") val reverseRouteId: String? = null,
    @SerialName("approx_distance_km") val approxDistanceKm: Double = 0.0,
    val stops: List<StopInfo> = emptyList(),
    val polyline: List<List<Double>> = emptyList()
)

@Serializable
data class RoutesResponse(
    @SerialName("coordinates_note") val coordinatesNote: String = "",
    val routes: List<RouteInfo> = emptyList()
)

@Serializable
data class RiderSessionCreateRequest(
    @SerialName("display_name") val displayName: String,
    @SerialName("pickup_stop_id") val pickupStopId: String,
    @SerialName("drop_stop_id") val dropStopId: String
)

@Serializable
data class RiderSessionUpdateRequest(
    @SerialName("pickup_stop_id") val pickupStopId: String? = null,
    @SerialName("drop_stop_id") val dropStopId: String? = null,
    @SerialName("still_at_spot") val stillAtSpot: Boolean? = null,
    @SerialName("got_a_ride") val gotARide: Boolean? = null
)

@Serializable
data class RiderSession(
    @SerialName("rider_session_id") val riderSessionId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("pickup_stop_id") val pickupStopId: String,
    @SerialName("pickup_stop_name") val pickupStopName: String = "",
    @SerialName("pickup_lat") val pickupLat: Double = 0.0,
    @SerialName("pickup_lng") val pickupLng: Double = 0.0,
    @SerialName("drop_stop_id") val dropStopId: String,
    @SerialName("drop_stop_name") val dropStopName: String = "",
    val active: Boolean = true,
    @SerialName("got_a_ride") val gotARide: Boolean = false,
    @SerialName("confirmed_handshake_id") val confirmedHandshakeId: String? = null,
    @SerialName("last_confirmed_at") val lastConfirmedAt: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class MatchedVehicle(
    @SerialName("trip_id") val tripId: String,
    @SerialName("vehicle_code") val vehicleCode: String,
    @SerialName("vehicle_type") val vehicleType: String,
    @SerialName("operator_name") val operatorName: String,
    @SerialName("route_id") val routeId: String,
    @SerialName("route_display_name") val routeDisplayName: String = "",
    @SerialName("variant_label") val variantLabel: String = "",
    @SerialName("is_bypass_route") val isBypassRoute: Boolean = false,
    @SerialName("seats_available") val seatsAvailable: Boolean = true,
    val lat: Double,
    val lng: Double,
    @SerialName("speed_kmh") val speedKmh: Double = 0.0,
    @SerialName("current_progress_index") val currentProgressIndex: Double = 0.0,
    @SerialName("distance_to_pickup_km") val distanceToPickupKm: Double = 0.0,
    @SerialName("eta_minutes") val etaMinutes: Int = 0,
    val freshness: String = "live",
    @SerialName("last_seen_seconds") val lastSeenSeconds: Int = 0,
    @SerialName("last_location_at") val lastLocationAt: String = "",
    @SerialName("active_handshake_id") val activeHandshakeId: String? = null,
    @SerialName("active_handshake_status") val activeHandshakeStatus: String? = null
)

@Serializable
data class FilteredVehicle(
    @SerialName("trip_id") val tripId: String,
    @SerialName("vehicle_code") val vehicleCode: String,
    @SerialName("vehicle_type") val vehicleType: String,
    @SerialName("route_id") val routeId: String,
    @SerialName("variant_label") val variantLabel: String = "",
    val lat: Double,
    val lng: Double,
    val freshness: String = "live",
    @SerialName("filter_code") val filterCode: String,
    @SerialName("filter_reason") val filterReason: String
)

@Serializable
data class FilteredOutSummary(
    @SerialName("total_active_trips") val totalActiveTrips: Int = 0,
    val matched: Int = 0,
    @SerialName("wrong_direction") val wrongDirection: Int = 0,
    @SerialName("seats_full") val seatsFull: Int = 0,
    @SerialName("route_mismatch") val routeMismatch: Int = 0,
    @SerialName("already_passed") val alreadyPassed: Int = 0,
    @SerialName("stale_gps") val staleGps: Int = 0,
    val rejected: Int = 0
)

@Serializable
data class VehicleMatchResponse(
    @SerialName("rider_session_id") val riderSessionId: String,
    @SerialName("pickup_stop_id") val pickupStopId: String,
    @SerialName("drop_stop_id") val dropStopId: String,
    @SerialName("evaluated_at") val evaluatedAt: String = "",
    @SerialName("matched_vehicles") val matchedVehicles: List<MatchedVehicle> = emptyList(),
    @SerialName("filtered_out_summary") val filteredOutSummary: FilteredOutSummary = FilteredOutSummary(),
    @SerialName("filtered_out_vehicles") val filteredOutVehicles: List<FilteredVehicle> = emptyList()
)

@Serializable
data class TripStartRequest(
    @SerialName("vehicle_code") val vehicleCode: String,
    @SerialName("vehicle_type") val vehicleType: String,
    @SerialName("operator_name") val operatorName: String,
    @SerialName("route_id") val routeId: String,
    @SerialName("seats_available") val seatsAvailable: Boolean = true,
    @SerialName("gps_active") val gpsActive: Boolean = true
)

@Serializable
data class TripStatusUpdateRequest(
    @SerialName("seats_available") val seatsAvailable: Boolean? = null,
    @SerialName("flip_return_route") val flipReturnRoute: Boolean? = null,
    @SerialName("end_early") val endEarly: Boolean? = null,
    @SerialName("end_trip") val endTrip: Boolean? = null
)

@Serializable
data class TripInfo(
    @SerialName("trip_id") val tripId: String,
    @SerialName("vehicle_code") val vehicleCode: String,
    @SerialName("vehicle_type") val vehicleType: String,
    @SerialName("operator_name") val operatorName: String,
    @SerialName("route_id") val routeId: String,
    @SerialName("route_display_name") val routeDisplayName: String = "",
    @SerialName("variant_label") val variantLabel: String = "",
    @SerialName("is_bypass_route") val isBypassRoute: Boolean = false,
    @SerialName("reverse_route_id") val reverseRouteId: String? = null,
    val status: String = "active",
    @SerialName("seats_available") val seatsAvailable: Boolean = true,
    @SerialName("gps_active") val gpsActive: Boolean = true,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    @SerialName("speed_kmh") val speedKmh: Double = 0.0,
    @SerialName("current_progress_index") val currentProgressIndex: Double = 0.0,
    val freshness: String = "live",
    @SerialName("last_seen_seconds") val lastSeenSeconds: Int = 0,
    @SerialName("last_location_at") val lastLocationAt: String = "",
    @SerialName("started_at") val startedAt: String = "",
    @SerialName("ended_at") val endedAt: String? = null,
    @SerialName("end_reason") val endReason: String? = null
)

@Serializable
data class TripLocationRequest(
    val lat: Double,
    val lng: Double,
    @SerialName("speed_kmh") val speedKmh: Double
)

@Serializable
data class TripLocationResponse(
    @SerialName("trip_id") val tripId: String,
    val lat: Double,
    val lng: Double,
    @SerialName("speed_kmh") val speedKmh: Double,
    @SerialName("current_progress_index") val currentProgressIndex: Double,
    val freshness: String,
    @SerialName("last_seen_seconds") val lastSeenSeconds: Int,
    @SerialName("distance_to_final_stop_km") val distanceToFinalStopKm: Double,
    @SerialName("route_end_approaching") val routeEndApproaching: Boolean,
    val timestamp: String
)

@Serializable
data class RiderWaitingItem(
    @SerialName("rider_session_id") val riderSessionId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("pickup_stop_id") val pickupStopId: String,
    @SerialName("pickup_stop_name") val pickupStopName: String = "",
    @SerialName("pickup_order_index") val pickupOrderIndex: Int = 0,
    @SerialName("drop_stop_id") val dropStopId: String,
    @SerialName("drop_stop_name") val dropStopName: String = "",
    @SerialName("distance_ahead_km") val distanceAheadKm: Double = 0.0,
    @SerialName("pickup_lat") val pickupLat: Double = 0.0,
    @SerialName("pickup_lng") val pickupLng: Double = 0.0,
    @SerialName("active_handshake_id") val activeHandshakeId: String? = null,
    @SerialName("active_handshake_status") val activeHandshakeStatus: String? = null
)

@Serializable
data class ClusterItem(
    @SerialName("cluster_id") val clusterId: String,
    @SerialName("stop_id") val stopId: String,
    @SerialName("stop_name") val stopName: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    @SerialName("waiting_count") val waitingCount: Int = 0,
    @SerialName("distance_ahead_km") val distanceAheadKm: Double = 0.0,
    @SerialName("radius_m") val radiusM: Int = 250,
    @SerialName("representative_rider_session_id") val representativeRiderSessionId: String = "",
    @SerialName("active_handshake_id") val activeHandshakeId: String? = null,
    @SerialName("active_handshake_status") val activeHandshakeStatus: String? = null
)

@Serializable
data class WaitingResponse(
    @SerialName("trip_id") val tripId: String,
    @SerialName("vehicle_type") val vehicleType: String,
    @SerialName("route_id") val routeId: String,
    @SerialName("total_waiting_ahead") val totalWaitingAhead: Int = 0,
    val riders: List<RiderWaitingItem> = emptyList(),
    val clusters: List<ClusterItem> = emptyList()
)

@Serializable
data class TicketRequest(
    @SerialName("fare_inr") val fareInr: Int,
    @SerialName("payment_mode") val paymentMode: String,
    val count: Int = 1
)

@Serializable
data class HisabTotals(
    @SerialName("passengers_count") val passengersCount: Int = 0,
    @SerialName("cash_total_inr") val cashTotalInr: Int = 0,
    @SerialName("upi_total_inr") val upiTotalInr: Int = 0,
    @SerialName("grand_total_inr") val grandTotalInr: Int = 0
)

@Serializable
data class TicketResponse(
    @SerialName("ticket_id") val ticketId: String,
    @SerialName("trip_id") val tripId: String,
    @SerialName("fare_inr") val fareInr: Int,
    @SerialName("payment_mode") val paymentMode: String,
    val count: Int,
    @SerialName("entry_total_inr") val entryTotalInr: Int,
    val totals: HisabTotals = HisabTotals(),
    @SerialName("whatsapp_summary") val whatsappSummary: String = ""
)

@Serializable
data class HandshakeCreateRequest(
    @SerialName("rider_session_id") val riderSessionId: String,
    @SerialName("trip_id") val tripId: String,
    @SerialName("initiated_by") val initiatedBy: String
)

@Serializable
data class HandshakeRespondRequest(
    @SerialName("actor_role") val actorRole: String,
    val decision: String
)

@Serializable
data class HandshakeCompleteRequest(
    val outcome: String
)

@Serializable
data class HandshakeData(
    @SerialName("handshake_id") val handshakeId: String,
    @SerialName("rider_session_id") val riderSessionId: String,
    @SerialName("rider_display_name") val riderDisplayName: String = "",
    @SerialName("trip_id") val tripId: String,
    @SerialName("vehicle_code") val vehicleCode: String = "",
    @SerialName("vehicle_type") val vehicleType: String = "bus",
    @SerialName("operator_name") val operatorName: String = "",
    @SerialName("route_id") val routeId: String = "",
    @SerialName("pickup_stop_id") val pickupStopId: String = "",
    @SerialName("pickup_stop_name") val pickupStopName: String = "",
    @SerialName("drop_stop_id") val dropStopId: String = "",
    @SerialName("drop_stop_name") val dropStopName: String = "",
    @SerialName("initiated_by") val initiatedBy: String = "rider",
    val status: String = "pending",
    val outcome: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
    @SerialName("remaining_seconds") val remainingSeconds: Int = 0,
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("cancelled_handshake_ids") val cancelledHandshakeIds: List<String> = emptyList(),
    val reason: String? = null
)

@Serializable
data class WsEnvelope(
    val event: String,
    val timestamp: String = "",
    val data: JsonObject = JsonObject(emptyMap())
)
