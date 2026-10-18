package com.ivzb.aaos.dashboard.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.ivzb.aaos.dashboard.data.binder.BinderConnectionState
import com.ivzb.aaos.dashboard.data.contacts.Contact
import com.ivzb.aaos.dashboard.data.drivemode.DriveMode
import com.ivzb.aaos.dashboard.data.power.VehiclePowerMode
import com.ivzb.aaos.dashboard.data.seat.Seat
import com.ivzb.aaos.dashboard.data.seat.SeatHeatLevel
import com.ivzb.aaos.dashboard.data.vehicle.VehicleConnection

@Immutable
data class DashboardUiState(
    val speedKmh: Int = 0,
    val gearLabel: String = GEAR_UNKNOWN_LABEL,
    val vehicleConnection: VehicleConnection = VehicleConnection.CONNECTING,
    val contacts: ContactsUiState = ContactsUiState(),
    val telematics: TelematicsUiState = TelematicsUiState(),
    val seatClimate: SeatClimateUiState = SeatClimateUiState(),
    val powerMode: VehiclePowerMode = VehiclePowerMode.Normal,
    val driveMode: DriveMode = DriveMode.NORMAL,
    val ambientLight: AmbientLightUiState = AmbientLightUiState(),
)

@Immutable
data class AmbientLightUiState(
    val selectedColor: Color? = null,
    val connection: BinderConnectionState = BinderConnectionState.DISCONNECTED,
)

@Immutable
data class SeatClimateUiState(
    val connection: BinderConnectionState = BinderConnectionState.DISCONNECTED,
    val seats: List<SeatUiState> = Seat.entries.map { SeatUiState(seat = it) },
)

@Immutable
data class SeatUiState(
    val seat: Seat,
    val level: SeatHeatLevel = SeatHeatLevel.OFF,
    val temperatureCelsius: Int? = null,
)

@Immutable
data class ContactsUiState(
    val isSyncing: Boolean = false,
    val syncedCount: Int = 0,
    val contacts: List<Contact> = emptyList(),
    val permissionDenied: Boolean = false,
    val error: String? = null,
    val hiddenWhileDriving: Int = 0,
)

@Immutable
data class TelematicsUiState(
    val connection: BinderConnectionState = BinderConnectionState.DISCONNECTED,
    val latestDiagnostic: String? = null,
    val ping: PingStatus = PingStatus.Idle,
)

@Immutable
sealed interface PingStatus {
    data object Idle : PingStatus
    data object Sending : PingStatus
    data object Delivered : PingStatus
    data class Failed(val reason: String) : PingStatus
}

const val GEAR_UNKNOWN_LABEL = "–"
