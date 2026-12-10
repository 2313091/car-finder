package uk.ac.chester.carfinder.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme

// Shown when the user has refused the location permission.
// It explains why the app needs it and offers the way to switch it on.
@Composable
fun LocationPermissionNotice(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    NoticeCard(
        icon = Icons.Filled.LocationOff,
        title = "Location permission needed",
        message = "Car Finder uses your location to save where you parked and to guide " +
            "you back. You can allow it in Settings.",
        buttonLabel = "Open settings",
        onButtonClick = onOpenSettings,
        modifier = modifier
    )
}

// Opens this app's own page in the phone's Settings, where its permissions can be changed
fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun LocationPermissionNoticePreview() {
    CarFinderTheme {
        LocationPermissionNotice(onOpenSettings = {}, modifier = Modifier.padding(16.dp))
    }
}
