package com.blinkbus.app.ui

import android.app.Activity
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.repository.AppRole
import com.blinkbus.app.data.repository.AppSessionHolder
import com.blinkbus.app.ui.auth.ForgotPasswordScreen
import com.blinkbus.app.ui.auth.LoginScreen
import com.blinkbus.app.ui.auth.OnboardingScreen
import com.blinkbus.app.ui.auth.OtpVerificationScreen
import com.blinkbus.app.ui.auth.ProfileSetupScreen
import com.blinkbus.app.ui.auth.RegisterScreen
import com.blinkbus.app.ui.auth.SplashScreen
import com.blinkbus.app.ui.bus.BusRouteDetailsScreen
import com.blinkbus.app.ui.bus.FindBusScreen
import com.blinkbus.app.ui.bus.LiveBusTrackingScreen
import com.blinkbus.app.ui.bus.PaymentAndConfirmScreen
import com.blinkbus.app.ui.bus.PickupNotificationScreen
import com.blinkbus.app.ui.bus.SeatSelectionScreen
import com.blinkbus.app.ui.cab.CabDriverScreen
import com.blinkbus.app.ui.common.RolePickerScreen
import com.blinkbus.app.ui.components.AnimatedBookingsNavIcon
import com.blinkbus.app.ui.components.AnimatedExploreNavIcon
import com.blinkbus.app.ui.components.AnimatedHomeNavIcon
import com.blinkbus.app.ui.components.AnimatedPlayNavIcon
import com.blinkbus.app.ui.components.AnimatedProfileNavIcon
import com.blinkbus.app.ui.components.BlinkMotion
import com.blinkbus.app.ui.conductor.ConductorScreen
import com.blinkbus.app.ui.connect.BlinkConnectScreen
import com.blinkbus.app.ui.games.GameDetailScreen
import com.blinkbus.app.ui.games.OfflineGamesScreen
import com.blinkbus.app.ui.home.DestinationSearchScreen
import com.blinkbus.app.ui.home.HomeDashboardScreen
import com.blinkbus.app.ui.lostfound.LostFoundScreen
import com.blinkbus.app.ui.ride.BlinkRideScreen
import com.blinkbus.app.ui.rider.RiderScreen
import com.blinkbus.app.ui.secondary.ContactPreferenceScreen
import com.blinkbus.app.ui.secondary.DemoDataManagerScreen
import com.blinkbus.app.ui.secondary.HelpSupportScreen
import com.blinkbus.app.ui.secondary.LanguageSettingsScreen
import com.blinkbus.app.ui.secondary.MyBookingsScreen
import com.blinkbus.app.ui.secondary.NotificationsScreen
import com.blinkbus.app.ui.secondary.PersonalInfoScreen
import com.blinkbus.app.ui.secondary.PrivacySecurityScreen
import com.blinkbus.app.ui.secondary.ProfileScreen
import com.blinkbus.app.ui.secondary.SavedPlacesScreen
import com.blinkbus.app.ui.secondary.TermsConditionsScreen
import com.blinkbus.app.ui.staff.ContactStaffScreen
import com.blinkbus.app.ui.staff.SimulatedCallScreen
import com.blinkbus.app.ui.staff.SimulatedChatScreen
import com.blinkbus.app.ui.theme.CloudGrey
import com.blinkbus.app.ui.theme.DividerSubtle
import com.blinkbus.app.ui.theme.MidnightNavy
import com.blinkbus.app.ui.theme.PureWhite
import com.blinkbus.app.ui.theme.SlateInactive
import com.blinkbus.app.ui.theme.VibrantTeal
import com.blinkbus.app.ui.tourism.DestinationDetailScreen
import com.blinkbus.app.ui.tourism.GuideProfileScreen
import com.blinkbus.app.ui.tourism.SavedTouristTripsScreen
import com.blinkbus.app.ui.tourism.TourPlannerScreen
import com.blinkbus.app.ui.tourism.TourismScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

sealed class AppRoute(val showsBottomBar: Boolean = false, val tabIndex: Int = -1) {
    data object Splash : AppRoute()
    data object Onboarding : AppRoute()
    data object Login : AppRoute()
    data object Register : AppRoute()
    data object Otp : AppRoute()
    data object ForgotPassword : AppRoute()
    data object ProfileSetup : AppRoute()

