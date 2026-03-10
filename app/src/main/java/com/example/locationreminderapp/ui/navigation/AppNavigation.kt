package com.example.locationreminderapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.locationreminderapp.ui.screens.*
import com.example.locationreminderapp.viewmodel.ReminderViewModel

object Routes {
    const val HOME = "home"
    const val LOCATION_LIST = "location_list"
    const val ADD_REMINDER = "add_reminder"
    const val MAP_VIEW = "map_view"
    const val GEOFENCE_SETUP = "geofence_setup"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: ReminderViewModel
) {
    val reminders by viewModel.reminders.collectAsState()
    val locations by viewModel.locations.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val defaultRadius by viewModel.defaultRadius.collectAsState()
    val selectedLatitude by viewModel.selectedLatitude.collectAsState()
    val selectedLongitude by viewModel.selectedLongitude.collectAsState()
    val geofenceRadius by viewModel.geofenceRadius.collectAsState()
    val triggerOnEntry by viewModel.triggerOnEntry.collectAsState()
    val triggerOnExit by viewModel.triggerOnExit.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                reminders = reminders,
                onToggleReminder = viewModel::toggleReminderActive,
                onDeleteReminder = viewModel::deleteReminder,
                onNavigateToAddReminder = { navController.navigate(Routes.ADD_REMINDER) },
                onNavigateToLocationList = { navController.navigate(Routes.LOCATION_LIST) },
                onNavigateToMapView = { navController.navigate(Routes.MAP_VIEW) },
                onNavigateToGeofenceSetup = { navController.navigate(Routes.GEOFENCE_SETUP) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.LOCATION_LIST) {
            LocationListScreen(
                locations = locations,
                onToggleFavorite = viewModel::toggleLocationFavorite,
                onDeleteLocation = viewModel::deleteLocation,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADD_REMINDER) {
            AddReminderScreen(
                locations = locations,
                selectedLatitude = selectedLatitude,
                selectedLongitude = selectedLongitude,
                geofenceRadius = geofenceRadius,
                triggerOnEntry = triggerOnEntry,
                triggerOnExit = triggerOnExit,
                onAddReminder = viewModel::addReminder,
                onNavigateToMapView = { navController.navigate(Routes.MAP_VIEW) },
                onNavigateToGeofenceSetup = { navController.navigate(Routes.GEOFENCE_SETUP) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MAP_VIEW) {
            MapViewScreen(
                reminders = reminders,
                selectedLatitude = selectedLatitude,
                selectedLongitude = selectedLongitude,
                geofenceRadius = geofenceRadius,
                onSetCoordinates = viewModel::setSelectedCoordinates,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.GEOFENCE_SETUP) {
            GeofenceSetupScreen(
                radius = geofenceRadius,
                triggerOnEntry = triggerOnEntry,
                triggerOnExit = triggerOnExit,
                onRadiusChange = viewModel::setGeofenceRadius,
                onEntryChange = viewModel::setTriggerOnEntry,
                onExitChange = viewModel::setTriggerOnExit,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                isDarkMode = isDarkMode,
                notificationsEnabled = notificationsEnabled,
                defaultRadius = defaultRadius,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onToggleNotifications = viewModel::toggleNotifications,
                onDefaultRadiusChange = viewModel::setDefaultRadius,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
