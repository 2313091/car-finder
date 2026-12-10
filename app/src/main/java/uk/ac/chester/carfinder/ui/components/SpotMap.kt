package uk.ac.chester.carfinder.ui.components

import android.content.Context
import android.location.Location
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import uk.ac.chester.carfinder.data.ParkingSpot

// How close the map starts. 18 shows individual buildings and car park rows.
private const val START_ZOOM = 18.0

// A map with a pin on the parked car and, once it is known, a figure where the user is.
// osmdroid's map is a classic Android view, so AndroidView is used to place it inside Compose.
@Composable
fun SpotMap(spot: ParkingSpot, userLocation: Location?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val carPoint = remember(spot.id) { GeoPoint(spot.latitude, spot.longitude) }

    val mapView = remember {
        // osmdroid must be set up before a map is made: this gives it a folder for
        // saved map tiles and tells the map server which app is asking for them
        Configuration.getInstance()
            .load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            // Draw the tiles larger on sharp screens so street names stay readable
            isTilesScaledToDpi = true
            controller.setZoom(START_ZOOM)
            controller.setCenter(carPoint)
        }
    }

    val carMarker = remember {
        Marker(mapView).apply {
            title = "Your car"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            mapView.overlays.add(this)
        }
    }
    val userMarker = remember {
        Marker(mapView).apply {
            title = "You are here"
            icon = ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.person)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
    }

    // True once the map has been zoomed to show the car and the user together
    var fittedToBoth by remember { mutableStateOf(false) }

    // The map loads tiles only while the screen is in use
    LifecycleResumeEffect(mapView) {
        mapView.onResume()
        onPauseOrDispose { mapView.onPause() }
    }
    // When the map leaves the screen for good, let it free its memory
    DisposableEffect(mapView) {
        onDispose { mapView.onDetach() }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            carMarker.position = carPoint
            if (userLocation != null) {
                val userPoint = GeoPoint(userLocation.latitude, userLocation.longitude)
                userMarker.position = userPoint
                if (userMarker !in map.overlays) {
                    map.overlays.add(userMarker)
                }
                if (!fittedToBoth) {
                    fittedToBoth = true
                    // Wait until the map has a size, then zoom so both markers are visible
                    map.post {
                        val box = BoundingBox.fromGeoPointsSafe(listOf(carPoint, userPoint))
                        map.zoomToBoundingBox(box.increaseByScale(1.6f), false)
                        if (map.zoomLevelDouble > START_ZOOM) {
                            map.controller.setZoom(START_ZOOM)
                        }
                    }
                }
            }
            map.invalidate()
        }
    )
}
