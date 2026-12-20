package com.example.data

import java.security.MessageDigest

val ALL_BLOOD_GROUPS = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

val RADIUS_OPTIONS_KM = listOf(5, 10, 20, 50, 0) // 0 means Any distance

val INDIAN_STATES = listOf(
    "Andhra Pradesh",
    "Telangana",
    "Karnataka",
    "Tamil Nadu",
    "Maharashtra",
    "Kerala",
    "Gujarat",
    "Rajasthan",
    "Uttar Pradesh",
    "West Bengal",
    "Delhi",
    "Punjab",
    "Madhya Pradesh",
    "Bihar",
    "Odisha",
    "Assam"
)

data class CityPreset(
    val name: String,
    val district: String,
    val state: String,
    val latitude: Double,
    val longitude: Double
)

val INDIA_CITY_PRESETS = listOf(
    CityPreset("Hyderabad", "Hyderabad", "Telangana", 17.3850, 78.4867),
    CityPreset("Vijayawada", "NTR", "Andhra Pradesh", 16.5062, 80.6480),
    CityPreset("Guntur", "Guntur", "Andhra Pradesh", 16.3067, 80.4365),
    CityPreset("Bengaluru", "Bengaluru Urban", "Karnataka", 12.9716, 77.5946),
    CityPreset("Chennai", "Chennai", "Tamil Nadu", 13.0827, 80.2707),
    CityPreset("Mumbai", "Mumbai", "Maharashtra", 19.0760, 72.8777),
    CityPreset("Pune", "Pune", "Maharashtra", 18.5204, 73.8567),
    CityPreset("New Delhi", "New Delhi", "Delhi", 28.6139, 77.2090)
)

enum class AvailabilityStatus(val code: String, val label: String, val shortLabel: String) {
    AVAILABLE("AVAILABLE", "Available to Donate", "Available"),
    TEMPORARILY_UNAVAILABLE("TEMPORARILY_UNAVAILABLE", "Temporarily Unavailable", "Temp. Away"),
    NOT_AVAILABLE("NOT_AVAILABLE", "Not Available", "Unavailable");

    companion object {
        fun fromCode(code: String): AvailabilityStatus =
            entries.firstOrNull { it.code == code } ?: AVAILABLE
    }
}

enum class UrgencyLevel(val code: String, val label: String) {
    CRITICAL("CRITICAL", "Critical (Immediate)"),
    URGENT("URGENT", "Urgent (Within 24h)"),
    STANDARD("STANDARD", "Planned / Scheduled");

    companion object {
        fun fromCode(code: String): UrgencyLevel =
            entries.firstOrNull { it.code == code } ?: URGENT
    }
}

data class BloodGroupCompatibility(
    val group: String,
    val donateTo: String,
    val receiveFrom: String,
    val note: String
)

val BLOOD_COMPATIBILITY_MAP = mapOf(
    "O-" to BloodGroupCompatibility("O-", "All blood groups", "O- only", "Universal Red Cell Donor"),
    "O+" to BloodGroupCompatibility("O+", "O+, A+, B+, AB+", "O+, O-", "Most common in India"),
    "A-" to BloodGroupCompatibility("A-", "A-, A+, AB-, AB+", "A-, O-", "Rare & valuable group"),
    "A+" to BloodGroupCompatibility("A+", "A+, AB+", "A+, A-, O+, O-", "High hospital demand"),
    "B-" to BloodGroupCompatibility("B-", "B-, B+, AB-, AB+", "B-, O-", "Rare group across India"),
    "B+" to BloodGroupCompatibility("B+", "B+, AB+", "B+, B-, O+, O-", "Very common in India"),
    "AB-" to BloodGroupCompatibility("AB-", "AB-, AB+", "AB-, A-, B-, O-", "Rarest blood group"),
    "AB+" to BloodGroupCompatibility("AB+", "AB+ only", "All blood groups", "Universal Recipient")
)

data class DonorWithDistance(
    val donor: DonorEntity,
    val distanceKm: Double,
    val bearingDegrees: Double
) {
    val availability: AvailabilityStatus
        get() = AvailabilityStatus.fromCode(donor.availabilityStatus)
}

data class BloodGroupStat(
    val bloodGroup: String,
    val totalCount: Int,
    val availableCount: Int
)

data class UserLocationState(
    val latitude: Double = 17.3850,
    val longitude: Double = 78.4867,
    val label: String = "Hyderabad, Telangana",
    val isGpsLive: Boolean = false
)

fun maskPhoneNumber(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    if (digits.length < 4) return "•••• ••••"
    val last2 = digits.takeLast(2)
    return "+91 ••••• •••$last2"
}

fun hashSecret(raw: String): String {
    if (raw.isBlank()) return ""
    val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

fun formatDistance(km: Double): String = when {
    km < 1.0 -> "${(km * 1000).toInt()} m away"
    km < 10.0 -> String.format("%.1f km away", km)
    else -> String.format("%.0f km away", km)
}

fun calculateDaysSinceDonation(dateStr: String): Long? {
    if (dateStr.isBlank()) return null
    return try {
        val parts = dateStr.trim().split("-")
        if (parts.size != 3) return null
        val cal = java.util.Calendar.getInstance()
        cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 0, 0, 0)
        val diffMs = System.currentTimeMillis() - cal.timeInMillis
        if (diffMs < 0) 0L else diffMs / (1000L * 60 * 60 * 24)
    } catch (_: Exception) {
        null
    }
}
