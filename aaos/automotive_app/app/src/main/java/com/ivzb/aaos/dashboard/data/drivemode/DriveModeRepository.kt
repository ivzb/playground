package com.ivzb.aaos.dashboard.data.drivemode

import android.content.Context
import android.content.Intent
import com.ivzb.aaos.dashboard.data.binder.AidlServiceClient
import com.oem.drivemode.IDriveModeCallback
import com.oem.drivemode.IDriveModeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class DriveMode(val aidlId: Int) {
    ECO(IDriveModeService.DRIVE_MODE_ECO),
    NORMAL(IDriveModeService.DRIVE_MODE_NORMAL),
    SPORT(IDriveModeService.DRIVE_MODE_SPORT),
}

class DriveModeRepository(context: Context) {

    private val _driveMode = MutableStateFlow(DriveMode.NORMAL)
    val driveMode: StateFlow<DriveMode> = _driveMode.asStateFlow()

    private val callback = object : IDriveModeCallback.Stub() {
        override fun onDriveModeChanged(mode: Int) {
            update(mode)
        }
    }

    private val client = AidlServiceClient<IDriveModeService>(
        context = context,
        bindIntent = Intent("com.oem.drivemode.action.BIND_DRIVE_MODE").setPackage("com.oem.drivemode"),
        asInterface = IDriveModeService.Stub::asInterface,
        tag = "DriveModeRepository",
        onConnected = { service ->
            service.registerCallback(callback)
            update(service.driveMode)
        },
        onDisconnecting = { it.unregisterCallback(callback) },
    )

    fun connect() = client.connect()

    fun disconnect() = client.disconnect()

    private fun update(aidlId: Int) {
        _driveMode.value = DriveMode.entries.find { it.aidlId == aidlId } ?: DriveMode.NORMAL
    }
}