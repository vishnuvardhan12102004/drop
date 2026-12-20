package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donors")
data class DonorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val mobileNumber: String,
    val passwordHash: String = "",
    val bloodGroup: String,
    val state: String,
    val district: String,
    val villageOrCity: String,
    val latitude: Double,
    val longitude: Double,
    val lastDonationDate: String = "",
    val availabilityStatus: String = AvailabilityStatus.AVAILABLE.code,
    val consentToStore: Boolean = true,
    val consentToCall: Boolean = true,
    val consentToNotify: Boolean = true,
    val source: String = "SELF",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blood_camps")
data class BloodCampEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val organizer: String,
    val venue: String,
    val villageOrCity: String,
    val district: String,
    val state: String,
    val dateLabel: String,
    val timeWindow: String,
    val contactNumber: String,
    val targetUnits: Int = 100,
    val latitude: Double,
    val longitude: Double,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "camp_registrations")
data class CampRegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val campId: Long,
    val campTitle: String,
    val donorId: Long = 0,
    val participantName: String,
    val mobileNumber: String,
    val bloodGroup: String,
    val preferredSlot: String = "09:00 AM - 11:00 AM",
    val status: String = "CONFIRMED",
    val registeredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_requests")
data class EmergencyRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientName: String,
    val bloodGroup: String,
    val unitsNeeded: Int,
    val hospitalName: String,
    val cityOrDistrict: String,
    val state: String,
    val contactNumber: String,
    val urgency: String = UrgencyLevel.CRITICAL.code,
    val notes: String = "",
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contact_messages")
data class ContactMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderName: String,
    val senderPhoneOrEmail: String,
    val subject: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)
