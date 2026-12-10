package uk.ac.chester.carfinder.ui.screens

import android.location.Location
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.carfinder.data.ParkingSpot
import uk.ac.chester.carfinder.location.arrowRotation
import uk.ac.chester.carfinder.location.bearingDegrees
import uk.ac.chester.carfinder.location.compassPoint
import uk.ac.chester.carfinder.location.distanceMetres
import uk.ac.chester.carfinder.ui.components.DirectionArrow
import uk.ac.chester.carfinder.ui.components.LocationOffNotice
import uk.ac.chester.carfinder.ui.components.LocationPermissionNotice
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme
import java.util.Locale
import kotlin.math.roundToInt

// Closer than this, the phone's position is not exact enough for the arrow to be trusted
private const val NEARBY_METRES = 10.0

// Shows how far away the car is and an arrow pointing towards it.
// Everything it shows is passed in: the saved spot, where the phone is and which way it faces.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindCarScreen(
    spot: ParkingSpot,
    userLocation: Location?,
    heading: Double?,
    hasCompass: Boolean,
    locationDenied: Boolean,
    locationOff: Boolean,
    onShowMap: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Find my car") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (locationDenied) {
                LocationPermissionNotice(onOpenSettings = onOpenSettings)
            } else if (locationOff) {
                LocationOffNotice(onOpenLocationSettings = onOpenLocationSettings)
            } else if (userLocation == null) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Finding your position…", style = MaterialTheme.typography.bodyLarge)
            } else {
                val distance = distanceMetres(
                    userLocation.latitude, userLocation.longitude,
                    spot.latitude, spot.longitude
                )
                val bearing = bearingDegrees(
                    userLocation.latitude, userLocation.longitude,
                    spot.latitude, spot.longitude
                )
                // Until the compass gives a reading, the phone is assumed to face north
                val rotation = arrowRotation(bearing, heading ?: 0.0)

                DirectionArrow(rotationDegrees = rotation.toFloat())
                if (!hasCompass) {
                    // Without a compass the arrow cannot turn with the phone, so say what it shows
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "This phone has no compass, so the arrow works like a map with " +
                            "north at the top. Your car is to the ${compassPoint(bearing)}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = formatDistance(distance), style = MaterialTheme.typography.displayMedium)
                if (distance < NEARBY_METRES) {
                    Text(
                        text = "Your car should be close by",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Position accurate to about ${userLocation.accuracy.roundToInt()} m",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Parked ${formatTime(spot.parkedAt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (spot.note.isNotBlank()) {
                Text(text = spot.note, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(onClick = onShowMap) {
                Icon(imageVector = Icons.Filled.Map, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Show on map")
            }
        }
    }
}

// Turns a distance into text: whole metres up to a kilometre, then kilometres with one decimal
fun formatDistance(metres: Double): String =
    if (metres < 1000) {
        "${metres.roundToInt()} m"
    } else {
        String.format(Locale.getDefault(), "%.1f km", metres / 1000)
    }

private val previewSpot = ParkingSpot(
    latitude = 53.1934,
    longitude = -2.8931,
    note = "Level 2, bay 14",
    parkedAt = 1796904300000
)

@Preview(showBackground = true)
@Composable
private fun FindCarScreenPreview() {
    val here = Location("preview").apply {
        latitude = 53.1921
        longitude = -2.8950
        accuracy = 8f
    }
    CarFinderTheme {
        FindCarScreen(
            spot = previewSpot,
            userLocation = here,
            heading = 20.0,
            hasCompass = true,
            locationDenied = false,
            locationOff = false,
            onShowMap = {},
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FindCarScreenWaitingPreview() {
    CarFinderTheme {
        FindCarScreen(
            spot = previewSpot,
            userLocation = null,
            heading = null,
            hasCompass = true,
            locationDenied = false,
            locationOff = false,
            onShowMap = {},
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onBack = {}
        )
    }
}
