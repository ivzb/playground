package com.ivzb.aaos.dashboard

import android.Manifest
import android.car.Car
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ivzb.aaos.dashboard.data.ambient.AmbientLightRepository
import com.ivzb.aaos.dashboard.data.car.CarConnection
import com.ivzb.aaos.dashboard.data.contacts.ContactsRepository
import com.ivzb.aaos.dashboard.data.drivemode.DriveModeRepository
import com.ivzb.aaos.dashboard.data.power.PowerStateRepository
import com.ivzb.aaos.dashboard.data.seat.SeatClimateRepository
import com.ivzb.aaos.dashboard.data.telematics.TelematicsRepository
import com.ivzb.aaos.dashboard.data.uxr.UxRestrictionsRepository
import com.ivzb.aaos.dashboard.data.vehicle.VehicleTelemetryRepository
import com.ivzb.aaos.dashboard.ui.DashboardScreen
import com.ivzb.aaos.dashboard.ui.DashboardViewModel
import com.ivzb.aaos.dashboard.ui.theme.DashboardTheme

class MainActivity : ComponentActivity() {

    private val viewModel: DashboardViewModel by viewModels {
        viewModelFactory {
            initializer {
                val context = applicationContext
                val carConnection = CarConnection(context)

                DashboardViewModel(
                    vehicleRepository = VehicleTelemetryRepository(carConnection),
                    contactsRepository = ContactsRepository(context.contentResolver),
                    telematicsRepository = TelematicsRepository(context),
                    seatClimateRepository = SeatClimateRepository(context),
                    powerStateRepository = PowerStateRepository(context),
                    ambientLightRepository = AmbientLightRepository(context),
                    uxRestrictionsRepository = UxRestrictionsRepository(carConnection),
                    driveModeRepository = DriveModeRepository(context),
                )
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        updatePermissionState()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        updatePermissionState()
        requestMissingPermissionsIfNeeded()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            DashboardTheme(driveMode = uiState.driveMode) {
                DashboardScreen(
                    uiState = uiState,
                    onEmergencyPing = viewModel::onEmergencyPingRequested,
                    onSeatTapped = viewModel::onSeatTapped,
                    onAmbientColorSelected = viewModel::onAmbientColorSelected,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        updatePermissionState()
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun updatePermissionState() {
        viewModel.onPermissionsChanged(
            vehicleGranted = isGranted(Car.PERMISSION_SPEED),
            contactsGranted = isGranted(Manifest.permission.READ_CONTACTS),
        )
    }

    private fun requestMissingPermissionsIfNeeded() {
        val missing = RUNTIME_PERMISSIONS.filterNot(::isGranted)

        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    private companion object {

        val RUNTIME_PERMISSIONS = listOf(
            Car.PERMISSION_SPEED,
            Car.PERMISSION_ENERGY,
            Manifest.permission.READ_CONTACTS,
        )

    }
}
