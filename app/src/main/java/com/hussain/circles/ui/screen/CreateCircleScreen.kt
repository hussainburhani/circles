package com.hussain.circles.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.hussain.circles.model.ContactModel
import com.hussain.circles.ui.theme.CircleColors
import com.hussain.circles.util.loadContacts
import com.hussain.circles.viewmodel.CircleViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCircleScreen(viewModel: CircleViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var selectedContacts by remember { mutableStateOf<Set<ContactModel>>(emptySet()) }
    var contacts by remember { mutableStateOf<List<ContactModel>>(emptyList()) }
    var showContactSheet by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scope.launch { contacts = loadContacts(context); showContactSheet = true }
        }
    }

    fun openContactPicker() {
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED -> {
                scope.launch { if (contacts.isEmpty()) contacts = loadContacts(context); showContactSheet = true }
            }
            else -> permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Circle") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    TextButton(onClick = {
                        if (name.isBlank()) { nameError = true; return@TextButton }
                        viewModel.createCircle(name.trim(), description.trim(), selectedColorIndex, selectedContacts.toList())
                        onBack()
                    }) { Text("Save") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Circle name") },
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
                Text("Color", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircleColors.forEachIndexed { index, color ->
                        ColorDot(color = color, selected = index == selectedColorIndex, onClick = { selectedColorIndex = index })
                    }
                }
            }
            item {
                OutlinedButton(onClick = { openContactPicker() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add contacts (${selectedContacts.size} selected)")
                }
            }
            if (selectedContacts.isNotEmpty()) {
                items(selectedContacts.toList()) { contact ->
                    ContactChipItem(contact = contact, onRemove = { selectedContacts = selectedContacts - contact })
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
}

@Composable
private fun ColorDot(color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape) else Modifier)
            .clickable(onClick = onClick)
    )
}

// ── Shared contact composables ────────────────────────────────────────────────

@Composable
fun ContactAvatar(name: String, photoUri: String?, size: Dp = 40.dp) {
    Box(modifier = Modifier.size(size).clip(CircleShape)) {
        if (photoUri != null) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(Uri.parse(photoUri))
                    .crossfade(true)
                    .build(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = { ContactInitials(name) },
                loading = { ContactInitials(name) }
            )
        } else {
            ContactInitials(name)
        }
    }
}

@Composable
private fun ContactInitials(name: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.take(1).uppercase(),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ContactChipItem(contact: ContactModel, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(name = contact.name, photoUri = contact.photoUri, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(contact.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            if (contact.phone.isNotEmpty()) {
                Text(contact.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, "Remove", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactPickerSheet(
    contacts: List<ContactModel>,
    selected: Set<ContactModel>,
    onDismiss: () -> Unit,
    onConfirm: (Set<ContactModel>) -> Unit
) {
    var current by remember { mutableStateOf(selected) }
    var search by remember { mutableStateOf("") }
    val filtered = contacts.filter { it.name.contains(search, ignoreCase = true) || it.phone.contains(search) }

    ModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.fillMaxHeight(0.85f)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select contacts", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { onConfirm(current) }) { Text("Done (${current.size})") }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search contacts") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) }
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
                items(filtered, key = { it.id }) { contact ->
                    val isSelected = contact in current
                    ListItem(
                        headlineContent = { Text(contact.name) },
                        supportingContent = if (contact.phone.isNotEmpty()) ({ Text(contact.phone) }) else null,
                        leadingContent = {
                            ContactAvatar(name = contact.name, photoUri = contact.photoUri, size = 40.dp)
                        },
                        trailingContent = {
                            Checkbox(checked = isSelected, onCheckedChange = {
                                current = if (it) current + contact else current - contact
                            })
                        },
                        modifier = Modifier.clickable {
                            current = if (isSelected) current - contact else current + contact
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
