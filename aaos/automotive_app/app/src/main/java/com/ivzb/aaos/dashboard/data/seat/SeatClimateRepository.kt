package com.ivzb.aaos.dashboard.data.seat

import android.content.Context
import android.content.Intent
import com.ivzb.aaos.dashboard.data.binder.AidlServiceClient
import com.ivzb.aaos.dashboard.data.binder.BinderConnectionState
import com.oem.seatclimate.ISeatClimateCallback
import com.oem.seatclimate.ISeatClimateService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Seat(val aidlId: Int) {
    DRIVER(ISeatClimateService.SEAT_DRIVER),
    FRONT_PASSENGER(ISeatClimateService.SEAT_FRONT_PASSENGER),
}

enum class SeatHeatLevel(val aidlId: Int) {
    OFF(ISeatClimateService.HEAT_LEVEL_OFF),
    LOW(ISeatClimateService.HEAT_LEVEL_LOW),
    HIGH(ISeatClimateService.HEAT_LEVEL_HIGH),
}

data class SeatHeatingState(
    val level: SeatHeatLevel = SeatHeatLevel.OFF,
    val temperatureCelsius: Float? = null,
)

class SeatClimateRepository(context: Context) {

    private val _seats = MutableStateFlow(Seat.entries.associateWith { SeatHeatingState() })
    val seats: StateFlow<Map<Seat, SeatHeatingState>> = _seats.asStateFlow()

    private val callback = object : ISeatClimateCallback.Stub() {
        override fun onSeatHeatLevelChanged(seat: Int, level: Int) {
            val heatLevel = heatLevelOf(level)

            updateSeat(seat) {
                it.copy(level = heatLevel, temperatureCelsius = it.temperatureCelsius.takeIf { heatLevel != SeatHeatLevel.OFF })
            }
        }

        override fun onSeatTemperatureChanged(seat: Int, temperatureCelsius: Float) {
            updateSeat(seat) { it.copy(temperatureCelsius = temperatureCelsius) }
        }
    }

    private val client = AidlServiceClient<ISeatClimateService>(
        context = context,
        bindIntent = Intent("com.oem.seatclimate.action.BIND_SEAT_CLIMATE").setPackage("com.oem.seatclimate"),
        asInterface = ISeatClimateService.Stub::asInterface,
        tag = "SeatClimateRepository",
        onConnected = { service ->
            service.registerCallback(callback)
            _seats.value = Seat.entries.associateWith { SeatHeatingState(level = heatLevelOf(service.getSeatHeatLevel(it.aidlId))) }
        },
        onDisconnecting = { it.unregisterCallback(callback) },
    )

    val connectionState: StateFlow<BinderConnectionState> = client.connectionState

    fun connect() = client.connect()

    fun disconnect() = client.disconnect()

    suspend fun setSeatHeatLevel(seat: Seat, level: SeatHeatLevel) {
        client.call { it.setSeatHeatLevel(seat.aidlId, level.aidlId) }
    }

    private fun heatLevelOf(aidlId: Int): SeatHeatLevel =
        SeatHeatLevel.entries.find { it.aidlId == aidlId } ?: SeatHeatLevel.OFF

    private fun updateSeat(aidlId: Int, transform: (SeatHeatingState) -> SeatHeatingState) {
        val seat = Seat.entries.find { it.aidlId == aidlId } ?: return
        _seats.update { it + (seat to transform(it.getValue(seat))) }
    }
}