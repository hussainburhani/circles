package com.hussain.circles.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "circle_members",
    primaryKeys = ["circleId", "contactId"],
    foreignKeys = [
        ForeignKey(
            entity = Circle::class,
            parentColumns = ["id"],
            childColumns = ["circleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("circleId")]
)
data class CircleMember(
    val circleId: Long,
    val contactId: String,
    val contactName: String,
    val contactPhone: String = "",
    val contactPhotoUri: String? = null
)
