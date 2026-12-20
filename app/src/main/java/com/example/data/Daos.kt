package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DonorDao {
    @Query("SELECT * FROM donors ORDER BY updatedAt DESC")
    fun observeAllDonors(): Flow<List<DonorEntity>>

    @Query("SELECT * FROM donors WHERE id = :id LIMIT 1")
    fun observeDonorById(id: Long): Flow<DonorEntity?>

    @Query("SELECT * FROM donors WHERE id = :id LIMIT 1")
    suspend fun getDonorById(id: Long): DonorEntity?

    @Query("SELECT * FROM donors WHERE mobileNumber = :mobile LIMIT 1")
    suspend fun getDonorByMobile(mobile: String): DonorEntity?

    @Query("SELECT COUNT(*) FROM donors")
    suspend fun countDonors(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDonor(donor: DonorEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(donors: List<DonorEntity>)

    @Update
    suspend fun updateDonor(donor: DonorEntity)

    @Delete
    suspend fun deleteDonor(donor: DonorEntity)

    @Query("DELETE FROM donors WHERE id = :id")
    suspend fun deleteDonorById(id: Long)
}

@Dao
interface BloodCampDao {
    @Query("SELECT * FROM blood_camps ORDER BY createdAt DESC")
    fun observeAllCamps(): Flow<List<BloodCampEntity>>

    @Query("SELECT COUNT(*) FROM blood_camps")
    suspend fun countCamps(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCamp(camp: BloodCampEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(camps: List<BloodCampEntity>)

    @Delete
    suspend fun deleteCamp(camp: BloodCampEntity)
}

@Dao
interface CampRegistrationDao {
    @Query("SELECT * FROM camp_registrations ORDER BY registeredAt DESC")
    fun observeAllRegistrations(): Flow<List<CampRegistrationEntity>>

    @Query("SELECT * FROM camp_registrations WHERE donorId = :donorId ORDER BY registeredAt DESC")
    fun observeRegistrationsForDonor(donorId: Long): Flow<List<CampRegistrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: CampRegistrationEntity): Long

    @Query("DELETE FROM camp_registrations WHERE id = :id")
    suspend fun deleteRegistrationById(id: Long)
}

@Dao
interface EmergencyRequestDao {
    @Query("SELECT * FROM emergency_requests ORDER BY CASE WHEN status = 'OPEN' THEN 0 ELSE 1 END, createdAt DESC")
    fun observeAllRequests(): Flow<List<EmergencyRequestEntity>>

    @Query("SELECT COUNT(*) FROM emergency_requests")
    suspend fun countRequests(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: EmergencyRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<EmergencyRequestEntity>)

    @Query("UPDATE emergency_requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM emergency_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Long)
}

@Dao
interface ContactMessageDao {
    @Query("SELECT * FROM contact_messages ORDER BY createdAt DESC")
    fun observeAllMessages(): Flow<List<ContactMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ContactMessageEntity): Long
}
