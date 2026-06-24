package com.hussain.circles.ui.screen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.hussain.circles.data.entity.CircleMember
import com.hussain.circles.model.ContactModel
import com.hussain.circles.ui.theme.CircleColors
import com.hussain.circles.util.loadContacts
import com.hussain.circles.viewmodel.CircleViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CircleDetailScreen(circleId: Long, viewModel: CircleViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val circle by viewModel.getCircleById(circleId).collectAsState(initial = null)
    val members by viewModel.getMembersForCircle(circleId).collectAsState(initial = emptyList())
    var contacts by remember { mutableStateOf<List<ContactModel>>(emptyList()) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) scope.launch { contacts = loadContacts(context); showAddSheet = true }
    }

    fun openAddContacts() {
        when {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED -> {
                scope.launch { if (contacts.isEmpty()) contacts = loadContacts(context); showAddSheet = true }
            }
            else -> permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    val circleColor = CircleColors.getOrElse(circle?.colorIndex ?: 0) { CircleColors[0] }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(circle?.name ?: "") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.DeleteOutline, "Delete circle", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { openAddContacts() }) {
                Icon(Icons.Default.PersonAdd, "Add member")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(circleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (circle?.name ?: "").take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(circle?.name ?: "", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${members.size} ${if (members.size == 1) "member" else "members"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (circle?.description?.isNotEmpty() == true) {
                    Text(circle!!.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 16.dp))
                }
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                Text("Members", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
            }
            if (members.isEmpty()) {
                item {
                    Text(
                        "No members yet. Tap + to add contacts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(members, key = { it.contactId }) { member ->
                    MemberRow(
                        member = member,
                        onCall = {
                            if (member.contactPhone.isNotEmpty()) {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.contactPhone}")))
                            }
                        },
                        onSms = {
                            if (member.contactPhone.isNotEmpty()) {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("sms:${member.contactPhone}")))
                            }
                        },
                        onRemove = { viewModel.removeMember(member) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete circle") },
            text = { Text("Delete \"${circle?.name}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = { circle?.let { viewModel.deleteCircle(it) }; showDeleteDialog = false; onBack() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddSheet) {
        val existingIds = members.map { it.contactId }.toSet()
        ContactPickerSheet(
            contacts = contacts.filter { it.id !in existingIds },
            selected = emptySet(),
            onDismiss = { showAddSheet = false },
            onConfirm = { selected ->
                selected.forEach { viewModel.addMember(circleId, it) }
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun MemberRow(member: CircleMember, onCall: () -> Unit, onSms: () -> Unit, onRemove: () -> Unit) {
    ListItem(
        headlineContent = { Text(member.contactName, fontWeight = FontWeight.Medium) },
        supportingContent = if (member.contactPhone.isNotEmpty()) ({ Text(member.contactPhone) }) else null,
        leadingContent = {
            ContactAvatar(name = member.contactName, photoUri = member.contactPhotoUri, size = 40.dp)
        },
        trailingContent = {
            Row {
                if (member.contactPhone.isNotEmpty()) {
                    IconButton(onClick = onCall) {
                        Icon(Icons.Default.Phone, "Call", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onSms) {
                        Icon(Icons.Default.Message, "Text", tint = MaterialTheme.colorScheme.secondary)
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.PersonRemove, "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    )
}
