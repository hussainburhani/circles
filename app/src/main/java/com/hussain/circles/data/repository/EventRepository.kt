package com.hussain.circles.data.repository

import com.hussain.circles.data.dao.EventDao
import com.hussain.circles.data.entity.Event
import com.hussain.circles.data.entity.EventInvite
import kotlinx.coroutines.flow.Flow

class EventRepository(private val dao: EventDao) {
    fun getAllEvents(): Flow<List<Event>> = dao.getAllEvents()
    fun getEventById(id: Long): Flow<Event?> = dao.getEventById(id)
    fun getInvitesForEvent(id: Long): Flow<List<EventInvite>> = dao.getInvitesForEvent(id)

    suspend fun createEvent(event: Event, invites: List<EventInvite>): Long {
        val id = dao.insertEvent(event)
        invites.forEach { dao.insertInvite(it.copy(eventId = id)) }
        return id
    }

    suspend fun updateEvent(event: Event) = dao.updateEvent(event)
    suspend fun deleteEvent(event: Event) = dao.deleteEvent(event)
}
