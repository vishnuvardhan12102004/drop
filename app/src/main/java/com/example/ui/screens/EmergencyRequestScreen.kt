package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ALL_BLOOD_GROUPS
import com.example.data.DonorWithDistance
import com.example.data.EmergencyRequestEntity
import com.example.data.LocationUtils
import com.example.data.UrgencyLevel
import com.example.ui.components.BloodGroupBadge
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.AvailableGreenSoft
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmergencyBannerBg
import com.example.ui.theme.EmergencyPulse

@Composable
fun EmergencyRequestScreen(
    requests: List<EmergencyRequestEntity>,
    allDonors: List<DonorWithDistance>,
    onSubmitRequest: (EmergencyRequestEntity) -> Unit,
    onFindMatchingDonors: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var patientName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var units by remember { mutableStateOf("1") }
    var hospital by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf(UrgencyLevel.CRITICAL) }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val matchingAvailableCount = remember(bloodGroup, allDonors) {
        allDonors.count { it.donor.bloodGroup == bloodGroup && it.donor.availabilityStatus == "AVAILABLE" }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Emergency Blood Request", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Post urgent hospital requirements & match donors immediately",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }
        }

        // Request Form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CrimsonBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = EmergencyPulse)
                        Spacer(Modifier.width(8.dp))
                        Text("New Urgent Request", style = MaterialTheme.typography.titleMedium.copy(color = EmergencyPulse))
                    }

                    OutlinedTextField(
                        value = patientName,
                        onValueChange = { patientName = it; errorText = null },
                        label = { Text("Patient Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("emergency_patient_input")
                    )

                    Text("Required Blood Group *", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ALL_BLOOD_GROUPS) { bg ->
                            FilterChip(
                                selected = bloodGroup == bg,
                                onClick = { bloodGroup = bg },
                                label = { Text(bg, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Surface(
                        color = AvailableGreenSoft,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "$matchingAvailableCount available $bloodGroup donor(s) currently registered on this device.",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall.copy(color = AvailableGreen)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = units,
                            onValueChange = { units = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Units") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.4f)
                        )
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it.filter { c -> c.isDigit() }.take(10); errorText = null },
                            label = { Text("Contact Phone *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f).testTag("emergency_contact_input")
                        )
                    }

                    OutlinedTextField(
                        value = hospital,
                        onValueChange = { hospital = it; errorText = null },
                        label = { Text("Hospital Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("emergency_hospital_input")
                    )

                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it; errorText = null },
                        label = { Text("Village / City / District *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Urgency Level", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(UrgencyLevel.entries) { level ->
                            FilterChip(
                                selected = urgency == level,
                                onClick = { urgency = level },
                                label = { Text(level.label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Ward / Additional Note (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorText?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                    Button(
                        onClick = {
                            if (patientName.isBlank() || hospital.isBlank() || city.isBlank() || contact.length < 10) {
                                errorText = "Please fill patient name, hospital, location, and 10-digit contact number."
                            } else {
                                onSubmitRequest(
                                    EmergencyRequestEntity(
                                        patientName = patientName.trim(),
                                        bloodGroup = bloodGroup,
                                        unitsNeeded = units.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                                        hospitalName = hospital.trim(),
                                        cityOrDistrict = city.trim(),
                                        state = "India",
                                        contactNumber = contact.trim(),
                                        urgency = urgency.code,
                                        notes = notes.trim()
                                    )
                                )
                                patientName = ""
                                hospital = ""
                                notes = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("emergency_submit_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyPulse)
                    ) {
                        Text("Submit Emergency Request")
                    }
                }
            }
        }

        // Active requests feed
        item {
            Text(
                text = "Active & Recent Requests (${requests.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(requests, key = { it.id }) { req ->
            val isOpen = req.status == "OPEN"
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOpen) EmergencyBannerBg else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isOpen) CrimsonBorder else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BloodGroupBadge(req.bloodGroup, size = 46.dp, highlighted = isOpen)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${req.patientName} • ${req.unitsNeeded} unit${if (req.unitsNeeded > 1) "s" else ""}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("${req.hospitalName}, ${req.cityOrDistrict}", style = MaterialTheme.typography.bodySmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isOpen) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AvailableGreen, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = if (isOpen) UrgencyLevel.fromCode(req.urgency).label else "Fulfilled",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isOpen) EmergencyPulse else AvailableGreen
                                    )
                                )
                            }
                        }
                    }
                    if (req.notes.isNotBlank()) {
                        Text(req.notes, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    if (isOpen) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { LocationUtils.launchDialer(context, req.contactNumber) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Call Family")
                            }
                            Button(
                                onClick = { onFindMatchingDonors(req.bloodGroup) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Find ${req.bloodGroup}")
                            }
                        }
                    }
                }
            }
        }
    }
}
