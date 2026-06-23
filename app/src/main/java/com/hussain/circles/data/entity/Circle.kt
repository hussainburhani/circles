package com.hussain.circles.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "circles")
data class Circle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
