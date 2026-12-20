package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ALL_BLOOD_GROUPS
import com.example.data.CityPreset
import com.example.data.DonorWithDistance
import com.example.data.INDIA_CITY_PRESETS
import com.example.data.RADIUS_OPTIONS_KM
import com.example.data.UserLocationState
import com.example.ui.FinderFilterState
import com.example.ui.components.DonorCard
import com.example.ui.components.DonorMapRadar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MedicalEligibilityBanner
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft

@Composable
fun FindDonorsScreen(
    donors: List<DonorWithDistance>,
    filter: FinderFilterState,
    userLocation: UserLocationState,
    isLocating: Boolean,
    onBloodGroupChange: (String?) -> Unit,
    onRadiusChange: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAvailableOnlyChange: (Boolean) -> Unit,
    onRequestGps: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onCallDonor: (DonorWithDistance) -> Unit,
    onOpenEmergencyRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var showRadarMap by remember { mutableStateOf(true) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRequestGps()
        } else {
            showCityPicker = true
        }
    }

    fun triggerGpsLookup() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            onRequestGps()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Find Blood Donors",
                    style = MaterialTheme.typography.headlineMedium
                )

                // Location strip with GPS & City picker
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Current search location",
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showCityPicker = true }
                        ) {
                            Text(
                                text = if (userLocation.isGpsLive) "Live GPS Location" else "Reference Location",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = userLocation.label,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        TextButton(
                            onClick = { showCityPicker = true },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Change")
                        }
                        Button(
                            onClick = { triggerGpsLookup() },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("find_donors_gps_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.MyLocation, contentDescription = "Use GPS", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Search bar for village, town, city, district, name
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("find_donors_search_input"),
                    placeholder = { Text("Search village, city, district, or donor name") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        // Blood Group chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filter.selectedBloodGroup == null,
                        onClick = { onBloodGroupChange(null) },
                        label = { Text("All Groups") },
                        modifier = Modifier.height(48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                items(ALL_BLOOD_GROUPS) { bg ->
                    FilterChip(
                        selected = filter.selectedBloodGroup == bg,
                        onClick = { onBloodGroupChange(if (filter.selectedBloodGroup == bg) null else bg) },
                        label = { Text(bg, fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("filter_bg_chip_$bg"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Distance Radius chips + Available Only + Radar Toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RADIUS_OPTIONS_KM) { km ->
                        val label = if (km == 0) "All India" else "Within $km km"
                        FilterChip(
                            selected = filter.radiusKm == km,
                            onClick = { onRadiusChange(km) },
                            label = { Text(label) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("filter_radius_chip_$km"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonSoft,
                                selectedLabelColor = CrimsonPrimary
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = filter.availableOnly,
                            onCheckedChange = onAvailableOnlyChange,
                            colors = SwitchDefaults.colors(checkedTrackColor = AvailableGreen)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Available only", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(
                        onClick = { showRadarMap = !showRadarMap },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (showRadarMap) "Hide Radar" else "Show Radar")
                    }
                }
            }
        }

        // Interactive Proximity Radar Map
        item {
            AnimatedVisibility(visible = showRadarMap) {
                DonorMapRadar(
                    donors = donors,
                    radiusKm = filter.radiusKm,
                    locationLabel = userLocation.label
                )
            }
        }

        // Results header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${donors.size} matching donor${if (donors.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Available & nearest first",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        if (donors.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No donors in this range",
                    subtitle = "Try expanding the distance radius to 50 km or All India, or submit an urgent emergency blood request.",
                    actionLabel = "Post Emergency Request",
                    onAction = onOpenEmergencyRequest
                )
            }
        } else {
            items(donors, key = { it.donor.id }) { donorItem ->
                DonorCard(
                    item = donorItem,
                    onCallClick = { onCallDonor(donorItem) }
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            MedicalEligibilityBanner()
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            onDismiss = { showCityPicker = false },
            onSelect = { preset ->
                onSelectCity(preset)
                showCityPicker = false
            }
        )
    }
}

@Composable
private fun CityPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (CityPreset) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Search City") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Pick a city or town if GPS access is disabled or unavailable:",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Spacer(Modifier.height(8.dp))
                INDIA_CITY_PRESETS.forEach { preset ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { onSelect(preset) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${preset.name}, ${preset.state}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
