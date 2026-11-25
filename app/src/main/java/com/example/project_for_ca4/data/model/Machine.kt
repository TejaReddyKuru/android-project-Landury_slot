package com.example.project_for_ca4.data.model

data class Machine(
    val machineId: String = "",
    val machineName: String = "",
    val hostelBlock: String = "Block A",
    val laundryRoom: String = "Floor 1 - Room 101",
    val machineType: String = "Front Load Washer",
    val capacity: Int = 7, // in kg
    val status: String = STATUS_AVAILABLE, // AVAILABLE, OCCUPIED, MAINTENANCE, OFFLINE
    val maintenanceMessage: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_AVAILABLE = "AVAILABLE"
        const val STATUS_OCCUPIED = "OCCUPIED"
        const val STATUS_MAINTENANCE = "MAINTENANCE"
        const val STATUS_OFFLINE = "OFFLINE"
    }

    val isAvailable: Boolean get() = status == STATUS_AVAILABLE && isActive
}
