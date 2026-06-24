package com.hussain.circles.ui.screen

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.hussain.circles.data.entity.Circle
import com.hussain.circles.model.ContactModel
import com.hussain.circles.util.loadContacts
import com.hussain.circles.viewmodel.CircleViewModel
import com.hussain.circles.viewmodel.EventViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    eventViewModel: EventViewModel,
    circleViewModel: CircleViewModel,
    pickedLocationName: String = "",
    pickedLocationLat: Double = 0.0,
    pickedLocationLng: Double = 0.0,
    onPickLocation: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var locationLat by remember { mutableDoubleStateOf(0.0) }
    var locationLng by remember { mutableDoubleStateOf(0.0) }
    var dateTime by remember { mutableLongStateOf(System.currentTimeMillis() + 3600_000) }
    var selectedContacts by remember { mutableStateOf<Set<ContactModel>>(emptySet()) }
    var selectedCircles by remember { mutableStateOf<Set<Circle>>(emptySet()) }
    var contacts by remember { mutableStateOf<List<ContactModel>>(emptyList()) }
    var showContactSheet by remember { mutableStateOf(false) }
    var showCircleSheet by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    // Sync location picked from the map screen
    LaunchedEffect(pickedLocationName) {
        if (pickedLocationName.isNotEmpty()) {
            location = pickedLocationName
            locationLat = pickedLocationLat
            locationLng = pickedLocationLng
        }
    }

    val circles by circleViewModel.circles.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) scope.launch { contacts = loadContacts(context); showContactSheet = true }
    }

    fun openContactPicker() {
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED -> {
                scope.launch { if (contacts.isEmpty()) contacts = loadContacts(context); showContactSheet = true }
            }
            else -> permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    fun pickDateTime() {
        val cal = Calendar.getInstance().apply { timeInMillis = dateTime }
        DatePickerDialog(context, { _, y, m, d ->
            TimePickerDialog(context, { _, h, min ->
                cal.set(y, m, d, h, min, 0)
                dateTime = cal.timeInMillis
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    val dateLabel = remember(dateTime) {
        SimpleDateFormat("EEE, d MMM yyyy · HH:mm", Locale.getDefault()).format(Date(dateTime))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Event") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    TextButton(onClick = {
                        if (name.isBlank()) { nameError = true; return@TextButton }
                        eventViewModel.createEvent(
                            name.trim(), description.trim(), location.trim(), dateTime,
                            locationLat, locationLng,
                            selectedContacts.toList(),
                            selectedCircles.map { it.id to it.name }
                        )
                        onBack()
                    }) { Text("Save") }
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
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Event name") },
                    isError = nameError,
                    supportingText = if (nameError) ({ Text("Name is required") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
            item {
                // Location row: text field + "Pick on map" button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it; if (it.isEmpty()) { locationLat = 0.0; locationLng = 0.0 } },
                        label = { Text("Location (optional)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.LocationOn, null) }
                    )
                    OutlinedIconButton(
                        onClick = onPickLocation,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(Icons.Default.Map, "Pick on map")
                    }
                }
                if (locationLat != 0.0 || locationLng != 0.0) {
                    Text(
                        "📍 Pinned: %.4f, %.4f".format(locationLat, locationLng),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
            }
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth().clickable { pickDateTime() }) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Date & time", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(dateLabel, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
            item {
                Text("Invite", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { openContactPicker() }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Contacts (${selectedContacts.size})")
                    }
                    OutlinedButton(onClick = { showCircleSheet = true }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Groups, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Circles (${selectedCircles.size})")
                    }
                }
            }
            if (selectedContacts.isNotEmpty()) {
                item { Text("Contacts", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(selectedContacts.toList()) { contact ->
                    ContactChipItem(contact = contact, onRemove = { selectedContacts = selectedContacts - contact })
                }
            }
            if (selectedCircles.isNotEmpty()) {
                item { Text("Circles", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(selectedCircles.toList()) { circle ->
                    ListItem(
                        headlineContent = { Text(circle.name, fontWeight = FontWeight.Medium) },
                        trailingContent = {
                            IconButton(onClick = { selectedCircles = selectedCircles - circle }) {
                                Icon(Icons.Default.Close, "Remove")
                            }
                        }
                    )
                }
            }
        }
    }

    if (showContactSheet) {
        ContactPickerSheet(
            contacts = contacts,
            selected = selectedContacts,
            onDismiss = { showContactSheet = false },
            onConfirm = { selectedContacts = it; showContactSheet = false }
        )
    }
    if (showCircleSheet) {
        CirclePickerSheet(
            circles = circles,
            selected = selectedCircles,
            onDismiss = { showCircleSheet = false },
            onConfirm = { selectedCircles = it; showCircleSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CirclePickerSheet(
    circles: List<Circle>,
    selected: Set<Circle>,
    onDismiss: () -> Unit,
    onConfirm: (Set<Circle>) -> Unit
) {
    var current by remember { mutableStateOf(selected) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Select circles", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { onConfirm(current) }) { Text("Done (${current.size})") }
            }
            Spacer(Modifier.height(12.dp))
            if (circles.isEmpty()) {
                Text(
                    "No circles yet. Create a circle first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                circles.forEach { circle ->
                    val isSelected = circle in current
                    ListItem(
                        headlineContent = { Text(circle.name) },
                        leadingContent = { Icon(Icons.Default.Groups, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            Checkbox(checked = isSelected, onCheckedChange = {
                                current = if (it) current + circle else current - circle
                            })
                        },
                        modifier = Modifier.clickable { current = if (isSelected) current - circle else current + circle }
                    )
                    HorizontalDivider()
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
