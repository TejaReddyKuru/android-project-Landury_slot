package com.example.project_for_ca4.utils

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseUtils {

    const val USERS_COLLECTION = "users"
    const val MACHINES_COLLECTION = "machines"
    const val BOOKINGS_COLLECTION = "bookings"
    const val NOTIFICATIONS_COLLECTION = "notifications"
    const val SETTINGS_COLLECTION = "settings"
    const val SETTINGS_DOC_ID = "laundry_config"

    fun isFirebaseInitialized(): Boolean {
        return try {
            FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty() &&
                    FirebaseAuth.getInstance() != null
        } catch (_: Exception) {
            false
        }
    }

    fun getAuth(): FirebaseAuth? {
        return try {
            FirebaseAuth.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    fun getFirestore(): FirebaseFirestore? {
        return try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }

    fun seedInitialFirestoreData() {
        val firestore = getFirestore() ?: return

        // 1. Seed Machines
        val machines = listOf(
            mapOf(
                "machineId" to "WM-01",
                "machineName" to "Washing Machine 01",
                "hostelBlock" to "Block A",
                "laundryRoom" to "Floor 1 - Room 101",
                "machineType" to "Front Load Washer",
                "capacity" to 7,
                "status" to "AVAILABLE",
                "maintenanceMessage" to "",
                "isActive" to true,
                "createdAt" to System.currentTimeMillis(),
            ),
            mapOf(
                "machineId" to "WM-02",
                "machineName" to "Washing Machine 02",
                "hostelBlock" to "Block A",
                "laundryRoom" to "Floor 1 - Room 101",
                "machineType" to "Front Load Washer",
                "capacity" to 8,
                "status" to "AVAILABLE",
                "maintenanceMessage" to "",
                "isActive" to true,
                "createdAt" to System.currentTimeMillis(),
            ),
            mapOf(
                "machineId" to "WM-03",
                "machineName" to "Washing Machine 03",
                "hostelBlock" to "Block A",
                "laundryRoom" to "Floor 2 - Room 201",
                "machineType" to "Top Load Washer",
                "capacity" to 7,
                "status" to "OCCUPIED",
                "maintenanceMessage" to "",
                "isActive" to true,
                "createdAt" to System.currentTimeMillis(),
            ),
            mapOf(
                "machineId" to "WM-04",
                "machineName" to "Washing Machine 04",
                "hostelBlock" to "Block B",
                "laundryRoom" to "Floor 1 - Room 102",
                "machineType" to "Front Load Washer",
                "capacity" to 10,
                "status" to "AVAILABLE",
                "maintenanceMessage" to "",
                "isActive" to true,
                "createdAt" to System.currentTimeMillis(),
            ),
            mapOf(
                "machineId" to "DR-01",
                "machineName" to "Dryer Machine 01",
                "hostelBlock" to "Block A",
                "laundryRoom" to "Floor 1 - Room 101",
                "machineType" to "Front Load Dryer",
                "capacity" to 8,
                "status" to "AVAILABLE",
                "maintenanceMessage" to "",
                "isActive" to true,
                "createdAt" to System.currentTimeMillis(),
            ),
        )

        machines.forEach { m ->
            val mId = m["machineId"] as String
            firestore.collection(MACHINES_COLLECTION).document(mId).set(m)
        }

        // 2. Seed Settings
        val settings = mapOf(
            "openingTime" to "06:00",
            "closingTime" to "22:00",
            "maxBookingsPerDay" to 2,
            "cancellationDeadlineMinutes" to 15,
        )
        firestore.collection(SETTINGS_COLLECTION).document(SETTINGS_DOC_ID).set(settings)

        // 3. Seed Admin User
        val adminUser = mapOf(
            "uid" to "hardcoded_admin_001",
            "name" to "System Administrator",
            "email" to "admin@laundryslot.com",
            "role" to "ADMIN",
        )
        firestore.collection(USERS_COLLECTION).document("hardcoded_admin_001").set(adminUser)
    }
}
