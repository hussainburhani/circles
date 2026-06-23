package com.hussain.circles.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

enum class InviteType { CONTACT, CIRCLE }

@Entity(
    tableName = "event_invites",
    primaryKeys = ["eventId", "type", "referenceId"],
    foreignKeys = [
        ForeignKey(
            entity = Event::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("eventId")]
)
data class EventInvite(
    val eventId: Long,
    val type: InviteType,
    val referenceId: String,
    val displayName: String
)