    // 5 Main Passenger Tabs
    data object Home : AppRoute(showsBottomBar = true, tabIndex = 0)
    data object Explore : AppRoute(showsBottomBar = true, tabIndex = 1)
    data object Bookings : AppRoute(showsBottomBar = true, tabIndex = 2)
    data object Play : AppRoute(showsBottomBar = true, tabIndex = 3)
    data object Profile : AppRoute(showsBottomBar = true, tabIndex = 4)

    // Focused Workflows (bottom bar hidden for clean immersion)
    data object Search : AppRoute()
    data object FindBus : AppRoute()
    data class BusDetails(val busId: String, val from: String = "", val to: String = "") : AppRoute()
    data class BusTrack(val busId: String) : AppRoute()
    data class SeatSelect(val busId: String) : AppRoute()
    data class Checkout(val busId: String, val seatSummary: String, val fare: Int) : AppRoute()
    data class PickupNotify(val busId: String, val from: String = "", val to: String = "") : AppRoute()
    data object BlinkRide : AppRoute()
    data object LostFound : AppRoute()
    data object ContactStaff : AppRoute()
    data object BlinkConnect : AppRoute()
    data class Tourism(val destId: String? = null) : AppRoute()
    data class TourismDest(val destId: String) : AppRoute()
    data class TourismGuide(val guideId: String) : AppRoute()
    data object TourismPlanner : AppRoute()
    data object TourismSavedTrips : AppRoute()
    data object Notifications : AppRoute()
    data object SavedPlaces : AppRoute()
    data object PersonalInfo : AppRoute()
    data object LanguageSettings : AppRoute()
    data object ContactPreference : AppRoute()
    data object PrivacySecurity : AppRoute()
    data object HelpSupport : AppRoute()
    data object TermsConditions : AppRoute()
    data object DemoManager : AppRoute()
    data object RideChat : AppRoute()
    data object RideCall : AppRoute()
    data class Game(val gameId: String) : AppRoute()

    // Preserved NH 58 Live Backend Roles
    data object LegacyRolePicker : AppRoute()
    data object LegacyRider : AppRoute()
    data object LegacyConductor : AppRoute()
    data object LegacyCab : AppRoute()
}

private data class BottomNavTab(
    val label: String,
    val route: AppRoute,
    val icon: ImageVector,
    val activeIcon: ImageVector
)

private enum class NavTransitionMode {
    FORWARD_ZOOM,
    BACK_ARROW_ZOOM,
    EDGE_BACK_INSTANT,
    TAB_SWITCH
}

