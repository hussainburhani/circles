package com.hussain.circles.data.dao

import androidx.room.*
import com.hussain.circles.data.entity.Event
import com.hussain.circles.data.entity.EventInvite
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY dateTime ASC")
    fun getAllEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE id = :id")
    fun getEventById(id: Long): Flow<Event?>

    @Query("SELECT * FROM event_invites WHERE eventId = :eventId")
    fun getInvitesForEvent(eventId: Long): Flow<List<EventInvite>>

    @Insert
    suspend fun insertEvent(event: Event): Long

    @Update
    suspend fun updateEvent(event: Event)

    @Delete
    suspend fun deleteEvent(event: Event)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvite(invite: EventInvite)

    @Delete
    suspend fun deleteInvite(invite: EventInvite)

    @Query("DELETE FROM event_invites WHERE eventId = :eventId")
    suspend fun deleteAllInvitesForEvent(eventId: Long)
}
