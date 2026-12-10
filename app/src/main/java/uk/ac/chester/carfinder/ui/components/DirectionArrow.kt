package uk.ac.chester.carfinder.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uk.ac.chester.carfinder.ui.theme.CarFinderTheme

// An arrow inside a circle that turns to point towards the car.
// 0 points straight up the screen, 90 points right, 180 down and 270 left.
@Composable
fun DirectionArrow(rotationDegrees: Float, modifier: Modifier = Modifier) {
    val rotation = remember { Animatable(rotationDegrees) }

    // Each time the direction changes, turn smoothly to it by the shortest way round
    LaunchedEffect(rotationDegrees) {
        rotation.animateTo(
            targetValue = rotation.value + shortestTurn(rotation.value, rotationDegrees),
            animationSpec = tween(durationMillis = 200)
        )
    }

    Box(
        modifier = modifier
            .size(220.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Navigation,
            contentDescription = "Direction to your car",
            modifier = Modifier
                .size(130.dp)
                .rotate(rotation.value),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// The smallest turn from one angle to another, from -180 to 180 degrees.
// Going from 350 to 10 gives 20, so the arrow does not spin the long way round.
private fun shortestTurn(from: Float, to: Float): Float =
    ((to - from) % 360f + 540f) % 360f - 180f

@Preview(showBackground = true)
@Composable
private fun DirectionArrowPreview() {
    CarFinderTheme {
        DirectionArrow(rotationDegrees = 45f)
    }
}
