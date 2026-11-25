package com.example.project_for_ca4.presentation.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_for_ca4.data.model.Booking
import com.example.project_for_ca4.data.model.LaundryConfig
import com.example.project_for_ca4.data.model.Machine
import com.example.project_for_ca4.presentation.components.BookingCard
import com.example.project_for_ca4.presentation.components.EmptyStateComposable
import com.example.project_for_ca4.presentation.components.PrimaryButton
import com.example.project_for_ca4.presentation.components.StatCard
import com.example.project_for_ca4.presentation.components.StatusBadge
import com.example.project_for_ca4.presentation.components.StyledTextField
import com.example.project_for_ca4.ui.theme.PrimaryPurple
import com.example.project_for_ca4.ui.theme.StatusError
import com.example.project_for_ca4.ui.theme.StatusSuccess
import com.example.project_for_ca4.ui.theme.StatusWarning

@Composable
fun AdminDashboardScreen(
    machines: List<Machine>,
    allBookings: List<Booking>,
    onNavigateToMachines: () -> Unit,
    onNavigateToBookings: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAnalytics: () -> Unit
) {
    val totalMachines = machines.size
    val availableMachines = machines.count { it.status == Machine.STATUS_AVAILABLE }
    val occupiedMachines = machines.count { it.status == Machine.STATUS_OCCUPIED }
    val maintenanceMachines = machines.count { it.status == Machine.STATUS_MAINTENANCE }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Admin Control Center",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Hostel laundry system overview & operations",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Stats grid
            Row(modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Total Machines",
                    value = "$totalMachines",
                    icon = Icons.Filled.LocalLaundryService,
                    iconBgColor = PrimaryPurple,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                StatCard(
                    title = "Available",
                    value = "$availableMachines",
                    icon = Icons.Filled.CheckCircle,
                    iconBgColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Occupied",
                    value = "$occupiedMachines",
                    icon = Icons.Filled.Event,
                    iconBgColor = StatusError,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                StatCard(
                    title = "Maintenance",
                    value = "$maintenanceMachines",
                    icon = Icons.Filled.Build,
                    iconBgColor = StatusWarning,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Admin Quick Modules",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                AdminModuleCard(
                    title = "Manage Machines",
                    subtitle = "Add, edit, status",
                    icon = Icons.Filled.LocalLaundryService,
                    onClick = onNavigateToMachines,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                AdminModuleCard(
                    title = "All Bookings",
                    subtitle = "View & cancel",
                    icon = Icons.Filled.Event,
                    onClick = onNavigateToBookings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                AdminModuleCard(
                    title = "Hostel Settings",
                    subtitle = "Hours & rules",
                    icon = Icons.Filled.Settings,
                    onClick = onNavigateToSettings,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                AdminModuleCard(
                    title = "Analytics",
                    subtitle = "Utilization trends",
                    icon = Icons.Filled.Analytics,
                    onClick = onNavigateToAnalytics,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recent Bookings Overview
            Text(
                text = "Recent Reservations",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (allBookings.isEmpty()) {
                EmptyStateComposable(title = "No Bookings", message = "No laundry reservations in system.")
            } else {
                allBookings.take(4).forEach { booking ->
                    BookingCard(booking = booking)
                }
            }
        }
    }
}

@Composable
fun AdminMachinesScreen(
    machines: List<Machine>,
    onAddMachine: (Machine) -> Unit,
    onUpdateMachine: (Machine) -> Unit,
    onDeleteMachine: (String) -> Unit,
    onUpdateStatus: (String, String, String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedMachineToEdit by remember { mutableStateOf<Machine?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBackClick != null) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column {
                        Text(
                            text = "Machine Management",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Add, edit, or set machine status",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add Machine",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Machine",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(machines, key = { it.machineId }) { machine ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = machine.machineName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${machine.machineId} • ${machine.hostelBlock} • ${machine.laundryRoom}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(status = machine.status)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { selectedMachineToEdit = machine },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Edit",
                                            tint = PrimaryPurple,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteMachine(machine.machineId) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete",
                                            tint = StatusError,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Status buttons row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    Triple(Machine.STATUS_AVAILABLE, "Available", StatusSuccess),
                                    Triple(Machine.STATUS_OCCUPIED, "Occupied", StatusError),
                                    Triple(Machine.STATUS_MAINTENANCE, "Maintenance", StatusWarning)
                                ).forEach { (statusKey, label, color) ->
                                    val isSelected = machine.status == statusKey
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) color.copy(alpha = 0.2f) else Color.Transparent)
                                            .border(1.dp, if (isSelected) color else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                            .clickable {
                                                onUpdateStatus(
                                                    machine.machineId,
                                                    statusKey,
                                                    if (statusKey == Machine.STATUS_MAINTENANCE) "Under Maintenance" else ""
                                                )
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || selectedMachineToEdit != null) {
        val editing = selectedMachineToEdit
        var mId by remember { mutableStateOf(editing?.machineId ?: "WM-0${machines.size + 1}") }
        var mName by remember { mutableStateOf(editing?.machineName ?: "") }
        var mBlock by remember { mutableStateOf(editing?.hostelBlock ?: "Block A") }
        var mRoom by remember { mutableStateOf(editing?.laundryRoom ?: "Floor 1 - Room 101") }
        var mCapacity by remember { mutableStateOf(editing?.capacity?.toString() ?: "7") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false; selectedMachineToEdit = null },
            title = { Text(text = if (editing != null) "Edit Machine" else "Add New Washing Machine", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    StyledTextField(value = mId, onValueChange = { mId = it }, label = "Machine ID (e.g. WM-07)")
                    Spacer(modifier = Modifier.height(8.dp))
                    StyledTextField(value = mName, onValueChange = { mName = it }, label = "Machine Name")
                    Spacer(modifier = Modifier.height(8.dp))
                    StyledTextField(value = mBlock, onValueChange = { mBlock = it }, label = "Hostel Block")
                    Spacer(modifier = Modifier.height(8.dp))
                    StyledTextField(value = mRoom, onValueChange = { mRoom = it }, label = "Laundry Room Location")
                    Spacer(modifier = Modifier.height(8.dp))
                    StyledTextField(value = mCapacity, onValueChange = { mCapacity = it }, label = "Capacity (kg)")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val cap = mCapacity.toIntOrNull() ?: 7
                    val m = Machine(
                        machineId = mId,
                        machineName = mName.ifEmpty { "Washing Machine $mId" },
                        hostelBlock = mBlock,
                        laundryRoom = mRoom,
                        capacity = cap,
                        status = editing?.status ?: Machine.STATUS_AVAILABLE
                    )
                    if (editing != null) onUpdateMachine(m) else onAddMachine(m)
                    showAddDialog = false
                    selectedMachineToEdit = null
                }) {
                    Text(text = "Save", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; selectedMachineToEdit = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
fun AdminBookingsScreen(
    bookings: List<Booking>,
    onCancelBooking: (String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredBookings = bookings.filter {
        it.userName.contains(searchQuery, ignoreCase = true) ||
                it.studentId.contains(searchQuery, ignoreCase = true) ||
                it.machineId.contains(searchQuery, ignoreCase = true) ||
                it.bookingId.contains(searchQuery, ignoreCase = true)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = "All Reservations",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Search and manage student laundry bookings",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            StyledTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Search by student name, ID or machine",
                leadingIcon = Icons.Filled.Search
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredBookings.isEmpty()) {
                EmptyStateComposable(title = "No Bookings Found", message = "No reservations match your search query.")
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredBookings, key = { it.bookingId }) { booking ->
                        BookingCard(
                            booking = booking,
                            onCancelClick = if (booking.isCancellable) {
                                { onCancelBooking(booking.bookingId) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsScreen(
    config: LaundryConfig,
    onSaveConfig: (LaundryConfig) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var openingTime by remember { mutableStateOf(config.openingTime) }
    var closingTime by remember { mutableStateOf(config.closingTime) }
    var maxBookings by remember { mutableStateOf(config.maxBookingsPerDay.toString()) }
    var deadlineMins by remember { mutableStateOf(config.cancellationDeadlineMinutes.toString()) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = "Laundry Operating Config",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Set operating hours, limits and cancellation policies",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            StyledTextField(value = openingTime, onValueChange = { openingTime = it }, label = "Opening Time (e.g. 06:00)")
            Spacer(modifier = Modifier.height(12.dp))
            StyledTextField(value = closingTime, onValueChange = { closingTime = it }, label = "Closing Time (e.g. 22:00)")
            Spacer(modifier = Modifier.height(12.dp))
            StyledTextField(value = maxBookings, onValueChange = { maxBookings = it }, label = "Max Bookings Per Student / Day")
            Spacer(modifier = Modifier.height(12.dp))
            StyledTextField(value = deadlineMins, onValueChange = { deadlineMins = it }, label = "Cancellation Deadline (Minutes)")

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Save Configuration",
                onClick = {
                    val updated = config.copy(
                        openingTime = openingTime,
                        closingTime = closingTime,
                        maxBookingsPerDay = maxBookings.toIntOrNull() ?: 2,
                        cancellationDeadlineMinutes = deadlineMins.toIntOrNull() ?: 15
                    )
                    onSaveConfig(updated)
                }
            )
        }
    }
}

@Composable
fun AdminAnalyticsScreen(
    machines: List<Machine>,
    bookings: List<Booking>,
    onBackClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = "Laundry Room Analytics",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Machine utilization and slot demand metrics",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            machines.forEach { m ->
                val mBookings = bookings.count { it.machineId == m.machineId }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = m.machineName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(text = "${m.machineId} • ${m.hostelBlock}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(text = "$mBookings Reservations", fontWeight = FontWeight.Bold, color = PrimaryPurple, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminModuleCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PrimaryPurple.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryPurple)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
