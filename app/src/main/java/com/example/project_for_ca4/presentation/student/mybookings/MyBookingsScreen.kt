package com.example.project_for_ca4.presentation.student.mybookings

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_for_ca4.data.model.Booking
import com.example.project_for_ca4.presentation.components.BookingCard
import com.example.project_for_ca4.presentation.components.EmptyStateComposable
import com.example.project_for_ca4.ui.theme.PrimaryPurple

@Composable
fun MyBookingsScreen(
    bookings: List<Booking>,
    onCancelBooking: (String) -> Unit,
    onBookSlotClick: () -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var selectedTab by remember { mutableStateOf(Booking.STATUS_UPCOMING) }

    val filteredBookings = when (selectedTab) {
        Booking.STATUS_UPCOMING -> bookings.filter { it.status == Booking.STATUS_UPCOMING }
        Booking.STATUS_ACTIVE -> bookings.filter { it.status == Booking.STATUS_ACTIVE }
        Booking.STATUS_COMPLETED -> bookings.filter { it.status == Booking.STATUS_COMPLETED }
        Booking.STATUS_CANCELLED -> bookings.filter { it.status == Booking.STATUS_CANCELLED }
        else -> bookings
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
                        text = "My Laundry Bookings",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Manage and track your active and past reservations",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tabs
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    Booking.STATUS_UPCOMING to "Upcoming",
                    Booking.STATUS_ACTIVE to "Active",
                    Booking.STATUS_COMPLETED to "Completed",
                    Booking.STATUS_CANCELLED to "Cancelled"
                ).forEach { (status, label) ->
                    FilterChip(
                        selected = selectedTab == status,
                        onClick = { selectedTab = status },
                        label = { Text(text = label, fontSize = 12.sp) },
                        modifier = Modifier.padding(end = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredBookings.isEmpty()) {
                EmptyStateComposable(
                    title = "No ${selectedTab.lowercase().replaceFirstChar { it.uppercase() }} Bookings",
                    message = "You don't have any ${selectedTab.lowercase()} laundry slot reservations.",
                    actionText = if (selectedTab == Booking.STATUS_UPCOMING) "Book a Machine" else null,
                    onActionClick = if (selectedTab == Booking.STATUS_UPCOMING) onBookSlotClick else null
                )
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
