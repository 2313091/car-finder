package uk.ac.chester.carfinder.ui.components

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme

// Shown when the phone's Location setting is switched off, so no app can get a position
@Composable
fun LocationOffNotice(onOpenLocationSettings: () -> Unit, modifier: Modifier = Modifier) {
    NoticeCard(
        icon = Icons.Filled.LocationDisabled,
        title = "Location is switched off",
        message = "Your phone's Location setting is off, so Car Finder cannot tell where you are. " +
            "Switch it on to park or to find your car.",
        buttonLabel = "Location settings",
        onButtonClick = onOpenLocationSettings,
        modifier = modifier
    )
}

// Opens the phone's Location page in Settings, where location can be switched on
fun openLocationSettings(context: Context) {
    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
}

@Preview(showBackground = true)
@Composable
private fun LocationOffNoticePreview() {
    CarFinderTheme {
        LocationOffNotice(onOpenLocationSettings = {}, modifier = Modifier.padding(16.dp))
    }
}
