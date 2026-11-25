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
        } catch (e: Exception) {
            false
        }
    }

    fun getAuth(): FirebaseAuth? {
        return try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    fun getFirestore(): FirebaseFirestore? {
        return try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }
}
