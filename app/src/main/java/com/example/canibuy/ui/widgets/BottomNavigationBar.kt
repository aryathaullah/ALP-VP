package com.example.canibuy.ui.widgets

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.canibuy.navigation.ActivityRoute
import com.example.canibuy.navigation.HomeRoute
import com.example.canibuy.navigation.ProfileRoute
import com.example.canibuy.navigation.UpcomingRoute
import com.example.canibuy.ui.theme.BluePrimary

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry.value?.destination

    NavigationBar {
        NavigationBarItem(
            selected = currentDestination?.hasRoute<HomeRoute>() == true,
            onClick = { navController.navigate(HomeRoute) { launchSingleTop = true } },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = BluePrimary)
        )
        NavigationBarItem(
            selected = currentDestination?.hasRoute<ActivityRoute>() == true,
            onClick = { navController.navigate(ActivityRoute) { launchSingleTop = true } },
            icon = { Icon(Icons.Filled.Wallet, contentDescription = "Activity") },
            label = { Text("Activity") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = BluePrimary)
        )
        NavigationBarItem(
            selected = currentDestination?.hasRoute<UpcomingRoute>() == true,
            onClick = { navController.navigate(UpcomingRoute) { launchSingleTop = true } },
            icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Upcoming") },
            label = { Text("Upcoming") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = BluePrimary)
        )
        NavigationBarItem(
            selected = currentDestination?.hasRoute<ProfileRoute>() == true,
            onClick = { navController.navigate(ProfileRoute) { launchSingleTop = true } },
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = BluePrimary)
        )
    }
}
