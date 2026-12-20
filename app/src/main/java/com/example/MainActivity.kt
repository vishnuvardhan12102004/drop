package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AvailabilityStatus
import com.example.data.DonorWithDistance
import com.example.data.LocationUtils
import com.example.ui.AppRoute
import com.example.ui.LifeDropViewModel
import com.example.ui.components.CallConsentDialog
import com.example.ui.components.LifeDropLogo
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthProfileScreen
import com.example.ui.screens.BloodGroupsScreen
import com.example.ui.screens.CampsScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.EmergencyRequestScreen
import com.example.ui.screens.FindDonorsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RegisterDonorScreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmergencyPulse
import com.example.ui.theme.LifeDropTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LifeDropTheme {
                LifeDropApp()
            }
        }
    }
}

private data class PrimaryTabItem(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeDropApp(viewModel: LifeDropViewModel = viewModel()) {
    val context = LocalContext.current
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.Home) }
    var editingProfileMode by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }
    var pendingCallDonor by remember { mutableStateOf<DonorWithDistance?>(null) }

    val allDonors by viewModel.allDonors.collectAsStateWithLifecycle()
    val donorsWithDistance by viewModel.donorsWithDistance.collectAsStateWithLifecycle()
    val filteredDonors by viewModel.filteredDonors.collectAsStateWithLifecycle()
    val bloodGroupStats by viewModel.bloodGroupStats.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val isLocating by viewModel.isLocating.collectAsStateWithLifecycle()
    val camps by viewModel.camps.collectAsStateWithLifecycle()
    val registrations by viewModel.campRegistrations.collectAsStateWithLifecycle()
    val emergencies by viewModel.emergencyRequests.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val loggedInDonor by viewModel.loggedInDonor.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeFeedback()
        }
    }

    val tabs = remember {
        listOf(
            PrimaryTabItem(AppRoute.Home, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            PrimaryTabItem(AppRoute.FindDonors, "Find", Icons.Rounded.Search, Icons.Outlined.Search, "nav_find"),
            PrimaryTabItem(AppRoute.BloodGroups, "Groups", Icons.Rounded.Bloodtype, Icons.Outlined.Bloodtype, "nav_groups"),
            PrimaryTabItem(AppRoute.Camps, "Camps", Icons.Rounded.Event, Icons.Outlined.Event, "nav_camps")
        )
    }
    val isPrimaryTab = currentRoute in tabs.map { it.route }

    fun navigateTo(route: AppRoute, editExisting: Boolean = false) {
        editingProfileMode = editExisting
        currentRoute = route
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isPrimaryTab) {
                    TopAppBar(
                        title = { LifeDropLogo(compact = true) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        actions = {
                            IconButton(
                                onClick = { navigateTo(AppRoute.EmergencyRequest) },
                                modifier = Modifier.testTag("topbar_emergency_button")
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = "Emergency Blood Request",
                                    tint = EmergencyPulse
                                )
                            }
                            IconButton(
                                onClick = { navigateTo(AppRoute.AuthProfile) },
                                modifier = Modifier.testTag("topbar_profile_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = "My Profile & Login",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { showMenuSheet = true },
                                modifier = Modifier.testTag("topbar_menu_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Menu,
                                    contentDescription = "Open Menu",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute == AppRoute.Home || currentRoute == AppRoute.FindDonors) {
                    FloatingActionButton(
                        onClick = { navigateTo(AppRoute.EmergencyRequest) },
                        containerColor = EmergencyPulse,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("fab_emergency_request")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = "Post Emergency Blood Request")
                    }
                }
            },
            bottomBar = {
                if (isPrimaryTab && !isExpanded) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonPrimary,
                                    selectedTextColor = CrimsonPrimary,
                                    indicatorColor = CrimsonSoft
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isPrimaryTab && isExpanded) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(Modifier.height(12.dp))
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                        when (currentRoute) {
                            AppRoute.Home -> HomeScreen(
                                stats = bloodGroupStats,
                                nearbyDonors = donorsWithDistance,
                                emergencies = emergencies,
                                userLocation = userLocation,
                                totalDonors = allDonors.size,
                                availableCount = allDonors.count { it.availabilityStatus == AvailabilityStatus.AVAILABLE.code },
                                onNavigate = { navigateTo(it) },
                                onSelectBloodGroup = { viewModel.setBloodGroupFilter(it) },
                                onCallDonor = { pendingCallDonor = it }
                            )

                            AppRoute.FindDonors -> FindDonorsScreen(
                                donors = filteredDonors,
                                filter = filter,
                                userLocation = userLocation,
                                isLocating = isLocating,
                                onBloodGroupChange = viewModel::setBloodGroupFilter,
                                onRadiusChange = viewModel::setRadiusFilter,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onAvailableOnlyChange = viewModel::setAvailableOnly,
                                onRequestGps = { viewModel.refreshGpsLocation() },
                                onSelectCity = viewModel::selectCityPreset,
                                onCallDonor = { pendingCallDonor = it },
                                onOpenEmergencyRequest = { navigateTo(AppRoute.EmergencyRequest) }
                            )

                            AppRoute.BloodGroups -> BloodGroupsScreen(
                                stats = bloodGroupStats,
                                allDonorsWithDistance = donorsWithDistance,
                                onCallDonor = { pendingCallDonor = it }
                            )

                            AppRoute.Camps -> CampsScreen(
                                camps = camps,
                                registrations = registrations,
                                loggedInDonor = loggedInDonor,
                                onRegisterForCamp = { viewModel.registerForCamp(it) },
                                onOpenAdmin = { navigateTo(AppRoute.AdminDashboard) }
                            )

                            AppRoute.RegisterDonor -> RegisterDonorScreen(
                                existingDonor = if (editingProfileMode) loggedInDonor else null,
                                userLocation = userLocation,
                                isLocating = isLocating,
                                onRequestGps = { callback -> viewModel.refreshGpsLocation(callback) },
                                onSaveNew = { donor, done -> viewModel.registerDonor(donor, autoSignIn = true, onComplete = done) },
                                onUpdateExisting = { donor, done -> viewModel.updateDonor(donor, onComplete = done) },
                                onBack = { navigateTo(AppRoute.Home) },
                                onDoneNavigateHome = { navigateTo(AppRoute.Home) }
                            )

                            AppRoute.AuthProfile -> {
                                val currentDonorId = loggedInDonor?.id ?: 0L
                                AuthProfileScreen(
                                    loggedInDonor = loggedInDonor,
                                    myCampRegistrations = registrations.filter { it.donorId == currentDonorId && currentDonorId != 0L },
                                emergencyAlertsEnabled = session.emergencyAlertsEnabled,
                                onLogin = viewModel::loginDonor,
                                onLogout = viewModel::logoutDonor,
                                onGoToRegister = { navigateTo(AppRoute.RegisterDonor, editExisting = false) },
                                onGoToEditProfile = { navigateTo(AppRoute.RegisterDonor, editExisting = true) },
                                onGoToAdmin = { navigateTo(AppRoute.AdminDashboard) },
                                onUpdateAvailability = viewModel::updateOwnAvailability,
                                onToggleEmergencyAlerts = viewModel::updateEmergencyAlerts,
                                onDeleteProfile = { id -> viewModel.deleteDonor(id, isSelfDelete = true) },
                                    onBack = { navigateTo(AppRoute.Home) }
                                )
                            }

                            AppRoute.AdminDashboard -> AdminDashboardScreen(
                                isAuthenticated = session.isAdminAuthenticated,
                                donors = allDonors,
                                stats = bloodGroupStats,
                                camps = camps,
                                registrations = registrations,
                                emergencies = emergencies,
                                referenceLocation = userLocation,
                                onLoginAdmin = viewModel::loginAdmin,
                                onLogoutAdmin = viewModel::logoutAdmin,
                                onAddDonor = { d -> viewModel.registerDonor(d, autoSignIn = false) {} },
                                onUpdateDonor = { d -> viewModel.updateDonor(d) },
                                onDeleteDonor = { id -> viewModel.deleteDonor(id, isSelfDelete = false) },
                                onCreateCamp = { c -> viewModel.createCamp(c) },
                                onDeleteCamp = { c -> viewModel.deleteCamp(c) },
                                onDeleteRegistration = { id -> viewModel.deleteCampRegistration(id) },
                                onToggleEmergencyFulfilled = viewModel::toggleEmergencyFulfilled,
                                onDeleteEmergency = viewModel::deleteEmergencyRequest,
                                onBack = { navigateTo(AppRoute.Home) }
                            )

                            AppRoute.EmergencyRequest -> EmergencyRequestScreen(
                                requests = emergencies,
                                allDonors = donorsWithDistance,
                                onSubmitRequest = { req -> viewModel.createEmergencyRequest(req) },
                                onFindMatchingDonors = { bg ->
                                    viewModel.setBloodGroupFilter(bg)
                                    viewModel.setRadiusFilter(50)
                                    navigateTo(AppRoute.FindDonors)
                                },
                                onBack = { navigateTo(AppRoute.Home) }
                            )

                            AppRoute.AboutUs -> AboutUsScreen(onBack = { navigateTo(AppRoute.Home) })

                            AppRoute.ContactUs -> ContactUsScreen(
                                onSubmitMessage = viewModel::submitContactMessage,
                                onBack = { navigateTo(AppRoute.Home) }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingCallDonor?.let { donorItem ->
        CallConsentDialog(
            donorItem = donorItem,
            onDismiss = { pendingCallDonor = null },
            onProceedCall = { phone ->
                pendingCallDonor = null
                LocationUtils.launchDialer(context, phone)
            }
        )
    }

    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LifeDropLogo()
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(Modifier.height(6.dp))
                MenuSheetItem(Icons.Rounded.PersonAdd, "Register as Donor") {
                    showMenuSheet = false; navigateTo(AppRoute.RegisterDonor, editExisting = false)
                }
                MenuSheetItem(Icons.Rounded.Person, if (loggedInDonor != null) "My Donor Profile" else "Login / Register") {
                    showMenuSheet = false; navigateTo(AppRoute.AuthProfile)
                }
                MenuSheetItem(Icons.Rounded.NotificationsActive, "Emergency Blood Request") {
                    showMenuSheet = false; navigateTo(AppRoute.EmergencyRequest)
                }
                MenuSheetItem(Icons.Rounded.AdminPanelSettings, "Admin Dashboard") {
                    showMenuSheet = false; navigateTo(AppRoute.AdminDashboard)
                }
                MenuSheetItem(Icons.Rounded.Info, "About Us") {
                    showMenuSheet = false; navigateTo(AppRoute.AboutUs)
                }
                MenuSheetItem(Icons.Rounded.Call, "Contact Us") {
                    showMenuSheet = false; navigateTo(AppRoute.ContactUs)
                }
            }
        }
    }
}

@Composable
private fun MenuSheetItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = CrimsonPrimary)
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}
