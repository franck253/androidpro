package com.example.locationreminderapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locationreminderapp.data.Reminder
import com.example.locationreminderapp.data.ReminderCategory
import com.example.locationreminderapp.data.SavedLocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReminderScreen(
    locations: List<SavedLocation>,
    selectedLatitude: Double,
    selectedLongitude: Double,
    geofenceRadius: Float,
    triggerOnEntry: Boolean,
    triggerOnExit: Boolean,
    onAddReminder: (Reminder) -> Unit,
    onNavigateToMapView: () -> Unit,
    onNavigateToGeofenceSetup: () -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedLocationName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ReminderCategory.GENERAL) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Reminder", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Title ──
            Text("📌 Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Reminder Title") },
                placeholder = { Text("e.g., Buy groceries") },
                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                isError = titleError,
                supportingText = if (titleError) {{ Text("Title is required") }} else null,
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                placeholder = { Text("Add details...") },
                leadingIcon = { Icon(Icons.Outlined.Notes, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
                minLines = 2,
                maxLines = 4
            )

            // ── Category ──
            Box {
                OutlinedTextField(
                    value = "${selectedCategory.emoji} ${selectedCategory.label}",
                    onValueChange = { },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Category") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showCategoryMenu = true }) {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select category")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    ReminderCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text("${cat.emoji} ${cat.label}") },
                            onClick = {
                                selectedCategory = cat
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            // ── Location ──
            Text("📍 Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            // Quick location picker from saved
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Pick from saved locations",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        locations.take(4).forEach { loc ->
                            FilterChip(
                                selected = selectedLocationName == loc.name,
                                onClick = {
                                    selectedLocationName = loc.name
                                    locationError = false
                                },
                                label = { Text(loc.name, style = MaterialTheme.typography.labelMedium) },
                                leadingIcon = if (selectedLocationName == loc.name) {{
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                }} else null,
                                shape = RoundedCornerShape(20.dp)
                            )
                        }
                    }
                    if (locationError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Please select a location",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Map & Geofence buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToMapView,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick on Map")
                }
                OutlinedButton(
                    onClick = onNavigateToGeofenceSetup,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Geofence")
                }
            }

            // Current selection preview
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            if (selectedLocationName.isNotBlank()) selectedLocationName else "No location selected",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Lat: ${String.format("%.4f", selectedLatitude)} · Lng: ${String.format("%.4f", selectedLongitude)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Radius: ${geofenceRadius.toInt()}m · ${if (triggerOnEntry) "Entry" else ""}${if (triggerOnEntry && triggerOnExit) " & " else ""}${if (triggerOnExit) "Exit" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Save Button ──
            Button(
                onClick = {
                    titleError = title.isBlank()
                    locationError = selectedLocationName.isBlank()
                    if (!titleError && !locationError) {
                        val selectedLoc = locations.find { it.name == selectedLocationName }
                        onAddReminder(
                            Reminder(
                                title = title.trim(),
                                notes = notes.trim(),
                                latitude = selectedLoc?.latitude ?: selectedLatitude,
                                longitude = selectedLoc?.longitude ?: selectedLongitude,
                                locationName = selectedLocationName,
                                radiusMeters = geofenceRadius,
                                triggerOnEntry = triggerOnEntry,
                                triggerOnExit = triggerOnExit,
                                category = selectedCategory
                            )
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Save Reminder",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
