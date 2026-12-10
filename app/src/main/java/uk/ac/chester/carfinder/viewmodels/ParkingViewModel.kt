package uk.ac.chester.carfinder.viewmodels

import android.Manifest
import android.app.Application
import androidx.annotation.RequiresPermission
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.chester.carfinder.data.ParkingDatabase
import uk.ac.chester.carfinder.data.ParkingSpot
import uk.ac.chester.carfinder.location.LocationProvider

class ParkingViewModel(application: Application) : AndroidViewModel(application) {

    private val parkingDao = ParkingDatabase.getInstance(application).parkingDao()
    private val locationProvider = LocationProvider(application)

    // True until the database has answered for the first time
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // The spot the car is parked in now, or null when no car is parked
    val currentSpot: StateFlow<ParkingSpot?> = parkingDao.currentSpot()
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // True while the app is waiting for a position to save
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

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
                parkingDao.insert(
                    ParkingSpot(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        note = note,
                        photoPath = photoPath,
                        parkedAt = System.currentTimeMillis()
                    )
                )
            }
            _isSaving.value = false
        }
    }
}
