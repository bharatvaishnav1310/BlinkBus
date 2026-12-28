package com.blinkbus.app.data.mock

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import com.blinkbus.app.R
import com.blinkbus.app.ui.components.MapPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Centralized single source of truth for the BLINK BUS prototype.
 * All screens read from and mutate these StateFlows so state remains consistent.
 * All data is fictional demonstration data — never real GPS or payment processing.
 */
object MockRepository {

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("blinkbus_demo_prefs", Context.MODE_PRIVATE)
            loadSavedGameScores()
        }
    }

    private fun nowTime(): String = SimpleDateFormat("hh:mm a", Locale.US).format(Date())

    // ─── Auth / User Profile ─────────────────────────────────────────────────
    private val _isOnboarded = MutableStateFlow(false)
    val isOnboarded: StateFlow<Boolean> = _isOnboarded.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfileState())
    val userProfile: StateFlow<UserProfileState> = _userProfile.asStateFlow()

    // Controls one-time Home entrance animation (only on app open or right after onboarding)
    var hasPlayedHomeEntrance: Boolean = false

    fun resetHomeEntranceFlag() {
        hasPlayedHomeEntrance = false
    }

    fun completeOnboarding() {
        _isOnboarded.value = true
        hasPlayedHomeEntrance = false
    }
    fun signIn(name: String? = null, email: String? = null) {
        _isOnboarded.value = true
        _isAuthenticated.value = true
        if (!name.isNullOrBlank() || !email.isNullOrBlank()) {
            _userProfile.update {
                val cleanName = name?.trim().takeUnless { n -> n.isNullOrBlank() } ?: it.fullName
                it.copy(
                    fullName = cleanName,
                    firstName = cleanName.substringBefore(" "),
                    email = email?.trim().takeUnless { e -> e.isNullOrBlank() } ?: it.email
                )
            }
        }
    }
    fun signOut() { _isAuthenticated.value = false }
    fun updateProfile(transform: (UserProfileState) -> UserProfileState) {
        _userProfile.update(transform)
    }

    // ─── Saved/Recent Locations ──────────────────────────────────────────────
    val popularRoutes = listOf(
        "Central Bus Stand" to "Railway Station",
        "City Centre" to "University",
        "Railway Station" to "Airport",
        "University" to "Central Bus Stand"
    )

    val allLocations = listOf(
        "Central Bus Stand",
        "Railway Station",
        "City Centre",
        "University",
        "Airport",
        "Lakefront Promenade",
        "Old Market Square",
        "Tech Park Gate 2",
        "Heritage Museum"
    )

    private val _recentSearches = MutableStateFlow(
        listOf("Central Bus Stand → Railway Station", "City Centre → University", "Railway Station → Airport")
    )
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    fun addRecentSearch(from: String, to: String) {
        val entry = "$from → $to"
        _recentSearches.update { (listOf(entry) + it.filterNot { item -> item == entry }).take(5) }
    }

    // ─── Buses & Simulation ──────────────────────────────────────────────────
    private val initialBuses = listOf(
        DemoBus(
            id = "bus_101",
            operator = "MetroLink Express (Demo)",
            busNumber = "BB-101",
            busType = "AC Electric",
            origin = "Central Bus Stand",
            destination = "Railway Station",
            departureTime = "08:30 AM",
            arrivalTime = "09:12 AM",
            duration = "42 min",
            fare = 35,
            availableSeats = 14,
            totalSeats = 28,
            occupiedSeatNumbers = setOf(1, 2, 5, 6, 9, 10, 13, 14, 17, 18, 21, 22, 25, 26),
            supportsSeatMap = true,
            trackingAvailable = true,
            status = BusStatus.ON_TIME,
            currentStopIndex = 1,
            progressBetweenStops = 0.4f,
            distanceAwayKm = 1.4f,
            etaMinutes = 5,
            lastSimulatedUpdate = "Just now (simulated)",
            driverName = "Rajesh Verma",
            driverInitials = "RV",
            conductorName = "Mahesh Joshi",
            conductorInitials = "MJ",
            isMoving = true,
            stops = listOf(
                BusStop("s1", "Central Bus Stand", "08:30 AM", "08:30 AM", 0.14f, 0.80f, 0f),
                BusStop("s2", "Old Market Square", "08:40 AM", "08:41 AM", 0.31f, 0.64f, 3.2f),
                BusStop("s3", "City Centre", "08:52 AM", "08:53 AM", 0.49f, 0.49f, 6.8f),
                BusStop("s4", "Civil Hospital", "09:02 AM", "09:03 AM", 0.68f, 0.35f, 9.5f),
                BusStop("s5", "Railway Station", "09:12 AM", "09:12 AM", 0.84f, 0.22f, 12.4f)
            )
        ),
        DemoBus(
            id = "bus_204",
            operator = "CitySwift Transit (Demo)",
            busNumber = "BB-204",
            busType = "Low-Floor Non-AC",
            origin = "City Centre",
            destination = "University",
            departureTime = "08:45 AM",
            arrivalTime = "09:20 AM",
            duration = "35 min",
            fare = 20,
            availableSeats = 9,
            totalSeats = 24,
            occupiedSeatNumbers = setOf(2, 3, 4, 7, 8, 11, 12, 15, 16, 19, 20, 21, 22, 23, 24),
            supportsSeatMap = true,
            trackingAvailable = true,
            status = BusStatus.DELAYED,
            currentStopIndex = 1,
            progressBetweenStops = 0.2f,
            distanceAwayKm = 2.6f,
            etaMinutes = 11,
            lastSimulatedUpdate = "1 min ago (simulated)",
            driverName = "Suresh Nair",
            driverInitials = "SN",
            conductorName = "Deepak Rao",
            conductorInitials = "DR",
            isMoving = true,
            stops = listOf(
                BusStop("u1", "City Centre", "08:45 AM", "08:50 AM", 0.18f, 0.68f, 0f),
                BusStop("u2", "Lakefront Promenade", "08:55 AM", "09:01 AM", 0.38f, 0.56f, 2.8f),
                BusStop("u3", "Tech Park Gate 2", "09:08 AM", "09:14 AM", 0.62f, 0.42f, 5.9f),
                BusStop("u4", "University", "09:20 AM", "09:26 AM", 0.85f, 0.28f, 8.7f)
            )
        ),
        DemoBus(
            id = "bus_308",
            operator = "SkyLine Shuttle (Demo)",
            busNumber = "BB-308",
            busType = "Volvo AC Coach",
            origin = "Railway Station",
            destination = "Airport",
            departureTime = "09:00 AM",
            arrivalTime = "09:48 AM",
            duration = "48 min",
            fare = 120,
            availableSeats = 18,
            totalSeats = 28,
            occupiedSeatNumbers = setOf(1, 4, 5, 8, 9, 12, 13, 16, 17, 20),
            supportsSeatMap = true,
            trackingAvailable = true,
            status = BusStatus.ON_TIME,
            currentStopIndex = 0,
            progressBetweenStops = 0.65f,
            distanceAwayKm = 3.8f,
            etaMinutes = 14,
            lastSimulatedUpdate = "Just now (simulated)",
            driverName = "Imran Sheikh",
            driverInitials = "IS",
            conductorName = "Rakesh Sharma",
            conductorInitials = "RS",
            isMoving = false,
            stops = listOf(
                BusStop("a1", "Railway Station", "09:00 AM", "09:00 AM", 0.15f, 0.72f, 0f),
                BusStop("a2", "Heritage Museum", "09:15 AM", "09:15 AM", 0.38f, 0.55f, 5.5f),
                BusStop("a3", "Ring Road Flyover", "09:30 AM", "09:30 AM", 0.64f, 0.36f, 13.0f),
                BusStop("a4", "Airport", "09:48 AM", "09:48 AM", 0.86f, 0.19f, 21.2f)
            )
        ),
        DemoBus(
            id = "bus_412",
            operator = "CivicLine Local (Demo)",
            busNumber = "BB-412",
            busType = "Standard City Bus",
            origin = "University",
            destination = "Central Bus Stand",
            departureTime = "09:15 AM",
            arrivalTime = "09:58 AM",
            duration = "43 min",
            fare = 25,
            availableSeats = 22,
            totalSeats = 32,
            occupiedSeatNumbers = emptySet(),
            supportsSeatMap = false, // Demonstrates passenger-count booking fallback
            trackingAvailable = false, // Demonstrates unavailable tracking state
            status = BusStatus.NO_SIGNAL,
            currentStopIndex = 0,
            progressBetweenStops = 0f,
            distanceAwayKm = 4.9f,
            etaMinutes = 19,
            lastSimulatedUpdate = "Unavailable in demo dataset",
            driverName = "Vikram Patel",
            driverInitials = "VP",
            conductorName = "Harish Meena",
            conductorInitials = "HM",
            isMoving = false,
            stops = listOf(
                BusStop("c1", "University", "09:15 AM", "09:15 AM", 0.82f, 0.25f, 0f),
                BusStop("c2", "Tech Park Gate 2", "09:29 AM", "09:29 AM", 0.60f, 0.42f, 4.1f),
                BusStop("c3", "City Centre", "09:44 AM", "09:44 AM", 0.40f, 0.61f, 7.9f),
                BusStop("c4", "Central Bus Stand", "09:58 AM", "09:58 AM", 0.18f, 0.78f, 11.6f)
            )
        )
    )

    private val _buses = MutableStateFlow(initialBuses)
    val buses: StateFlow<List<DemoBus>> = _buses.asStateFlow()

    fun tickBusSimulation() {
        _buses.update { list ->
            list.map { bus ->
                if (!bus.trackingAvailable || bus.status == BusStatus.CANCELLED || bus.stops.size < 2) {
                    bus
                } else {
                    var nextProgress = bus.progressBetweenStops + 0.14f
                    var nextIdx = bus.currentStopIndex
                    if (nextProgress >= 1f) {
                        nextProgress = 0f
                        nextIdx = if (nextIdx + 1 >= bus.stops.lastIndex) 0 else nextIdx + 1
                    }
                    val remainingStops = (bus.stops.lastIndex - nextIdx).coerceAtLeast(1)
                    bus.copy(
                        currentStopIndex = nextIdx,
                        progressBetweenStops = nextProgress,
                        etaMinutes = (remainingStops * 3 + (1f - nextProgress).times(3).toInt()).coerceAtLeast(1),
                        lastSimulatedUpdate = "${nowTime()} (simulated)"
                    )
                }
            }
        }
    }

    fun updateBusStatus(busId: String, status: BusStatus) {
        _buses.update { list ->
            list.map { if (it.id == busId) it.copy(status = status, lastSimulatedUpdate = "Updated by Demo Manager") else it }
        }
    }

    fun adjustBusEta(busId: String, deltaMinutes: Int) {
        _buses.update { list ->
            list.map {
                if (it.id == busId) it.copy(etaMinutes = (it.etaMinutes + deltaMinutes).coerceAtLeast(1))
                else it
            }
        }
    }

    fun addDemoBus(number: String, operator: String, from: String, to: String, fare: Int) {
        val newBus = DemoBus(
            id = "bus_${System.currentTimeMillis()}",
            operator = "$operator (Demo)",
            busNumber = number.ifBlank { "BB-900" },
            busType = "AC Electric",
            origin = from,
            destination = to,
            departureTime = "10:15 AM",
            arrivalTime = "10:55 AM",
            duration = "40 min",
            fare = fare.coerceAtLeast(10),
            availableSeats = 20,
            totalSeats = 28,
            occupiedSeatNumbers = setOf(1, 2, 5, 6, 9, 10, 13, 14),
            supportsSeatMap = true,
            trackingAvailable = true,
            status = BusStatus.ON_TIME,
            currentStopIndex = 0,
            progressBetweenStops = 0.25f,
            distanceAwayKm = 2.1f,
            etaMinutes = 8,
            lastSimulatedUpdate = "Just added (Demo)",
            driverName = "Arjun Das",
            driverInitials = "AD",
            conductorName = "Kiran Sen",
            conductorInitials = "KS",
            isMoving = true,
            stops = listOf(
                BusStop("n1", from, "10:15 AM", "10:15 AM", 0.16f, 0.78f, 0f),
                BusStop("n2", "City Centre", "10:35 AM", "10:35 AM", 0.50f, 0.50f, 6.2f),
                BusStop("n3", to, "10:55 AM", "10:55 AM", 0.84f, 0.22f, 12.1f)
            )
        )
        _buses.update { listOf(newBus) + it }
    }

    // ─── Blink Ride Drivers ──────────────────────────────────────────────────
    private val _cabDrivers = MutableStateFlow(
        listOf(
            DemoCabDriver(
                id = "cab_1",
                name = "Rohan Kulkarni",
                initials = "RK",
                vehicleModel = "Maruti Dzire Hybrid",
                registrationMasked = "DEMO-27-XX-4409",
                rating = 4.9f,
                tripsCount = 412,
                currentLocation = "Near City Centre Signal",
                routeOrigin = "Central Bus Stand",
                routeDestination = "Airport",
                isOnUserRoute = true,
                routeOverlapPercent = 88,
                detourMinutes = 3,
                pickupEtaMinutes = 4,
                seatsAvailable = 2,
                estimatedFare = 145,
                mapX = 0.36f,
                mapY = 0.58f,
                routePoints = listOf(
                    MapPoint(0.16f, 0.78f, "Start"),
                    MapPoint(0.36f, 0.58f, "Driver"),
                    MapPoint(0.55f, 0.44f, "Pickup"),
                    MapPoint(0.84f, 0.22f, "Destination")
                )
            ),
            DemoCabDriver(
                id = "cab_2",
                name = "Ananya Menon",
                initials = "AM",
                vehicleModel = "Tata Tigor EV",
                registrationMasked = "DEMO-27-XX-8123",
                rating = 4.8f,
                tripsCount = 268,
                currentLocation = "Old Market Square",
                routeOrigin = "Old Market Square",
                routeDestination = "University",
                isOnUserRoute = true,
                routeOverlapPercent = 76,
                detourMinutes = 5,
                pickupEtaMinutes = 6,
                seatsAvailable = 3,
                estimatedFare = 110,
                mapX = 0.28f,
                mapY = 0.44f,
                routePoints = listOf(
                    MapPoint(0.28f, 0.44f, "Driver"),
                    MapPoint(0.49f, 0.49f, "Pickup"),
                    MapPoint(0.82f, 0.26f, "Destination")
                )
            ),
            DemoCabDriver(
                id = "cab_3",
                name = "Karthik Iyer",
                initials = "KI",
                vehicleModel = "Hyundai Aura",
                registrationMasked = "DEMO-27-XX-2091",
                rating = 4.7f,
                tripsCount = 530,
                currentLocation = "Railway Station Stand",
                routeOrigin = "Railway Station",
                routeDestination = "Available anywhere",
                isOnUserRoute = false,
                routeOverlapPercent = 0,
                detourMinutes = 0,
                pickupEtaMinutes = 7,
                seatsAvailable = 4,
                estimatedFare = 240,
                mapX = 0.68f,
                mapY = 0.34f,
                routePoints = listOf(
                    MapPoint(0.68f, 0.34f, "Cab"),
                    MapPoint(0.49f, 0.49f, "Pickup"),
                    MapPoint(0.84f, 0.22f, "Destination")
                )
            ),
            DemoCabDriver(
                id = "cab_4",
                name = "Farhan Ali",
                initials = "FA",
                vehicleModel = "Toyota Glanza",
                registrationMasked = "DEMO-27-XX-6654",
                rating = 4.9f,
                tripsCount = 194,
                currentLocation = "Lakefront Promenade",
                routeOrigin = "Lakefront Promenade",
                routeDestination = "Available anywhere",
                isOnUserRoute = false,
                routeOverlapPercent = 0,
                detourMinutes = 0,
                pickupEtaMinutes = 9,
                seatsAvailable = 3,
                estimatedFare = 260,
                mapX = 0.56f,
                mapY = 0.72f,
                routePoints = listOf(
                    MapPoint(0.56f, 0.72f, "Cab"),
                    MapPoint(0.49f, 0.49f, "Pickup"),
                    MapPoint(0.84f, 0.22f, "Destination")
                )
            )
        )
    )
    val cabDrivers: StateFlow<List<DemoCabDriver>> = _cabDrivers.asStateFlow()

    private val _rideRequestState = MutableStateFlow(RideRequestState.IDLE)
    val rideRequestState: StateFlow<RideRequestState> = _rideRequestState.asStateFlow()

    fun setRideRequestState(state: RideRequestState) {
        _rideRequestState.value = state
    }

    // ─── Lost & Found ────────────────────────────────────────────────────────
    private val _lostReports = MutableStateFlow(
        listOf(
            LostFoundReport(
                id = "LF-1042",
                type = ReportType.LOST,
                category = "Electronics",
                itemName = "Navy Wireless Earbuds Case",
                description = "Compact matte navy charging case with subtle teal sticker on the back.",
                busNumber = "BB-101",
                route = "Central Bus Stand → Railway Station",
                date = "24 Dec 2026",
                approxTime = "06:15 PM",
                locationNote = "Window seat row 3 (left side)",
                status = ReportStatus.MATCH_FOUND
            ),
            LostFoundReport(
                id = "LF-1039",
                type = ReportType.FOUND,
                category = "Accessories",
                itemName = "Brown Leather Cardholder",
                description = "Turned in to authorised conductor desk. Private details hidden.",
                busNumber = "BB-204",
                route = "City Centre → University",
                date = "23 Dec 2026",
                approxTime = "09:40 AM",
                locationNote = "Near rear exit door",
                status = ReportStatus.UNDER_REVIEW,
                handoverStatus = "Held at Central Depot (Demo)"
            )
        )
    )
    val lostReports: StateFlow<List<LostFoundReport>> = _lostReports.asStateFlow()

    val possibleMatches = listOf(
        PossibleMatchItem(
            id = "PM-1",
            category = "Electronics",
            generalSummary = "Dark earbuds charging case submitted after evening trip",
            matchingRoute = "Central Bus Stand → Railway Station",
            matchingDate = "24 Dec 2026",
            matchScorePercent = 92
        ),
        PossibleMatchItem(
            id = "PM-2",
            category = "Bags",
            generalSummary = "Small grey canvas pouch with travel items",
            matchingRoute = "City Centre → University",
            matchingDate = "22 Dec 2026",
            matchScorePercent = 74
        )
    )

    fun submitLostFoundReport(report: LostFoundReport) {
        _lostReports.update { listOf(report) + it }
    }

    // ─── Tourism (Real Udaipur landmark photos bundled offline) ──────────────
    val destinations = listOf(
        TouristDestination(
            id = "dest_1",
            name = "Taj Lake Palace",
            city = "Udaipur",
            tag = "Iconic Heritage",
            description = "Resting gracefully on Lake Pichola, this white-marble island palace is celebrated for its carved jharokhas, tranquil courtyards, and golden-hour reflections across the water.",
            rating = 4.9f,
            suggestedDuration = "2.5 hrs",
            bestTime = "04:00 PM – 06:30 PM",
            accentColor = Color(0xFF1A4B7C),
            mapX = 0.25f,
            mapY = 0.36f,
            imageRes = R.drawable.dest_lake_palace,
            galleryRes = listOf(
                R.drawable.dest_lake_palace, R.drawable.dest_lake_palace_2, R.drawable.dest_lake_palace_3,
                R.drawable.gal_lake_1, R.drawable.gal_lake_2, R.drawable.gal_lake_3,
                R.drawable.gal_lake_4, R.drawable.gal_lake_5, R.drawable.gal_lake_6,
                R.drawable.gal_lake_7, R.drawable.gal_lake_8, R.drawable.gal_lake_9,
                R.drawable.gal_lake_10, R.drawable.gal_lake_11, R.drawable.gal_lake_12,
                R.drawable.gal_lake_13, R.drawable.gal_lake_14, R.drawable.gal_lake_15
            ),
            entryNote = "Open daily • Boat rides 10:00 AM – 06:00 PM (hotel guests inside)",
            highlights = listOf("Lake Pichola Views", "Marble Courtyards", "Sunset Boat Ride", "Photography")
        ),
        TouristDestination(
            id = "dest_2",
            name = "City Palace Udaipur",
            city = "Udaipur",
            tag = "Royal Architecture",
            description = "Towering above the eastern bank of Lake Pichola, Rajasthan's largest palace complex blends Rajput and Mughal craftsmanship across ornate balconies, mirror halls, and museum galleries.",
            rating = 4.8f,
            suggestedDuration = "3 hrs",
            bestTime = "09:00 AM – 09:00 PM",
            accentColor = Color(0xFF8E5B2B),
            mapX = 0.74f,
            mapY = 0.44f,
            imageRes = R.drawable.dest_city_palace,
            galleryRes = listOf(
                R.drawable.dest_city_palace, R.drawable.dest_city_palace_2, R.drawable.dest_city_palace_3,
                R.drawable.gal_city_1, R.drawable.gal_city_2, R.drawable.gal_city_3,
                R.drawable.gal_city_4, R.drawable.gal_city_5, R.drawable.gal_city_6,
                R.drawable.gal_city_7, R.drawable.gal_city_8, R.drawable.gal_city_9,
                R.drawable.gal_city_10, R.drawable.gal_city_11, R.drawable.gal_city_12,
                R.drawable.gal_city_13, R.drawable.gal_city_14, R.drawable.gal_city_15
            ),
            entryNote = "Open daily • Crystal Gallery till 06:30 PM (tickets ~08:00 PM)",
            highlights = listOf("Crystal Gallery", "Moti Chowk Murals", "Panoramic Terrace", "Museum")
        ),
        TouristDestination(
            id = "dest_3",
            name = "Saheliyon-ki-Bari",
            city = "Udaipur",
            tag = "Gardens & Nature",
            description = "Historic Garden of the Maidens featuring shaded marble pavilions, lotus pools, sculpted elephant fountains, and serene walking paths designed for peaceful morning visits.",
            rating = 4.7f,
            suggestedDuration = "1.5 hrs",
            bestTime = "09:00 AM – 07:00 PM",
            accentColor = Color(0xFF167A62),
            mapX = 0.56f,
            mapY = 0.28f,
            imageRes = R.drawable.dest_saheliyon,
            galleryRes = listOf(
                R.drawable.dest_saheliyon, R.drawable.dest_saheliyon_2, R.drawable.dest_saheliyon_3,
                R.drawable.gal_garden_1, R.drawable.gal_garden_2, R.drawable.gal_garden_3,
                R.drawable.gal_garden_4, R.drawable.gal_garden_5, R.drawable.gal_garden_6,
                R.drawable.gal_garden_7, R.drawable.gal_garden_8, R.drawable.gal_garden_9,
                R.drawable.gal_garden_10, R.drawable.gal_garden_11, R.drawable.gal_garden_12,
                R.drawable.gal_garden_13, R.drawable.gal_garden_14, R.drawable.gal_garden_15
            ),
            entryNote = "Open daily • No weekly closing day (morning ideal)",
            highlights = listOf("Lotus Pools", "Marble Fountains", "Quiet Trails", "Botanical Shade")
        ),
        TouristDestination(
            id = "dest_4",
            name = "Sajjangarh Monsoon Palace",
            city = "Udaipur",
            tag = "Hilltop Viewpoint",
            description = "Perched high on Bansdara Peak overlooking Fateh Sagar Lake and the Aravalli hills, this hilltop palace is Udaipur's most breathtaking vantage point for sunset vistas.",
            rating = 4.8f,
            suggestedDuration = "2 hrs",
            bestTime = "09:00 AM – 06:00 PM",
            accentColor = Color(0xFF9C3D54),
            mapX = 0.42f,
            mapY = 0.66f,
            imageRes = R.drawable.dest_monsoon_palace,
            galleryRes = listOf(
                R.drawable.dest_monsoon_palace, R.drawable.dest_monsoon_palace_2, R.drawable.dest_monsoon_palace_3,
                R.drawable.gal_monsoon_1, R.drawable.gal_monsoon_2, R.drawable.gal_monsoon_3,
                R.drawable.gal_monsoon_4, R.drawable.gal_monsoon_5, R.drawable.gal_monsoon_6,
                R.drawable.gal_monsoon_7, R.drawable.gal_monsoon_8, R.drawable.gal_monsoon_9,
                R.drawable.gal_monsoon_10, R.drawable.gal_monsoon_11, R.drawable.gal_monsoon_12,
                R.drawable.gal_monsoon_13, R.drawable.gal_monsoon_14, R.drawable.gal_monsoon_15
            ),
            entryNote = "Open daily • Forest gate last entry ~05:00 PM – 05:30 PM",
            highlights = listOf("Aravalli Views", "Fateh Sagar Panorama", "Sunset Point", "Wildlife Sanctuary")
        )
    )

    val touristBuses = listOf(
        TouristBus(
            id = "tb_1",
            operator = "Blink Heritage Tours (Demo)",
            tourName = "City Lakes & Palaces Loop",
            city = "Udaipur",
            route = "Central Stand → Lake Palace → Gardens → Museum",
            duration = "4 hrs",
            price = 399,
            nextDeparture = "10:00 AM (illustrative)",
            trackingAvailable = true,
            accentColor = Color(0xFF1A4B7C),
            stops = listOf(
                BusStop("t1", "Central Bus Stand", "10:00 AM", "10:00 AM", 0.14f, 0.78f, 0f),
                BusStop("t2", "Heritage Lake Palace", "10:35 AM", "10:35 AM", 0.35f, 0.52f, 4.2f),
                BusStop("t3", "Emerald Gardens", "11:45 AM", "11:45 AM", 0.62f, 0.34f, 8.6f),
                BusStop("t4", "City Museum Exit", "01:30 PM", "01:30 PM", 0.84f, 0.24f, 12.0f)
            )
        ),
        TouristBus(
            id = "tb_2",
            operator = "PinkCity Explorer (Demo)",
            tourName = "Sunset Citadel & Bazaar",
            city = "Jaipur",
            route = "Railway Stn → Citadel → Old Bazaar → Hawa Square",
            duration = "5 hrs",
            price = 499,
            nextDeparture = "02:30 PM (illustrative)",
            trackingAvailable = true,
            accentColor = Color(0xFF8E5B2B),
            stops = listOf(
                BusStop("j1", "Railway Station", "02:30 PM", "02:30 PM", 0.16f, 0.72f, 0f),
                BusStop("j2", "Royal Citadel", "03:15 PM", "03:15 PM", 0.44f, 0.38f, 6.8f),
                BusStop("j3", "Old Bazaar Trail", "05:30 PM", "05:30 PM", 0.76f, 0.58f, 11.4f)
            )
        )
    )

    val tourGuides = listOf(
        TourGuide(
            id = "g_1",
            name = "Meera Rathore",
            initials = "MR",
            city = "Udaipur",
            languages = listOf("English", "Hindi", "French"),
            expertise = "Architecture & Royal History",
            rating = 4.9f,
            reviewsCount = 128,
            experienceYears = 7,
            hourlyPrice = 450,
            bio = "Certified heritage storyteller (demo profile) helping travellers uncover hidden courtyards, photography angles, and local craft workshops.",
            availableToday = true,
            avatarRes = R.drawable.guide_meera
        ),
        TourGuide(
            id = "g_2",
            name = "Devendra Singh",
            initials = "DS",
            city = "Jaipur",
            languages = listOf("English", "Hindi"),
            expertise = "Food Trails & Old Markets",
            rating = 4.8f,
            reviewsCount = 94,
            experienceYears = 5,
            hourlyPrice = 380,
            bio = "Friendly local curator (demo profile) specialising in authentic street-food walks and relaxed pace itineraries for families.",
            availableToday = true,
            avatarRes = R.drawable.guide_devendra
        ),
        TourGuide(
            id = "g_3",
            name = "Priya Kapoor",
            initials = "PK",
            city = "Udaipur",
            languages = listOf("English", "Hindi", "German"),
            expertise = "Nature & Photography",
            rating = 4.7f,
            reviewsCount = 67,
            experienceYears = 4,
            hourlyPrice = 420,
            bio = "Landscape photographer and nature enthusiast (demo profile) curating sunrise lake viewpoints and peaceful walking routes.",
            availableToday = false,
            avatarRes = R.drawable.guide_priya
        )
    )

    private val _savedItineraries = MutableStateFlow(
        listOf("Udaipur 1-Day Heritage & Lakes (Illustrative)")
    )
    val savedItineraries: StateFlow<List<String>> = _savedItineraries.asStateFlow()

    fun saveItinerary(title: String) {
        _savedItineraries.update { (listOf(title) + it).distinct() }
    }

    fun generateItinerary(destination: String, interests: Set<String>): List<ItineraryStop> {
        val base = listOf(
            ItineraryStop(
                "09:00 AM",
                "$destination Heritage Promenade",
                "Begin with a calm morning walk overlooking historic architecture and waterfront views.",
                "60 min", "Start point", "—", Color(0xFF1A4B7C)
            ),
            ItineraryStop(
                "10:30 AM",
                if (interests.contains("Nature")) "Emerald Botanical Gardens" else "City Art & History Museum",
                if (interests.contains("Nature")) "Shaded lotus ponds and quiet garden trails ideal for photography." else "Curated galleries covering regional craftsmanship and history.",
                "75 min", "2.4 km", "12 min", Color(0xFF167A62)
            ),
            ItineraryStop(
                "12:30 PM",
                if (interests.contains("Food")) "Artisan Courtyard Café" else "Central Viewing Terrace",
                "Midday break with regional vegetarian cuisine and comfortable seating.",
                "60 min", "1.6 km", "8 min", Color(0xFF8E5B2B)
            ),
            ItineraryStop(
                "02:30 PM",
                if (interests.contains("Shopping")) "Old Market Craft Lane" else "Grand Citadel & Observatory",
                "Explore handloom crafts, souvenirs, or panoramic afternoon vistas.",
                "90 min", "3.1 km", "14 min", Color(0xFF9C3D54)
            )
        )
        return base
    }

    // ─── Blink Connect (Social) ──────────────────────────────────────────────
    val socialInterests = listOf("Technology", "Books", "Travel", "Music", "Education", "Photography", "Gaming")

    val socialProfiles = listOf(
        SocialProfile(
            id = "sp_1",
            displayName = "Neha S.",
            initials = "NS",
            bio = "Product designer & sci-fi reader who enjoys quiet morning commutes and sharing book recommendations.",
            interests = listOf("Books", "Photography", "Travel"),
            prefersText = true,
            prefersVoice = false,
            availableNow = true,
            cityLabel = "Same city (location hidden)",
            accentColor = Color(0xFF12B8A6)
        ),
        SocialProfile(
            id = "sp_2",
            displayName = "Kabir M.",
            initials = "KM",
            bio = "Android developer learning Kotlin Multiplatform. Always happy to chat about tech, indie games, or lo-fi playlists.",
            interests = listOf("Technology", "Gaming", "Music"),
            prefersText = true,
            prefersVoice = true,
            availableNow = true,
            cityLabel = "Same city (location hidden)",
            accentColor = Color(0xFF3984D6)
        ),
        SocialProfile(
            id = "sp_3",
            displayName = "Aditi R.",
            initials = "AR",
            bio = "History grad student and weekend landscape photographer. Prefer thoughtful text messages first.",
            interests = listOf("Education", "Photography", "Travel"),
            prefersText = true,
            prefersVoice = false,
            availableNow = false,
            cityLabel = "Nearby corridor (location hidden)",
            accentColor = Color(0xFF102A43)
        ),
        SocialProfile(
            id = "sp_4",
            displayName = "Rishi P.",
            initials = "RP",
            bio = "Acoustic guitarist and chess hobbyist. Open to a friendly voice chat on longer intercity journeys.",
            interests = listOf("Music", "Gaming", "Travel"),
            prefersText = true,
            prefersVoice = true,
            availableNow = true,
            cityLabel = "Same city (location hidden)",
            accentColor = Color(0xFFE89B27)
        )
    )

    private val _blockedProfileIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedProfileIds: StateFlow<Set<String>> = _blockedProfileIds.asStateFlow()

    fun blockProfile(id: String) {
        _blockedProfileIds.update { it + id }
    }

    // ─── Bookings ────────────────────────────────────────────────────────────
    private val _bookings = MutableStateFlow(
        listOf(
            DemoBooking(
                id = "BB-89412",
                kind = BookingKind.BUS,
                title = "Central Bus Stand → Railway Station",
                subtitle = "MetroLink Express • BB-101",
                date = "25 Dec 2026",
                time = "08:30 AM – 09:12 AM",
                fare = 35,
                status = BookingStatus.UPCOMING,
                seatSummary = "Seat 11",
                busId = "bus_101"
            ),
            DemoBooking(
                id = "BR-55209",
                kind = BookingKind.BLINK_RIDE,
                title = "City Centre → Airport",
                subtitle = "Shared Route Match • Rohan K.",
                date = "22 Dec 2026",
                time = "05:10 PM",
                fare = 145,
                status = BookingStatus.COMPLETED,
                seatSummary = "1 seat"
            ),
            DemoBooking(
                id = "TB-31044",
                kind = BookingKind.TOURIST_BUS,
                title = "City Lakes & Palaces Loop",
                subtitle = "Blink Heritage Tours • Udaipur",
                date = "18 Dec 2026",
                time = "10:00 AM",
                fare = 399,
                status = BookingStatus.CANCELLED,
                seatSummary = "2 passes"
            )
        )
    )
    val bookings: StateFlow<List<DemoBooking>> = _bookings.asStateFlow()

    fun addBooking(booking: DemoBooking) {
        _bookings.update { listOf(booking) + it }
        _notifications.update {
            listOf(
                DemoNotification(
                    id = "n_${System.currentTimeMillis()}",
                    group = NotificationGroup.BOOKING,
                    title = "Booking Confirmed (Demo)",
                    message = "${booking.title} • ID ${booking.id}",
                    timestamp = "Just now",
                    isUnread = true,
                    targetRoute = "bookings"
                )
            ) + it
        }
    }

    // ─── Notifications ───────────────────────────────────────────────────────
    private val _notifications = MutableStateFlow(
        listOf(
            DemoNotification("n1", NotificationGroup.BUS, "Bus BB-101 Approaching", "Simulated ETA: 5 min to Old Market Square.", "2m ago", true, "bus_track/bus_101"),
            DemoNotification("n2", NotificationGroup.BOOKING, "Upcoming Journey Reminder", "Your seat on BB-101 departs at 08:30 AM.", "18m ago", true, "bookings"),
            DemoNotification("n3", NotificationGroup.RIDE, "Route Match Available", "Verified demo driver heading toward Airport (88% match).", "42m ago", false, "blink_ride"),
            DemoNotification("n4", NotificationGroup.LOST_FOUND, "Possible Match Found", "An item matching report LF-1042 was submitted.", "2h ago", true, "lost_found"),
            DemoNotification("n5", NotificationGroup.TOURISM, "New Heritage Tour Slot", "City Lakes & Palaces Loop opens illustrative 10 AM slot.", "5h ago", false, "tourism"),
            DemoNotification("n6", NotificationGroup.CONNECT, "New Interest Match", "Kabir M. shares Technology & Music with you.", "1d ago", false, "connect")
        )
    )
    val notifications: StateFlow<List<DemoNotification>> = _notifications.asStateFlow()

    fun markAllNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(isUnread = false) } }
    }

    fun markNotificationRead(id: String) {
        _notifications.update { list -> list.map { if (it.id == id) it.copy(isUnread = false) else it } }
    }

    // ─── Offline Games Progress ──────────────────────────────────────────────
    private val _gameScores = MutableStateFlow<Map<String, String>>(emptyMap())
    val gameScores: StateFlow<Map<String, String>> = _gameScores.asStateFlow()

    private fun loadSavedGameScores() {
        val p = prefs ?: return
        _gameScores.value = mapOf(
            "memory" to (p.getString("score_memory", "Best: —") ?: "Best: —"),
            "number" to (p.getString("score_number", "Best: —") ?: "Best: —"),
            "sudoku" to (p.getString("score_sudoku", "Solved: 0") ?: "Solved: 0"),
            "quiz" to (p.getString("score_quiz", "High: 0/5") ?: "High: 0/5"),
            "word" to (p.getString("score_word", "Solved: 0") ?: "Solved: 0")
        )
    }

    fun saveGameScore(gameKey: String, label: String) {
        prefs?.edit()?.putString("score_$gameKey", label)?.apply()
        _gameScores.update { it + (gameKey to label) }
    }
}

