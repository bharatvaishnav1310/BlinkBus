package com.blinkbus.app.data.mock

import androidx.compose.ui.graphics.Color
import com.blinkbus.app.ui.components.MapPoint

enum class BusStatus { ON_TIME, DELAYED, CANCELLED, NO_SIGNAL }

enum class BusClass(
    val label: String,
    val shortLabel: String,
    val ratePerKm: Float,
    val subtitle: String
) {
    ORDINARY("Ordinary", "Ordinary", 1.15f, "₹1.15/km • UDR–CHG ₹130"),
    EXPRESS("Express", "Express", 1.25f, "₹1.25/km • UDR–CHG ₹141"),
    DELUXE_NON_AC("Deluxe (Non-AC)", "Deluxe", 1.55f, "₹1.55/km • UDR–CHG ₹175"),
    DELUXE_AC("Deluxe AC", "Deluxe AC", 2.10f, "₹2.10/km • UDR–CHG ₹237");

    fun computeFare(distanceKm: Float): Int =
        kotlin.math.round(distanceKm * ratePerKm).toInt().coerceAtLeast(15)

    companion object {
        fun fromBusType(busType: String): BusClass {
            val t = busType.lowercase()
            return when {
                t.contains("non-ac") && t.contains("deluxe") -> DELUXE_NON_AC
                t.contains("volvo") || t.contains("super luxury") || (t.contains("ac") && !t.contains("non-ac")) -> DELUXE_AC
                t.contains("deluxe") || t.contains("delux") -> DELUXE_NON_AC
                t.contains("express") -> EXPRESS
                else -> ORDINARY
            }
        }
    }
}

data class BusStop(
    val id: String,
    val name: String,
    val scheduledTime: String,
    val simulatedTime: String,
    val mapX: Float,
    val mapY: Float,
    val distanceKmFromStart: Float
)

data class MatchedTripSegment(
    val bus: DemoBus,
    val fromStop: BusStop,
    val toStop: BusStop,
    val distanceKm: Float,
    val durationText: String
)

private val STOP_ALIASES = mapOf(
    "mangalwar" to "mangalwad chauraha",
    "mangalwada" to "mangalwad chauraha",
    "mangalwad" to "mangalwad chauraha",
    "mangalwad choraha" to "mangalwad chauraha",
    "mangalwad chouraha" to "mangalwad chauraha",
    "kir ki chauki" to "kir ki chowki",
    "keer ki chowki" to "kir ki chowki",
    "kher ki chowki" to "kir ki chowki",
    "kir ki choki" to "kir ki chowki",
    "bhadsora" to "bhadsoda",
    "bhadsawar" to "bhadsoda",
    "bansan" to "bansen",
    "chittor" to "chittorgarh",
    "chittaurgarh" to "chittorgarh",
    "udr" to "udaipur",
    "udaipole" to "udaipur",
    "udiapole" to "udaipur",
    "debaari" to "debari",
    "dabook" to "dabok",
    "bhatevar" to "bhatewar",
    "fatahnagar" to "fatehnagar",
    "fateh nagar" to "fatehnagar",
    "bhupal sagar" to "bhupalsagar",
    "bhopal sagar" to "bhupalsagar",
    "bhopalsagar" to "bhupalsagar",
    "kapason" to "kapasan",
    "kailashpuri" to "eklingji",
    "eklingi" to "eklingji",
    "delwada" to "delwara",
    "nathdwar" to "nathdwara",
    "nimbhera" to "nimbahera"
)

fun normalizeStopQuery(raw: String): String {
    val clean = raw.trim().lowercase()
    if (clean.isEmpty()) return ""
    return STOP_ALIASES[clean] ?: clean
}

private val STOP_CODES = mapOf(
    "udaipur" to "UDR",
    "debari" to "DBR",
    "dabok" to "DBK",
    "bhatewar" to "BTW",
    "kir ki chowki" to "KKC",
    "mangalwad chauraha" to "MGD",
    "mangalwad" to "MGD",
    "bhadsoda" to "BDS",
    "bhadsora" to "BDS",
    "bansen" to "BSN",
    "mavli" to "MVL",
    "fatehnagar" to "FTN",
    "bhupalsagar" to "BPS",
    "kapasan" to "KPS",
    "chittorgarh" to "CHR",
    "nimbahera" to "NMB",
    "sukher" to "SKR",
    "eklingji" to "EKL",
    "delwara" to "DLW",
    "nathdwara" to "NTD",
    "central bus stand" to "CBS",
    "railway station" to "STN",
    "city centre" to "CTR",
    "university" to "UNI",
    "airport" to "APT"
)

fun stopCode(name: String): String {
    val norm = normalizeStopQuery(name)
    STOP_CODES[norm]?.let { return it }
    STOP_CODES.entries.firstOrNull { norm.contains(it.key) }?.let { return it.value }
    return name.trim().replace(Regex("[^A-Za-z]"), "").take(3).uppercase().ifEmpty { "---" }
}

