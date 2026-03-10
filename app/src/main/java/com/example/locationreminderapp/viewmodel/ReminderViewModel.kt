package com.example.locationreminderapp.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.locationreminderapp.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    // ── Reminders ──
    private val _reminders = MutableStateFlow(mockReminders.toMutableList().toList())
    val reminders: StateFlow<List<Reminder>> = _reminders.asStateFlow()

    // ── Saved Locations ──
    private val _locations = MutableStateFlow(mockLocations.toMutableList().toList())
    val locations: StateFlow<List<SavedLocation>> = _locations.asStateFlow()

    // ── Settings ──
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(prefs.getBoolean("notifications", true))
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _defaultRadius = MutableStateFlow(prefs.getFloat("default_radius", 200f))
    val defaultRadius: StateFlow<Float> = _defaultRadius.asStateFlow()

    // ── Map state ──
    private val _selectedLatitude = MutableStateFlow(37.7749)
    val selectedLatitude: StateFlow<Double> = _selectedLatitude.asStateFlow()

    private val _selectedLongitude = MutableStateFlow(-122.4194)
    val selectedLongitude: StateFlow<Double> = _selectedLongitude.asStateFlow()

    // ── Geofence setup state ──
    private val _geofenceRadius = MutableStateFlow(200f)
    val geofenceRadius: StateFlow<Float> = _geofenceRadius.asStateFlow()

    private val _triggerOnEntry = MutableStateFlow(true)
    val triggerOnEntry: StateFlow<Boolean> = _triggerOnEntry.asStateFlow()

    private val _triggerOnExit = MutableStateFlow(false)
    val triggerOnExit: StateFlow<Boolean> = _triggerOnExit.asStateFlow()

    // ── Reminder CRUD ──

    fun addReminder(reminder: Reminder) {
        _reminders.update { it + reminder }
    }

    fun deleteReminder(id: String) {
        _reminders.update { list -> list.filter { it.id != id } }
    }

    fun toggleReminderActive(id: String) {
        _reminders.update { list ->
            list.map {
                if (it.id == id) it.copy(isActive = !it.isActive) else it
            }
        }
    }

    // ── Location CRUD ──

    fun addLocation(location: SavedLocation) {
        _locations.update { it + location }
    }

    fun deleteLocation(id: String) {
        _locations.update { list -> list.filter { it.id != id } }
    }

    fun toggleLocationFavorite(id: String) {
        _locations.update { list ->
            list.map {
                if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
            }
        }
    }

    // ── Map ──

    fun setSelectedCoordinates(lat: Double, lng: Double) {
        _selectedLatitude.value = lat
        _selectedLongitude.value = lng
    }

    // ── Geofence ──

    fun setGeofenceRadius(radius: Float) {
        _geofenceRadius.value = radius
    }

    fun setTriggerOnEntry(value: Boolean) {
        _triggerOnEntry.value = value
    }

    fun setTriggerOnExit(value: Boolean) {
        _triggerOnExit.value = value
    }

    // ── Settings ──

    fun toggleDarkMode() {
        val newValue = !_isDarkMode.value
        _isDarkMode.value = newValue
        prefs.edit().putBoolean("dark_mode", newValue).apply()
    }

    fun toggleNotifications() {
        val newValue = !_notificationsEnabled.value
        _notificationsEnabled.value = newValue
        prefs.edit().putBoolean("notifications", newValue).apply()
    }

    fun setDefaultRadius(radius: Float) {
        _defaultRadius.value = radius
        prefs.edit().putFloat("default_radius", radius).apply()
    }

    // ── Stats ──

    val activeRemindersCount: Int
        get() = _reminders.value.count { it.isActive }

    val totalLocationsCount: Int
        get() = _locations.value.size
}
