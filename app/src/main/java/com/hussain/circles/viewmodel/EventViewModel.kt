package com.hussain.circles.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hussain.circles.CirclesApp
import com.hussain.circles.data.entity.Event
import com.hussain.circles.data.entity.EventInvite
import com.hussain.circles.data.entity.InviteType
import com.hussain.circles.data.repository.EventRepository
import com.hussain.circles.model.ContactModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EventViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = EventRepository((application as CirclesApp).database.eventDao())

    val events: StateFlow<List<Event>> = repo.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getInvitesForEvent(eventId: Long): Flow<List<EventInvite>> =
        repo.getInvitesForEvent(eventId)

    fun getEventById(eventId: Long): Flow<Event?> =
        repo.getEventById(eventId)

    fun createEvent(
        name: String,
        description: String,
        location: String,
        dateTime: Long,
        latitude: Double,
        longitude: Double,
        contacts: List<ContactModel>,
        circles: List<Pair<Long, String>>
    ) {
        viewModelScope.launch {
            val event = Event(
                name = name,
                description = description,
                location = location,
                latitude = latitude,
                longitude = longitude,
                dateTime = dateTime
            )
            val invites = mutableListOf<EventInvite>()
            contacts.forEach {
                invites += EventInvite(eventId = 0, type = InviteType.CONTACT, referenceId = it.id, displayName = it.name)
            }
            circles.forEach { (id, circleName) ->
                invites += EventInvite(eventId = 0, type = InviteType.CIRCLE, referenceId = id.toString(), displayName = circleName)
            }
            repo.createEvent(event, invites)
        }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch { repo.deleteEvent(event) }
    }
}
