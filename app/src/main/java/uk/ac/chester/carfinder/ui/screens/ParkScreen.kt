package uk.ac.chester.carfinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.carfinder.data.ParkingSpot
import uk.ac.chester.carfinder.ui.components.NoCarParked
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme
import java.text.DateFormat
import java.util.Date

// The main screen. It only draws what it is given and reports taps through onPark,
// so it holds no data of its own.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkScreen(
    spot: ParkingSpot?,
    isLoading: Boolean,
    canPark: Boolean,
    onPark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Car Finder") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator()
                spot == null -> {
                    NoCarParked()
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = onPark, enabled = canPark) {
                        Icon(imageVector = Icons.Filled.LocalParking, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Park here")
                    }
                }
                else -> ParkedSummary(spot)
            }
        }
    }
}

@Composable
private fun ParkedSummary(spot: ParkingSpot) {
    Icon(
        imageVector = Icons.Filled.DirectionsCar,
        contentDescription = null,
        modifier = Modifier.size(72.dp),
        tint = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(text = "Car parked", style = MaterialTheme.typography.titleLarge)
    Text(
        text = "Since ${formatTime(spot.parkedAt)}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// Turns a stored time in milliseconds into text such as "10 Dec 2026, 14:05"
fun formatTime(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))

@Preview(showBackground = true)
@Composable
private fun ParkScreenEmptyPreview() {
    CarFinderTheme {
        ParkScreen(spot = null, isLoading = false, canPark = true, onPark = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ParkScreenParkedPreview() {
    CarFinderTheme {
        ParkScreen(
            spot = ParkingSpot(latitude = 53.1934, longitude = -2.8931, parkedAt = 1796904300000),
            isLoading = false,
            canPark = true,
            onPark = {}
        )
    }
}
