package com.example.project_for_ca4.data.repository

import com.example.project_for_ca4.data.model.Machine
import com.example.project_for_ca4.utils.FirebaseUtils
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

interface MachineRepository {
    fun getMachines(): Flow<List<Machine>>
    suspend fun addMachine(machine: Machine): Result<Unit>
    suspend fun updateMachine(machine: Machine): Result<Unit>
    suspend fun deleteMachine(machineId: String): Result<Unit>
    suspend fun updateMachineStatus(machineId: String, status: String, maintenanceMessage: String = ""): Result<Unit>
}

class MachineRepositoryImpl : MachineRepository {

    private val firestore: FirebaseFirestore? get() = FirebaseUtils.getFirestore()

    private val defaultSampleMachines = listOf(
        Machine(
            machineId = "WM-01",
            machineName = "Washing Machine 01",
            hostelBlock = "Block A",
            laundryRoom = "Floor 1 - Room 101",
            machineType = "Front Load Washer",
            capacity = 7,
            status = Machine.STATUS_AVAILABLE,
        ),
        Machine(
            machineId = "WM-02",
            machineName = "Washing Machine 02",
            hostelBlock = "Block A",
            laundryRoom = "Floor 1 - Room 101",
            machineType = "Front Load Washer",
            capacity = 8,
            status = Machine.STATUS_AVAILABLE,
        ),
        Machine(
            machineId = "WM-03",
            machineName = "Washing Machine 03",
            hostelBlock = "Block A",
            laundryRoom = "Floor 2 - Room 201",
            machineType = "Top Load Washer",
            capacity = 7,
            status = Machine.STATUS_OCCUPIED,
        ),
        Machine(
            machineId = "WM-04",
            machineName = "Washing Machine 04",
            hostelBlock = "Block B",
            laundryRoom = "Floor 1 - Room 102",
            machineType = "Front Load Washer",
            capacity = 10,
            status = Machine.STATUS_AVAILABLE,
        ),
        Machine(
            machineId = "DR-01",
            machineName = "Dryer Machine 01",
            hostelBlock = "Block A",
            laundryRoom = "Floor 1 - Room 101",
            machineType = "Front Load Dryer",
            capacity = 8,
            status = Machine.STATUS_AVAILABLE,
        ),
    )

    private val localMachines = MutableStateFlow(defaultSampleMachines)

    override fun getMachines(): Flow<List<Machine>> = callbackFlow {
        val currentFirestore = firestore
        if (currentFirestore == null) {
            val job = launch {
                localMachines.collect { machines ->
                    trySend(machines)
                }
            }
            awaitClose { job.cancel() }
            return@callbackFlow
        }

        trySend(localMachines.value)

        var isUsingLocalFallback = true
        val localJob = launch {
            localMachines.collect { localList ->
                if (isUsingLocalFallback) {
                    trySend(localList)
                }
            }
        }

        val listenerRegistration = currentFirestore.collection(FirebaseUtils.MACHINES_COLLECTION)
            .addSnapshotListener { snapshot: QuerySnapshot?, error: FirebaseFirestoreException? ->
                if (error != null) {
                    isUsingLocalFallback = true
                    trySend(localMachines.value)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val remoteMachines = snapshot.documents.mapNotNull { doc: DocumentSnapshot ->
                        doc.toObject(Machine::class.java)
                    }
                    if (remoteMachines.isEmpty()) {
                        isUsingLocalFallback = true
                        trySend(localMachines.value)
                    } else {
                        val mergedList = localMachines.value.toMutableList()
                        remoteMachines.forEach { remote ->
                            val index = mergedList.indexOfFirst { it.machineId == remote.machineId }
                            if (index >= 0) {
                                mergedList[index] = remote
                            } else {
                                mergedList.add(remote)
                            }
                        }
                        localMachines.value = mergedList
                        isUsingLocalFallback = false
                        trySend(mergedList)
                    }
                }
            }

        awaitClose {
            listenerRegistration.remove()
            localJob.cancel()
        }
    }

    override suspend fun addMachine(machine: Machine): Result<Unit> {
        val updated = localMachines.value.filterNot { it.machineId == machine.machineId } + machine
        localMachines.value = updated

        val currentFirestore = firestore ?: return Result.success(Unit)

        return try {
            currentFirestore.collection(FirebaseUtils.MACHINES_COLLECTION)
                .document(machine.machineId)
                .set(machine)
                .await()
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun updateMachine(machine: Machine): Result<Unit> {
        val updated = localMachines.value.map { if (it.machineId == machine.machineId) machine else it }
        localMachines.value = updated

        val currentFirestore = firestore ?: return Result.success(Unit)

        return try {
            currentFirestore.collection(FirebaseUtils.MACHINES_COLLECTION)
                .document(machine.machineId)
                .set(machine)
                .await()
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun deleteMachine(machineId: String): Result<Unit> {
        val updated = localMachines.value.filterNot { it.machineId == machineId }
        localMachines.value = updated

        val currentFirestore = firestore ?: return Result.success(Unit)

        return try {
            currentFirestore.collection(FirebaseUtils.MACHINES_COLLECTION)
                .document(machineId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun updateMachineStatus(
        machineId: String,
        status: String,
        maintenanceMessage: String,
    ): Result<Unit> {
        val updated = localMachines.value.map {
            if (it.machineId == machineId) {
                it.copy(status = status, maintenanceMessage = maintenanceMessage)
            } else it
        }
        localMachines.value = updated

        val currentFirestore = firestore ?: return Result.success(Unit)

        return try {
            val updates = mapOf<String, Any>(
                "status" to status,
                "maintenanceMessage" to maintenanceMessage,
            )
            currentFirestore.collection(FirebaseUtils.MACHINES_COLLECTION)
                .document(machineId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }
}
