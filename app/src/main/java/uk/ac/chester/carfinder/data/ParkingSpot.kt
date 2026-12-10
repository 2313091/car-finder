package uk.ac.chester.carfinder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parking_spots")
data class ParkingSpot(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val latitude: Double,
    val longitude: Double,
    val note: String = "",
    // Path of the photo file in the app's storage, or null when no photo was taken
    val photoPath: String? = null,
    // Times are stored as milliseconds since 1970, which Room can save without a converter
    val parkedAt: Long,
    // Stays null while the car is still parked here
    val leftAt: Long? = null
)
