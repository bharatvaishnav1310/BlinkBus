package com.blinkbus.app.ui.strings

data class BlinkBusStrings(
    val isHindi: Boolean
) {
    val appTitle = "Blink Bus"
    val appSubtitle = if (isHindi) "लाइव दो-तरफ़ा हाइवे सवारी" else "Live two-way highway hailing"
    val quickDemoName = if (isHindi) "डेमो नाम" else "Quick Demo Name"
    val nameRequired = if (isHindi) "कृपया नाम दर्ज करें" else "Please enter a name"

    val roleRider = if (isHindi) "यात्री / Rider" else "Rider / यात्री"
    val roleRiderSub = if (isHindi) "पास की बस और शेयर्ड कैब खोजें" else "Find approaching buses & shared cabs"
    val roleConductor = if (isHindi) "कंडक्टर / Bus Conductor" else "Bus Conductor / कंडक्टर"
    val roleConductorSub = if (isHindi) "रूट चलाएं • यात्रियों को लें • हिसाब" else "Run route • pick up riders • hisab"
    val roleCab = if (isHindi) "कैब ड्राइवर / Cab Driver" else "Cab Driver / कैब ड्राइवर"
    val roleCabSub = if (isHindi) "डार्क HUD • बड़े बटन • आवाज़ अलर्ट" else "Dark HUD • big buttons • voice alerts"

    val startRoute = if (isHindi) "रूट शुरू करें" else "Start Route"
    val seatsAvailable = if (isHindi) "सीट उपलब्ध" else "Seats Available"
    val seatsFull = if (isHindi) "सीट फुल" else "Seats Full"
    val accept = if (isHindi) "स्वीकार" else "Accept"
    val reject = if (isHindi) "मना करें" else "Reject"
    val skip = if (isHindi) "छोड़ें" else "Skip"
    val pickedUp = if (isHindi) "बैठा लिया" else "Picked Up"
    val noShow = if (isHindi) "नहीं आए" else "No Show"
    val flipReturnRoute = if (isHindi) "वापसी रूट शुरू करें" else "Flip Return Route"
    val hisab = if (isHindi) "हिसाब" else "Hisab"
    val gotARide = if (isHindi) "गाड़ी मिल गई" else "Got a Ride"
    val stillAtSpot = if (isHindi) "यहीं हूँ" else "Still at Spot"
    val back = if (isHindi) "वापस" else "Back"

    val serverSettings = if (isHindi) "सर्वर सेटिंग्स" else "Server Settings"
    val testConnection = if (isHindi) "कनेक्शन जांचें" else "Test Connection"
    val save = if (isHindi) "सेव करें" else "Save"
    val cancel = if (isHindi) "रद्द करें" else "Cancel"

    // Rider Mode keys
    val pickupStop = if (isHindi) "पिकअप स्टॉप" else "Pickup Stop"
    val dropStop = if (isHindi) "ड्रॉप स्टॉप" else "Drop Stop"
    val findVehicles = if (isHindi) "गाड़ियाँ खोजें" else "Find Vehicles"
    val updateStops = if (isHindi) "स्टॉप बदलें" else "Update Stops"
    val requestPickup = if (isHindi) "गाड़ी रोकें" else "Request Pickup"
    val showFiltered = if (isHindi) "फ़िल्टर गाड़ियाँ दिखाएं" else "Show filtered"
    val noVehiclesAhead = if (isHindi) "अभी कोई गाड़ी आगे नहीं आ रही है" else "No matching vehicles approaching yet"
    val driverOfferTitle = if (isHindi) "ड्राइवर का पिकअप ऑफ़र" else "Incoming Driver Offer"
    val boardedTitle = if (isHindi) "यात्रा शुरू! धन्यवाद" else "Boarded! Have a safe ride"
    val findAnotherRide = if (isHindi) "नई गाड़ी खोजें" else "Find Another Ride"
    val sameStopError = if (isHindi) "पिकअप और ड्रॉप स्टॉप अलग होने चाहिए" else "Pickup and drop stops must be different"
    val live = if (isHindi) "लाइव" else "Live"
    val delayed = if (isHindi) "देरी" else "Delayed"
    val bypass = if (isHindi) "बाईपास" else "Bypass"

    // Conductor Mode keys
    val routeLabel = if (isHindi) "रूट चुनें" else "Select Route"
    val vehicleCode = if (isHindi) "गाड़ी नंबर" else "Vehicle Code"
    val operatorName = if (isHindi) "ऑपरेटर नाम" else "Operator Name"
    val indoorDemoPin = if (isHindi) "इनडोर डेमो पिन उपयोग करें" else "Use Indoor Demo Pin"
    val gpsWarning = if (isHindi) "GPS बंद है — लाइव शेयरिंग के लिए ऑन करें" else "GPS is off — turn on Location for live updates"
    val endTrip = if (isHindi) "ट्रिप खत्म करें" else "End Trip"
    val sendOffer = if (isHindi) "पिकअप भेजें" else "Send Offer"
    val waitingAhead = if (isHindi) "आगे इंतज़ार" else "Waiting Ahead"
    val incomingRequests = if (isHindi) "पिकअप अनुरोध" else "Incoming Requests"
    val confirmedPickups = if (isHindi) "पुष्ट पिकअप" else "Confirmed Pickups"
    val endApproaching = if (isHindi) "अंतिम स्टॉप पास आ रहा है (0.8 km)" else "Approaching final stop (0.8 km)"
    val cash = if (isHindi) "नकद" else "Cash"
    val upi = if (isHindi) "यूपीआई" else "UPI"
    val addTicket = if (isHindi) "टिकट जोड़ें" else "Add Ticket"
    val copySummary = if (isHindi) "कॉपी करें" else "Copy"
    val shareSummary = if (isHindi) "शेयर करें" else "Share"

    // Cab Driver Dark HUD keys
    val cabHudTitle = if (isHindi) "Blink Bus · कैब" else "Blink Bus · Cab"
    val sendOfferCab = if (isHindi) "सवारी बुलाएँ" else "Send Offer"
    val noClustersAhead = if (isHindi) "आगे कोई यात्री इंतज़ार में नहीं है" else "No waiting riders ahead"
    val refresh = if (isHindi) "रिफ्रेश" else "Refresh"
    val voiceOn = if (isHindi) "आवाज़ चालू" else "Voice On"
    val voiceMuted = if (isHindi) "म्यूट" else "Muted"
}
