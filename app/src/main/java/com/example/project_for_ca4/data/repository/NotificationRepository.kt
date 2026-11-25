package com.example.project_for_ca4.data.repository

import com.example.project_for_ca4.data.model.NotificationModel
import com.example.project_for_ca4.utils.FirebaseUtils
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface NotificationRepository {
    fun getUserNotifications(userId: String): Flow<List<NotificationModel>>
    suspend fun sendNotification(notification: NotificationModel): Result<Unit>
    suspend fun markAsRead(notificationId: String): Result<Unit>
}

class NotificationRepositoryImpl : NotificationRepository {

    private val firestore: FirebaseFirestore? get() = FirebaseUtils.getFirestore()

    override fun getUserNotifications(userId: String): Flow<List<NotificationModel>> = callbackFlow {
        val currentFirestore = firestore ?: run {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = currentFirestore.collection(FirebaseUtils.NOTIFICATIONS_COLLECTION)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc -> doc.toObject(NotificationModel::class.java) }
                    trySend(list)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun sendNotification(notification: NotificationModel): Result<Unit> {
        val currentFirestore = firestore ?: return Result.failure(Exception("Firebase is not initialized"))
        val finalNotification = if (notification.notificationId.isEmpty()) {
            notification.copy(notificationId = "notif_" + System.currentTimeMillis())
        } else notification

        return try {
            currentFirestore.collection(FirebaseUtils.NOTIFICATIONS_COLLECTION)
                .document(finalNotification.notificationId)
                .set(finalNotification)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        val currentFirestore = firestore ?: return Result.failure(Exception("Firebase is not initialized"))

        return try {
            currentFirestore.collection(FirebaseUtils.NOTIFICATIONS_COLLECTION)
                .document(notificationId)
                .update("isRead", true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
