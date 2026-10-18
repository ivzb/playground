package com.ivzb.aaos.dashboard.data.uxr

import android.car.Car
import android.car.drivingstate.CarUxRestrictions
import android.car.drivingstate.CarUxRestrictionsManager
import com.ivzb.aaos.dashboard.data.car.CarConnection
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

data class DrivingRestrictions(
    val requiresDistractionOptimization: Boolean,
    val maxContentItems: Int?,
    val maxStringLength: Int?,
) {
    companion object {
        val Unrestricted = DrivingRestrictions(false, null, null)
        val Unknown = DrivingRestrictions(true, 21, 120)
    }
}

class UxRestrictionsRepository(private val carConnection: CarConnection) {

    fun restrictions(): Flow<DrivingRestrictions> = carConnection.car.flatMapLatest { car ->
        val manager = car?.getCarManager(Car.CAR_UX_RESTRICTION_SERVICE) as? CarUxRestrictionsManager

        if (manager == null) {
            flowOf(DrivingRestrictions.Unknown)
        } else {
            callbackFlow {
                manager.registerListener { trySend(it.toModel()) }
                manager.currentCarUxRestrictions?.let { trySend(it.toModel()) }

                awaitClose { manager.unregisterListener() }
            }
        }
    }

    private fun CarUxRestrictions.toModel(): DrivingRestrictions {
        if (!isRequiresDistractionOptimization) {
            return DrivingRestrictions.Unrestricted
        }

        return DrivingRestrictions(
            requiresDistractionOptimization = true,
            maxContentItems = maxCumulativeContentItems.takeIf { (activeRestrictions and CarUxRestrictions.UX_RESTRICTIONS_LIMIT_CONTENT) != 0 },
            maxStringLength = maxRestrictedStringLength.takeIf { (activeRestrictions and CarUxRestrictions.UX_RESTRICTIONS_LIMIT_STRING_LENGTH) != 0 },
        )
    }
}