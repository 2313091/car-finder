package uk.ac.chester.carfinder.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

private val locationPermissions = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

// True when the user has allowed precise or approximate location
fun hasLocationPermission(context: Context): Boolean =
    locationPermissions.any { permission ->
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

// Shows nothing itself. It asks for the location permission once, when it first appears,
// and reports the answer through onResult.
@Composable
fun RequestLocationPermission(onResult: (granted: Boolean) -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        onResult(results.values.any { granted -> granted })
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) {
            onResult(true)
        } else {
            launcher.launch(locationPermissions)
        }
    }
}
