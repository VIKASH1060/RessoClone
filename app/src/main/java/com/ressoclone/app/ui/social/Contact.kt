package com.ressoclone.app.ui.social


data class Contact(
    val id: String,
    val name: String,
    val phoneNumber: String? = null,
    val email: String? = null,
    val isOnResso: Boolean = false,
    val avatarUrl: String? = null
)
