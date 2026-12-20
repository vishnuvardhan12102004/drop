package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.AvailabilityStatus
import com.example.data.DonorWithDistance
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.TempAmber
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun DonorMapRadar(
    donors: List<DonorWithDistance>,
    radiusKm: Int,
    locationLabel: String,
    modifier: Modifier = Modifier
) {
    val maxKm = if (radiusKm > 0) radiusKm.toDouble() else 50.0
    val ringColor = MaterialTheme.colorScheme.outline
    val fillBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nearby Donor Radar",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$locationLabel • Within ${if (radiusKm == 0) "All India" else "$radiusKm km"}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                Text(
                    text = "${donors.size} plotted",
                    style = MaterialTheme.typography.labelMedium.copy(color = CrimsonPrimary)
                )
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(fillBg)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadiusPx = min(size.width, size.height) * 0.43f

                    // Crosshair guides
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    drawLine(
                        color = ringColor,
                        start = Offset(center.x - maxRadiusPx, center.y),
                        end = Offset(center.x + maxRadiusPx, center.y),
                        strokeWidth = 1.5f,
                        pathEffect = dash
                    )
                    drawLine(
                        color = ringColor,
                        start = Offset(center.x, center.y - maxRadiusPx),
                        end = Offset(center.x, center.y + maxRadiusPx),
                        strokeWidth = 1.5f,
                        pathEffect = dash
                    )

                    // Concentric distance rings
                    listOf(0.25f, 0.5f, 0.75f, 1f).forEachIndexed { idx, factor ->
                        drawCircle(
                            color = if (idx == 3) CrimsonPrimary.copy(alpha = 0.35f) else ringColor,
                            radius = maxRadiusPx * factor,
                            center = center,
                            style = Stroke(width = if (idx == 3) 2.5f else 1.5f)
                        )
                    }

                    // Donor pins relative to user location
                    donors.forEach { item ->
                        val ratio = (item.distanceKm / maxKm).coerceIn(0.08, 0.96).toFloat()
                        val angleRad = Math.toRadians(item.bearingDegrees - 90.0)
                        val px = center.x + (maxRadiusPx * ratio * cos(angleRad)).toFloat()
                        val py = center.y + (maxRadiusPx * ratio * sin(angleRad)).toFloat()
                        val pinColor = when (item.availability) {
                            AvailabilityStatus.AVAILABLE -> AvailableGreen
                            AvailabilityStatus.TEMPORARILY_UNAVAILABLE -> TempAmber
                            AvailabilityStatus.NOT_AVAILABLE -> Color.Gray
                        }
                        drawCircle(
                            color = pinColor.copy(alpha = 0.22f),
                            radius = 16f,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 9f,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = pinColor,
                            radius = 6.5f,
                            center = Offset(px, py)
                        )
                    }

                    // Requester center pin
                    drawCircle(
                        color = CrimsonPrimary.copy(alpha = 0.18f),
                        radius = 22f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 11f,
                        center = center
                    )
                    drawCircle(
                        color = CrimsonPrimary,
                        radius = 7.5f,
                        center = center
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = CrimsonPrimary, label = "You")
                LegendDot(color = AvailableGreen, label = "Available")
                LegendDot(color = TempAmber, label = "Temp. Away")
                LegendDot(color = Color.Gray, label = "Unavailable")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
