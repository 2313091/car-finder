package uk.ac.chester.carfinder.viewmodels

import android.Manifest
import android.app.Application
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.chester.carfinder.data.ParkingDatabase
import uk.ac.chester.carfinder.data.ParkingRepository
import uk.ac.chester.carfinder.data.ParkingSpot
import uk.ac.chester.carfinder.location.CompassSensor
import uk.ac.chester.carfinder.location.LocationProvider

class ParkingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        ParkingRepository(ParkingDatabase.getInstance(application).parkingDao())
    private val locationProvider = LocationProvider(application)
    private val compassSensor = CompassSensor(application)

    // True until the database has answered for the first time
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // The spot the car is parked in now, or null when no car is parked
    val currentSpot: StateFlow<ParkingSpot?> = repository.currentSpot
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // The spots the car has left, newest first, for the history screen
    val pastSpots: StateFlow<List<ParkingSpot>> = repository.pastSpots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // True while the app is waiting for a position to save
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    // Whether the phone's Location setting is on. It follows the setting as the user changes it.
    val locationOn: StateFlow<Boolean> = locationProvider.locationOnChanges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), locationProvider.isLocationOn())

    // A message for the user about something that went wrong, or null when there is none
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // Where the phone is now, or null while it is not being followed
    private val _userLocation = MutableStateFlow<Location?>(null)
    val userLocation: StateFlow<Location?> = _userLocation.asStateFlow()

    // The coroutine that follows the phone's position, kept so that it can be stopped
    private var trackingJob: Job? = null

    // False on a phone with no compass, where the arrow cannot follow the way the phone is turned
    val hasCompass: Boolean = compassSensor.isAvailable

    // Which way the phone is facing in degrees from north, or null before the first reading.
    // The sensor runs only while a screen is collecting this.
    val heading: StateFlow<Double?> = compassSensor.headings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Reads the current location and saves it as the parking spot,
    // together with the note and the photo if the user added them
    @RequiresPermission(
        anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION]
    )
    fun parkHere(note: String = "", photoPath: String? = null) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val location = locationProvider.currentLocation()
            if (location != null) {
                repository.park(location.latitude, location.longitude, note, photoPath)
            } else {
                _message.value = "Your position could not be found. Please try again."
            }
            _isSaving.value = false
        }
    }

    // Called by the screen once it has shown the message, so that it is not shown twice
    fun messageShown() {
        _message.value = null
    }

    // Called when the user drives away: the current spot stops being the current one
    fun leaveSpot() {
        val spot = currentSpot.value ?: return
        viewModelScope.launch {
            repository.leave(spot)
        }
    }

    // Starts following the phone's position for the find screen
    @RequiresPermission(
        anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION]
    )
    fun startTracking() {
        if (trackingJob != null) return
        trackingJob = viewModelScope.launch {
            locationProvider.locationUpdates().collect { location ->
                _userLocation.value = location
            }
        }
    }

    // Stops following the position, so the GPS is not left running
    fun stopTracking() {
        trackingJob?.cancel()
        trackingJob = null
        _userLocation.value = null
    }
}
