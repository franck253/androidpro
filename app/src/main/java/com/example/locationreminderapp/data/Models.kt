package com.example.locationreminderapp.data

import java.util.UUID

data class Reminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val radiusMeters: Float = 200f,
    val isActive: Boolean = true,
    val triggerOnEntry: Boolean = true,
    val triggerOnExit: Boolean = false,
    val category: ReminderCategory = ReminderCategory.GENERAL,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ReminderCategory(val label: String, val emoji: String) {
    GENERAL("General", "📌"),
    SHOPPING("Shopping", "🛒"),
    WORK("Work", "💼"),
    HOME("Home", "🏠"),
    FITNESS("Fitness", "🏋️"),
    FOOD("Food & Drink", "☕")
}

data class SavedLocation(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val isFavorite: Boolean = false
)

// ── Mock Data ──

val mockLocations = listOf(
    SavedLocation(
        id = "loc1",
        name = "Home",
        address = "123 Main Street, Springfield",
        latitude = 37.7749,
        longitude = -122.4194,
        isFavorite = true
    ),
    SavedLocation(
        id = "loc2",
        name = "Office",
        address = "456 Business Ave, Downtown",
        latitude = 37.7849,
        longitude = -122.4094,
        isFavorite = true
    ),
    SavedLocation(
        id = "loc3",
        name = "Gym",
        address = "789 Fitness Blvd, Midtown",
        latitude = 37.7649,
        longitude = -122.4294,
        isFavorite = false
    ),
    SavedLocation(
        id = "loc4",
        name = "Grocery Store",
        address = "321 Market St, Eastside",
        latitude = 37.7949,
        longitude = -122.3994,
        isFavorite = false
    ),
    SavedLocation(
        id = "loc5",
        name = "Coffee Shop",
        address = "654 Brew Lane, Westend",
        latitude = 37.7549,
        longitude = -122.4394,
        isFavorite = true
    )
)

val mockReminders = listOf(
    Reminder(
        id = "rem1",
        title = "Buy groceries",
        notes = "Milk, eggs, bread, and vegetables",
        latitude = 37.7949,
        longitude = -122.3994,
        locationName = "Grocery Store",
        radiusMeters = 200f,
        isActive = true,
        triggerOnEntry = true,
        category = ReminderCategory.SHOPPING
    ),
    Reminder(
        id = "rem2",
        title = "Submit timesheet",
        notes = "Don't forget Friday deadline",
        latitude = 37.7849,
        longitude = -122.4094,
        locationName = "Office",
        radiusMeters = 150f,
        isActive = true,
        triggerOnEntry = true,
        category = ReminderCategory.WORK
    ),
    Reminder(
        id = "rem3",
        title = "Leg day workout",
        notes = "Squats, lunges, and deadlifts",
        latitude = 37.7649,
        longitude = -122.4294,
        locationName = "Gym",
        radiusMeters = 100f,
        isActive = false,
        triggerOnEntry = true,
        category = ReminderCategory.FITNESS
    ),
    Reminder(
        id = "rem4",
        title = "Water the plants",
        notes = "Check the garden too",
        latitude = 37.7749,
        longitude = -122.4194,
        locationName = "Home",
        radiusMeters = 50f,
        isActive = true,
        triggerOnEntry = true,
        triggerOnExit = false,
        category = ReminderCategory.HOME
    ),
    Reminder(
        id = "rem5",
        title = "Try the new latte",
        notes = "Ask for oat milk",
        latitude = 37.7549,
        longitude = -122.4394,
        locationName = "Coffee Shop",
        radiusMeters = 100f,
        isActive = true,
        triggerOnEntry = true,
        category = ReminderCategory.FOOD
    )
)
