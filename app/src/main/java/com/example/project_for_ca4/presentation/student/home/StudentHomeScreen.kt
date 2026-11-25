package com.example.project_for_ca4.presentation.student.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_for_ca4.data.model.Booking
import com.example.project_for_ca4.data.model.Machine
import com.example.project_for_ca4.data.model.User
import com.example.project_for_ca4.presentation.components.BookingCard
import com.example.project_for_ca4.presentation.components.MachineCard
import com.example.project_for_ca4.presentation.components.PrimaryButton
import com.example.project_for_ca4.presentation.components.StatCard
import com.example.project_for_ca4.ui.theme.PrimaryPurple
import com.example.project_for_ca4.ui.theme.StatusError
import com.example.project_for_ca4.ui.theme.StatusSuccess
import com.example.project_for_ca4.ui.theme.StatusWarning
import java.util.Calendar

@Composable
fun StudentHomeScreen(
    user: User,
    machines: List<Machine>,
    userBookings: List<Booking>,
    onBookSlotClick: (String?) -> Unit,
    onCancelBooking: (String) -> Unit,
    onViewAllMachines: () -> Unit
) {
    val totalMachines = machines.size
    val availableCount = machines.count { it.status == Machine.STATUS_AVAILABLE }
    val occupiedCount = machines.count { it.status == Machine.STATUS_OCCUPIED }
    val maintenanceCount = machines.count { it.status == Machine.STATUS_MAINTENANCE }

    val upcomingBooking = userBookings.firstOrNull { it.status == Booking.STATUS_UPCOMING || it.status == Booking.STATUS_ACTIVE }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryPurple.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPurple
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "$greeting,",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = user.name.ifEmpty { "Student" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Booking Banner Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryPurple)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Reserve Your Laundry Machine",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Avoid wait times. Book an available slot in advance for your hostel block.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryButton(
                        text = "Book a Laundry Slot",
                        onClick = { onBookSlotClick(null) },
                        icon = Icons.Filled.ArrowForward,
                        modifier = Modifier.height(46.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Stats Grid
            Text(
                text = "Live Availability Stats",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "Available",
                    value = "$availableCount",
                    icon = Icons.Filled.CheckCircle,
                    iconBgColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                StatCard(
                    title = "Occupied",
                    value = "$occupiedCount",
                    icon = Icons.Filled.Schedule,
                    iconBgColor = StatusError,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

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
                    title = "Maintenance",
                    value = "$maintenanceCount",
                    icon = Icons.Filled.Build,
                    iconBgColor = StatusWarning,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Upcoming Booking Section
            if (upcomingBooking != null) {
                Text(
                    text = "Your Next Booking",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                BookingCard(
                    booking = upcomingBooking,
                    onCancelClick = { onCancelBooking(upcomingBooking.bookingId) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Quick Machine List Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Machines in ${user.hostelBlock.ifEmpty { "Hostel" }}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "See All",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryPurple,
                    modifier = Modifier.clickable { onViewAllMachines() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            machines.take(3).forEach { machine ->
                MachineCard(
                    machine = machine,
                    onBookClick = { onBookSlotClick(machine.machineId) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
