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
        "Udaipur" to "Chittorgarh",
        "Chittorgarh" to "Udaipur",
        "Udaipur" to "Mangalwad Chauraha",
        "Udaipur" to "Fatehnagar",
        "Udaipur" to "Nathdwara",
        "Chittorgarh" to "Nimbahera"
    )

    val allLocations = listOf(
        "Udaipur",
        "Debari",
        "Dabok",
        "Bhatewar",
        "Kir Ki Chowki",
        "Mangalwad Chauraha",
        "Bhadsoda",
        "Bansen",
        "Mavli",
        "Fatehnagar",
        "Bhupalsagar",
        "Kapasan",
        "Chittorgarh",
        "Nimbahera",
        "Sukher",
        "Eklingji",
        "Delwara",
        "Nathdwara",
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

    private val _selectedBusClass = MutableStateFlow<BusClass?>(null)
    val selectedBusClass: StateFlow<BusClass?> = _selectedBusClass.asStateFlow()

    fun setSelectedBusClass(busClass: BusClass?) {
        _selectedBusClass.value = busClass
    }

    private val _searchOrigin = MutableStateFlow("")
    val searchOrigin: StateFlow<String> = _searchOrigin.asStateFlow()

    private val _searchDestination = MutableStateFlow("")
    val searchDestination: StateFlow<String> = _searchDestination.asStateFlow()

    private val _searchDate = MutableStateFlow(java.time.LocalDate.now())
    val searchDate: StateFlow<java.time.LocalDate> = _searchDate.asStateFlow()

    // Remembers the last query that finished loading so navigating back skips re-running the skeleton animation
    var lastCompletedBusSearchKey: String? = null

    fun setSearchOrigin(origin: String) {
        _searchOrigin.value = origin
    }

    fun setSearchDestination(destination: String) {
        _searchDestination.value = destination
    }

    fun setSearchDate(date: java.time.LocalDate) {
        _searchDate.value = date
    }

    fun clearBusSearch() {
        _searchOrigin.value = ""
        _searchDestination.value = ""
        _searchDate.value = java.time.LocalDate.now()
        lastCompletedBusSearchKey = null
    }

    private val _recentSearches = MutableStateFlow(
        listOf("Udaipur → Chittorgarh", "Udaipur → Mangalwad Chauraha", "Central Bus Stand → Railway Station")
    )
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    fun addRecentSearch(from: String, to: String) {
        val entry = "$from → $to"
        _recentSearches.update { (listOf(entry) + it.filterNot { item -> item == entry }).take(5) }
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
    }

    fun removeRecentSearch(entry: String) {
        _recentSearches.update { it.filterNot { item -> item == entry } }
    }

    private fun formatMinToTime(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
        val h24 = wrapped / 60
        val m = wrapped % 60
        val ampm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, m, ampm)
    }

    private data class StopDef(
        val name: String,
        val distanceKm: Float,
        val mapX: Float,
        val mapY: Float
    )

    private fun buildInterpolatedStops(
        prefix: String,
        depTime: String,
        arrTime: String,
        defs: List<StopDef>
    ): List<BusStop> {
        val startMin = parseMinutesOfDay(depTime) ?: 390
        val rawEndMin = parseMinutesOfDay(arrTime) ?: (startMin + 140)
        val totalMin = if (rawEndMin <= startMin) (rawEndMin + 24 * 60 - startMin) else (rawEndMin - startMin)
        val totalKm = defs.last().distanceKm.coerceAtLeast(1f)
        return defs.mapIndexed { idx, s ->
            val ratio = s.distanceKm / totalKm
            val t = formatMinToTime(startMin + kotlin.math.round(totalMin * ratio).toInt())
            BusStop("${prefix}_${idx + 1}", s.name, t, t, s.mapX, s.mapY, s.distanceKm)
        }
    }

    private fun reverseStopDefs(defs: List<StopDef>): List<StopDef> {
        val maxDist = defs.last().distanceKm
        return defs.reversed().map { it.copy(distanceKm = maxDist - it.distanceKm) }
    }

    // Route 1: NH-27 (Udaipur ↔ Chittorgarh, 114.2 km) — exact OSM highway-projected distances via Mangalwad Chauraha
    private val udrChgNh27Defs = listOf(
        StopDef("Udaipur", 0f, 0.08f, 0.78f),
        StopDef("Debari", 9.5f, 0.17f, 0.71f),
        StopDef("Dabok", 18.2f, 0.25f, 0.65f),
        StopDef("Bhatewar", 33.1f, 0.37f, 0.56f),
        StopDef("Kir Ki Chowki", 51.6f, 0.50f, 0.48f),
        StopDef("Mangalwad Chauraha", 63.2f, 0.59f, 0.42f),
        StopDef("Bhadsoda", 77.6f, 0.70f, 0.35f),
        StopDef("Bansen", 86.5f, 0.78f, 0.29f),
        StopDef("Chittorgarh", 114.2f, 0.92f, 0.20f)
    )
    private val chgUdrNh27Defs = reverseStopDefs(udrChgNh27Defs)

    // Route 2: SH-9 (Udaipur ↔ Mavli ↔ Fatehnagar ↔ Bhupalsagar ↔ Kapasan ↔ Chittorgarh, 118 km)
    private val udrChgSh9Defs = listOf(
        StopDef("Udaipur", 0f, 0.08f, 0.78f),
        StopDef("Debari", 12f, 0.18f, 0.69f),
        StopDef("Dabok", 19f, 0.27f, 0.61f),
        StopDef("Mavli", 40f, 0.40f, 0.46f),
        StopDef("Fatehnagar", 53f, 0.52f, 0.35f),
        StopDef("Bhupalsagar", 66f, 0.63f, 0.29f),
        StopDef("Kapasan", 81f, 0.75f, 0.25f),
        StopDef("Chittorgarh", 118f, 0.92f, 0.20f)
    )
    private val chgUdrSh9Defs = reverseStopDefs(udrChgSh9Defs)

    // Route 3: NH-58 (Udaipur ↔ Sukher ↔ Eklingji ↔ Delwara ↔ Nathdwara, 48 km)
    private val udrNtdNh58Defs = listOf(
        StopDef("Udaipur", 0f, 0.18f, 0.80f),
        StopDef("Sukher", 10f, 0.30f, 0.66f),
        StopDef("Eklingji", 22f, 0.46f, 0.50f),
        StopDef("Delwara", 27f, 0.58f, 0.39f),
        StopDef("Nathdwara", 48f, 0.82f, 0.20f)
    )
    private val ntdUdrNh58Defs = reverseStopDefs(udrNtdNh58Defs)

    // Route 4: NH-27 + NH-79 (Udaipur ↔ Chittorgarh ↔ Nimbahera, 149 km)
    private val udrNmbNh79Defs = udrChgNh27Defs + listOf(
        StopDef("Nimbahera", 149f, 0.96f, 0.42f)
    )
    private val nmbUdrNh79Defs = reverseStopDefs(udrNmbNh79Defs)

    // Short Fatehnagar ↔ Udaipur SH-9 segment (53 km)
    private val ftnUdrSh9Defs = reverseStopDefs(udrChgSh9Defs.take(5))

    private fun scheduledBus(
        id: String,
        operator: String,
        busNumber: String,
        busType: String,
        depTime: String,
        arrTime: String,
        defs: List<StopDef>,
        viaLabel: String,
        logoRes: Int,
        availableSeats: Int = 18,
        totalSeats: Int = 42,
        driverName: String = "Bhawani Singh",
        conductorName: String = "Khemraj Meena"
    ): DemoBus {
        val stops = buildInterpolatedStops(id, depTime, arrTime, defs)
        val startMin = parseMinutesOfDay(depTime) ?: 0
        val endMin = parseMinutesOfDay(arrTime) ?: 0
        val diff = if (endMin <= startMin) (endMin + 24 * 60 - startMin) else (endMin - startMin)
        val h = diff / 60
        val m = diff % 60
        val dur = when {
            h == 0 -> "${m} min"
            m == 0 -> "${h}h"
            else -> "${h}h ${m}m"
        }
        val occCount = (totalSeats - availableSeats).coerceAtLeast(0)
        val baseFare = BusClass.fromBusType(busType).computeFare(defs.last().distanceKm)
        return DemoBus(
            id = id,
            operator = operator,
            busNumber = busNumber,
            busType = busType,
            origin = defs.first().name,
            destination = defs.last().name,
            departureTime = depTime,
            arrivalTime = arrTime,
            duration = dur,
            fare = baseFare,
            availableSeats = availableSeats,
            totalSeats = totalSeats,
            occupiedSeatNumbers = (1..occCount).toSet(),
            supportsSeatMap = true,
            trackingAvailable = true,
            status = BusStatus.ON_TIME,
            currentStopIndex = 1,
            progressBetweenStops = 0.25f,
            distanceAwayKm = 3.6f,
            etaMinutes = 11,
            lastSimulatedUpdate = "Published timetable",
            driverName = driverName,
            driverInitials = driverName.split(" ").take(2).joinToString("") { it.first().toString() },
            conductorName = conductorName,
            conductorInitials = conductorName.split(" ").take(2).joinToString("") { it.first().toString() },
            isMoving = true,
            stops = stops,
            logoRes = logoRes,
            viaLabel = viaLabel
        )
    }

    // ─── Buses & Simulation ──────────────────────────────────────────────────
    // Real RSRTC schedules sourced from published Rajasthan Roadways timetables (rajasthangraminbus.in).
    // Intermediate stop arrival times are proportionally interpolated by verified highway distance.
    private val initialBuses = buildList {
        // 1. Real RSRTC Udaipur → Chittorgarh (via NH-27, 42 daily services)
        val rsrtcUdrChg = listOf(
            Triple("Sleeper Semi-Deluxe", "03:15 AM", "05:30 AM"),
            Triple("Semi-Deluxe", "06:30 AM", "09:00 AM"),
            Triple("Ordinary", "07:35 AM", "10:35 AM"),
            Triple("Express", "07:50 AM", "10:30 AM"),
            Triple("Express", "08:25 AM", "10:55 AM"),
            Triple("Ordinary", "08:45 AM", "11:45 AM"),
            Triple("Semi-Deluxe", "08:50 AM", "11:20 AM"),
            Triple("Express", "09:20 AM", "11:40 AM"),
            Triple("Ordinary", "09:30 AM", "12:30 PM"),
            Triple("Express", "09:45 AM", "12:20 PM"),
            Triple("Super Luxury", "10:00 AM", "12:00 PM"),
            Triple("Express", "10:25 AM", "12:55 PM"),
            Triple("Ordinary", "10:50 AM", "01:50 PM"),
            Triple("Express", "11:00 AM", "01:15 PM"),
            Triple("Express", "11:20 AM", "01:50 PM"),
            Triple("Ordinary", "11:30 AM", "02:30 PM"),
            Triple("Express", "12:00 PM", "02:40 PM"),
            Triple("Ordinary", "12:15 PM", "03:00 PM"),
            Triple("Semi-Deluxe", "12:30 PM", "02:50 PM"),
            Triple("Ordinary", "12:45 PM", "03:45 PM"),
            Triple("Express", "01:05 PM", "03:45 PM"),
            Triple("Express", "01:25 PM", "03:45 PM"),
            Triple("Express", "01:45 PM", "04:15 PM"),
            Triple("Ordinary", "02:00 PM", "05:00 PM"),
            Triple("Express", "02:00 PM", "04:30 PM"),
            Triple("Express", "02:15 PM", "04:50 PM"),
            Triple("Ordinary", "02:30 PM", "05:30 PM"),
            Triple("Express", "02:40 PM", "05:20 PM"),
            Triple("Express", "03:10 PM", "05:40 PM"),
            Triple("Express", "03:25 PM", "05:55 PM"),
            Triple("Express", "03:45 PM", "06:10 PM"),
            Triple("Express", "04:00 PM", "06:30 PM"),
            Triple("Express", "04:20 PM", "06:50 PM"),
            Triple("Express", "04:20 PM", "06:45 PM"),
            Triple("Ordinary", "04:30 PM", "07:30 PM"),
            Triple("Express", "05:20 PM", "07:50 PM"),
            Triple("Express", "05:40 PM", "08:10 PM"),
            Triple("Semi-Deluxe", "06:15 PM", "08:45 PM"),
            Triple("Express", "06:45 PM", "09:15 PM"),
            Triple("Express", "09:00 PM", "11:30 PM"),
            Triple("Sleeper Semi-Deluxe", "09:20 PM", "12:40 AM"),
            Triple("AC Sleeper", "11:00 PM", "01:00 AM") // source listed typo "11:55 pm"
        )
        rsrtcUdrChg.forEachIndexed { i, (svc, dep, arr) ->
            add(
                scheduledBus(
                    id = "udr_chg_rsrtc_${i + 1}",
                    operator = "RSRTC $svc",
                    busNumber = "RJ-27-PA-${1400 + i * 7}",
                    busType = svc,
                    depTime = dep,
                    arrTime = arr,
                    defs = udrChgNh27Defs,
                    viaLabel = "Via Mangalwad",
                    logoRes = R.drawable.logo_rsrtc,
                    availableSeats = 9 + ((i * 5) % 18),
                    totalSeats = if (svc.contains("Sleeper")) 32 else 42
                )
            )
        }

        // Private operators on Udaipur → Chittorgarh (via NH-27)
        add(scheduledBus("udr_shri_0915", "Shrinath Travel Agency", "RJ-27-PA-2219", "AC Seater", "09:15 AM", "11:25 AM", udrChgNh27Defs, "Via Mangalwad", R.drawable.logo_shrinath, availableSeats = 8, totalSeats = 36))
        add(scheduledBus("udr_jain_1400", "Jain Parshwanath Travels", "RJ-27-PA-4106", "AC Sleeper", "02:00 PM", "04:15 PM", udrChgNh27Defs, "Via Mangalwad", R.drawable.logo_jain_parshwanath, availableSeats = 15, totalSeats = 34))
        add(scheduledBus("udr_shri_1730", "Shrinath Travel Agency", "RJ-27-PA-3318", "AC Seater", "05:30 PM", "07:40 PM", udrChgNh27Defs, "Via Mangalwad", R.drawable.logo_shrinath, availableSeats = 7, totalSeats = 36))
        add(scheduledBus("udr_ashok_1845", "Ashok Travels", "RJ-27-PA-5812", "Deluxe Non-AC", "06:45 PM", "09:00 PM", udrChgNh27Defs, "Via Mangalwad", R.drawable.logo_ashok, availableSeats = 12, totalSeats = 40))

        // 2. Real RSRTC Chittorgarh → Udaipur (via NH-27, 44 daily services)
        val rsrtcChgUdr = listOf(
            Triple("AC Sleeper (Volvo)", "03:18 AM", "05:00 AM"),
            Triple("Express", "05:45 AM", "08:15 AM"),
            Triple("Ordinary", "06:15 AM", "09:15 AM"),
            Triple("Express", "06:16 AM", "08:45 AM"),
            Triple("Express", "07:00 AM", "09:30 AM"),
            Triple("Express", "07:25 AM", "10:00 AM"),
            Triple("Ordinary", "08:00 AM", "11:00 AM"),
            Triple("Ordinary", "08:00 AM", "10:30 AM"),
            Triple("Express", "08:20 AM", "10:50 AM"),
            Triple("Semi-Deluxe", "08:35 AM", "11:35 AM"),
            Triple("Semi-Deluxe", "08:50 AM", "11:10 AM"),
            Triple("Ordinary", "09:00 AM", "12:00 PM"),
            Triple("Express", "09:10 AM", "11:40 AM"),
            Triple("Express", "09:30 AM", "12:00 PM"),
            Triple("Express", "09:50 AM", "12:20 PM"),
            Triple("Ordinary", "10:00 AM", "01:00 PM"),
            Triple("Express", "10:35 AM", "01:05 PM"),
            Triple("Express", "10:55 AM", "01:30 PM"),
            Triple("Express", "11:15 AM", "01:45 PM"),
            Triple("Express", "11:20 AM", "02:20 PM"),
            Triple("Express", "11:45 AM", "02:15 PM"),
            Triple("Ordinary", "12:00 PM", "03:00 PM"),
            Triple("Express", "12:05 PM", "02:30 PM"),
            Triple("Express", "12:25 PM", "02:55 PM"),
            Triple("Express", "12:50 PM", "03:20 PM"),
            Triple("Ordinary", "01:00 PM", "04:00 PM"),
            Triple("Express", "01:15 PM", "03:45 PM"),
            Triple("Express", "01:40 PM", "04:10 PM"),
            Triple("Ordinary", "02:00 PM", "05:00 PM"),
            Triple("Semi-Deluxe", "02:20 PM", "04:50 PM"),
            Triple("Express", "02:35 PM", "04:30 PM"),
            Triple("Express", "02:50 PM", "05:30 PM"),
            Triple("Express", "03:15 PM", "05:45 PM"),
            Triple("Ordinary", "03:30 PM", "06:30 PM"),
            Triple("Express", "03:40 PM", "06:10 PM"),
            Triple("Semi-Deluxe", "04:00 PM", "06:30 PM"),
            Triple("Semi-Deluxe", "04:25 PM", "07:00 PM"),
            Triple("Ordinary", "04:30 PM", "07:30 PM"),
            Triple("Express", "04:45 PM", "07:15 PM"),
            Triple("Express", "05:20 PM", "07:50 PM"),
            Triple("Super Luxury", "05:40 PM", "07:30 PM"),
            Triple("Express", "06:00 PM", "08:30 PM"),
            Triple("Semi-Deluxe", "06:30 PM", "08:45 PM"),
            Triple("Sleeper Semi-Deluxe", "07:30 PM", "10:00 PM")
        )
        rsrtcChgUdr.forEachIndexed { i, (svc, dep, arr) ->
            add(
                scheduledBus(
                    id = "chg_udr_rsrtc_${i + 1}",
                    operator = "RSRTC $svc",
                    busNumber = "RJ-09-PA-${3000 + i * 6}",
                    busType = svc,
                    depTime = dep,
                    arrTime = arr,
                    defs = chgUdrNh27Defs,
                    viaLabel = "Via Mangalwad",
                    logoRes = R.drawable.logo_rsrtc,
                    availableSeats = 8 + ((i * 7) % 20),
                    totalSeats = if (svc.contains("Sleeper")) 32 else 42
                )
            )
        }
        add(scheduledBus("chg_shri_1730", "Shrinath Travel Agency", "RJ-09-PA-5120", "AC Seater", "05:30 PM", "07:45 PM", chgUdrNh27Defs, "Via Mangalwad", R.drawable.logo_shrinath, availableSeats = 11, totalSeats = 36))

        // 3. Route 2 — SH-9 via Fatehnagar & Kapasan (Udaipur ↔ Mavli ↔ Fatehnagar ↔ Bhupalsagar ↔ Kapasan ↔ Chittorgarh, 118 km)
        // Note: Fatehnagar → Udaipur 07:15 AM Ordinary is directly from published RSRTC table;
        // full SH-9 through-corridor runs reflect typical SH-9 duration (~2h 45m–3h 00m).
        add(scheduledBus("ftn_udr_0715", "RSRTC Ordinary", "RJ-27-PA-4412", "Ordinary", "07:15 AM", "08:45 AM", ftnUdrSh9Defs, "Via Fatehnagar", R.drawable.logo_rsrtc, availableSeats = 20, totalSeats = 42))
        listOf(
            Triple("Ordinary", "06:15 AM", "09:15 AM"),
            Triple("Express", "08:30 AM", "11:15 AM"),
            Triple("Ordinary", "10:45 AM", "01:45 PM"),
            Triple("Express", "01:15 PM", "04:00 PM"),
            Triple("Ordinary", "04:05 PM", "07:05 PM"),
            Triple("Express", "05:50 PM", "08:35 PM"),
            Triple("Ordinary", "07:40 PM", "10:40 PM")
        ).forEachIndexed { i, (svc, dep, arr) ->
            add(
                scheduledBus(
                    id = "udr_chg_sh9_${i + 1}",
                    operator = "RSRTC $svc",
                    busNumber = "RJ-27-PA-${6100 + i * 11}",
                    busType = svc,
                    depTime = dep,
                    arrTime = arr,
                    defs = udrChgSh9Defs,
                    viaLabel = "Via Fatehnagar",
                    logoRes = R.drawable.logo_rsrtc,
                    availableSeats = 12 + ((i * 5) % 16)
                )
            )
        }
        listOf(
            Triple("Ordinary", "06:45 AM", "09:45 AM"),
            Triple("Express", "09:40 AM", "12:25 PM"),
            Triple("Ordinary", "12:30 PM", "03:30 PM"),
            Triple("Express", "03:55 PM", "06:40 PM"),
            Triple("Ordinary", "06:15 PM", "09:15 PM")
        ).forEachIndexed { i, (svc, dep, arr) ->
            add(
                scheduledBus(
                    id = "chg_udr_sh9_${i + 1}",
                    operator = "RSRTC $svc",
                    busNumber = "RJ-09-PA-${6400 + i * 9}",
                    busType = svc,
                    depTime = dep,
                    arrTime = arr,
                    defs = chgUdrSh9Defs,
                    viaLabel = "Via Fatehnagar",
                    logoRes = R.drawable.logo_rsrtc,
                    availableSeats = 14 + ((i * 3) % 14)
                )
            )
        }

        // 4. NH-58: Udaipur ↔ Nathdwara (48 km, Sukher → Eklingji → Delwara → Nathdwara)
        // Published RSRTC Udaipur → Rajsamand (via Nathdwara) + verified 05:45 AM & 08:00 PM Express
        listOf(
            Triple("Express", "05:00 AM", "06:00 AM"),
            Triple("Express", "05:45 AM", "06:45 AM"),
            Triple("Express", "07:00 AM", "08:10 AM"),
            Triple("Express", "07:25 AM", "08:30 AM"),
            Triple("Semi-Deluxe", "08:00 AM", "09:05 AM"),
            Triple("Express", "08:30 AM", "09:40 AM"),
            Triple("Express", "08:40 AM", "09:50 AM"),
            Triple("Express", "12:20 PM", "01:30 PM"),
            Triple("Express", "08:00 PM", "09:05 PM")
        ).forEachIndexed { i, (svc, dep, arr) ->
            add(
                scheduledBus(
                    id = "udr_ntd_rsrtc_${i + 1}",
                    operator = "RSRTC $svc",
                    busNumber = "RJ-27-PA-${7100 + i * 8}",
                    busType = svc,
                    depTime = dep,
                    arrTime = arr,
                    defs = udrNtdNh58Defs,
                    viaLabel = "Via Eklingji",
                    logoRes = R.drawable.logo_rsrtc,
                    availableSeats = 10 + ((i * 4) % 18)
                )
            )
        }
        // Published RSRTC Nathdwara → Udaipur (27 daily services)
        val rsrtcNtdUdr = listOf(
            Triple("Express", "09:05 AM", "10:10 AM"),
            Triple("Express", "09:15 AM", "10:30 AM"),
            Triple("Express", "09:25 AM", "10:30 AM"),
            Triple("Express", "09:50 AM", "11:30 AM"),
            Triple("Super Luxury", "10:40 AM", "11:30 AM"),
            Triple("Express", "11:00 AM", "12:30 PM"),
            Triple("Express", "11:00 AM", "12:15 PM"),
            Triple("Express", "11:45 AM", "01:00 PM"),
            Triple("Express", "01:00 PM", "03:00 PM"),
            Triple("Express", "01:30 PM", "02:45 PM"),
            Triple("Express", "02:45 PM", "04:00 PM"),
            Triple("Express", "03:00 PM", "04:15 PM"),
            Triple("Semi-Deluxe", "04:00 PM", "05:00 PM"), // source listed typo "04:30 pm"
            Triple("Super Luxury", "04:40 PM", "05:30 PM"),
            Triple("Express", "04:40 PM", "06:30 PM"),
            Triple("Express", "04:45 PM", "06:00 PM"),
            Triple("Express", "05:50 PM", "07:00 PM"),
            Triple("Express", "06:00 PM", "07:30 PM"),
            Triple("Express", "06:05 PM", "07:00 PM"),
            Triple("Express", "06:40 PM", "08:10 PM"),
            Triple("Express", "07:00 PM", "08:30 PM"),
            Triple("Semi-Deluxe", "07:00 PM", "08:00 PM"),
            Triple("Express", "07:00 PM", "08:30 PM"),
            Triple("Express", "07:05 PM", "08:20 PM"),
            Triple("Express", "07:35 PM", "08:45 PM"),
            Triple("Express", "08:05 PM", "09:15 PM"),
            Triple("Super Luxury", "08:10 PM", "09:00 PM")
        )
        rsrtcNtdUdr.forEachIndexed { i, (svc, dep, arr) ->
            add(
                scheduledBus(
                    id = "ntd_udr_rsrtc_${i + 1}",
                    operator = "RSRTC $svc",
                    busNumber = "RJ-30-PA-${8100 + i * 5}",
                    busType = svc,
                    depTime = dep,
                    arrTime = arr,
                    defs = ntdUdrNh58Defs,
                    viaLabel = "Via Eklingji",
                    logoRes = R.drawable.logo_rsrtc,
                    availableSeats = 9 + ((i * 5) % 19)
                )
            )
        }

        // 5. NH-79: Nimbahera ↔ Chittorgarh ↔ Udaipur (published 06:45 AM Nimbahera → Udaipur Express)
        add(scheduledBus("nmb_udr_0645", "RSRTC Express", "RJ-09-PA-9104", "Express", "06:45 AM", "09:30 AM", nmbUdrNh79Defs, "Via Chittorgarh", R.drawable.logo_rsrtc, availableSeats = 16))
        add(scheduledBus("udr_nmb_0415", "RSRTC Express", "RJ-27-PA-9208", "Express", "04:15 PM", "07:10 PM", udrNmbNh79Defs, "Via Chittorgarh", R.drawable.logo_rsrtc, availableSeats = 18))

        // Keep existing demo city buses for Live Tracking / Bookings / Lost & Found references
        add(DemoBus(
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
        ))
        add(DemoBus(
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
        ))
        add(DemoBus(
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
        ))
        add(DemoBus(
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
        ))
    }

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
            city = "Chittorgarh",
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

