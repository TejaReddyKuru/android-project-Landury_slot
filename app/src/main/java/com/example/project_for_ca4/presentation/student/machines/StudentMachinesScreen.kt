package com.example.project_for_ca4.presentation.student.machines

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_for_ca4.data.model.Machine
import com.example.project_for_ca4.presentation.components.EmptyStateComposable
import com.example.project_for_ca4.presentation.components.MachineCard
import com.example.project_for_ca4.ui.theme.PrimaryPurple

@Composable
fun StudentMachinesScreen(
    machines: List<Machine>,
    onBookMachine: (String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredMachines = when (selectedFilter) {
        "AVAILABLE" -> machines.filter { it.status == Machine.STATUS_AVAILABLE }
        "OCCUPIED" -> machines.filter { it.status == Machine.STATUS_OCCUPIED }
        "MAINTENANCE" -> machines.filter { it.status == Machine.STATUS_MAINTENANCE }
        else -> machines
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
                        text = "Washing Machines",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Real-time availability status",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Filters
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("ALL" to "All", "AVAILABLE" to "Available", "OCCUPIED" to "Occupied", "MAINTENANCE" to "Maintenance").forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(text = label, fontSize = 12.sp) },
                        modifier = Modifier.padding(end = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = androidx.compose.ui.graphics.Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredMachines.isEmpty()) {
                EmptyStateComposable(
                    title = "No Machines Found",
                    message = "No washing machines match the selected filter '$selectedFilter'."
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredMachines, key = { it.machineId }) { machine ->
                        MachineCard(
                            machine = machine,
                            onBookClick = { onBookMachine(machine.machineId) }
                        )
                    }
                }
            }
        }
    }
}
