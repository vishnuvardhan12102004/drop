package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ALL_BLOOD_GROUPS
import com.example.data.AvailabilityStatus
import com.example.data.BloodCampEntity
import com.example.data.BloodGroupStat
import com.example.data.CampRegistrationEntity
import com.example.data.CityPreset
import com.example.data.ContactMessageEntity
import com.example.data.DonorEntity
import com.example.data.DonorWithDistance
import com.example.data.EmergencyRequestEntity
import com.example.data.LifeDropDatabase
import com.example.data.LifeDropRepository
import com.example.data.LocationUtils
import com.example.data.SessionState
import com.example.data.SessionStore
import com.example.data.UserLocationState
import com.example.data.hashSecret
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FinderFilterState(
    val selectedBloodGroup: String? = null,
    val radiusKm: Int = 20, // 5, 10, 20, 50, or 0 for Any
    val searchQuery: String = "",
    val availableOnly: Boolean = false
)

class LifeDropViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LifeDropRepository(LifeDropDatabase.getInstance(application))
    private val sessionStore = SessionStore(application)

    private val _userLocation = MutableStateFlow(UserLocationState())
    val userLocation: StateFlow<UserLocationState> = _userLocation.asStateFlow()

    private val _filter = MutableStateFlow(FinderFilterState())
    val filter: StateFlow<FinderFilterState> = _filter.asStateFlow()

    private val _isLocating = MutableStateFlow(false)
    val isLocating: StateFlow<Boolean> = _isLocating.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    val session: StateFlow<SessionState> = sessionStore.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionState())

    val allDonors: StateFlow<List<DonorEntity>> = repository.donors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val camps: StateFlow<List<BloodCampEntity>> = repository.camps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val campRegistrations: StateFlow<List<CampRegistrationEntity>> = repository.campRegistrations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emergencyRequests: StateFlow<List<EmergencyRequestEntity>> = repository.emergencyRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactMessages: StateFlow<List<ContactMessageEntity>> = repository.contactMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val donorsWithDistance: StateFlow<List<DonorWithDistance>> = combine(
        allDonors,
        userLocation
    ) { donors, loc ->
        donors.map { donor ->
            DonorWithDistance(
                donor = donor,
                distanceKm = LocationUtils.distanceKm(loc.latitude, loc.longitude, donor.latitude, donor.longitude),
                bearingDegrees = LocationUtils.bearingDegrees(loc.latitude, loc.longitude, donor.latitude, donor.longitude)
            )
        }.sortedWith(
            compareBy<DonorWithDistance> {
                when (it.availability) {
                    AvailabilityStatus.AVAILABLE -> 0
                    AvailabilityStatus.TEMPORARILY_UNAVAILABLE -> 1
                    AvailabilityStatus.NOT_AVAILABLE -> 2
                }
            }.thenBy { it.distanceKm }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredDonors: StateFlow<List<DonorWithDistance>> = combine(
        donorsWithDistance,
        filter
    ) { list, f ->
        list.filter { item ->
            val groupMatch = f.selectedBloodGroup == null || item.donor.bloodGroup == f.selectedBloodGroup
            val radiusMatch = f.radiusKm == 0 || item.distanceKm <= f.radiusKm
            val availabilityMatch = !f.availableOnly || item.availability == AvailabilityStatus.AVAILABLE
            val query = f.searchQuery.trim().lowercase()
            val queryMatch = query.isEmpty() ||
                item.donor.fullName.lowercase().contains(query) ||
                item.donor.villageOrCity.lowercase().contains(query) ||
                item.donor.district.lowercase().contains(query) ||
                item.donor.state.lowercase().contains(query) ||
                item.donor.bloodGroup.lowercase().contains(query)
            groupMatch && radiusMatch && availabilityMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bloodGroupStats: StateFlow<List<BloodGroupStat>> = allDonors.combine(userLocation) { donors, _ ->
        ALL_BLOOD_GROUPS.map { bg ->
            val matching = donors.filter { it.bloodGroup == bg }
            BloodGroupStat(
                bloodGroup = bg,
                totalCount = matching.size,
                availableCount = matching.count { it.availabilityStatus == AvailabilityStatus.AVAILABLE.code }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ALL_BLOOD_GROUPS.map { BloodGroupStat(it, 0, 0) })

    val loggedInDonor: StateFlow<DonorEntity?> = combine(allDonors, session) { donors, s ->
        if (s.loggedInDonorId == 0L) null else donors.firstOrNull { it.id == s.loggedInDonorId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun setBloodGroupFilter(group: String?) {
        _filter.value = _filter.value.copy(selectedBloodGroup = group)
    }

    fun setRadiusFilter(radiusKm: Int) {
        _filter.value = _filter.value.copy(radiusKm = radiusKm)
    }

    fun setSearchQuery(query: String) {
        _filter.value = _filter.value.copy(searchQuery = query)
    }

    fun setAvailableOnly(enabled: Boolean) {
        _filter.value = _filter.value.copy(availableOnly = enabled)
    }

    fun selectCityPreset(preset: CityPreset) {
        _userLocation.value = UserLocationState(
            latitude = preset.latitude,
            longitude = preset.longitude,
            label = "${preset.name}, ${preset.state}",
            isGpsLive = false
        )
        showFeedback("Location updated to ${preset.name}")
    }

    fun refreshGpsLocation(onResult: ((UserLocationState?) -> Unit)? = null) {
        viewModelScope.launch {
            _isLocating.value = true
            val loc = LocationUtils.fetchCurrentLocation(getApplication())
            _isLocating.value = false
            if (loc != null) {
                _userLocation.value = loc
                showFeedback("GPS location detected: ${loc.label}")
            } else {
                showFeedback("Unable to read GPS signal. You can select your city manually.")
            }
            onResult?.invoke(loc)
        }
    }

    fun registerDonor(
        donor: DonorEntity,
        autoSignIn: Boolean = true,
        onComplete: (Result<Long>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.registerDonor(donor)
            result.onSuccess { newId ->
                if (autoSignIn) {
                    sessionStore.setLoggedInDonor(newId)
                }
                showFeedback("Donor registered successfully!")
            }.onFailure { err ->
                showFeedback(err.message ?: "Registration failed")
            }
            onComplete(result)
        }
    }

    fun updateDonor(donor: DonorEntity, onComplete: ((Result<Unit>) -> Unit)? = null) {
        viewModelScope.launch {
            val result = repository.updateDonor(donor)
            result.onSuccess {
                showFeedback("Donor details updated")
            }.onFailure {
                showFeedback(it.message ?: "Update failed")
            }
            onComplete?.invoke(result)
        }
    }

    fun updateOwnAvailability(donor: DonorEntity, status: AvailabilityStatus) {
        viewModelScope.launch {
            repository.updateDonor(donor.copy(availabilityStatus = status.code))
            showFeedback("Availability updated to ${status.label}")
        }
    }

    fun deleteDonor(donorId: Long, isSelfDelete: Boolean = false, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.deleteDonorById(donorId)
            if (isSelfDelete) {
                sessionStore.logoutDonor()
                showFeedback("Your donor profile has been permanently removed.")
            } else {
                showFeedback("Donor record deleted.")
            }
            onComplete?.invoke()
        }
    }

    fun loginDonor(mobile: String, pin: String, onComplete: (Result<DonorEntity>) -> Unit) {
        viewModelScope.launch {
            val result = repository.authenticateDonor(mobile, pin)
            result.onSuccess { donor ->
                sessionStore.setLoggedInDonor(donor.id)
                showFeedback("Welcome back, ${donor.fullName}!")
            }
            onComplete(result)
        }
    }

    fun logoutDonor() {
        viewModelScope.launch {
            sessionStore.logoutDonor()
            showFeedback("Signed out of donor account")
        }
    }

    fun loginAdmin(pin: String): Boolean {
        val currentHash = session.value.adminPinHash
        return if (hashSecret(pin) == currentHash) {
            viewModelScope.launch {
                sessionStore.setAdminAuthenticated(true)
                showFeedback("Admin Dashboard unlocked")
            }
            true
        } else {
            false
        }
    }

    fun logoutAdmin() {
        viewModelScope.launch {
            sessionStore.setAdminAuthenticated(false)
            showFeedback("Signed out of Admin mode")
        }
    }

    fun updateEmergencyAlerts(enabled: Boolean) {
        viewModelScope.launch { sessionStore.setEmergencyAlerts(enabled) }
    }

    fun createCamp(camp: BloodCampEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.createCamp(camp)
            showFeedback("Blood donation camp created!")
            onComplete?.invoke()
        }
    }

    fun deleteCamp(camp: BloodCampEntity) {
        viewModelScope.launch {
            repository.deleteCamp(camp)
            showFeedback("Camp removed")
        }
    }

    fun registerForCamp(registration: CampRegistrationEntity, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.registerForCamp(registration)
            showFeedback("Registered for ${registration.campTitle}")
            onComplete?.invoke()
        }
    }

    fun deleteCampRegistration(id: Long) {
        viewModelScope.launch {
            repository.deleteCampRegistration(id)
            showFeedback("Registration removed")
        }
    }

    fun createEmergencyRequest(request: EmergencyRequestEntity, onComplete: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val result = repository.createEmergencyRequest(request)
            result.onSuccess { id ->
                _filter.value = _filter.value.copy(selectedBloodGroup = request.bloodGroup, radiusKm = 50)
                showFeedback("Emergency request posted for ${request.bloodGroup}")
                onComplete?.invoke(id)
            }
        }
    }

    fun toggleEmergencyFulfilled(id: Long, fulfilled: Boolean) {
        viewModelScope.launch {
            repository.markEmergencyFulfilled(id, fulfilled)
            showFeedback(if (fulfilled) "Marked as fulfilled" else "Reopened emergency request")
        }
    }

    fun deleteEmergencyRequest(id: Long) {
        viewModelScope.launch {
            repository.deleteEmergencyRequest(id)
            showFeedback("Emergency request removed")
        }
    }

    fun submitContactMessage(message: ContactMessageEntity, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.submitContactMessage(message)
            showFeedback("Thank you! Your message has been saved locally.")
            onComplete()
        }
    }
}
