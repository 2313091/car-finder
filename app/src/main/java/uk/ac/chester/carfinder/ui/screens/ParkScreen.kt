package uk.ac.chester.carfinder.ui.screens

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import uk.ac.chester.carfinder.data.ParkingSpot
import uk.ac.chester.carfinder.data.PhotoStore
import uk.ac.chester.carfinder.ui.components.LocationOffNotice
import uk.ac.chester.carfinder.ui.components.LocationPermissionNotice
import uk.ac.chester.carfinder.ui.components.NoCarParked
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme
import java.io.File
import java.text.DateFormat
import java.util.Date

// The main screen. The saved spot comes in from outside and a tap on Park is reported
// through onPark. The note being typed and the photo just taken are kept here,
// because they only matter until the spot is saved.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkScreen(
    spot: ParkingSpot?,
    isLoading: Boolean,
    canPark: Boolean,
    hasCamera: Boolean,
    locationDenied: Boolean,
    locationOff: Boolean,
    message: String?,
    onPark: (note: String, photoPath: String?) -> Unit,
    onFindCar: () -> Unit,
    onLeave: () -> Unit,
    onShowHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photoStore = remember { PhotoStore(context) }

    var note by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    // The file the camera is writing to, remembered until the camera app comes back
    var pendingPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { saved ->
        if (saved) {
            // A new photo replaces any earlier one
            photoStore.delete(photoPath)
            photoPath = pendingPhotoPath
        } else {
            // The camera was cancelled, so the empty file is not needed
            photoStore.delete(pendingPhotoPath)
        }
        pendingPhotoPath = null
    }

    // Once the spot has been saved, clear the form ready for next time
    LaunchedEffect(spot?.id) {
        if (spot != null) {
            note = ""
            photoPath = null
        }
    }

    // Shows a short message at the bottom of the screen when something went wrong
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Car Finder") },
                actions = {
                    IconButton(onClick = onShowHistory) {
                        Icon(imageVector = Icons.Filled.History, contentDescription = "History")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator()
                spot == null -> {
                    NoCarParked()
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        placeholder = { Text("Level 2, bay 14") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    photoPath?.let { path ->
                        SpotPhoto(path = path, modifier = Modifier.height(160.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (hasCamera) {
                        OutlinedButton(
                            onClick = {
                                val file = photoStore.newPhotoFile()
                                pendingPhotoPath = file.absolutePath
                                try {
                                    takePicture.launch(photoStore.uriFor(file))
                                } catch (e: ActivityNotFoundException) {
                                    // There is a camera but no app that can take the picture
                                    photoStore.delete(pendingPhotoPath)
                                    pendingPhotoPath = null
                                    scope.launch {
                                        snackbarHostState.showSnackbar("No camera app was found")
                                    }
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (photoPath == null) "Add photo" else "Retake photo")
                        }
                    } else {
                        // The photo is optional, so parking still works without a camera
                        Text(
                            text = "This device has no camera, so a photo cannot be added.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    if (locationDenied) {
                        LocationPermissionNotice(onOpenSettings = onOpenSettings)
                        Spacer(modifier = Modifier.height(12.dp))
                    } else if (locationOff) {
                        LocationOffNotice(onOpenLocationSettings = onOpenLocationSettings)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Button(
                        onClick = { onPark(note.trim(), photoPath) },
                        enabled = canPark
                    ) {
                        Icon(imageVector = Icons.Filled.LocalParking, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Park here")
                    }
                }
                else -> ParkedSummary(spot = spot, onFindCar = onFindCar, onLeave = onLeave)
            }
        }
    }
}

@Composable
private fun ParkedSummary(spot: ParkingSpot, onFindCar: () -> Unit, onLeave: () -> Unit) {
    // True while the "are you sure" question is on screen
    var confirmLeave by rememberSaveable { mutableStateOf(false) }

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
    if (spot.note.isNotBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = spot.note, style = MaterialTheme.typography.bodyLarge)
    }
    spot.photoPath?.let { path ->
        Spacer(modifier = Modifier.height(16.dp))
        SpotPhoto(path = path, modifier = Modifier.height(240.dp))
    }
    Spacer(modifier = Modifier.height(24.dp))
    Button(onClick = onFindCar) {
        Icon(imageVector = Icons.Filled.Explore, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Find my car")
    }
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedButton(onClick = { confirmLeave = true }) {
        Text("I've left this spot")
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text("Leave this spot?") },
            text = { Text("The app will stop pointing to it. You can park again whenever you like.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmLeave = false
                        onLeave()
                    }
                ) {
                    Text("Leave")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLeave = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Shows a photo from the app's storage with rounded corners
@Composable
fun SpotPhoto(path: String, modifier: Modifier = Modifier) {
    AsyncImage(
        model = File(path),
        contentDescription = "Photo of the parking spot",
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

// Turns a stored time in milliseconds into text such as "10 Dec 2026, 14:05"
fun formatTime(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))

@Preview(showBackground = true)
@Composable
private fun ParkScreenEmptyPreview() {
    CarFinderTheme {
        ParkScreen(
            spot = null,
            isLoading = false,
            canPark = true,
            hasCamera = true,
            locationDenied = false,
            locationOff = false,
            message = null,
            onPark = { _, _ -> },
            onFindCar = {},
            onLeave = {},
            onShowHistory = {},
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onMessageShown = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ParkScreenParkedPreview() {
    CarFinderTheme {
        ParkScreen(
            spot = ParkingSpot(
                latitude = 53.1934,
                longitude = -2.8931,
                note = "Level 2, bay 14",
                parkedAt = 1796904300000
            ),
            isLoading = false,
            canPark = true,
            hasCamera = true,
            locationDenied = false,
            locationOff = false,
            message = null,
            onPark = { _, _ -> },
            onFindCar = {},
            onLeave = {},
            onShowHistory = {},
            onOpenSettings = {},
            onOpenLocationSettings = {},
            onMessageShown = {}
        )
    }
}
