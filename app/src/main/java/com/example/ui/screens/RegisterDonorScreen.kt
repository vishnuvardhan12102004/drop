package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ALL_BLOOD_GROUPS
import com.example.data.AvailabilityStatus
import com.example.data.DonorEntity
import com.example.data.INDIAN_STATES
import com.example.data.UserLocationState
import com.example.data.hashSecret
import com.example.ui.components.MedicalEligibilityBanner
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenSoft
import com.example.ui.theme.CrimsonPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterDonorScreen(
    existingDonor: DonorEntity?,
    userLocation: UserLocationState,
    isLocating: Boolean,
    onRequestGps: (onCaptured: (UserLocationState?) -> Unit) -> Unit,
    onSaveNew: (DonorEntity, onDone: (Result<Long>) -> Unit) -> Unit,
    onUpdateExisting: (DonorEntity, onDone: (Result<Unit>) -> Unit) -> Unit,
    onBack: () -> Unit,
    onDoneNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val isEditing = existingDonor != null

    var fullName by remember(existingDonor) { mutableStateOf(existingDonor?.fullName ?: "") }
    var mobileNumber by remember(existingDonor) { mutableStateOf(existingDonor?.mobileNumber ?: "") }
    var pin by remember { mutableStateOf("") }
    var bloodGroup by remember(existingDonor) { mutableStateOf(existingDonor?.bloodGroup ?: "O+") }
    var state by remember(existingDonor) { mutableStateOf(existingDonor?.state ?: "Telangana") }
    var stateMenuExpanded by remember { mutableStateOf(false) }
    var district by remember(existingDonor) { mutableStateOf(existingDonor?.district ?: "") }
    var villageOrCity by remember(existingDonor) { mutableStateOf(existingDonor?.villageOrCity ?: "") }
    var latitude by remember(existingDonor) { mutableDoubleStateOf(existingDonor?.latitude ?: userLocation.latitude) }
    var longitude by remember(existingDonor) { mutableDoubleStateOf(existingDonor?.longitude ?: userLocation.longitude) }
    var gpsCapturedLabel by remember(existingDonor) {
        mutableStateOf(
            if (existingDonor != null) "Saved coordinates" else "Using current reference location"
        )
    }
    var lastDonationDate by remember(existingDonor) { mutableStateOf(existingDonor?.lastDonationDate ?: "") }
    var availability by remember(existingDonor) {
        mutableStateOf(
            if (existingDonor != null) AvailabilityStatus.fromCode(existingDonor.availabilityStatus)
            else AvailabilityStatus.AVAILABLE
        )
    }
    var consentToStore by remember(existingDonor) { mutableStateOf(existingDonor?.consentToStore ?: false) }
    var consentToCall by remember(existingDonor) { mutableStateOf(existingDonor?.consentToCall ?: true) }
    var consentToNotify by remember(existingDonor) { mutableStateOf(existingDonor?.consentToNotify ?: true) }

    var errorText by remember { mutableStateOf<String?>(null) }
    var showConfirmation by remember { mutableStateOf(false) }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            onRequestGps { loc ->
                if (loc != null) {
                    latitude = loc.latitude
                    longitude = loc.longitude
                    gpsCapturedLabel = "GPS: ${loc.label}"
                }
            }
        }
    }

    if (showConfirmation) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(AvailableGreenSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Registration confirmed",
                            tint = AvailableGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = if (isEditing) "Profile Updated!" else "Thank You, Lifesaver!",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "$fullName ($bloodGroup) is registered locally in $villageOrCity, $district. Your phone number stays masked until someone follows your consent flow.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    MedicalEligibilityBanner()
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onDoneNavigateHome,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("registration_done_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Text("Back to Home")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = if (isEditing) "Edit Donor Profile" else "Register as Donor",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Your details help patients find nearby voluntary donors fast.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorText = null },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_name_input")
                    )

                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it.filter { ch -> ch.isDigit() }.take(10); errorText = null },
                        label = { Text("Mobile Number (10 digits) *") },
                        supportingText = { Text("Never displayed publicly to other users") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        enabled = !isEditing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_mobile_input")
                    )

                    if (!isEditing) {
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(6); errorText = null },
                            label = { Text("Create 4–6 Digit Login PIN *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_pin_input")
                        )
                    }

                    Text("Select Blood Group *", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ALL_BLOOD_GROUPS) { bg ->
                            FilterChip(
                                selected = bloodGroup == bg,
                                onClick = { bloodGroup = bg },
                                label = { Text(bg, fontWeight = FontWeight.Bold) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("register_bg_$bg"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = stateMenuExpanded,
                        onExpandedChange = { stateMenuExpanded = !stateMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = state,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("State *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateMenuExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = stateMenuExpanded,
                            onDismissRequest = { stateMenuExpanded = false }
                        ) {
                            INDIAN_STATES.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st) },
                                    onClick = {
                                        state = st
                                        stateMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = district,
                            onValueChange = { district = it; errorText = null },
                            label = { Text("District *") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("register_district_input")
                        )
                        OutlinedTextField(
                            value = villageOrCity,
                            onValueChange = { villageOrCity = it; errorText = null },
                            label = { Text("Village / City *") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("register_city_input")
                        )
                    }

                    // GPS Capture Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Location Coordinates", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = gpsCapturedLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                                Text(
                                    text = String.format("%.4f, %.4f", latitude, longitude),
                                    style = MaterialTheme.typography.bodySmall.copy(color = CrimsonPrimary)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (ok) {
                                        onRequestGps { loc ->
                                            if (loc != null) {
                                                latitude = loc.latitude
                                                longitude = loc.longitude
                                                gpsCapturedLabel = "GPS: ${loc.label}"
                                            }
                                        }
                                    } else {
                                        gpsLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                if (isLocating) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Use GPS")
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = lastDonationDate,
                        onValueChange = { lastDonationDate = it },
                        label = { Text("Last Blood Donation Date (YYYY-MM-DD)") },
                        placeholder = { Text("Leave blank if first-time donor") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Availability Status", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AvailabilityStatus.entries) { st ->
                            FilterChip(
                                selected = availability == st,
                                onClick = { availability = st },
                                label = { Text(st.label) },
                                modifier = Modifier.height(48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (st == AvailabilityStatus.AVAILABLE) AvailableGreen else CrimsonPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Consent & Privacy section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Privacy & Consent", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = consentToStore,
                            onCheckedChange = { consentToStore = it; errorText = null },
                            colors = CheckboxDefaults.colors(checkedColor = CrimsonPrimary),
                            modifier = Modifier.testTag("register_consent_checkbox")
                        )
                        Text(
                            text = "I consent to storing my donor details on this device so nearby patients can match my blood group. *",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Allow direct calling via dialer (number stays masked)",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = consentToCall,
                            onCheckedChange = { consentToCall = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = CrimsonPrimary)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Notify me for nearby emergency requests",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = consentToNotify,
                            onCheckedChange = { consentToNotify = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = CrimsonPrimary)
                        )
                    }
                }
            }
        }

        item {
            MedicalEligibilityBanner()
        }

        errorText?.let { msg ->
            item {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            Button(
                onClick = {
                    when {
                        fullName.isBlank() -> errorText = "Please enter your full name."
                        mobileNumber.length < 10 -> errorText = "Please enter a valid 10-digit mobile number."
                        !isEditing && pin.length < 4 -> errorText = "Please create a 4–6 digit PIN for login."
                        district.isBlank() || villageOrCity.isBlank() -> errorText = "Please enter your district and village/city."
                        !consentToStore -> errorText = "Please confirm your privacy consent before registering."
                        else -> {
                            if (existingDonor != null) {
                                val updated = existingDonor.copy(
                                    fullName = fullName.trim(),
                                    bloodGroup = bloodGroup,
                                    state = state,
                                    district = district.trim(),
                                    villageOrCity = villageOrCity.trim(),
                                    latitude = latitude,
                                    longitude = longitude,
                                    lastDonationDate = lastDonationDate.trim(),
                                    availabilityStatus = availability.code,
                                    consentToStore = consentToStore,
                                    consentToCall = consentToCall,
                                    consentToNotify = consentToNotify
                                )
                                onUpdateExisting(updated) { res ->
                                    res.onSuccess { showConfirmation = true }
                                        .onFailure { errorText = it.message }
                                }
                            } else {
                                val entity = DonorEntity(
                                    fullName = fullName.trim(),
                                    mobileNumber = mobileNumber.trim(),
                                    passwordHash = hashSecret(pin),
                                    bloodGroup = bloodGroup,
                                    state = state,
                                    district = district.trim(),
                                    villageOrCity = villageOrCity.trim(),
                                    latitude = latitude,
                                    longitude = longitude,
                                    lastDonationDate = lastDonationDate.trim(),
                                    availabilityStatus = availability.code,
                                    consentToStore = consentToStore,
                                    consentToCall = consentToCall,
                                    consentToNotify = consentToNotify,
                                    source = "SELF"
                                )
                                onSaveNew(entity) { res ->
                                    res.onSuccess { showConfirmation = true }
                                        .onFailure { errorText = it.message }
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("register_submit_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text(
                    text = if (isEditing) "Save Profile Changes" else "Complete Donor Registration",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
            }
        }
    }
}