fun parseMinutesOfDay(timeStr: String): Int? {
    val m = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)""", RegexOption.IGNORE_CASE).find(timeStr.trim()) ?: return null
    var h = m.groupValues[1].toIntOrNull() ?: return null
    val min = m.groupValues[2].toIntOrNull() ?: return null
    val ampm = m.groupValues[3].uppercase()
    if (ampm == "PM" && h < 12) h += 12
    if (ampm == "AM" && h == 12) h = 0
    return h * 60 + min
}

private fun formatDurationMinutes(totalMinutes: Int): String {
    val safe = if (totalMinutes < 0) totalMinutes + 24 * 60 else totalMinutes
    val h = safe / 60
    val m = safe % 60
    return when {
        h == 0 -> "${m} min"
        m == 0 -> "${h}h"
        else -> "${h}h ${m}m"
    }
}

enum class StopTimelineState {
    COMPLETED,
    NEXT,
    UPCOMING
}

enum class TripPhase {
    NOT_STARTED,
    IN_TRANSIT,
    COMPLETED
}

data class StopScheduleStatus(
    val stop: BusStop,
    val state: StopTimelineState,
    val scheduledMinutes: Int,
    val statusNote: String,
    val badgeLabel: String? = null
)

data class LiveTripStatus(
    val phase: TripPhase,
    val currentStopIndex: Int,
    val nextStopIndex: Int?,
    val progressBetweenStops: Float,
    val etaToNextMinutes: Int?,
    val headlineLabel: String,
    val stopStatuses: List<StopScheduleStatus>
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
    val stops: List<BusStop>,
    val logoRes: Int? = null,
    val viaLabel: String = ""
) {
    val routePoints: List<MapPoint>
        get() = stops.map { MapPoint(it.mapX, it.mapY, it.name) }

    val actualBusClass: BusClass
        get() = BusClass.fromBusType(busType)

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

    fun matchSegment(fromQuery: String, toQuery: String): MatchedTripSegment? {
        if (stops.size < 2) return null
        val nFrom = normalizeStopQuery(fromQuery)
        val nTo = normalizeStopQuery(toQuery)

        fun matches(stopName: String, query: String): Boolean {
            if (query.isEmpty()) return true
            val s = normalizeStopQuery(stopName)
            return s.contains(query) || query.contains(s)
        }

        val fromIdx = if (nFrom.isEmpty()) 0 else stops.indexOfFirst { matches(it.name, nFrom) }
        val toIdx = if (nTo.isEmpty()) stops.lastIndex else stops.indexOfLast { matches(it.name, nTo) }

        if (fromIdx < 0 || toIdx < 0 || fromIdx >= toIdx) return null

        val fromStop = stops[fromIdx]
        val toStop = stops[toIdx]
        val dist = kotlin.math.abs(toStop.distanceKmFromStart - fromStop.distanceKmFromStart)
        val startMin = parseMinutesOfDay(fromStop.scheduledTime)
        val endMin = parseMinutesOfDay(toStop.scheduledTime)
        val dur = if (startMin != null && endMin != null) {
            formatDurationMinutes(endMin - startMin)
        } else {
            duration
        }
        return MatchedTripSegment(this, fromStop, toStop, dist, dur)
    }

    fun fareForClass(busClass: BusClass, fromQuery: String = "", toQuery: String = ""): Int {
        val seg = matchSegment(fromQuery, toQuery)
        if (seg != null && seg.distanceKm > 0f) {
            return busClass.computeFare(seg.distanceKm)
        }
        val totalDist = stops.lastOrNull()?.distanceKmFromStart ?: 0f
        return if (totalDist > 0f) busClass.computeFare(totalDist) else fare
    }

    fun segmentDistanceKm(fromQuery: String = "", toQuery: String = ""): Float {
        return matchSegment(fromQuery, toQuery)?.distanceKm
            ?: stops.lastOrNull()?.distanceKmFromStart
            ?: 0f
    }

    /**
     * Computes this bus's real-time progress along its own published schedule
     * relative to the device's current local time (minutes since midnight, 0..1439).
     * Properly handles overnight routes (e.g. 09:20 PM -> 12:40 AM).
     */
    fun computeLiveTripStatus(nowMinutes: Int): LiveTripStatus {
        if (stops.isEmpty()) {
            return LiveTripStatus(
                phase = TripPhase.NOT_STARTED,
                currentStopIndex = 0,
                nextStopIndex = null,
                progressBetweenStops = 0f,
                etaToNextMinutes = null,
                headlineLabel = "Schedule unavailable",
                stopStatuses = emptyList()
            )
        }

        // Build strictly monotonic stop times in minutes (handle overnight wrap-around)
        val monoMins = mutableListOf<Int>()
        for (i in stops.indices) {
            val parsed = parseMinutesOfDay(stops[i].scheduledTime)
                ?: if (monoMins.isNotEmpty()) monoMins.last() + 15 else 0
            var m = parsed
            if (monoMins.isNotEmpty()) {
                while (m < monoMins.last()) m += 1440
            }
            monoMins.add(m)
        }

        val firstMin = monoMins.first()
        val lastMin = monoMins.last()

        // If the trip crosses midnight and current device time is past midnight before arrival, shift +1440
        val effNow = if (lastMin >= 1440 && nowMinutes < (lastMin - 1440)) {
            nowMinutes + 1440
        } else {
            nowMinutes
        }

        val phase: TripPhase
        val currentIdx: Int
        val nextIdx: Int?
        val progress: Float
        val etaToNext: Int?
        val headline: String

        when {
            effNow < firstMin -> {
                phase = TripPhase.NOT_STARTED
                currentIdx = 0
                nextIdx = 0
                progress = 0f
                val minsUntil = (firstMin - effNow).coerceAtLeast(1)
                etaToNext = minsUntil
                headline = "Departs in ${formatDurationMinutes(minsUntil)}"
            }
            effNow >= lastMin -> {
                phase = TripPhase.COMPLETED
                currentIdx = stops.lastIndex
                nextIdx = null
                progress = 1f
                etaToNext = null
                headline = "Arrived at ${stops.last().name}"
            }
            else -> {
                phase = TripPhase.IN_TRANSIT
                val lastPassed = monoMins.indexOfLast { it <= effNow }.coerceIn(0, (stops.lastIndex - 1).coerceAtLeast(0))
                val upcoming = (lastPassed + 1).coerceAtMost(stops.lastIndex)
                val segStart = monoMins[lastPassed]
                val segEnd = monoMins[upcoming]
                val segDur = (segEnd - segStart).coerceAtLeast(1)
                currentIdx = lastPassed
                nextIdx = upcoming
                progress = ((effNow - segStart).toFloat() / segDur.toFloat()).coerceIn(0f, 1f)
                val minsToNext = (segEnd - effNow).coerceAtLeast(0)
                etaToNext = minsToNext
                headline = if (minsToNext == 0) {
                    "Arriving at ${stops[upcoming].name}"
                } else {
                    "Next: ${stops[upcoming].name} • ${formatDurationMinutes(minsToNext)}"
                }
            }
        }

        val stopStatuses = stops.mapIndexed { idx, stop ->
            val stopMin = monoMins[idx]
            val isLast = idx == stops.lastIndex
            when (phase) {
                TripPhase.NOT_STARTED -> {
                    if (idx == 0) {
                        val wait = (stopMin - effNow).coerceAtLeast(1)
                        StopScheduleStatus(
                            stop = stop,
                            state = StopTimelineState.NEXT,
                            scheduledMinutes = stopMin,
                            statusNote = "Scheduled ${stop.scheduledTime} • Departs in ${formatDurationMinutes(wait)}",
                            badgeLabel = "Starts"
                        )
                    } else {
                        StopScheduleStatus(
                            stop = stop,
                            state = StopTimelineState.UPCOMING,
                            scheduledMinutes = stopMin,
                            statusNote = "Scheduled ${stop.scheduledTime}"
                        )
                    }
                }
                TripPhase.IN_TRANSIT -> {
                    when {
                        idx <= currentIdx -> StopScheduleStatus(
                            stop = stop,
                            state = StopTimelineState.COMPLETED,
                            scheduledMinutes = stopMin,
                            statusNote = "Scheduled ${stop.scheduledTime} • Departed"
                        )
                        idx == nextIdx -> {
                            val mins = (stopMin - effNow).coerceAtLeast(0)
                            val etaLabel = when {
                                mins == 0 -> "Arriving now"
                                isLast -> "Arrives in ${formatDurationMinutes(mins)}"
                                else -> "In ${formatDurationMinutes(mins)}"
                            }
                            StopScheduleStatus(
                                stop = stop,
                                state = StopTimelineState.NEXT,
                                scheduledMinutes = stopMin,
                                statusNote = "Scheduled ${stop.scheduledTime} • $etaLabel",
                                badgeLabel = "Next"
                            )
                        }
                        else -> StopScheduleStatus(
                            stop = stop,
                            state = StopTimelineState.UPCOMING,
                            scheduledMinutes = stopMin,
                            statusNote = "Scheduled ${stop.scheduledTime}"
                        )
                    }
                }
                TripPhase.COMPLETED -> StopScheduleStatus(
                    stop = stop,
                    state = StopTimelineState.COMPLETED,
                    scheduledMinutes = stopMin,
                    statusNote = if (isLast) {
                        "Scheduled ${stop.scheduledTime} • Arrived"
                    } else {
                        "Scheduled ${stop.scheduledTime} • Departed"
                    }
                )
            }
        }

        return LiveTripStatus(
            phase = phase,
            currentStopIndex = currentIdx,
            nextStopIndex = nextIdx,
            progressBetweenStops = progress,
            etaToNextMinutes = etaToNext,
            headlineLabel = headline,
            stopStatuses = stopStatuses
        )
    }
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
    val phone: String = "9829041573",
    val email: String = "aarav.demo@blinkbus.app",
    val language: String = "English",
    val communicationPref: String = "Text preferred",
    val savedHome: String = "City Centre, Block B",
    val savedWork: String = "University Tech Park",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val connectConsentGiven: Boolean = false
)

