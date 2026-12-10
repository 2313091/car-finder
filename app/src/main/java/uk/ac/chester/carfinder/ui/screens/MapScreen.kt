package uk.ac.chester.carfinder.ui.screens

import android.location.Location
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import uk.ac.chester.carfinder.data.ParkingSpot
import uk.ac.chester.carfinder.ui.components.SpotMap

// A full-screen map of the parked car and the user, with a button for walking directions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    spot: ParkingSpot,
    userLocation: Location?,
    onDirections: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Map") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onDirections,
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = null
                    )
                },
                text = { Text("Walk there") }
            )
        }
    ) { innerPadding ->
        SpotMap(
            spot = spot,
            userLocation = userLocation,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}
