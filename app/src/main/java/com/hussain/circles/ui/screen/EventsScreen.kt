package com.hussain.circles.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hussain.circles.data.entity.Event
import com.hussain.circles.viewmodel.EventViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    viewModel: EventViewModel,
    onCreateEvent: () -> Unit,
    onEventClick: (Long) -> Unit
) {
    val events by viewModel.events.collectAsState()
    val now = System.currentTimeMillis()
    val upcoming = events.filter { it.dateTime >= now }
    val past = events.filter { it.dateTime < now }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Events") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateEvent) {
                Icon(Icons.Default.Add, "Create event")
            }
        }
    ) { padding ->
        if (events.isEmpty()) {
            EmptyState(
                modifier = Modifier.fillMaxSize().padding(padding),
                icon = { Icon(Icons.Outlined.EventNote, null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) },
                title = "No events yet",
                subtitle = "Tap + to create your first event"
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
                if (upcoming.isNotEmpty()) {
                    item {
                        Text("Upcoming", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    items(upcoming, key = { it.id }) { event ->
                        EventCard(event = event, onClick = { onEventClick(event.id) })
                        Spacer(Modifier.height(8.dp))
                    }
                }
                if (past.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Past", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    items(past, key = { it.id }) { event ->
                        EventCard(event = event, onClick = { onEventClick(event.id) }, dimmed = true)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: Event, onClick: () -> Unit, dimmed: Boolean = false) {
    val alpha = if (dimmed) 0.6f else 1f
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(if (dimmed) 0.dp else 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DateBadge(millis = event.dateTime, alpha = alpha)
            Column(modifier = Modifier.weight(1f)) {
                Text(event.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
                if (event.location.isNotEmpty()) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha))
                        Spacer(Modifier.width(4.dp))
                        Text(event.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha))
                    }
                }
                if (event.description.isNotEmpty()) {
                    Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha), maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun DateBadge(millis: Long, alpha: Float = 1f) {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    val day = SimpleDateFormat("d", Locale.getDefault()).format(cal.time)
    val month = SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time)
    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = alpha), shape = MaterialTheme.shapes.small) {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text(day, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = alpha))
                Text(month, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = alpha))
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha))
    }
}
