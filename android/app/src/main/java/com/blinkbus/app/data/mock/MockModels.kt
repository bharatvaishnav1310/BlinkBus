package com.blinkbus.app.data.mock

import androidx.compose.ui.graphics.Color
import com.blinkbus.app.ui.components.MapPoint

enum class BusStatus { ON_TIME, DELAYED, CANCELLED, NO_SIGNAL }

data class BusStop(
    val id: String,
    val name: String,
    val scheduledTime: String,
    val simulatedTime: String,
    val mapX: Float,
    val mapY: Float,
    val distanceKmFromStart: Float
)

data class DemoBus(
    val id: String,
    val operator: String,
    val busNumber: String,
    val busType: String,
    val origin: String,
    val destination: String,
    val departureTime: String,
    val arrivalTime: String,
    val duration: String,
    val fare: Int,
    val availableSeats: Int,
    val totalSeats: Int,
    val occupiedSeatNumbers: Set<Int>,
    val supportsSeatMap: Boolean,
    val trackingAvailable: Boolean,
    val status: BusStatus,
    val currentStopIndex: Int,
    val progressBetweenStops: Float, // 0f..1f
    val distanceAwayKm: Float,
    val etaMinutes: Int,
    val lastSimulatedUpdate: String,
    val driverName: String,
    val driverInitials: String,
    val conductorName: String,
    val conductorInitials: String,
    val isMoving: Boolean,
    val stops: List<BusStop>
) {
    val routePoints: List<MapPoint>
        get() = stops.map { MapPoint(it.mapX, it.mapY, it.name) }

    fun currentMapPoint(): MapPoint {
        if (stops.isEmpty()) return MapPoint(0.5f, 0.5f)
        val fromIdx = currentStopIndex.coerceIn(0, stops.lastIndex)
        val toIdx = (fromIdx + 1).coerceAtMost(stops.lastIndex)
        val a = stops[fromIdx]
        val b = stops[toIdx]
        val t = progressBetweenStops.coerceIn(0f, 1f)
        return MapPoint(a.mapX + (b.mapX - a.mapX) * t, a.mapY + (b.mapY - a.mapY) * t)
    }

    val nextStopName: String
        get() = stops.getOrNull((currentStopIndex + 1).coerceAtMost(stops.lastIndex))?.name ?: destination

    val currentLocationLabel: String
        get() = stops.getOrNull(currentStopIndex)?.name ?: origin
}

enum class RideRequestState { IDLE, WAITING, ACCEPTED, DECLINED, EXPIRED, COMPLETED }

data class DemoCabDriver(
    val id: String,
    val name: String,
    val initials: String,
    val vehicleModel: String,
    val registrationMasked: String,
    val rating: Float,
    val tripsCount: Int,
    val currentLocation: String,
    val routeOrigin: String,
    val routeDestination: String,
    val isOnUserRoute: Boolean,
    val routeOverlapPercent: Int,
    val detourMinutes: Int,
    val pickupEtaMinutes: Int,
    val seatsAvailable: Int,
    val estimatedFare: Int,
    val mapX: Float,
    val mapY: Float,
    val routePoints: List<MapPoint>,
    val isDemoAvailable: Boolean = true
)

enum class ReportType { LOST, FOUND }

enum class ReportStatus(val label: String) {
    SUBMITTED("Report Submitted"),
    UNDER_REVIEW("Under Review"),
    MATCH_FOUND("Possible Match Identified"),
    OPERATOR_CONTACTED("Operator Contacted"),
    RECOVERED("Item Recovered")
}

data class LostFoundReport(
    val id: String,
    val type: ReportType,
    val category: String,
    val itemName: String,
    val description: String,
    val busNumber: String,
    val route: String,
    val date: String,
    val approxTime: String,
    val locationNote: String,
    val status: ReportStatus,
    val handoverStatus: String = "With Depot Staff (Demo)"
)

data class PossibleMatchItem(
    val id: String,
    val category: String,
    val generalSummary: String,
    val matchingRoute: String,
    val matchingDate: String,
    val matchScorePercent: Int
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: String,
    val delivered: Boolean = true
)

data class TouristDestination(
    val id: String,
    val name: String,
    val city: String,
    val tag: String,
    val description: String,
    val rating: Float,
    val suggestedDuration: String,
    val bestTime: String,
    val accentColor: Color,
    val mapX: Float,
    val mapY: Float,
    val imageRes: Int? = null,
    val galleryRes: List<Int> = emptyList(),
    val entryNote: String = "Illustrative demo info",
    val highlights: List<String> = emptyList()
)

data class TouristBus(
    val id: String,
    val operator: String,
    val tourName: String,
    val city: String,
    val route: String,
    val duration: String,
    val price: Int,
    val nextDeparture: String,
    val trackingAvailable: Boolean,
    val stops: List<BusStop>,
    val accentColor: Color
)

data class TourGuide(
    val id: String,
    val name: String,
    val initials: String,
    val city: String,
    val languages: List<String>,
    val expertise: String,
    val rating: Float,
    val reviewsCount: Int,
    val experienceYears: Int,
    val hourlyPrice: Int,
    val bio: String,
    val availableToday: Boolean,
    val avatarRes: Int? = null
)

data class ItineraryStop(
    val time: String,
    val placeName: String,
    val description: String,
    val durationLabel: String,
    val distanceFromPrev: String,
    val travelTime: String,
    val accentColor: Color
)

data class SocialProfile(
    val id: String,
    val displayName: String,
    val initials: String,
    val bio: String,
    val interests: List<String>,
    val prefersText: Boolean,
    val prefersVoice: Boolean,
    val availableNow: Boolean,
    val cityLabel: String,
    val accentColor: Color
)

enum class BookingKind(val label: String) {
    BUS("Bus Ticket"),
    BLINK_RIDE("Blink Ride"),
    TOURIST_BUS("Tourist Bus"),
    TOUR_GUIDE("Tour Guide")
}

enum class BookingStatus(val label: String) {
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class DemoBooking(
    val id: String,
    val kind: BookingKind,
    val title: String,
    val subtitle: String,
    val date: String,
    val time: String,
    val fare: Int,
    val status: BookingStatus,
    val seatSummary: String = "",
    val passengerName: String = "Aarav Sharma",
    val busId: String? = null
)

enum class NotificationGroup(val label: String) {
    BUS("Bus Updates"),
    BOOKING("Booking Updates"),
    RIDE("Blink Ride"),
    TOURISM("Tourism"),
    LOST_FOUND("Lost & Found"),
    CONNECT("Blink Connect")
}

data class DemoNotification(
    val id: String,
    val group: NotificationGroup,
    val title: String,
    val message: String,
    val timestamp: String,
    val isUnread: Boolean,
    val targetRoute: String
)

data class UserProfileState(
    val firstName: String = "Aarav",
    val fullName: String = "Aarav Sharma",
    val phone: String = "+91 98XXX XX410",
    val email: String = "aarav.demo@blinkbus.app",
    val language: String = "English",
    val communicationPref: String = "Text preferred",
    val savedHome: String = "City Centre, Block B",
    val savedWork: String = "University Tech Park",
    val connectConsentGiven: Boolean = false
)

