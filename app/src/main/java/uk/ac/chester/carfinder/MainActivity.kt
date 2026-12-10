package uk.ac.chester.carfinder

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.chester.carfinder.ui.components.RequestLocationPermission
import uk.ac.chester.carfinder.ui.screens.FindCarScreen
import uk.ac.chester.carfinder.ui.screens.ParkScreen
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme
import uk.ac.chester.carfinder.viewmodels.ParkingViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ParkingViewModel by viewModels()

    // The Park button is only enabled after the location permission has been granted,
    // and the position is only followed when it has been, so neither call is made without it.
    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarFinderTheme {
                val spot by viewModel.currentSpot.collectAsStateWithLifecycle()
                val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
                val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
                var hasPermission by remember { mutableStateOf(false) }
                // Which of the two screens is on show
                var showFindCar by rememberSaveable { mutableStateOf(false) }

                RequestLocationPermission { granted -> hasPermission = granted }

                val parkedSpot = spot
                if (showFindCar && parkedSpot != null) {
                    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
                    val heading by viewModel.heading.collectAsStateWithLifecycle()

                    // Follow the position only while this screen is visible
                    LifecycleStartEffect(hasPermission) {
                        if (hasPermission) viewModel.startTracking()
                        onStopOrDispose { viewModel.stopTracking() }
                    }
                    BackHandler { showFindCar = false }

                    FindCarScreen(
                        spot = parkedSpot,
                        userLocation = userLocation,
                        heading = heading,
                        onBack = { showFindCar = false }
                    )
                } else {
                    ParkScreen(
                        spot = spot,
                        isLoading = isLoading,
                        canPark = hasPermission && !isSaving,
                        onPark = { note, photoPath -> viewModel.parkHere(note, photoPath) },
                        onFindCar = { showFindCar = true }
                    )
                }
            }
        }
    }
}
