package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.ALL_BLOOD_GROUPS
import com.example.data.AvailabilityStatus
import com.example.data.BloodCampEntity
import com.example.data.BloodGroupStat
import com.example.data.CampRegistrationEntity
import com.example.data.DonorEntity
import com.example.data.EmergencyRequestEntity
import com.example.data.UserLocationState
import com.example.ui.components.AvailabilityChip
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.SpaceGrotesk

@Composable
fun AdminDashboardScreen(
    isAuthenticated: Boolean,
    donors: List<DonorEntity>,
    stats: List<BloodGroupStat>,
    camps: List<BloodCampEntity>,
    registrations: List<CampRegistrationEntity>,
    emergencies: List<EmergencyRequestEntity>,
    referenceLocation: UserLocationState,
    onLoginAdmin: (String) -> Boolean,
    onLogoutAdmin: () -> Unit,
    onAddDonor: (DonorEntity) -> Unit,
    onUpdateDonor: (DonorEntity) -> Unit,
    onDeleteDonor: (Long) -> Unit,
    onCreateCamp: (BloodCampEntity) -> Unit,
    onDeleteCamp: (BloodCampEntity) -> Unit,
    onDeleteRegistration: (Long) -> Unit,
    onToggleEmergencyFulfilled: (Long, Boolean) -> Unit,
    onDeleteEmergency: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    if (!isAuthenticated) {
        var pin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = CrimsonPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Enter your local Admin PIN to manage blood donation camps, donors, and camp registrations.\n(Default demo PIN: 1234)",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(6); error = null },
                        label = { Text("Admin PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = {
                            if (!onLoginAdmin(pin)) error = "Invalid Admin PIN. Default demo PIN is 1234."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_unlock_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Text("Unlock Dashboard")
                    }
                    TextButton(onClick = onBack) { Text("Back to App") }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var filterGroup by remember { mutableStateOf<String?>(null) }

    var editingDonor by remember { mutableStateOf<DonorEntity?>(null) }
    var showAddDonorDialog by remember { mutableStateOf(false) }
    var showCreateCampDialog by remember { mutableStateOf(false) }
    var pendingDeleteDonor by remember { mutableStateOf<DonorEntity?>(null) }

    val filteredDonors = remember(donors, searchQuery, filterGroup) {
        donors.filter { d ->
            val groupOk = filterGroup == null || d.bloodGroup == filterGroup
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                d.fullName.lowercase().contains(q) ||
                d.district.lowercase().contains(q) ||
                d.villageOrCity.lowercase().contains(q) ||
                d.mobileNumber.contains(q)
            groupOk && qOk
        }
    }

    val tabs = listOf("Donors (${donors.size})", "Camps (${camps.size})", "Registrations (${registrations.size})", "Emergencies (${emergencies.size})")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text("Admin Dashboard", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onLogoutAdmin) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Lock Admin")
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiCard("Total Donors", "${donors.size}", CrimsonPrimary, Modifier.weight(1f))
                KpiCard(
                    "Available",
                    "${donors.count { it.availabilityStatus == AvailabilityStatus.AVAILABLE.code }}",
                    AvailableGreen,
                    Modifier.weight(1f)
                )
                KpiCard("Camp Regs", "${registrations.size}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
        }

        // Blood-group-wise chart bars
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Blood Group Distribution", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    val maxCount = (stats.maxOfOrNull { it.totalCount } ?: 1).coerceAtLeast(1)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.forEach { stat ->
                            val barHeight = (stat.totalCount.toFloat() / maxCount.toFloat() * 52f).coerceAtLeast(6f)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${stat.totalCount}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CrimsonPrimary)
                                )
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(barHeight.dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(CrimsonPrimary)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(stat.bloodGroup, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Tabs
        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 0.dp,
                containerColor = Color.Transparent
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search name, area, mobile") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { showAddDonorDialog = true },
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("admin_add_donor_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add donor")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = filterGroup == null,
                                    onClick = { filterGroup = null },
                                    label = { Text("All") }
                                )
                            }
                            items(ALL_BLOOD_GROUPS) { bg ->
                                FilterChip(
                                    selected = filterGroup == bg,
                                    onClick = { filterGroup = if (filterGroup == bg) null else bg },
                                    label = { Text(bg) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CrimsonPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                items(filteredDonors, key = { it.id }) { donor ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BloodGroupBadge(donor.bloodGroup, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(donor.fullName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${donor.villageOrCity}, ${donor.district} • ${donor.mobileNumber}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                                Spacer(Modifier.height(4.dp))
                                AvailabilityChip(AvailabilityStatus.fromCode(donor.availabilityStatus))
                            }
                            IconButton(onClick = { editingDonor = donor }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit donor", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { pendingDeleteDonor = donor }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete donor", tint = CrimsonPrimary)
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    Button(
                        onClick = { showCreateCampDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_create_camp_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Create New Blood Donation Camp")
                    }
                }
                items(camps, key = { it.id }) { camp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(camp.title, style = MaterialTheme.typography.titleMedium)
                                Text("${camp.dateLabel} • ${camp.venue}, ${camp.district}", style = MaterialTheme.typography.bodySmall)
                                Text("Target: ${camp.targetUnits} units • ${camp.organizer}", style = MaterialTheme.typography.bodySmall.copy(color = CrimsonPrimary))
                            }
                            IconButton(onClick = { onDeleteCamp(camp) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete camp", tint = CrimsonPrimary)
                            }
                        }
                    }
                }
            }

            2 -> {
                if (registrations.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No camp registrations yet",
                            subtitle = "When users register for a blood donation camp, their entries appear here."
                        )
                    }
                } else {
                    items(registrations, key = { it.id }) { reg ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BloodGroupBadge(reg.bloodGroup, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(reg.participantName, style = MaterialTheme.typography.titleSmall)
                                    Text(reg.campTitle, style = MaterialTheme.typography.bodySmall)
                                    Text("${reg.preferredSlot} • ${reg.mobileNumber}", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                }
                                IconButton(onClick = { onDeleteRegistration(reg.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove registration", tint = CrimsonPrimary)
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                if (emergencies.isEmpty()) {
                    item { EmptyStateView("No emergency requests", "All urgent blood requests are cleared.") }
                } else {
                    items(emergencies, key = { it.id }) { req ->
                        val isOpen = req.status == "OPEN"
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BloodGroupBadge(req.bloodGroup, size = 42.dp, highlighted = isOpen)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${req.patientName} (${req.unitsNeeded} u)", style = MaterialTheme.typography.titleSmall)
                                    Text("${req.hospitalName} • ${req.cityOrDistrict}", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = if (isOpen) "${req.urgency} • OPEN" else "FULFILLED",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (isOpen) CrimsonPrimary else AvailableGreen
                                        )
                                    )
                                }
                                IconButton(onClick = { onToggleEmergencyFulfilled(req.id, isOpen) }) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "Toggle fulfilled",
                                        tint = if (isOpen) MaterialTheme.colorScheme.onSurfaceVariant else AvailableGreen
                                    )
                                }
                                IconButton(onClick = { onDeleteEmergency(req.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete request", tint = CrimsonPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDonorDialog || editingDonor != null) {
        AdminDonorEditorDialog(
            initial = editingDonor,
            defaultLat = referenceLocation.latitude,
            defaultLon = referenceLocation.longitude,
            onDismiss = {
                showAddDonorDialog = false
                editingDonor = null
            },
            onSave = { donor ->
                if (editingDonor == null) onAddDonor(donor) else onUpdateDonor(donor)
                showAddDonorDialog = false
                editingDonor = null
            }
        )
    }

    if (showCreateCampDialog) {
        AdminCreateCampDialog(
            defaultLat = referenceLocation.latitude,
            defaultLon = referenceLocation.longitude,
            onDismiss = { showCreateCampDialog = false },
            onSave = { camp ->
                onCreateCamp(camp)
                showCreateCampDialog = false
            }
        )
    }

    pendingDeleteDonor?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDonor = null },
            title = { Text("Remove Donor Record?") },
            text = { Text("Permanently remove ${target.fullName} (${target.bloodGroup}) upon request?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDonor(target.id)
                        pendingDeleteDonor = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDonor = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            )
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
        }
    }
}

@Composable
private fun AdminDonorEditorDialog(
    initial: DonorEntity?,
    defaultLat: Double,
    defaultLon: Double,
    onDismiss: () -> Unit,
    onSave: (DonorEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName ?: "") }
    var mobile by remember { mutableStateOf(initial?.mobileNumber ?: "") }
    var bloodGroup by remember { mutableStateOf(initial?.bloodGroup ?: "O+") }
    var state by remember { mutableStateOf(initial?.state ?: "Telangana") }
    var district by remember { mutableStateOf(initial?.district ?: "") }
    var village by remember { mutableStateOf(initial?.villageOrCity ?: "") }
    var status by remember {
        mutableStateOf(
            if (initial != null) AvailabilityStatus.fromCode(initial.availabilityStatus)
            else AvailabilityStatus.AVAILABLE
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Camp Donor" else "Edit Donor Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Mobile Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ALL_BLOOD_GROUPS) { bg ->
                        FilterChip(
                            selected = bloodGroup == bg,
                            onClick = { bloodGroup = bg },
                            label = { Text(bg) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonPrimary, selectedLabelColor = Color.White)
                        )
                    }
                }
                OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true)
                OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District") }, singleLine = true)
                OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village / City") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AvailabilityStatus.entries) { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.shortLabel) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && mobile.length >= 10 && district.isNotBlank()) {
                        val entity = (initial ?: DonorEntity(
                            fullName = name.trim(),
                            mobileNumber = mobile.trim(),
                            bloodGroup = bloodGroup,
                            state = state.trim(),
                            district = district.trim(),
                            villageOrCity = village.ifBlank { district }.trim(),
                            latitude = defaultLat + ((Math.random() - 0.5) * 0.08),
                            longitude = defaultLon + ((Math.random() - 0.5) * 0.08),
                            source = "CAMP"
                        )).copy(
                            fullName = name.trim(),
                            mobileNumber = mobile.trim(),
                            bloodGroup = bloodGroup,
                            state = state.trim(),
                            district = district.trim(),
                            villageOrCity = village.ifBlank { district }.trim(),
                            availabilityStatus = status.code
                        )
                        onSave(entity)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AdminCreateCampDialog(
    defaultLat: Double,
    defaultLon: Double,
    onDismiss: () -> Unit,
    onSave: (BloodCampEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var organizer by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("Telangana") }
    var dateLabel by remember { mutableStateOf("20 Jan 2027") }
    var timeWindow by remember { mutableStateOf("09:00 AM – 03:00 PM") }
    var contact by remember { mutableStateOf("") }
    var targetUnits by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Blood Donation Camp") },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Camp Name *") }, singleLine = true) }
                item { OutlinedTextField(value = organizer, onValueChange = { organizer = it }, label = { Text("Organizer *") }, singleLine = true) }
                item { OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue *") }, singleLine = true) }
                item { OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Village / City") }, singleLine = true) }
                item { OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District *") }, singleLine = true) }
                item { OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true) }
                item { OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = { Text("Date") }, singleLine = true) }
                item { OutlinedTextField(value = timeWindow, onValueChange = { timeWindow = it }, label = { Text("Time Window") }, singleLine = true) }
                item { OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact Phone") }, singleLine = true) }
                item { OutlinedTextField(value = targetUnits, onValueChange = { targetUnits = it.filter { c -> c.isDigit() } }, label = { Text("Target Units") }, singleLine = true) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && venue.isNotBlank() && district.isNotBlank()) {
                        onSave(
                            BloodCampEntity(
                                title = title.trim(),
                                organizer = organizer.ifBlank { "Community Blood Trust" }.trim(),
                                venue = venue.trim(),
                                villageOrCity = city.ifBlank { district }.trim(),
                                district = district.trim(),
                                state = state.trim(),
                                dateLabel = dateLabel.trim(),
                                timeWindow = timeWindow.trim(),
                                contactNumber = contact.ifBlank { "104" }.trim(),
                                targetUnits = targetUnits.toIntOrNull() ?: 100,
                                latitude = defaultLat,
                                longitude = defaultLon
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("Create Camp")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
