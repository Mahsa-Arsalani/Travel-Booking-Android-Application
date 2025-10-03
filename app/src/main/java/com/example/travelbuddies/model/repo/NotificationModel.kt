package com.example.travelbuddies.model.repo

import com.example.travelbuddies.R


class NotificationModel {
    val notificationChips = mapOf(
        "last_minute" to R.string.last_minute_chip.toString(),
        "new_trip_buddy" to R.string.new_trip_buddy_chip.toString(),
        "canceled_trip" to R.string.cancelled_trip_chip.toString(),
        "edited_trip" to R.string.edited_trip_chip.toString(),
        "new_buddy_review" to R.string.new_buddy_review_chip.toString(),
        "new_trip_review" to R.string.new_trip_review_chip.toString(),
        "application_status_update" to R.string.application_status_update_chip.toString()
    )
}