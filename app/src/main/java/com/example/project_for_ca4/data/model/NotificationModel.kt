package com.example.project_for_ca4.data.model

data class NotificationModel(
    val notificationId: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = TYPE_INFO, // BOOKING_SUCCESS, UPCOMING_REMINDER, CANCELLATION, MAINTENANCE, INFO
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_BOOKING_SUCCESS = "BOOKING_SUCCESS"
        const val TYPE_UPCOMING_REMINDER = "UPCOMING_REMINDER"
        const val TYPE_CANCELLATION = "CANCELLATION"
        const val TYPE_MAINTENANCE = "MAINTENANCE"
        const val TYPE_INFO = "INFO"
    }
}
