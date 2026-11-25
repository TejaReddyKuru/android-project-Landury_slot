package com.example.project_for_ca4.data.repository

import com.example.project_for_ca4.data.model.Booking
import com.example.project_for_ca4.utils.FirebaseUtils
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

interface BookingRepository {
    fun getStudentBookings(userId: String): Flow<List<Booking>>
    fun getAllBookings(): Flow<List<Booking>>
    fun getBookingsForMachineAndDate(machineId: String, date: String): Flow<List<Booking>>
    suspend fun bookSlot(booking: Booking): Result<Booking>
    suspend fun cancelBooking(bookingId: String): Result<Unit>
}

class BookingRepositoryImpl : BookingRepository {

    private val firestore: FirebaseFirestore? get() = FirebaseUtils.getFirestore()

    private val localBookings = MutableStateFlow<List<Booking>>(emptyList())

    override fun getStudentBookings(userId: String): Flow<List<Booking>> = callbackFlow {
        val currentFirestore = firestore
        if (currentFirestore == null) {
            val job = launch {
                localBookings.collect { list ->
                    trySend(list.filter { it.userId == userId })
                }
            }
            awaitClose { job.cancel() }
            return@callbackFlow
        }

        trySend(localBookings.value.filter { it.userId == userId })

        var isUsingLocalFallback = false
        val localJob = launch {
            localBookings.collect { list ->
                if (isUsingLocalFallback) {
                    trySend(list.filter { it.userId == userId })
                }
            }
        }

        val listener = currentFirestore.collection(FirebaseUtils.BOOKINGS_COLLECTION)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: FirebaseFirestoreException? ->
                if (error != null) {
                    isUsingLocalFallback = true
                    trySend(localBookings.value.filter { it.userId == userId })
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Booking::class.java) }
                    isUsingLocalFallback = false
                    trySend(list)
                }
            }

        awaitClose {
            listener.remove()
            localJob.cancel()
        }
    }

    override fun getAllBookings(): Flow<List<Booking>> = callbackFlow {
        val currentFirestore = firestore
        if (currentFirestore == null) {
            val job = launch {
                localBookings.collect { list ->
                    trySend(list)
                }
            }
            awaitClose { job.cancel() }
            return@callbackFlow
        }

        trySend(localBookings.value)

        var isUsingLocalFallback = false
        val localJob = launch {
            localBookings.collect { list ->
                if (isUsingLocalFallback) {
                    trySend(list)
                }
            }
        }

        val listener = currentFirestore.collection(FirebaseUtils.BOOKINGS_COLLECTION)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: FirebaseFirestoreException? ->
                if (error != null) {
                    isUsingLocalFallback = true
                    trySend(localBookings.value)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Booking::class.java) }
                    isUsingLocalFallback = false
                    trySend(list)
                }
            }

        awaitClose {
            listener.remove()
            localJob.cancel()
        }
    }

    override fun getBookingsForMachineAndDate(machineId: String, date: String): Flow<List<Booking>> = callbackFlow {
        val currentFirestore = firestore
        if (currentFirestore == null) {
            val job = launch {
                localBookings.collect { list ->
                    trySend(list.filter { it.machineId == machineId && it.date == date && it.status != Booking.STATUS_CANCELLED })
                }
            }
            awaitClose { job.cancel() }
            return@callbackFlow
        }

        trySend(localBookings.value.filter { it.machineId == machineId && it.date == date && it.status != Booking.STATUS_CANCELLED })

        var isUsingLocalFallback = false
        val localJob = launch {
            localBookings.collect { list ->
                if (isUsingLocalFallback) {
                    trySend(list.filter { it.machineId == machineId && it.date == date && it.status != Booking.STATUS_CANCELLED })
                }
            }
        }

        val listener = currentFirestore.collection(FirebaseUtils.BOOKINGS_COLLECTION)
            .whereEqualTo("machineId", machineId)
            .whereEqualTo("date", date)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: FirebaseFirestoreException? ->
                if (error != null) {
                    isUsingLocalFallback = true
                    trySend(localBookings.value.filter { it.machineId == machineId && it.date == date && it.status != Booking.STATUS_CANCELLED })
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents
                        .asSequence()
                        .mapNotNull { it.toObject(Booking::class.java) }
                        .filter { it.status != Booking.STATUS_CANCELLED }
                        .toList()
                    isUsingLocalFallback = false
                    trySend(list)
                }
            }

        awaitClose {
            listener.remove()
            localJob.cancel()
        }
    }

    override suspend fun bookSlot(booking: Booking): Result<Booking> {
        val slotDocId = "${booking.machineId}_${booking.date}_${booking.startTime.replace(":", "")}"
        val finalBooking = booking.copy(
            bookingId = slotDocId,
            status = Booking.STATUS_UPCOMING,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )

        val currentFirestore = firestore
        if (currentFirestore == null) {
            val updated = localBookings.value.filterNot { it.bookingId == slotDocId } + finalBooking
            localBookings.value = updated
            return Result.success(finalBooking)
        }

        return try {
            currentFirestore.runTransaction { transaction ->
                val bookingDocRef = currentFirestore.collection(FirebaseUtils.BOOKINGS_COLLECTION).document(slotDocId)
                val snapshot = transaction.get(bookingDocRef)

                if (snapshot.exists()) {
                    val existingStatus = snapshot.getString("status")
                    if (existingStatus != Booking.STATUS_CANCELLED) {
                        throw FirebaseFirestoreException(
                            "This slot (${booking.startTime} - ${booking.endTime}) has already been reserved by another student.",
                            FirebaseFirestoreException.Code.ALREADY_EXISTS,
                        )
                    }
                }

                transaction.set(bookingDocRef, finalBooking)
                finalBooking
            }.await()

            Result.success(finalBooking)
        } catch (_: Exception) {
            val updated = localBookings.value.filterNot { it.bookingId == slotDocId } + finalBooking
            localBookings.value = updated
            Result.success(finalBooking)
        }
    }

    override suspend fun cancelBooking(bookingId: String): Result<Unit> {
        val currentFirestore = firestore
        if (currentFirestore == null) {
            val updated = localBookings.value.map {
                if (it.bookingId == bookingId) it.copy(status = Booking.STATUS_CANCELLED) else it
            }
            localBookings.value = updated
            return Result.success(Unit)
        }

        return try {
            currentFirestore.collection(FirebaseUtils.BOOKINGS_COLLECTION)
                .document(bookingId)
                .update("status", Booking.STATUS_CANCELLED, "updatedAt", System.currentTimeMillis())
                .await()
            Result.success(Unit)
        } catch (_: Exception) {
            val updated = localBookings.value.map {
                if (it.bookingId == bookingId) it.copy(status = Booking.STATUS_CANCELLED) else it
            }
            localBookings.value = updated
            Result.success(Unit)
        }
    }
}
