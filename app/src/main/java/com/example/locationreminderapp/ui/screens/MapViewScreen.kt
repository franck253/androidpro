package com.example.locationreminderapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locationreminderapp.data.Reminder
import com.example.locationreminderapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapViewScreen(
    reminders: List<Reminder>,
    selectedLatitude: Double,
    selectedLongitude: Double,
    geofenceRadius: Float,
    onSetCoordinates: (Double, Double) -> Unit,
    onBack: () -> Unit
) {
    var mapType by remember { mutableStateOf("Normal") }
    val mapTypes = listOf("Normal", "Satellite", "Hybrid")

    // Animated pulse for the pin
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Map View", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Map type selector
                    var showMapTypeMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showMapTypeMenu = true }) {
                            Icon(Icons.Outlined.Layers, contentDescription = "Map type")
                        }
                        DropdownMenu(
                            expanded = showMapTypeMenu,
                            onDismissRequest = { showMapTypeMenu = false }
                        ) {
                            mapTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (type == mapType) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                            Text(type)
                                        }
                                    },
                                    onClick = {
                                        mapType = type
                                        showMapTypeMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Simulated Map Area ──
            val mapBgColor = when (mapType) {
                "Satellite" -> Color(0xFF1B3A2D)
                "Hybrid" -> Color(0xFF1E3040)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            }
            val gridColor = when (mapType) {
                "Satellite" -> Color(0xFF2A5A3D)
                "Hybrid" -> Color(0xFF2A4A5A)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            }
            val textOnMap = when (mapType) {
                "Satellite", "Hybrid" -> Color.White.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(mapBgColor)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            // Convert tap position to simulated coordinates
                            val newLat = selectedLatitude + (size.height / 2 - offset.y) * 0.00001
                            val newLng = selectedLongitude + (offset.x - size.width / 2) * 0.00001
                            onSetCoordinates(newLat, newLng)
                        }
                    }
            ) {
                val gridSpacing = 60.dp.toPx()
                val dotRadius = 2.dp.toPx()

                // Draw decorative grid
                for (x in 0..((size.width / gridSpacing).toInt() + 1)) {
                    for (y in 0..((size.height / gridSpacing).toInt() + 1)) {
                        drawCircle(
                            color = gridColor,
                            radius = dotRadius,
                            center = Offset(x * gridSpacing, y * gridSpacing)
                        )
                    }
                }

                // Simulated "roads" (decorative lines)
                val roadColor = gridColor.copy(alpha = 0.5f)
                drawLine(
                    color = roadColor,
                    start = Offset(0f, size.height * 0.4f),
                    end = Offset(size.width, size.height * 0.4f),
                    strokeWidth = 3.dp.toPx()
                )
                drawLine(
                    color = roadColor,
                    start = Offset(size.width * 0.3f, 0f),
                    end = Offset(size.width * 0.3f, size.height),
                    strokeWidth = 3.dp.toPx()
                )
                drawLine(
                    color = roadColor,
                    start = Offset(0f, size.height * 0.7f),
                    end = Offset(size.width, size.height * 0.6f),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = roadColor,
                    start = Offset(size.width * 0.65f, 0f),
                    end = Offset(size.width * 0.7f, size.height),
                    strokeWidth = 2.dp.toPx()
                )

                // Draw reminder pins
                reminders.forEach { reminder ->
                    val pinX = size.width / 2 + ((reminder.longitude - selectedLongitude) * 100000).toFloat()
                    val pinY = size.height / 2 - ((reminder.latitude - selectedLatitude) * 100000).toFloat()

                    if (pinX in 0f..size.width && pinY in 0f..size.height) {
                        // Geofence circle
                        drawCircle(
                            color = if (reminder.isActive) GeofenceCircle else Color.Gray.copy(alpha = 0.1f),
                            radius = reminder.radiusMeters / 3,
                            center = Offset(pinX, pinY)
                        )
                        drawCircle(
                            color = if (reminder.isActive) GeofenceCircleBorder else Color.Gray.copy(alpha = 0.3f),
                            radius = reminder.radiusMeters / 3,
                            center = Offset(pinX, pinY),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                            )
                        )
                        // Pin dot
                        drawCircle(
                            color = if (reminder.isActive) MapPinActive else MapPinInactive,
                            radius = 8.dp.toPx(),
                            center = Offset(pinX, pinY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = Offset(pinX, pinY)
                        )
                    }
                }

                // Selected location pin with pulse
                val centerX = size.width / 2
                val centerY = size.height / 2

                // Pulse circle
                drawCircle(
                    color = GradientStart.copy(alpha = pulseAlpha),
                    radius = 40.dp.toPx() * pulseScale,
                    center = Offset(centerX, centerY)
                )

                // Main pin
                drawCircle(
                    color = GradientStart,
                    radius = 12.dp.toPx(),
                    center = Offset(centerX, centerY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 6.dp.toPx(),
                    center = Offset(centerX, centerY)
                )
            }

            // ── Map type badge ──
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                tonalElevation = 4.dp
            ) {
                Text(
                    "🗺️ $mapType View",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            // ── Coordinates overlay ──
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                tonalElevation = 8.dp,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "📍 Selected Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Latitude",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                String.format("%.6f", selectedLatitude),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Longitude",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                String.format("%.6f", selectedLongitude),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Tap anywhere on the map to select a location",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ── Crosshair ──
            Icon(
                Icons.Outlined.GpsFixed,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                    .padding(8.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
