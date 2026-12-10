package uk.ac.chester.carfinder.location

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Reads which way the phone is pointing, using Android's rotation vector sensor
class CompassSensor(context: Context) {

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Null on a device that has no such sensor
    private val rotationSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    // False on a phone that cannot tell which way it is facing
    val isAvailable: Boolean = rotationSensor != null

    // Sends the direction the top of the phone is pointing, in degrees from north (0 up to 360).
    // The sensor is only switched on while something is collecting the flow.
    fun headings(): Flow<Double> = callbackFlow {
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                // orientation[0] is the turn around the vertical axis, in radians from -pi to pi
                val degrees = Math.toDegrees(orientation[0].toDouble())
                trySend((degrees + 360) % 360)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // Not needed: the heading is used as it arrives
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        awaitClose { sensorManager.unregisterListener(listener) }
    }
}
