package com.example.camerarental

data class AppNotification(
    val id: Int,
    val bookingId: Int,
    val title: String,
    val message: String,
    val createdAt: String,
    val isRead: Boolean
)