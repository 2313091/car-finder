package uk.ac.chester.carfinder.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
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
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme

// A list of the places the car has been parked and has since left, newest first
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    spots: List<ParkingSpot>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("History") },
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
        if (spots.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nothing here yet. A spot appears once you have left it.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(spots, key = { it.id }) { spot ->
                    HistoryRow(spot)
                    HorizontalDivider()
                }
            }
        }
    }
}

// One past spot: when it was parked, how long for, the note, and the photo if there is one
@Composable
private fun HistoryRow(spot: ParkingSpot) {
    val stayed = spot.leftAt?.let { leftAt -> formatDuration(leftAt - spot.parkedAt) }

    ListItem(
        headlineContent = { Text(formatTime(spot.parkedAt)) },
        supportingContent = {
            val details = listOfNotNull(
                stayed?.let { "Stayed $it" },
                spot.note.takeIf { it.isNotBlank() }
            )
            Text(details.joinToString(separator = "  ·  "))
        },
        leadingContent = {
            val photoPath = spot.photoPath
            if (photoPath != null) {
                SpotPhoto(path = photoPath, modifier = Modifier.size(56.dp))
            } else {
                Icon(
                    imageVector = Icons.Filled.LocalParking,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

// Turns a length of time in milliseconds into text such as "45 min" or "2 h 5 min"
fun formatDuration(millis: Long): String {
    val totalMinutes = millis / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        totalMinutes < 1 -> "under a minute"
        hours == 0L -> "$minutes min"
        else -> "$hours h $minutes min"
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    CarFinderTheme {
        HistoryScreen(
            spots = listOf(
                ParkingSpot(
                    id = 2,
                    latitude = 53.1934,
                    longitude = -2.8931,
                    note = "Level 2, bay 14",
                    parkedAt = 1796904300000,
                    leftAt = 1796911800000
                ),
                ParkingSpot(
                    id = 1,
                    latitude = 53.1921,
                    longitude = -2.8950,
                    parkedAt = 1796817900000,
                    leftAt = 1796820600000
                )
            ),
            onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenEmptyPreview() {
    CarFinderTheme {
        HistoryScreen(spots = emptyList(), onBack = {})
    }
}
