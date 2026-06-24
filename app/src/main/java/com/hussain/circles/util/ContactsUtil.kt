package com.hussain.circles.util

import android.content.Context
import android.provider.ContactsContract
import com.hussain.circles.model.ContactModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun loadContacts(context: Context): List<ContactModel> = withContext(Dispatchers.IO) {
    val seen = mutableSetOf<String>()
    val contacts = mutableListOf<ContactModel>()
    context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
        ),
        null, null,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
    )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
        val nameCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val phoneCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val photoCol = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)
        while (cursor.moveToNext()) {
            val id = cursor.getString(idCol) ?: continue
            if (seen.add(id)) {
                contacts += ContactModel(
                    id = id,
                    name = cursor.getString(nameCol) ?: "",
                    phone = cursor.getString(phoneCol) ?: "",
                    photoUri = cursor.getString(photoCol)
                )
            }
        }
    }
    contacts
}
