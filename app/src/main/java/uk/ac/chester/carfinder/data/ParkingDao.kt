package uk.ac.chester.carfinder.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ParkingDao {

    // The spot the car is parked in now, or null when no car is parked
    @Query("SELECT * FROM parking_spots WHERE leftAt IS NULL ORDER BY parkedAt DESC LIMIT 1")
    fun currentSpot(): Flow<ParkingSpot?>

    // Earlier spots, newest first
    @Query("SELECT * FROM parking_spots WHERE leftAt IS NOT NULL ORDER BY leftAt DESC")
    fun pastSpots(): Flow<List<ParkingSpot>>

    @Insert
    suspend fun insert(spot: ParkingSpot): Long

    @Update
    suspend fun update(spot: ParkingSpot)
}
