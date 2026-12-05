package com.example.camerarental

object Constants {

    // Intent keys: use these everywhere so keys always match
    const val EXTRA_CAMERA_ID = "camera_id"
    const val EXTRA_START_DATE = "start_date"   // yyyy-MM-dd
    const val EXTRA_END_DATE = "end_date"       // yyyy-MM-dd
    const val EXTRA_DAYS = "rental_days"
    const val EXTRA_TOTAL_PRICE = "total_price"
    const val EXTRA_BOOKING_ID = "booking_id"

    // Catalogue filters (sent from Home)
    const val EXTRA_CATEGORY = "category_keyword"
    const val EXTRA_SEARCH = "search_text"

    // Notification channels
    const val CHANNEL_BOOKING = "booking_channel"
    const val CHANNEL_UPDATES = "rental_updates_channel"
}