@Composable
fun BlinkBusRoot(session: AppSessionHolder) {
    val context = LocalContext.current
    val activity = context as? Activity
    val density = LocalDensity.current

    val stack = remember { mutableStateListOf<AppRoute>(AppRoute.Splash) }
    val tabSaveableStateHolder = rememberSaveableStateHolder()
    var transitionMode by remember { mutableStateOf(NavTransitionMode.FORWARD_ZOOM) }
    var lastBackPressMs by remember { mutableLongStateOf(0L) }
    var showExitHint by remember { mutableStateOf(false) }

    // Live interactive predictive edge-back state (StudySphere_2 floating card drag)
    var isEdgeBackActive by remember { mutableStateOf(false) }
    var edgeBackProgress by remember { mutableFloatStateOf(0f) }
    var edgeBackSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    val current = stack.last()
    val isInnerScreen = stack.size > 1 && !current.showsBottomBar
    val previewRoute: AppRoute? = if (isInnerScreen) stack[stack.lastIndex - 1] else null

    // Single source of truth for status bar icons: force dark icons on light screens, white on dark heroes (Home, BusDetails)
    val isHomeTabActive = current == AppRoute.Home
    val hasDarkHeader = isHomeTabActive || current is AppRoute.BusDetails
    LaunchedEffect(hasDarkHeader, current) {
        val act = activity ?: return@LaunchedEffect
        val ctrl = androidx.core.view.WindowCompat.getInsetsController(act.window, act.window.decorView)
        ctrl.isAppearanceLightStatusBars = !hasDarkHeader
    }

    LaunchedEffect(showExitHint) {
        if (showExitHint) {
            delay(2000)
            showExitHint = false
        }
    }

    fun push(route: AppRoute) {
        transitionMode = NavTransitionMode.FORWARD_ZOOM
        showExitHint = false
        stack.add(route)
    }

    fun replaceAll(route: AppRoute) {
        transitionMode = NavTransitionMode.FORWARD_ZOOM
        showExitHint = false
        stack.clear()
        stack.add(route)
    }

    fun popViaArrow() {
        showExitHint = false
        transitionMode = NavTransitionMode.BACK_ARROW_ZOOM
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
        } else if (current.showsBottomBar && current != AppRoute.Home) {
            stack.clear()
            stack.add(AppRoute.Home)
        }
    }

    fun commitPopInstant() {
        showExitHint = false
        transitionMode = NavTransitionMode.EDGE_BACK_INSTANT
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
        } else if (current.showsBottomBar && current != AppRoute.Home) {
            stack.clear()
            stack.add(AppRoute.Home)
        }
    }

    fun selectTab(route: AppRoute) {
        if (route.tabIndex !in 0..4) return
        if (current.showsBottomBar && current == route) return
        showExitHint = false
        transitionMode = NavTransitionMode.TAB_SWITCH
        stack.clear()
        stack.add(route)
    }

    // 1. Interactive Predictive Edge-Back Gesture — STRICTLY for inner screens only
    PredictiveBackHandler(enabled = isInnerScreen) { progressFlow ->
        isEdgeBackActive = true
        edgeBackProgress = 0f
        try {
            progressFlow.collect { event ->
                edgeBackSwipeEdge = event.swipeEdge
                edgeBackProgress = event.progress.coerceIn(0f, 1f)
            }
            // Gesture committed -> instant zero-anim swap (StudySphere_2 behavior)
            isEdgeBackActive = false
            edgeBackProgress = 0f
            commitPopInstant()
        } catch (_: CancellationException) {
            // Gesture cancelled -> snap back cleanly
            isEdgeBackActive = false
            edgeBackProgress = 0f
        }
    }

    // 2. Bottom nav tabs return to Home via normal tab slide; Home uses double-back to exit
    BackHandler(enabled = !isInnerScreen) {
        when {
            current.showsBottomBar && current != AppRoute.Home -> {
                selectTab(AppRoute.Home)
            }
            current == AppRoute.Home -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs < 2000L) {
                    activity?.finish()
                } else {
                    lastBackPressMs = now
                    showExitHint = true
                }
            }
            else -> activity?.finish()
        }
    }

    val tabs = remember {
        listOf(
            BottomNavTab("Home", AppRoute.Home, Icons.Outlined.Home, Icons.Rounded.Home),
            BottomNavTab("Explore", AppRoute.Explore, Icons.Outlined.Explore, Icons.Rounded.Explore),
            BottomNavTab("Bookings", AppRoute.Bookings, Icons.Outlined.ConfirmationNumber, Icons.Rounded.ConfirmationNumber),
            BottomNavTab("Play", AppRoute.Play, Icons.Outlined.SportsEsports, Icons.Rounded.SportsEsports),
            BottomNavTab("Profile", AppRoute.Profile, Icons.Outlined.Person, Icons.Rounded.Person)
        )
    }

    @Composable
    fun RenderRoute(route: AppRoute) {
        when (route) {
            AppRoute.Splash -> SplashScreen(onFinished = { replaceAll(AppRoute.Onboarding) })
            AppRoute.Onboarding -> OnboardingScreen(onComplete = { replaceAll(AppRoute.Login) })
            AppRoute.Login -> LoginScreen(
                onSignedIn = { replaceAll(AppRoute.Home) },
                onCreateAccount = { push(AppRoute.Register) },
                onForgotPassword = { push(AppRoute.ForgotPassword) }
            )
            AppRoute.Register -> RegisterScreen(
                onBack = { popViaArrow() },
                onContinueOtp = { push(AppRoute.Otp) }
            )
            AppRoute.Otp -> OtpVerificationScreen(
                onBack = { popViaArrow() },
                onVerified = { push(AppRoute.ProfileSetup) }
            )
            AppRoute.ForgotPassword -> ForgotPasswordScreen(onBack = { popViaArrow() })
            AppRoute.ProfileSetup -> ProfileSetupScreen(onFinish = { replaceAll(AppRoute.Home) })

            AppRoute.Home -> HomeDashboardScreen(
                isActiveTab = isHomeTabActive,
                onOpenSearch = { push(AppRoute.Search) },
                onOpenBusSearch = {
                    MockRepository.clearBusSearch()
                    push(AppRoute.FindBus)
                },
                onOpenBlinkRide = { push(AppRoute.BlinkRide) },
                onOpenTourism = { push(AppRoute.Tourism()) },
                onOpenLostFound = { push(AppRoute.LostFound) },
                onOpenContactStaff = { push(AppRoute.ContactStaff) },
                onOpenConnect = { push(AppRoute.BlinkConnect) },
                onOpenGames = { selectTab(AppRoute.Play) },
                onOpenBookings = { selectTab(AppRoute.Bookings) },
                onOpenNotifications = { push(AppRoute.Notifications) },
                onOpenProfile = { selectTab(AppRoute.Profile) },
                onTrackBus = { id -> push(AppRoute.BusTrack(id)) },
                onOpenDestination = { id -> push(AppRoute.TourismDest(id)) }
            )
            AppRoute.Explore -> TourismScreen(
                onBack = null,
                onOpenDestination = { id -> push(AppRoute.TourismDest(id)) },
                onOpenGuide = { id -> push(AppRoute.TourismGuide(id)) },
                onOpenPlanner = { push(AppRoute.TourismPlanner) },
                onOpenSavedTrips = { push(AppRoute.TourismSavedTrips) }
            )
            AppRoute.Bookings -> MyBookingsScreen(
                onBack = null,
                onTrackBus = { id -> push(AppRoute.BusTrack(id)) }
            )
            AppRoute.Play -> OfflineGamesScreen(
                onBack = null,
                onOpenGame = { gameId -> push(AppRoute.Game(gameId)) }
            )
            is AppRoute.Game -> GameDetailScreen(
                gameId = route.gameId,
                onBack = { popViaArrow() }
            )
            AppRoute.Profile -> ProfileScreen(
                onOpenNotifications = { push(AppRoute.Notifications) },
                onOpenSavedPlaces = { push(AppRoute.SavedPlaces) },
                onOpenPersonalInfo = { push(AppRoute.PersonalInfo) },
                onOpenLanguage = { push(AppRoute.LanguageSettings) },
                onOpenContactPref = { push(AppRoute.ContactPreference) },
                onOpenPrivacySecurity = { push(AppRoute.PrivacySecurity) },
                onOpenHelpSupport = { push(AppRoute.HelpSupport) },
                onOpenTerms = { push(AppRoute.TermsConditions) },
                onOpenDemoManager = { push(AppRoute.DemoManager) },
                onOpenLegacyRoles = { push(AppRoute.LegacyRolePicker) },
                onLogout = {
                    MockRepository.signOut()
                    replaceAll(AppRoute.Login)
                }
            )

            AppRoute.Search -> DestinationSearchScreen(
                onBack = { popViaArrow() },
                onPickDestination = { dest ->
                    MockRepository.clearBusSearch()
                    MockRepository.setSearchDestination(dest.trim())
                    push(AppRoute.FindBus)
                }
            )
            AppRoute.FindBus -> FindBusScreen(
                onBack = { popViaArrow() },
                onSelectBusDetails = { id, from, to -> push(AppRoute.BusDetails(id, from, to)) },
                onTrackBus = { id -> push(AppRoute.BusTrack(id)) }
            )
            is AppRoute.BusDetails -> BusRouteDetailsScreen(
                busId = route.busId,
                userFrom = route.from,
                userTo = route.to,
                onBack = { popViaArrow() },
                onTrackLive = { push(AppRoute.BusTrack(route.busId)) },
                onBookTicket = { push(AppRoute.SeatSelect(route.busId)) },
                onNotifyConductor = { push(AppRoute.PickupNotify(route.busId, route.from, route.to)) }
            )
            is AppRoute.BusTrack -> LiveBusTrackingScreen(
                busId = route.busId,
                onBack = { popViaArrow() },
                onNotifyConductor = { push(AppRoute.PickupNotify(route.busId)) }
            )
            is AppRoute.SeatSelect -> SeatSelectionScreen(
                busId = route.busId,
                onBack = { popViaArrow() },
                onContinue = { summary, fare -> push(AppRoute.Checkout(route.busId, summary, fare)) }
            )
            is AppRoute.Checkout -> PaymentAndConfirmScreen(
                busId = route.busId,
                seatSummary = route.seatSummary,
                fare = route.fare,
                onBack = { popViaArrow() },
                onDone = { replaceAll(AppRoute.Bookings) }
            )
            is AppRoute.PickupNotify -> PickupNotificationScreen(
                busId = route.busId,
                userFrom = route.from,
                userTo = route.to,
                onBack = { popViaArrow() }
            )
            AppRoute.BlinkRide -> BlinkRideScreen(
                onBack = { popViaArrow() },
                onMessageDriver = { push(AppRoute.RideChat) },
                onCallDriver = { push(AppRoute.RideCall) }
            )
            AppRoute.RideChat -> SimulatedChatScreen(
                name = "Blink Ride Driver",
                subtitle = "Demo Route-Sharing Driver",
                quickReplies = listOf("I am at the pickup point", "Please share ETA"),
                onBack = { popViaArrow() },
                onCall = { push(AppRoute.RideCall) }
            )
            AppRoute.RideCall -> SimulatedCallScreen(
                name = "Blink Ride Driver",
                role = "Simulated Cab Call",
                onEnd = { popViaArrow() }
            )
            AppRoute.LostFound -> LostFoundScreen(
                onBack = { popViaArrow() },
                onContactStaff = { push(AppRoute.ContactStaff) }
            )
            AppRoute.ContactStaff -> ContactStaffScreen(onBack = { popViaArrow() })
            AppRoute.BlinkConnect -> BlinkConnectScreen(onBack = { popViaArrow() })
            is AppRoute.Tourism -> TourismScreen(
                onBack = { popViaArrow() },
                onOpenDestination = { id -> push(AppRoute.TourismDest(id)) },
                onOpenGuide = { id -> push(AppRoute.TourismGuide(id)) },
                onOpenPlanner = { push(AppRoute.TourismPlanner) },
                onOpenSavedTrips = { push(AppRoute.TourismSavedTrips) }
            )
            is AppRoute.TourismDest -> DestinationDetailScreen(
                destId = route.destId,
                onBack = { popViaArrow() },
                onPlanTour = { push(AppRoute.TourismPlanner) },
                onFindBus = {
                    MockRepository.clearBusSearch()
                    push(AppRoute.FindBus)
                }
            )
            is AppRoute.TourismGuide -> GuideProfileScreen(
                guideId = route.guideId,
                onBack = { popViaArrow() }
            )
            AppRoute.TourismPlanner -> TourPlannerScreen(onBack = { popViaArrow() })
            AppRoute.TourismSavedTrips -> SavedTouristTripsScreen(onBack = { popViaArrow() })
            AppRoute.Notifications -> NotificationsScreen(
                onBack = { popViaArrow() },
                onNavigateRoute = { target ->
                    when {
                        target.startsWith("bus_track/") -> push(AppRoute.BusTrack(target.removePrefix("bus_track/")))
                        target == "bookings" -> selectTab(AppRoute.Bookings)
                        target == "blink_ride" -> push(AppRoute.BlinkRide)
                        target == "lost_found" -> push(AppRoute.LostFound)
                        target == "tourism" -> push(AppRoute.Tourism())
                        target == "connect" -> push(AppRoute.BlinkConnect)
                    }
                }
            )
            AppRoute.SavedPlaces -> SavedPlacesScreen(
                onBack = { popViaArrow() },
                onOpenSearch = { push(AppRoute.Search) }
            )
            AppRoute.PersonalInfo -> PersonalInfoScreen(onBack = { popViaArrow() })
            AppRoute.LanguageSettings -> LanguageSettingsScreen(onBack = { popViaArrow() })
            AppRoute.ContactPreference -> ContactPreferenceScreen(onBack = { popViaArrow() })
            AppRoute.PrivacySecurity -> PrivacySecurityScreen(onBack = { popViaArrow() })
            AppRoute.HelpSupport -> HelpSupportScreen(
                onBack = { popViaArrow() },
                onOpenContactStaff = { push(AppRoute.ContactStaff) }
            )
            AppRoute.TermsConditions -> TermsConditionsScreen(onBack = { popViaArrow() })
            AppRoute.DemoManager -> DemoDataManagerScreen(onBack = { popViaArrow() })

            // Preserved NH 58 live backend roles
            AppRoute.LegacyRolePicker -> RolePickerScreen(
                session = session,
                onSelectRole = { role ->
                    when (role) {
                        AppRole.RIDER -> push(AppRoute.LegacyRider)
                        AppRole.BUS -> push(AppRoute.LegacyConductor)
                        AppRole.CAB -> push(AppRoute.LegacyCab)
                    }
                }
            )
            AppRoute.LegacyRider -> RiderScreen(session = session, onBack = { popViaArrow() })
            AppRoute.LegacyConductor -> ConductorScreen(session = session, onBack = { popViaArrow() })
            AppRoute.LegacyCab -> CabDriverScreen(session = session, onBack = { popViaArrow() })
        }
    }

    Scaffold(
        containerColor = CloudGrey
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Live underlay preview revealed during predictive edge-back swipe (StudySphere_2)
            if (isEdgeBackActive && previewRoute != null) {
                Box(modifier = Modifier.fillMaxSize()) {
                    RenderRoute(previewRoute)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = (0.22f * (1f - edgeBackProgress)).coerceAtLeast(0f)))
                    )
                }
            }

            // Active screen transformed as a floating rounded card during edge-back drag
            val cornerPx = with(density) { (32.dp * (edgeBackProgress * 2.5f).coerceAtMost(1f)).toPx() }
            val elevationPx = with(density) { (20.dp * edgeBackProgress).toPx() }
            val dir = if (edgeBackSwipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (isEdgeBackActive && previewRoute != null) {
                            translationX = dir * edgeBackProgress * size.width * 0.48f
                            val s = 1f - (0.20f * edgeBackProgress)
                            scaleX = s
                            scaleY = s
                            shadowElevation = elevationPx
                            shape = RoundedCornerShape(cornerPx)
                            clip = true
                        }
                    }
            ) {
                // Sudden instant switch between bottom-nav tabs (no sliding transition).
                // SaveableStateProvider preserves scroll position & local state for all 5 main tabs
                // when navigating into inner screens and coming back (and across tab switches).
                AnimatedContent(
                    targetState = current,
                    transitionSpec = {
                        when (transitionMode) {
                            NavTransitionMode.FORWARD_ZOOM -> BlinkMotion.zoomForward()
                            NavTransitionMode.BACK_ARROW_ZOOM -> BlinkMotion.zoomBackArrow()
                            NavTransitionMode.EDGE_BACK_INSTANT -> BlinkMotion.instantCommit()
                            NavTransitionMode.TAB_SWITCH -> BlinkMotion.instantCommit()
                        }
                    },
                    label = "blink_root_nav"
                ) { targetRoute ->
                    if (targetRoute.showsBottomBar) {
                        tabSaveableStateHolder.SaveableStateProvider(key = "main_tab_${targetRoute.tabIndex}") {
                            RenderRoute(targetRoute)
                        }
                    } else {
                        RenderRoute(targetRoute)
                    }
                }
            }

            // Floating pill bottom navigation bar comfortably housing all 5 icons + labels
            if (current.showsBottomBar) {
                val activeBarIndex = current.tabIndex.coerceIn(0, 4)
                BlinkBottomNavigationBar(
                    tabs = tabs,
                    activeTabIndex = activeBarIndex,
                    onSelectTab = { selectTab(it.route) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Double-back exit confirmation pill on Home
            AnimatedVisibility(
                visible = showExitHint && current == AppRoute.Home,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 92.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MidnightNavy.copy(alpha = 0.94f),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = "Swipe back again to exit",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BlinkBottomNavigationBar(
    tabs: List<BottomNavTab>,
    activeTabIndex: Int,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = PureWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.72f)),
        shadowElevation = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == activeTabIndex
                var tapCount by remember { mutableIntStateOf(0) }
                val tint by animateColorAsState(
                    targetValue = if (selected) VibrantTeal else SlateInactive,
                    animationSpec = tween(220),
                    label = "nav_tint_$index"
                )
                val pillBg by animateColorAsState(
                    targetValue = if (selected) VibrantTeal.copy(alpha = 0.12f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "nav_pill_bg_$index"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillBg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            tapCount++
                            onSelectTab(tab)
                        }
                ) {
                    val iconModifier = Modifier.size(22.dp)
                    when (index) {
                        0 -> AnimatedHomeNavIcon(tint = tint, filled = selected, tapCount = tapCount, modifier = iconModifier)
                        1 -> AnimatedExploreNavIcon(tint = tint, filled = selected, tapCount = tapCount, modifier = iconModifier)
                        2 -> AnimatedBookingsNavIcon(tint = tint, filled = selected, tapCount = tapCount, modifier = iconModifier)
                        3 -> AnimatedPlayNavIcon(tint = tint, filled = selected, tapCount = tapCount, modifier = iconModifier)
                        else -> AnimatedProfileNavIcon(tint = tint, filled = selected, tapCount = tapCount, modifier = iconModifier)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
