package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.BLOOD_COMPATIBILITY_MAP
import com.example.data.BloodGroupStat
import com.example.data.DonorWithDistance
import com.example.ui.components.DonorCard
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.SpaceGrotesk

@Composable
fun BloodGroupsScreen(
    stats: List<BloodGroupStat>,
    allDonorsWithDistance: List<DonorWithDistance>,
    onCallDonor: (DonorWithDistance) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGroup by remember { mutableStateOf("O+") }
    val matching = remember(selectedGroup, allDonorsWithDistance) {
        allDonorsWithDistance.filter { it.donor.bloodGroup == selectedGroup }
    }
    val compatibility = BLOOD_COMPATIBILITY_MAP[selectedGroup]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Blood Group Dashboard",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Select any blood group to inspect compatibility and nearby registered donors.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // 8 blood group cards in 2 columns
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                stats.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { stat ->
                            val isSelected = stat.bloodGroup == selectedGroup
                            val ratio = if (stat.totalCount > 0) {
                                stat.availableCount.toFloat() / stat.totalCount.toFloat()
                            } else 0f
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedGroup = stat.bloodGroup }
                                    .testTag("blood_group_card_${stat.bloodGroup}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) CrimsonSoft else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) CrimsonPrimary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSelected) CrimsonPrimary else CrimsonSoft)
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = stat.bloodGroup,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = SpaceGrotesk,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) Color.White else CrimsonPrimary
                                                )
                                            )
                                        }
                                        Text(
                                            text = "${stat.totalCount}",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = SpaceGrotesk,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                        color = AvailableGreen,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${stat.availableCount} available now",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (stat.availableCount > 0) AvailableGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compatibility card for selected group
        if (compatibility != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, CrimsonBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$selectedGroup Compatibility",
                                style = MaterialTheme.typography.titleLarge.copy(color = CrimsonPrimary)
                            )
                            Surface(
                                color = CrimsonSoft,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = compatibility.note,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(color = CrimsonPrimary)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Can Donate To",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                Text(
                                    text = compatibility.donateTo,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Can Receive From",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                Text(
                                    text = compatibility.receiveFrom,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Matching $selectedGroup Donors (${matching.size})",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        if (matching.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No $selectedGroup donors registered yet",
                    subtitle = "Invite voluntary donors from your community to register with LifeDrop."
                )
            }
        } else {
            items(matching, key = { it.donor.id }) { donorItem ->
                DonorCard(
                    item = donorItem,
                    onCallClick = { onCallDonor(donorItem) }
                )
            }
        }
    }
}
