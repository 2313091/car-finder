package uk.ac.chester.carfinder.data

import kotlinx.coroutines.flow.Flow

// The one place the rest of the app goes to for parking spots.
// The view model asks this class and does not need to know that a Room database is behind it.
class ParkingRepository(private val parkingDao: ParkingDao) {

    // The spot the car is parked in now, or null when no car is parked
    val currentSpot: Flow<ParkingSpot?> = parkingDao.currentSpot()

    // The spots the car has left, newest first
    val pastSpots: Flow<List<ParkingSpot>> = parkingDao.pastSpots()

    // Saves a new spot, parked at this moment
    suspend fun park(latitude: Double, longitude: Double, note: String, photoPath: String?) {
        parkingDao.insert(
            ParkingSpot(
                latitude = latitude,
                longitude = longitude,
                note = note,
                photoPath = photoPath,
                parkedAt = System.currentTimeMillis()
            )
        )
    }

    // Marks a spot as left. The row is kept, with the time, so it can appear in the history.
    suspend fun leave(spot: ParkingSpot) {
        parkingDao.update(spot.copy(leftAt = System.currentTimeMillis()))
    }
}
