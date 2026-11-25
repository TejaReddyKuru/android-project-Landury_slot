package com.example.project_for_ca4.data.repository

import com.example.project_for_ca4.data.model.LaundryConfig
import com.example.project_for_ca4.utils.FirebaseUtils
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface SettingsRepository {
    fun getLaundryConfig(): Flow<LaundryConfig>
    suspend fun updateLaundryConfig(config: LaundryConfig): Result<Unit>
}

class SettingsRepositoryImpl : SettingsRepository {

    private val firestore: FirebaseFirestore? get() = FirebaseUtils.getFirestore()

    override fun getLaundryConfig(): Flow<LaundryConfig> = callbackFlow {
        val currentFirestore = firestore ?: run {
            trySend(LaundryConfig())
            awaitClose { }
            return@callbackFlow
        }

        val listener = currentFirestore.collection(FirebaseUtils.SETTINGS_COLLECTION)
            .document(FirebaseUtils.SETTINGS_DOC_ID)
            .addSnapshotListener { snapshot, error ->
                if ((error != null) || (snapshot == null) || (!snapshot.exists())) {
                    trySend(LaundryConfig())
                    return@addSnapshotListener
                }
                val config = snapshot.toObject(LaundryConfig::class.java) ?: LaundryConfig()
                trySend(config)
            }

        awaitClose { listener.remove() }
    }

    override suspend fun updateLaundryConfig(config: LaundryConfig): Result<Unit> {
        val currentFirestore = firestore ?: return Result.failure(Exception("Firebase is not initialized"))

        return try {
            currentFirestore.collection(FirebaseUtils.SETTINGS_COLLECTION)
                .document(FirebaseUtils.SETTINGS_DOC_ID)
                .set(config)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
