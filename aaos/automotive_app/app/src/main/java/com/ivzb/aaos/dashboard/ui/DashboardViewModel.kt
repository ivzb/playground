package com.ivzb.aaos.dashboard.ui

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ivzb.aaos.dashboard.data.ambient.AmbientLightRepository
import com.ivzb.aaos.dashboard.data.contacts.ContactsRepository
import com.ivzb.aaos.dashboard.data.drivemode.DriveModeRepository
import com.ivzb.aaos.dashboard.data.power.PowerStateRepository
import com.ivzb.aaos.dashboard.data.power.VehiclePowerMode
import com.ivzb.aaos.dashboard.data.seat.Seat
import com.ivzb.aaos.dashboard.data.seat.SeatClimateRepository
import com.ivzb.aaos.dashboard.data.seat.SeatHeatLevel
import com.ivzb.aaos.dashboard.data.telematics.TelematicsRepository
import com.ivzb.aaos.dashboard.data.uxr.DrivingRestrictions
import com.ivzb.aaos.dashboard.data.uxr.UxRestrictionsRepository
import com.ivzb.aaos.dashboard.data.vehicle.VehicleConnection
import com.ivzb.aaos.dashboard.data.vehicle.VehicleTelemetry
import com.ivzb.aaos.dashboard.data.vehicle.VehicleTelemetryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class DashboardViewModel(
    private val vehicleRepository: VehicleTelemetryRepository,
    private val contactsRepository: ContactsRepository,
    private val telematicsRepository: TelematicsRepository,
    private val seatClimateRepository: SeatClimateRepository,
    private val powerStateRepository: PowerStateRepository,
    private val ambientLightRepository: AmbientLightRepository,
    private val uxRestrictionsRepository: UxRestrictionsRepository,
    private val driveModeRepository: DriveModeRepository,
) : ViewModel() {

    private val permissions = MutableStateFlow(PermissionState())
    private val pingStatus = MutableStateFlow<PingStatus>(PingStatus.Idle)
    private val selectedColor = MutableStateFlow<Color?>(null)

    private val powerMode = powerStateRepository.observePowerState()
        .stateIn(viewModelScope, SharingStarted.Eagerly, VehiclePowerMode.Normal)

    private val drivingRestrictions = uxRestrictionsRepository.restrictions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DrivingRestrictions.Unknown)

    private val vehicleTelemetry = combine(
        permissions.map { it.vehicleGranted }.distinctUntilChanged(),
        powerMode.map { it is VehiclePowerMode.GarageMode }.distinctUntilChanged(),
    ) { granted, garageMode -> granted to garageMode }
        .flatMapLatest { (granted, garageMode) ->
            when {
                granted == null -> emptyFlow()
                !granted -> flowOf(VehicleTelemetry(connection = VehicleConnection.PERMISSION_DENIED))
                garageMode -> flowOf(VehicleTelemetry(connection = VehicleConnection.SUSPENDED))
                else -> vehicleRepository.telemetry()
            }
        }
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5000), replay = 1)

    private val speedKmh = powerMode
        .map { speedSampleIntervalMs(it) }
        .distinctUntilChanged()
        .flatMapLatest { intervalMs ->
            if (intervalMs == null) {
                flowOf(0)
            } else {
                vehicleTelemetry
                    .mapNotNull { it.speedMetersPerSecond }
                    .sample(intervalMs)
                    .map { (it * MPS_TO_KMH).roundToInt().coerceAtLeast(0) }
            }
        }
        .distinctUntilChanged()
        .onStart { emit(0) }

    private val gearLabel = vehicleTelemetry
        .map { it.gear }
        .distinctUntilChanged()
        .map { gearToLabel(it) }
        .onStart { emit(GEAR_UNKNOWN_LABEL) }

    private val vehicleConnection = vehicleTelemetry
        .map { it.connection }
        .distinctUntilChanged()
        .onStart { emit(VehicleConnection.CONNECTING) }

    private val unrestrictedContacts = permissions
        .map { it.contactsGranted }
        .distinctUntilChanged()
        .flatMapLatest { granted ->
            when (granted) {
                null -> emptyFlow()
                false -> flowOf(ContactsUiState(permissionDenied = true))
                true -> contactsRepository.contactSyncEvents()
                    .scan(ContactsUiState()) { state, event -> state.reduce(event) }
            }
        }
        .onStart { emit(ContactsUiState()) }

    private val contacts = combine(unrestrictedContacts, drivingRestrictions) { state, restrictions ->
        state.restrictedTo(restrictions)
    }

    private val diagnostics = telematicsRepository.diagnostics
        .map<String, String?> { prettyPrintJson(it) }
        .flowOn(Dispatchers.Default)
        .onStart { emit(null) }

    private val telematics = combine(
        telematicsRepository.connectionState,
        diagnostics,
        pingStatus,
        drivingRestrictions,
    ) { connection, diagnostic, ping, restrictions ->
        TelematicsUiState(connection, diagnostic?.limitTo(restrictions.maxStringLength), ping)
    }

    private val seatClimate = combine(
        seatClimateRepository.connectionState,
        seatClimateRepository.seats,
    ) { connection, seats ->
        SeatClimateUiState(
            connection = connection,
            seats = Seat.entries.map { seat ->
                val state = seats.getValue(seat)
                SeatUiState(
                    seat = seat,
                    level = state.level,
                    temperatureCelsius = state.temperatureCelsius?.takeIf { state.level != SeatHeatLevel.OFF }?.roundToInt(),
                )
            },
        )
    }

    private val ambientLight = combine(selectedColor, ambientLightRepository.connectionState) { color, connection ->
        AmbientLightUiState(color, connection)
    }

    private val cluster = combine(
        speedKmh,
        gearLabel,
        vehicleConnection,
        powerMode,
        driveModeRepository.driveMode,
    ) { speed, gear, connection, power, driveMode ->
        DashboardUiState(
            speedKmh = speed,
            gearLabel = gear,
            vehicleConnection = connection,
            powerMode = power,
            driveMode = driveMode,
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        cluster,
        contacts,
        telematics,
        seatClimate,
        ambientLight,
    ) { base, contacts, telematics, seatClimate, ambientLight ->
        base.copy(contacts = contacts, telematics = telematics, seatClimate = seatClimate, ambientLight = ambientLight)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    init {
        telematicsRepository.connect()
        seatClimateRepository.connect()
        ambientLightRepository.connect()
        driveModeRepository.connect()

        viewModelScope.launch {
            selectedColor
                .filterNotNull()
                .debounce(150)
                .collect { ambientLightRepository.updateAmbientColor(it) }
        }
    }

    fun onPermissionsChanged(vehicleGranted: Boolean, contactsGranted: Boolean) {
        permissions.value = PermissionState(vehicleGranted, contactsGranted)
    }

    fun onAmbientColorSelected(color: Color) {
        selectedColor.value = color
    }

    fun onSeatTapped(seat: Seat) {
        val current = seatClimateRepository.seats.value.getValue(seat).level
        val next = SeatHeatLevel.entries[(current.ordinal + 1) % SeatHeatLevel.entries.size]

        viewModelScope.launch { seatClimateRepository.setSeatHeatLevel(seat, next) }
    }

    fun onEmergencyPingRequested() {
        if (pingStatus.value == PingStatus.Sending) {
            return
        }

        pingStatus.value = PingStatus.Sending

        viewModelScope.launch {
            pingStatus.value = telematicsRepository.triggerEmergencyPing(EMERGENCY_REASON_DRIVER).fold(
                onSuccess = { PingStatus.Delivered },
                onFailure = { PingStatus.Failed(it.message ?: it.javaClass.simpleName) },
            )
        }
    }

    override fun onCleared() {
        telematicsRepository.disconnect()
        seatClimateRepository.disconnect()
        ambientLightRepository.disconnect()
        driveModeRepository.disconnect()
        super.onCleared()
    }

    companion object {

        private const val MPS_TO_KMH = 3.6f

        private const val EMERGENCY_REASON_DRIVER = "DRIVER_INITIATED"
    }
}
