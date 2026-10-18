package com.ivzb.aaos.dashboard.data.vehicle

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.util.Log
import com.ivzb.aaos.dashboard.data.car.CarConnection
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

enum class VehicleConnection { CONNECTING, CONNECTED, DISCONNECTED, UNAVAILABLE, PERMISSION_DENIED, SUSPENDED }

data class VehicleTelemetry(
    val connection: VehicleConnection = VehicleConnection.CONNECTING,
    val speedMetersPerSecond: Float? = null,
    val gear: Int? = null,
)

class VehicleTelemetryRepository(private val carConnection: CarConnection) {

    fun telemetry(): Flow<VehicleTelemetry> = carConnection.car.flatMapLatest { car ->
        if (car == null) {
            flowOf(VehicleTelemetry(connection = VehicleConnection.DISCONNECTED))
        } else {
            telemetry(car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager)
        }
    }

    private fun telemetry(manager: CarPropertyManager): Flow<VehicleTelemetry> = callbackFlow {
        var telemetry = VehicleTelemetry()

        fun update(newTelemetry: VehicleTelemetry) {
            telemetry = newTelemetry
            trySend(newTelemetry)
        }

        val callback = object : CarPropertyManager.CarPropertyEventCallback {
            override fun onChangeEvent(value: CarPropertyValue<*>) {
                if (value.status != CarPropertyValue.STATUS_AVAILABLE) {
                    return
                }

                when (value.propertyId) {
                    VehiclePropertyIds.PERF_VEHICLE_SPEED -> update(telemetry.copy(speedMetersPerSecond = value.value as? Float))
                    VehiclePropertyIds.GEAR_SELECTION -> update(telemetry.copy(gear = value.value as? Int))
                }
            }

            override fun onErrorEvent(propertyId: Int, areaId: Int) {
                Log.w(TAG, "VHAL error for ${VehiclePropertyIds.toString(propertyId)}")
            }
        }

        val speed = manager.subscribe(callback, VehiclePropertyIds.PERF_VEHICLE_SPEED, CarPropertyManager.SENSOR_RATE_FASTEST)
        val gear = manager.subscribe(callback, VehiclePropertyIds.GEAR_SELECTION, CarPropertyManager.SENSOR_RATE_ONCHANGE)

        update(
            telemetry.copy(
                connection = if (speed || gear) {
                    VehicleConnection.CONNECTED
                } else {
                    VehicleConnection.UNAVAILABLE
                }
            )
        )

        awaitClose { manager.unregisterCallback(callback) }
    }.conflate()

    private fun CarPropertyManager.subscribe(
        callback: CarPropertyManager.CarPropertyEventCallback,
        propertyId: Int,
        rate: Float,
    ): Boolean = try {
        registerCallback(callback, propertyId, rate)
    } catch (e: SecurityException) {
        Log.e(TAG, "Missing permission for ${VehiclePropertyIds.toString(propertyId)}", e)
        false
    } catch (e: IllegalArgumentException) {
        Log.e(TAG, "Unsupported property ${VehiclePropertyIds.toString(propertyId)}", e)
        false
    }

    private companion object {
        const val TAG = "VehicleTelemetryRepo"
    }
}
