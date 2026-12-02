package com.ressoclone.app.ui.social

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.provider.ContactsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.awaitClose
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contact sync for Social features (feature 3): reads the device address book
 * to suggest friends who already use the app.
 */
@Singleton
class SocialRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun getContacts(): Flow<List<Contact>> = callbackFlow {
        try {
            val contacts = withContext(Dispatchers.IO) {
                readContacts()
            }
            trySend(contacts)
        } catch (e: Exception) {
            trySend(emptyList())
        }
        awaitClose {}
    }

    private fun readContacts(): List<Contact> {
        val resolver: ContentResolver = context.contentResolver
        val cursor: Cursor? = resolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            null, null, null, null
        ) ?: return emptyList()

        val contacts = mutableListOf<Contact>()
        try {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts._ID)) ?: ""
                    val name = cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)) ?: "Unknown"
                    val hasPhone = cursor.getInt(cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)) > 0

                    var phoneNumber: String? = null
                    if (hasPhone) {
                        val phones = resolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?",
                            arrayOf(id),
                            null
                        )
                        if (phones != null) {
                            if (phones.moveToFirst()) {
                                phoneNumber = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER))
                            }
                            phones.close()
                        }
                    }

                    contacts.add(Contact(id = id, name = name, phoneNumber = phoneNumber))
                } while (cursor.moveToNext())
            }
        } finally {
            cursor.close()
        }
        return contacts
    }
}
