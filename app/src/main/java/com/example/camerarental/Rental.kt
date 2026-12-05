package com.example.camerarental

data class Rental(
    val id: Int,
    val userId: Int,
    val referenceNumber: String,
    val cameraId: Int,
    val cameraName: String,
    val cameraCategory: String,
    val customerName: String,
    val phone: String,
    val email: String,
    val startDate: String,   // yyyy-MM-dd
    val endDate: String,     // yyyy-MM-dd
    val days: Int,
    val dailyPrice: Double,
    val totalPrice: Double,
    var status: String
) {
    companion object {
        const val STATUS_CONFIRMED = "Confirmed"
        const val STATUS_ONGOING = "Ongoing"
        const val STATUS_COMPLETED = "Completed"
        const val STATUS_CANCELLED = "Cancelled"
    }
}