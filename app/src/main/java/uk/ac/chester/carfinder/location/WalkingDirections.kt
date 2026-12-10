package uk.ac.chester.carfinder.location

import android.content.Context
import android.content.Intent
import android.net.Uri

// Opens a maps app with directions to the given position.
// Returns false when no app on the phone is able to show it.
fun openWalkingDirections(context: Context, latitude: Double, longitude: Double): Boolean {
    // Google Maps understands this address and starts walking directions straight away
    val walkingNavigation = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("google.navigation:q=$latitude,$longitude&mode=w")
    )
    // Any maps app understands a geo address. It shows the place with a labelled pin.
    val label = Uri.encode("Parked car")
    val placeOnMap = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($label)")
    )

    // Use the first of the two that some installed app can open
    val intent = listOf(walkingNavigation, placeOnMap)
        .firstOrNull { it.resolveActivity(context.packageManager) != null }
        ?: return false

    context.startActivity(intent)
    return true
}
