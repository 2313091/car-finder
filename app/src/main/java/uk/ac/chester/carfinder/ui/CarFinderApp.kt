package uk.ac.chester.carfinder.ui

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import uk.ac.chester.carfinder.location.openWalkingDirections
import uk.ac.chester.carfinder.ui.components.RequestLocationPermission
import uk.ac.chester.carfinder.ui.components.hasLocationPermission
import uk.ac.chester.carfinder.ui.components.openAppSettings
import uk.ac.chester.carfinder.ui.components.openLocationSettings
import uk.ac.chester.carfinder.ui.screens.FindCarScreen
import uk.ac.chester.carfinder.ui.screens.HistoryScreen
import uk.ac.chester.carfinder.ui.screens.MapScreen
import uk.ac.chester.carfinder.ui.screens.ParkScreen
import uk.ac.chester.carfinder.viewmodels.ParkingViewModel

// The names of the screens, used to move between them
private object Routes {
    const val PARK = "park"
    const val FIND = "find"
    const val MAP = "map"
    const val HISTORY = "history"
}

// The top of the app's interface: it holds the navigation between the screens
// and hands each screen the data it needs from the view model.
//
// The Park button is only enabled after the location permission has been granted,
// and the position is only followed when it has been, so neither call is made without it.
@SuppressLint("MissingPermission")
@Composable
fun CarFinderApp(viewModel: ParkingViewModel = viewModel()) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val spot by viewModel.currentSpot.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val locationOn by viewModel.locationOn.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    // False on a device with no camera at all, front or back
    val hasCamera = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    var hasPermission by remember { mutableStateOf(false) }
    // True once the user has answered the permission question, so a refusal can be told
    // apart from simply not having been asked yet
    var permissionAnswered by remember { mutableStateOf(false) }
    val locationDenied = permissionAnswered && !hasPermission

    RequestLocationPermission { granted ->
        hasPermission = granted
        permissionAnswered = true
    }
    // The permission can be changed in Settings while the app is in the background,
    // so it is checked again every time the app comes back to the front
    LifecycleResumeEffect(Unit) {
        hasPermission = hasLocationPermission(context)
        onPauseOrDispose { }
    }

    // Follow the position only while a screen that shows it is visible.
    // Location being switched on is one of the keys, so following starts again when it is.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val needsLocation = currentRoute == Routes.FIND || currentRoute == Routes.MAP
    LifecycleStartEffect(hasPermission, needsLocation, locationOn) {
        if (hasPermission && needsLocation && locationOn) viewModel.startTracking()
        onStopOrDispose { viewModel.stopTracking() }
    }

    NavHost(navController = navController, startDestination = Routes.PARK) {
        composable(Routes.PARK) {
            ParkScreen(
                spot = spot,
                isLoading = isLoading,
                canPark = hasPermission && locationOn && !isSaving,
                hasCamera = hasCamera,
                locationDenied = locationDenied,
                locationOff = !locationOn,
                message = message,
                onPark = { note, photoPath -> viewModel.parkHere(note, photoPath) },
                onFindCar = { navController.navigate(Routes.FIND) { launchSingleTop = true } },
                onLeave = { viewModel.leaveSpot() },
                onShowHistory = { navController.navigate(Routes.HISTORY) { launchSingleTop = true } },
                onOpenSettings = { openAppSettings(context) },
                onOpenLocationSettings = { openLocationSettings(context) },
                onMessageShown = { viewModel.messageShown() }
            )
        }
        composable(Routes.FIND) {
            val parkedSpot = spot
            if (parkedSpot != null) {
                // Collected here so that the compass runs only while this screen is on show
                val heading by viewModel.heading.collectAsStateWithLifecycle()
                FindCarScreen(
                    spot = parkedSpot,
                    userLocation = userLocation,
                    heading = heading,
                    hasCompass = viewModel.hasCompass,
                    locationDenied = locationDenied,
                    locationOff = !locationOn,
                    onShowMap = { navController.navigate(Routes.MAP) { launchSingleTop = true } },
                    onOpenSettings = { openAppSettings(context) },
                    onOpenLocationSettings = { openLocationSettings(context) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.MAP) {
            val parkedSpot = spot
            if (parkedSpot != null) {
                MapScreen(
                    spot = parkedSpot,
                    userLocation = userLocation,
                    onDirections = {
                        val opened = openWalkingDirections(
                            context, parkedSpot.latitude, parkedSpot.longitude
                        )
                        if (!opened) {
                            Toast.makeText(context, "No maps app was found", Toast.LENGTH_LONG).show()
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.HISTORY) {
            // Collected here so that the list is read only while this screen is on show
            val pastSpots by viewModel.pastSpots.collectAsStateWithLifecycle()
            HistoryScreen(spots = pastSpots, onBack = { navController.popBackStack() })
        }
    }
}
