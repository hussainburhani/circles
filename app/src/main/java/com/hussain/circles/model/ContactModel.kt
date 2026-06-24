package com.hussain.circles.model

data class ContactModel(
    val id: String,
    val name: String,
    val phone: String = "",
    val photoUri: String? = null
)
