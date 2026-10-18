package com.ivzb.aaos.dashboard.data.contacts

import android.content.ContentResolver
import android.database.ContentObserver
import android.provider.ContactsContract.Contacts
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.sample

@Immutable
data class Contact(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
    val hasPhoneNumber: Boolean,
)

sealed interface ContactSyncEvent {
    data class Progress(val count: Int) : ContactSyncEvent
    data class Settled(val contacts: List<Contact>) : ContactSyncEvent
    data class Failed(val reason: String) : ContactSyncEvent
}

class ContactsRepository(private val contentResolver: ContentResolver) {

    fun contactSyncEvents(): Flow<ContactSyncEvent> {
        val progress = contactChanges()
            .sample(250)
            .map { ContactSyncEvent.Progress(queryContactCount()) }

        val settled = contactChanges()
            .debounce(500)
            .map { ContactSyncEvent.Settled(queryAllContacts()) }

        return merge(progress, settled)
            .flowOn(Dispatchers.IO)
            .catch { error ->
                if (error !is SecurityException) {
                    throw error
                }

                emit(ContactSyncEvent.Failed("Contacts permission was revoked"))
            }
    }

    private fun contactChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }

        contentResolver.registerContentObserver(Contacts.CONTENT_URI, true, observer)
        trySend(Unit)

        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }.conflate()

    private fun queryContactCount(): Int =
        contentResolver.query(Contacts.CONTENT_URI, arrayOf(Contacts._ID), SELECTION, null, null)
            ?.use { it.count } ?: 0

    private fun queryAllContacts(): List<Contact> =
        contentResolver.query(Contacts.CONTENT_URI, PROJECTION, SELECTION, null, SORT_ORDER)?.use { cursor ->
            val contacts = ArrayList<Contact>(cursor.count)

            while (cursor.moveToNext()) {
                contacts += Contact(
                    id = cursor.getLong(0),
                    lookupKey = cursor.getString(1).orEmpty(),
                    displayName = cursor.getString(2).orEmpty(),
                    hasPhoneNumber = cursor.getInt(3) == 1,
                )
            }

            contacts
        } ?: emptyList()

    private companion object {
        val PROJECTION = arrayOf(
            Contacts._ID,
            Contacts.LOOKUP_KEY,
            Contacts.DISPLAY_NAME_PRIMARY,
            Contacts.HAS_PHONE_NUMBER,
        )
        const val SELECTION = "${Contacts.DISPLAY_NAME_PRIMARY} IS NOT NULL"
        const val SORT_ORDER = "${Contacts.DISPLAY_NAME_PRIMARY} COLLATE LOCALIZED ASC"
    }
}
