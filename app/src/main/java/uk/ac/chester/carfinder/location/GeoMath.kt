package uk.ac.chester.carfinder.location

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// Average radius of the Earth in metres
private const val EARTH_RADIUS_METRES = 6_371_000.0

// Distance in metres between two points on the Earth's surface, using the haversine formula.
// The Earth is treated as a perfect sphere, which is accurate to within about half a percent.
fun distanceMetres(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double {
    val latDifference = Math.toRadians(toLat - fromLat)
    val lonDifference = Math.toRadians(toLon - fromLon)
    val a = sin(latDifference / 2).pow(2) +
        cos(Math.toRadians(fromLat)) * cos(Math.toRadians(toLat)) * sin(lonDifference / 2).pow(2)
    return 2 * EARTH_RADIUS_METRES * asin(sqrt(a))
}

// Compass direction to travel from the first point to reach the second, in degrees:
// 0 is north, 90 is east, 180 is south and 270 is west.
fun bearingDegrees(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double {
    val fromLatRadians = Math.toRadians(fromLat)
    val toLatRadians = Math.toRadians(toLat)
    val lonDifference = Math.toRadians(toLon - fromLon)
    val y = sin(lonDifference) * cos(toLatRadians)
    val x = cos(fromLatRadians) * sin(toLatRadians) -
        sin(fromLatRadians) * cos(toLatRadians) * cos(lonDifference)
    return normaliseDegrees(Math.toDegrees(atan2(y, x)))
}

// How far the arrow must be turned on screen: the direction of the car
// compared with the direction the phone is facing.
fun arrowRotation(bearingToCar: Double, phoneHeading: Double): Double =
    normaliseDegrees(bearingToCar - phoneHeading)

// The nearest of the eight compass points to a bearing, for example "north-east" for 41 degrees
fun compassPoint(bearing: Double): String {
    val points = listOf(
        "north", "north-east", "east", "south-east",
        "south", "south-west", "west", "north-west"
    )
    // Each point covers 45 degrees, centred on its own direction
    val index = ((normaliseDegrees(bearing) + 22.5) / 45).toInt() % points.size
    return points[index]
}

// Brings any angle into the range 0 up to (but not including) 360
private fun normaliseDegrees(degrees: Double): Double = ((degrees % 360) + 360) % 360
