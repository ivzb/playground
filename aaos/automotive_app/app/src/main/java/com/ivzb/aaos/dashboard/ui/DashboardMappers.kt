package com.ivzb.aaos.dashboard.ui

import android.car.VehicleGear
import com.ivzb.aaos.dashboard.data.contacts.ContactSyncEvent
import com.ivzb.aaos.dashboard.data.power.VehiclePowerMode
import com.ivzb.aaos.dashboard.data.uxr.DrivingRestrictions
import org.json.JSONException
import org.json.JSONObject

const val SPEED_SAMPLE_NORMAL_MS = 100L

const val SPEED_SAMPLE_BATTERY_SAVER_MS = 1_000L

internal fun speedSampleIntervalMs(mode: VehiclePowerMode): Long? = when (mode) {
    VehiclePowerMode.Normal -> SPEED_SAMPLE_NORMAL_MS
    VehiclePowerMode.BatterySaver -> SPEED_SAMPLE_BATTERY_SAVER_MS
    VehiclePowerMode.GarageMode -> null
}

internal fun gearToLabel(gear: Int?): String = when (gear) {
    VehicleGear.GEAR_PARK -> "P"
    VehicleGear.GEAR_REVERSE -> "R"
    VehicleGear.GEAR_NEUTRAL -> "N"
    VehicleGear.GEAR_DRIVE -> "D"
    VehicleGear.GEAR_FIRST -> "1"
    VehicleGear.GEAR_SECOND -> "2"
    VehicleGear.GEAR_THIRD -> "3"
    VehicleGear.GEAR_FOURTH -> "4"
    VehicleGear.GEAR_FIFTH -> "5"
    VehicleGear.GEAR_SIXTH -> "6"
    VehicleGear.GEAR_SEVENTH -> "7"
    VehicleGear.GEAR_EIGHTH -> "8"
    VehicleGear.GEAR_NINTH -> "9"
    else -> GEAR_UNKNOWN_LABEL
}

internal fun prettyPrintJson(raw: String): String = try {
    JSONObject(raw).toString(2)
} catch (e: JSONException) {
    raw
}

internal fun String.limitTo(maxLength: Int?): String = when {
    maxLength == null || length <= maxLength -> this
    maxLength <= 1 -> "..."
    else -> take(maxLength - 1) + "..."
}

internal fun ContactsUiState.restrictedTo(restrictions: DrivingRestrictions): ContactsUiState {
    val maxItems = restrictions.maxContentItems
    val maxLength = restrictions.maxStringLength

    if (maxItems == null && maxLength == null) {
        return this
    }

    val visible = if (maxItems != null && contacts.size > maxItems) contacts.take(maxItems) else contacts

    return copy(
        contacts = if (maxLength == null) visible else visible.map { it.copy(displayName = it.displayName.limitTo(maxLength)) },
        hiddenWhileDriving = contacts.size - visible.size,
    )
}

internal fun ContactsUiState.reduce(event: ContactSyncEvent): ContactsUiState = when (event) {
    is ContactSyncEvent.Progress -> copy(isSyncing = true, syncedCount = event.count, error = null)
    is ContactSyncEvent.Settled -> copy(
        isSyncing = false,
        syncedCount = event.contacts.size,
        contacts = event.contacts,
        error = null,
    )
    is ContactSyncEvent.Failed -> copy(isSyncing = false, error = event.reason)
}
