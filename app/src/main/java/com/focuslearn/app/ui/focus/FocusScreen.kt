package com.focuslearn.app.ui.focus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.data.local.entity.TrustedContactEntity
import com.focuslearn.app.di.AppContainer
import com.focuslearn.app.focus.FocusSessionService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FocusScreen(container: AppContainer) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val trustedContacts by container.focusRepository.trustedContacts.collectAsStateWithLifecycle(initialValue = emptyList())
    val activeSession by container.focusRepository.activeSession.collectAsStateWithLifecycle(initialValue = null)
    val recentSessions by container.focusRepository.recentSessions.collectAsStateWithLifecycle(initialValue = emptyList())

    var hasDndAccess by remember { mutableStateOf(container.dndController.hasNotificationPolicyAccess()) }
    var selectedMinutes by remember { mutableIntStateOf(60) }
    var showCustomDurationDialog by remember { mutableStateOf(false) }
    var showManualContactDialog by remember { mutableStateOf(false) }
    var remainingMillis by remember { mutableLongStateOf(0L) }

    // Refresh permission state & live countdown safely
    LaunchedEffect(activeSession?.id) {
        while (true) {
            runCatching {
                hasDndAccess = container.dndController.hasNotificationPolicyAccess()
                val session = activeSession
                val endAt = session?.scheduledEndAt ?: 0L
                remainingMillis = (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
                if (session != null && remainingMillis <= 0L) {
                    container.dndController.restorePreviousDnd()
                    container.focusRepository.endSession(session.id, completed = true)
                }
            }
            delay(1000L)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Optional notification display handled gracefully */ }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        var pickedName = ""
        var pickedPhone = ""
        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getString(0)
                pickedName = cursor.getString(1) ?: ""
                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(id),
                    null
                )?.use { phoneCursor ->
                    if (phoneCursor.moveToFirst()) {
                        pickedPhone = phoneCursor.getString(0) ?: ""
                    }
                }
            }
        }
        if (pickedName.isNotBlank() && pickedPhone.isNotBlank()) {
            scope.launch {
                container.focusRepository.addTrustedContact(pickedName, pickedPhone)
                    .onSuccess {
                        Toast.makeText(context, "Added $pickedName. Remember to star them in Contacts.", Toast.LENGTH_LONG).show()
                    }
                    .onFailure {
                        Toast.makeText(context, it.message ?: "Could not add contact", Toast.LENGTH_SHORT).show()
                    }
            }
        } else {
            Toast.makeText(context, "No phone number found for this contact.", Toast.LENGTH_SHORT).show()
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            contactPickerLauncher.launch(null)
        } else {
            showManualContactDialog = true
            Toast.makeText(context, "Contacts permission denied. You can add a number manually.", Toast.LENGTH_LONG).show()
        }
    }

    val isSessionActive = activeSession != null && remainingMillis > 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Smart Focus Mode", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Silence distractions using official Android Do Not Disturb. Only your starred trusted contacts can ring through.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Permission Card
        if (!hasDndAccess) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Do Not Disturb Access Required",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Grant Notification Policy Access so FocusLearn can turn on Priority DND and restore your exact previous setting when your study session ends.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { container.dndController.openNotificationPolicySettings() }) {
                            Text("Grant DND Access")
                        }
                    }
                }
            }
        }

        // Active Countdown Banner / Start Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSessionActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (isSessionActive) Icons.Default.DoNotDisturbOn else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isSessionActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isSessionActive) "Focus Mode Active" else "Ready to Focus",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isSessionActive) {
                            FocusSessionService.formatMillis(remainingMillis)
                        } else {
                            "${selectedMinutes} min session"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "DND Status: ${container.dndController.currentInterruptionFilterLabel()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))

                    if (!isSessionActive) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(30 to "30 min", 60 to "1 hr", 120 to "2 hr", 240 to "4 hr").forEach { (mins, label) ->
                                    FilterChip(
                                        selected = selectedMinutes == mins,
                                        onClick = { selectedMinutes = mins },
                                        label = { Text(label) }
                                    )
                                }
                                FilterChip(
                                    selected = selectedMinutes !in listOf(30, 60, 120, 240),
                                    onClick = { showCustomDurationDialog = true },
                                    label = { Text("Custom") }
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    if (!hasDndAccess) {
                                        container.dndController.openNotificationPolicySettings()
                                        return@Button
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    scope.launch {
                                        val snapshot = container.dndController.captureCurrentState()
                                        val session = container.focusRepository.createSession(
                                            durationMinutes = selectedMinutes,
                                            previousInterruptionFilter = snapshot.interruptionFilter,
                                            previousPriorityCategories = snapshot.priorityCategories,
                                            previousCallSenders = snapshot.callSenders,
                                            previousMessageSenders = snapshot.messageSenders
                                        )
                                        val enabled = container.dndController.activateFocusDnd(
                                            sessionId = session.id,
                                            endAtMillis = session.scheduledEndAt,
                                            snapshot = snapshot
                                        )
                                        if (enabled) {
                                            runCatching { FocusSessionService.start(context, session.id, session.scheduledEndAt) }
                                            Toast.makeText(context, "Focus Mode started for $selectedMinutes min", Toast.LENGTH_SHORT).show()
                                        } else {
                                            container.focusRepository.endSession(session.id, completed = false)
                                            Toast.makeText(context, "Could not enable DND. Check policy access.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Start Focus Session")
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                val id = activeSession?.id ?: -1L
                                runCatching { FocusSessionService.stop(context, id) }
                                container.dndController.restorePreviousDnd()
                                scope.launch {
                                    if (id > 0L) container.focusRepository.endSession(id, completed = false)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("End & Restore Previous DND")
                        }
                    }
                }
            }
        }

        // Trusted Contacts Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Trusted Contacts (${trustedContacts.size}/3)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Star these contacts in Phone/Contacts so Android lets their calls ring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (trustedContacts.size >= 3) {
                            Toast.makeText(context, "Maximum 3 trusted contacts allowed.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                            contactPickerLauncher.launch(null)
                        } else {
                            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                        }
                    },
                    enabled = trustedContacts.size < 3
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Contact")
                }
                OutlinedButton(
                    onClick = { showManualContactDialog = true },
                    enabled = trustedContacts.size < 3
                ) {
                    Text("Add Manually")
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI)
                        runCatching { context.startActivity(intent) }
                    }
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Star")
                }
            }
        }

        items(trustedContacts, key = { it.id }) { contact ->
            TrustedContactCard(
                contact = contact,
                onRemove = {
                    scope.launch { container.focusRepository.removeTrustedContact(contact) }
                }
            )
        }

        if (recentSessions.isNotEmpty()) {
            item {
                Text("Recent Sessions", style = MaterialTheme.typography.titleMedium)
            }
            items(recentSessions.take(5), key = { it.id }) { session ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${session.durationMinutes} min session", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Status: ${session.status.name.lowercase().replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (session.status.name == "COMPLETED") Icons.Default.CheckCircle else Icons.Default.DoNotDisturbOn,
                            contentDescription = null,
                            tint = if (session.status.name == "COMPLETED") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showCustomDurationDialog) {
        var input by remember { mutableStateOf(selectedMinutes.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomDurationDialog = false },
            title = { Text("Custom Duration (minutes)") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter(Char::isDigit).take(3) },
                    label = { Text("Minutes (5 – 480)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val mins = input.toIntOrNull()?.coerceIn(5, 480) ?: 60
                    selectedMinutes = mins
                    showCustomDurationDialog = false
                }) {
                    Text("Set")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDurationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showManualContactDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showManualContactDialog = false },
            title = { Text("Add Trusted Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Contact Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        container.focusRepository.addTrustedContact(name, phone)
                            .onSuccess { showManualContactDialog = false }
                            .onFailure {
                                Toast.makeText(context, it.message ?: "Invalid input", Toast.LENGTH_SHORT).show()
                            }
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualContactDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TrustedContactCard(
    contact: TrustedContactEntity,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                Text(contact.phoneNumber, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
