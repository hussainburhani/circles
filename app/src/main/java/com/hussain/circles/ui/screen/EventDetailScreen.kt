package com.hussain.circles.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.hussain.circles.data.entity.EventInvite
import com.hussain.circles.data.entity.InviteType
import com.hussain.circles.viewmodel.EventViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(eventId: Long, viewModel: EventViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val event by viewModel.getEventById(eventId).collectAsState(initial = null)
    val invites by viewModel.getInvitesForEvent(eventId).collectAsState(initial = emptyList())
    var showDeleteDialog by remember { mutableStateOf(false) }

    val dateLabel = remember(event?.dateTime) {
        event?.dateTime?.let {
            SimpleDateFormat("EEEE, d MMMM yyyy 'at' HH:mm", Locale.getDefault()).format(Date(it))
        } ?: ""
    }

    val contactInvites = invites.filter { it.type == InviteType.CONTACT }
    val circleInvites = invites.filter { it.type == InviteType.CIRCLE }

    val hasCoords = (event?.latitude ?: 0.0) != 0.0 || (event?.longitude ?: 0.0) != 0.0
    val hasLocation = event?.location?.isNotEmpty() == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(event?.name ?: "") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.DeleteOutline, "Delete event", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                InfoRow(icon = { Icon(Icons.Default.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary) }, text = dateLabel)
            }

            // Location section
            if (hasLocation) {
                item {
                    InfoRow(icon = { Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary) }, text = event!!.location)
                }
            }

            // Embedded map thumbnail when coordinates are available
            if (hasCoords) {
                item {
                    val lat = event!!.latitude
                    val lng = event!!.longitude
                    val markerPos = LatLng(lat, lng)
                    GoogleMap(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        cameraPositionState = rememberCameraPositionState {
                            position = CameraPosition.fromLatLngZoom(markerPos, 14f)
                        },
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            scrollGesturesEnabled = false,
                            zoomGesturesEnabled = false,
                            tiltGesturesEnabled = false,
                            rotationGesturesEnabled = false,
                            mapToolbarEnabled = false,
                            myLocationButtonEnabled = false
                        )
                    ) {
                        Marker(state = rememberMarkerState(position = markerPos))
                    }
                }
            }

            // Open in Google Maps button
            if (hasLocation || hasCoords) {
                item {
                    OutlinedButton(
                        onClick = {
                            val uri = if (hasCoords) {
                                Uri.parse("geo:${event!!.latitude},${event!!.longitude}?q=${Uri.encode(event!!.location.ifEmpty { "${event!!.latitude},${event!!.longitude}" })}")
                            } else {
                                Uri.parse("geo:0,0?q=${Uri.encode(event!!.location)}")
                            }
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Map, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open in Google Maps")
                    }
                }
            }

            if (event?.description?.isNotEmpty() == true) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(event!!.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                    }
                }
            }

            item {
                HorizontalDivider()
                Spacer(Modifier.height(4.dp))
                Text("Invited (${invites.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            if (invites.isEmpty()) {
                item {
                    Text(
                        "No one invited yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            if (circleInvites.isNotEmpty()) {
                item { Text("Circles", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(circleInvites, key = { it.referenceId }) { invite ->
                    InviteRow(invite = invite)
                    HorizontalDivider()
                }
            }
            if (contactInvites.isNotEmpty()) {
                item { Text("Contacts", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(contactInvites, key = { it.referenceId }) { invite ->
                    InviteRow(invite = invite)
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete event") },
            text = { Text("Delete \"${event?.name}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = { event?.let { viewModel.deleteEvent(it) }; showDeleteDialog = false; onBack() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun InfoRow(icon: @Composable () -> Unit, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon()
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun InviteRow(invite: EventInvite) {
    ListItem(
        headlineContent = { Text(invite.displayName, fontWeight = FontWeight.Medium) },
        leadingContent = {
            if (invite.type == InviteType.CIRCLE) {
                Icon(Icons.Default.Groups, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            } else {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        invite.displayName.take(1).uppercase(),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}
