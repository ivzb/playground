package com.ivzb.aaos.dashboard.data.ambient

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.ivzb.aaos.dashboard.data.binder.BinderConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AmbientLightContract {
    const val SERVICE_PACKAGE = "com.oem.hardware"
    const val SERVICE_CLASS = "com.oem.hardware.AmbientLightService"

    const val MSG_SET_AMBIENT_COLOR = 1001
    const val KEY_COLOR_ARGB = "key_color_argb"
}

class AmbientLightRepository(context: Context) {

    private val appContext = context.applicationContext

    private val _connectionState = MutableStateFlow(BinderConnectionState.DISCONNECTED)
    val connectionState: StateFlow<BinderConnectionState> = _connectionState.asStateFlow()

    private var remoteMessenger: Messenger? = null
    private var desiredArgb: Int? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            val messenger = Messenger(binder)
            remoteMessenger = messenger
            _connectionState.value = BinderConnectionState.CONNECTED

            desiredArgb?.let { send(messenger, it) }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            remoteMessenger = null
            _connectionState.value = BinderConnectionState.RECONNECTING
        }

        override fun onBindingDied(name: ComponentName) {
            remoteMessenger = null
            _connectionState.value = BinderConnectionState.RECONNECTING
            appContext.unbindService(this)
            bind()
        }

        override fun onNullBinding(name: ComponentName) {
            _connectionState.value = BinderConnectionState.UNAVAILABLE
        }
    }

    fun connect() {
        _connectionState.value = BinderConnectionState.CONNECTING
        bind()
    }

    private fun bind() {
        val intent = Intent().setComponent(
            ComponentName(AmbientLightContract.SERVICE_PACKAGE, AmbientLightContract.SERVICE_CLASS),
        )

        val accepted = try {
            appContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        } catch (e: SecurityException) {
            Log.e(TAG, "Not allowed to bind ${AmbientLightContract.SERVICE_CLASS}", e)
            _connectionState.value = BinderConnectionState.UNAVAILABLE
            return
        }

        if (!accepted) {
            _connectionState.value = BinderConnectionState.UNAVAILABLE
        }
    }

    fun disconnect() {
        remoteMessenger = null
        _connectionState.value = BinderConnectionState.DISCONNECTED

        try {
            appContext.unbindService(connection)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Ambient light service was not bound", e)
        }
    }

    fun updateAmbientColor(color: Color) {
        val argb = color.toArgb()
        desiredArgb = argb
        remoteMessenger?.let { send(it, argb) }
    }

    private fun send(messenger: Messenger, argb: Int) {
        val message = Message.obtain(null, AmbientLightContract.MSG_SET_AMBIENT_COLOR).apply {
            data = Bundle(1).apply { putInt(AmbientLightContract.KEY_COLOR_ARGB, argb) }
        }

        try {
            messenger.send(message)
        } catch (e: RemoteException) {
            Log.w(TAG, "Failed to send ambient color", e)
        }
    }

    private companion object {
        const val TAG = "AmbientLightRepo"
    }
}