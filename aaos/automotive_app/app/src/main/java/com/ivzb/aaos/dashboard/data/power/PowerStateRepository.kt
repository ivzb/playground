package com.ivzb.aaos.dashboard.data.power

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

sealed interface VehiclePowerMode {
    data object Normal : VehiclePowerMode
    data object BatterySaver : VehiclePowerMode
    data object GarageMode : VehiclePowerMode
}

class PowerStateRepository(context: Context) {

    private val appContext = context.applicationContext

    fun observePowerState(): Flow<VehiclePowerMode> = callbackFlow {
        var screenOn = true
        var batteryLow = isBatteryLow()

        fun publish() {
            trySend(
                when {
                    !screenOn -> VehiclePowerMode.GarageMode
                    batteryLow -> VehiclePowerMode.BatterySaver
                    else -> VehiclePowerMode.Normal
                },
            )
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_BATTERY_LOW -> batteryLow = true
                    Intent.ACTION_BATTERY_OKAY -> batteryLow = false
                    Intent.ACTION_SCREEN_OFF -> screenOn = false
                    Intent.ACTION_SCREEN_ON -> screenOn = true
                }

                publish()
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }

        ContextCompat.registerReceiver(appContext, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        publish()

        awaitClose { appContext.unregisterReceiver(receiver) }
    }.distinctUntilChanged()

    private fun isBatteryLow(): Boolean =
        ContextCompat.registerReceiver(
            appContext,
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )?.getBooleanExtra(BatteryManager.EXTRA_BATTERY_LOW, false) ?: false
}
