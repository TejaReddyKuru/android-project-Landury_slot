package com.example.project_for_ca4.data.model

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val userName: String = "",
    val studentId: String = "",
    val machineId: String = "",
    val machineName: String = "",
    val date: String = "", // Format: YYYY-MM-DD
    val startTime: String = "", // Format: HH:mm (e.g. 08:00)
    val endTime: String = "", // Format: HH:mm (e.g. 09:00)
    val status: String = STATUS_UPCOMING, // UPCOMING, ACTIVE, COMPLETED, CANCELLED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_UPCOMING = "UPCOMING"
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_CANCELLED = "CANCELLED"
    }

    val isCancellable: Boolean get() = status == STATUS_UPCOMING || status == STATUS_ACTIVE
}
