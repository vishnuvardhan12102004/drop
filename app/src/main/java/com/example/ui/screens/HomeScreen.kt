package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BloodGroupStat
import com.example.data.DonorWithDistance
import com.example.data.EmergencyRequestEntity
import com.example.data.UserLocationState
import com.example.ui.AppRoute
import com.example.ui.components.BloodGroupBadge
import com.example.ui.components.DonorCard
import com.example.ui.components.LocalStorageNoticeCard
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmergencyBannerBg
import com.example.ui.theme.EmergencyPulse
import com.example.ui.theme.SpaceGrotesk

@Composable
fun HomeScreen(
    stats: List<BloodGroupStat>,
    nearbyDonors: List<DonorWithDistance>,
    emergencies: List<EmergencyRequestEntity>,
    userLocation: UserLocationState,
    totalDonors: Int,
    availableCount: Int,
    onNavigate: (AppRoute) -> Unit,
    onSelectBloodGroup: (String) -> Unit,
    onCallDonor: (DonorWithDistance) -> Unit,
    modifier: Modifier = Modifier
) {
    val openEmergencies = emergencies.filter { it.status == "OPEN" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_donate),
                        contentDescription = "Donate Blood, Save Lives illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        CrimsonDark.copy(alpha = 0.92f),
                                        CrimsonPrimary.copy(alpha = 0.68f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = userLocation.label,
                                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Donate Blood,\nSave Lives",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$availableCount of $totalDonors donors ready nearby across villages, towns & cities",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.92f)
                                ),
                                maxLines = 2
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigate(AppRoute.FindDonors) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_find_donors_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = CrimsonPrimary
                                )
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Find Donors", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppRoute.RegisterDonor) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_become_donor_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.5.dp, Color.White),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Be a Donor", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Local-mode notice (since user declined Firebase setup)
        item {
            LocalStorageNoticeCard()
        }

        // Emergency alert strip
        if (openEmergencies.isNotEmpty()) {
            item {
                val topUrgent = openEmergencies.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppRoute.EmergencyRequest) }
                        .testTag("home_emergency_banner_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = EmergencyBannerBg),
                    border = BorderStroke(1.dp, CrimsonBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmergencyPulse.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Emergency blood request",
                                tint = EmergencyPulse,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${openEmergencies.size} Active Emergency Request${if (openEmergencies.size > 1) "s" else ""}",
                                style = MaterialTheme.typography.titleSmall.copy(color = EmergencyPulse)
                            )
                            Text(
                                text = "Need ${topUrgent.bloodGroup} (${topUrgent.unitsNeeded} unit${if (topUrgent.unitsNeeded > 1) "s" else ""}) • ${topUrgent.hospitalName}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open emergency requests",
                            tint = EmergencyPulse
                        )
                    }
                }
            }
        }

        // Blood Group Statistics 4x2 grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Blood Group Availability",
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(
                    onClick = { onNavigate(AppRoute.BloodGroups) },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("View all")
                }
            }
            Spacer(Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                stats.chunked(4).forEach { rowStats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowStats.forEach { stat ->
                            BloodGroupStatTile(
                                stat = stat,
                                onClick = {
                                    onSelectBloodGroup(stat.bloodGroup)
                                    onNavigate(AppRoute.FindDonors)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Quick Services / Pages row
        item {
            Text(
                text = "Quick Services",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickServiceTile(
                    icon = Icons.Rounded.Event,
                    label = "Camps",
                    onClick = { onNavigate(AppRoute.Camps) },
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.VolunteerActivism,
                    label = "Emergency",
                    onClick = { onNavigate(AppRoute.EmergencyRequest) },
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.AdminPanelSettings,
                    label = "Admin",
                    onClick = { onNavigate(AppRoute.AdminDashboard) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickServiceTile(
                    icon = Icons.Rounded.Info,
                    label = "About Us",
                    onClick = { onNavigate(AppRoute.AboutUs) },
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.Call,
                    label = "Contact",
                    onClick = { onNavigate(AppRoute.ContactUs) },
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.PersonAdd,
                    label = "My Account",
                    onClick = { onNavigate(AppRoute.AuthProfile) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Nearby Donors section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearby Donors",
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(
                    onClick = { onNavigate(AppRoute.FindDonors) },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("See map & all")
                }
            }
        }

        items(nearbyDonors.take(4), key = { it.donor.id }) { donorItem ->
            DonorCard(
                item = donorItem,
                onCallClick = { onCallDonor(donorItem) }
            )
        }
    }
}

@Composable
private fun BloodGroupStatTile(
    stat: BloodGroupStat,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_bg_tile_${stat.bloodGroup}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stat.bloodGroup,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonPrimary
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${stat.totalCount}",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "${stat.availableCount} ready",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (stat.availableCount > 0) AvailableGreen else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickServiceTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CrimsonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
