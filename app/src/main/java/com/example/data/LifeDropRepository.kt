package com.example.data

import kotlinx.coroutines.flow.Flow

class LifeDropRepository(private val database: LifeDropDatabase) {
    private val donorDao = database.donorDao()
    private val campDao = database.bloodCampDao()
    private val registrationDao = database.campRegistrationDao()
    private val emergencyDao = database.emergencyRequestDao()
    private val contactDao = database.contactMessageDao()

    val donors: Flow<List<DonorEntity>> = donorDao.observeAllDonors()
    val camps: Flow<List<BloodCampEntity>> = campDao.observeAllCamps()
    val campRegistrations: Flow<List<CampRegistrationEntity>> = registrationDao.observeAllRegistrations()
    val emergencyRequests: Flow<List<EmergencyRequestEntity>> = emergencyDao.observeAllRequests()
    val contactMessages: Flow<List<ContactMessageEntity>> = contactDao.observeAllMessages()

    suspend fun ensureSeeded() {
        if (donorDao.countDonors() == 0) {
            donorDao.insertAll(SeedData.sampleDonors)
        }
        if (campDao.countCamps() == 0) {
            campDao.insertAll(SeedData.sampleCamps)
        }
        if (emergencyDao.countRequests() == 0) {
            emergencyDao.insertAll(SeedData.sampleEmergencies)
        }
    }

    fun observeDonorById(id: Long): Flow<DonorEntity?> = donorDao.observeDonorById(id)

    suspend fun getDonorByMobile(mobile: String): DonorEntity? = donorDao.getDonorByMobile(mobile.trim())

    suspend fun registerDonor(donor: DonorEntity): Result<Long> = try {
        val existing = donorDao.getDonorByMobile(donor.mobileNumber.trim())
        if (existing != null) {
            Result.failure(IllegalArgumentException("A donor with this mobile number is already registered. Please log in instead."))
        } else {
            val id = donorDao.insertDonor(donor.copy(mobileNumber = donor.mobileNumber.trim()))
            Result.success(id)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateDonor(donor: DonorEntity): Result<Unit> = try {
        donorDao.updateDonor(donor.copy(updatedAt = System.currentTimeMillis()))
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteDonorById(id: Long): Result<Unit> = try {
        donorDao.deleteDonorById(id)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun authenticateDonor(mobile: String, pin: String): Result<DonorEntity> {
        val donor = donorDao.getDonorByMobile(mobile.trim())
            ?: return Result.failure(IllegalArgumentException("No donor account found for this mobile number."))
        if (donor.passwordHash.isBlank()) {
            return Result.failure(IllegalArgumentException("This record was added at a donation camp. Please register or ask Admin to set a PIN."))
        }
        return if (donor.passwordHash == hashSecret(pin)) {
            Result.success(donor)
        } else {
            Result.failure(IllegalArgumentException("Incorrect PIN. Please try again."))
        }
    }

    suspend fun createCamp(camp: BloodCampEntity): Result<Long> = try {
        Result.success(campDao.insertCamp(camp))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteCamp(camp: BloodCampEntity): Result<Unit> = try {
        campDao.deleteCamp(camp)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun registerForCamp(registration: CampRegistrationEntity): Result<Long> = try {
        Result.success(registrationDao.insertRegistration(registration))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteCampRegistration(id: Long) = registrationDao.deleteRegistrationById(id)

    suspend fun createEmergencyRequest(request: EmergencyRequestEntity): Result<Long> = try {
        Result.success(emergencyDao.insertRequest(request))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun markEmergencyFulfilled(id: Long, fulfilled: Boolean) {
        emergencyDao.updateStatus(id, if (fulfilled) "FULFILLED" else "OPEN")
    }

    suspend fun deleteEmergencyRequest(id: Long) = emergencyDao.deleteRequestById(id)

    suspend fun submitContactMessage(message: ContactMessageEntity): Result<Long> = try {
        Result.success(contactDao.insertMessage(message))
    } catch (e: Exception) {
        Result.failure(e)
    }
}
