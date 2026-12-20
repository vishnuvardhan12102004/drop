package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.AvailabilityStatus
import com.example.data.CampRegistrationEntity
import com.example.data.DonorEntity
import com.example.data.calculateDaysSinceDonation
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.MedicalEligibilityBanner
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft

@Composable
fun AuthProfileScreen(
    loggedInDonor: DonorEntity?,
    myCampRegistrations: List<CampRegistrationEntity>,
    emergencyAlertsEnabled: Boolean,
    onLogin: (mobile: String, pin: String, onDone: (Result<DonorEntity>) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onGoToRegister: () -> Unit,
    onGoToEditProfile: () -> Unit,
    onGoToAdmin: () -> Unit,
    onUpdateAvailability: (DonorEntity, AvailabilityStatus) -> Unit,
    onToggleEmergencyAlerts: (Boolean) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    if (loggedInDonor == null) {
        var mobile by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text("Login / Register", style = MaterialTheme.typography.headlineMedium)
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = CrimsonPrimary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Donor Sign In", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Manage your availability & privacy",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10); error = null },
                            label = { Text("Mobile Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_mobile_input")
                        )

                        OutlinedTextField(
                            value = pin,
                            onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6); error = null },
                            label = { Text("Login PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_pin_input")
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Demo donor account: 9848012341 • PIN: 1234",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }

                        error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                if (mobile.length < 10 || pin.length < 4) {
                                    error = "Enter a 10-digit mobile number and your PIN."
                                } else {
                                    onLogin(mobile, pin) { res ->
                                        res.onFailure { error = it.message }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            Text("Sign In")
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        OutlinedButton(
                            onClick = onGoToRegister,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("login_go_register_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("New here? Register as Blood Donor")
                        }

                        TextButton(
                            onClick = onGoToAdmin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Admin Dashboard")
                        }
                    }
                }
            }
        }
        return
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    val currentStatus = AvailabilityStatus.fromCode(loggedInDonor.availabilityStatus)
    val daysSince = calculateDaysSinceDonation(loggedInDonor.lastDonationDate)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Text("My Donor Profile", style = MaterialTheme.typography.headlineSmall)
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out")
                }
            }
        }

        // Identity Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BloodGroupBadge(loggedInDonor.bloodGroup, size = 56.dp, highlighted = true)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(loggedInDonor.fullName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${loggedInDonor.villageOrCity}, ${loggedInDonor.district}, ${loggedInDonor.state}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = when {
                                    loggedInDonor.lastDonationDate.isBlank() -> "No previous donation recorded"
                                    daysSince != null -> "Last donated: ${loggedInDonor.lastDonationDate} ($daysSince days ago)"
                                    else -> "Last donated: ${loggedInDonor.lastDonationDate}"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = CrimsonPrimary)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onGoToEditProfile,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile")
                        }
                        OutlinedButton(
                            onClick = onGoToAdmin,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Admin")
                        }
                    }
                }
            }
        }

        // Availability Switcher
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Donation Availability", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Update your status anytime so patients contact available donors first.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(Modifier.height(4.dp))
                    AvailabilityStatus.entries.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onUpdateAvailability(loggedInDonor, st) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentStatus == st,
                                onClick = { onUpdateAvailability(loggedInDonor, st) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = if (st == AvailabilityStatus.AVAILABLE) AvailableGreen else CrimsonPrimary
                                )
                            )
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (currentStatus == st) FontWeight.SemiBold else FontWeight.Normal
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    MedicalEligibilityBanner()
                }
            }
        }

        // Emergency Alert Preference
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nearby Emergency Alerts", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Receive in-app highlights when your blood group is urgently needed nearby.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Switch(
                        checked = emergencyAlertsEnabled,
                        onCheckedChange = onToggleEmergencyAlerts,
                        colors = SwitchDefaults.colors(checkedTrackColor = AvailableGreen)
                    )
                }
            }
        }

        // My Camp Registrations
        if (myCampRegistrations.isNotEmpty()) {
            item { Text("My Camp Registrations", style = MaterialTheme.typography.titleMedium) }
            items(myCampRegistrations, key = { it.id }) { reg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AvailableGreen)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(reg.campTitle, style = MaterialTheme.typography.titleSmall)
                            Text("Slot: ${reg.preferredSlot}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Delete Account
        item {
            TextButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CrimsonPrimary)
                Spacer(Modifier.width(6.dp))
                Text("Delete My Donor Profile", color = CrimsonPrimary)
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Donor Profile?") },
            text = { Text("This permanently deletes your donor details from this device. You can re-register anytime.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteProfile(loggedInDonor.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Delete Permanently") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}
