package com.ivzb.aaos.dashboard.data.telematics

import android.content.Context
import android.content.Intent
import com.ivzb.aaos.dashboard.data.binder.AidlServiceClient
import com.ivzb.aaos.dashboard.data.binder.BinderConnectionState
import com.oem.telematics.ITelematicsCallback
import com.oem.telematics.ITelematicsService
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

class TelematicsRepository(context: Context) {

    private val _diagnostics = MutableSharedFlow<String>(
        replay = 1,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val diagnostics: SharedFlow<String> = _diagnostics.asSharedFlow()

    private val callback = object : ITelematicsCallback.Stub() {
        override fun onDiagnosticReceived(payloadJson: String?) {
            if (payloadJson != null) {
                _diagnostics.tryEmit(payloadJson)
            }
        }
    }

    private val client = AidlServiceClient<ITelematicsService>(
        context = context,
        bindIntent = Intent("com.oem.telematics.action.BIND_TELEMATICS").setPackage("com.oem.telematics"),
        asInterface = ITelematicsService.Stub::asInterface,
        tag = "TelematicsRepository",
        onConnected = { it.registerCallback(callback) },
        onDisconnecting = { it.unregisterCallback(callback) },
    )

    val connectionState: StateFlow<BinderConnectionState> = client.connectionState

    fun connect() = client.connect()

    fun disconnect() = client.disconnect()

    suspend fun triggerEmergencyPing(reason: String): Result<Unit> =
        client.call { it.triggerEmergencyPing(reason) }
}
