package com.ivzb.aaos.dashboard.data.binder

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.IInterface
import android.os.RemoteException
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

enum class BinderConnectionState { DISCONNECTED, CONNECTING, CONNECTED, RECONNECTING, UNAVAILABLE }

class AidlServiceClient<T : IInterface>(
    context: Context,
    private val bindIntent: Intent,
    private val asInterface: (IBinder) -> T,
    private val tag: String,
    private val onConnected: (T) -> Unit,
    private val onDisconnecting: (T) -> Unit,
) {
    private val appContext = context.applicationContext

    private val _connectionState = MutableStateFlow(BinderConnectionState.DISCONNECTED)
    val connectionState: StateFlow<BinderConnectionState> = _connectionState.asStateFlow()

    private var service: T? = null
    private var bound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            val remote = asInterface(binder)

            try {
                onConnected(remote)
                service = remote
                _connectionState.value = BinderConnectionState.CONNECTED
            } catch (e: Exception) {
                Log.w(tag, "Service failed during setup", e)
                _connectionState.value = BinderConnectionState.RECONNECTING
            }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            service = null
            _connectionState.value = BinderConnectionState.RECONNECTING
        }

        override fun onBindingDied(name: ComponentName) {
            disconnect()
            connect()
        }

        override fun onNullBinding(name: ComponentName) {
            _connectionState.value = BinderConnectionState.UNAVAILABLE
        }
    }

    fun connect() {
        if (bound) {
            return
        }

        _connectionState.value = BinderConnectionState.CONNECTING

        bound = try {
            appContext.bindService(bindIntent, connection, Context.BIND_AUTO_CREATE)
        } catch (e: SecurityException) {
            Log.e(tag, "Cannot bind $bindIntent", e)
            _connectionState.value = BinderConnectionState.UNAVAILABLE
            return
        }

        if (!bound) {
            appContext.unbindService(connection)
            _connectionState.value = BinderConnectionState.UNAVAILABLE
        }
    }

    fun disconnect() {
        if (!bound) {
            return
        }

        try {
            service?.let(onDisconnecting)
        } catch (e: RemoteException) {
            Log.w(tag, "Service already gone while disconnecting", e)
        }

        service = null
        bound = false
        appContext.unbindService(connection)
        _connectionState.value = BinderConnectionState.DISCONNECTED
    }

    suspend fun <R> call(block: (T) -> R): Result<R> {
        val remote = service ?: return Result.failure(IllegalStateException("Service not connected"))

        return withContext(Dispatchers.IO) {
            try {
                Result.success(block(remote))
            } catch (e: RemoteException) {
                Log.w(tag, "Remote call failed", e)
                Result.failure(e)
            } catch (e: SecurityException) {
                Log.w(tag, "Remote call rejected", e)
                Result.failure(e)
            }
        }
    }
}
