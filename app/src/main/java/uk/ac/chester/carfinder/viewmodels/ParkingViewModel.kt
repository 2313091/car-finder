package uk.ac.chester.carfinder.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import uk.ac.chester.carfinder.data.ParkingDatabase
import uk.ac.chester.carfinder.data.ParkingSpot

class ParkingViewModel(application: Application) : AndroidViewModel(application) {

    private val parkingDao = ParkingDatabase.getInstance(application).parkingDao()

    // True until the database has answered for the first time
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // The spot the car is parked in now, or null when no car is parked
    val currentSpot: StateFlow<ParkingSpot?> = parkingDao.currentSpot()
        .onEach { _isLoading.value = false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
