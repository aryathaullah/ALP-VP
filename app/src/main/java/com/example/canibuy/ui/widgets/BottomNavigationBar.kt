package com.example.canibuy.ui.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.canibuy.navigation.ActivityRoute
import com.example.canibuy.navigation.HomeRoute
import com.example.canibuy.navigation.ProfileRoute
import com.example.canibuy.navigation.UpcomingRoute
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.LimeSoft
import com.example.canibuy.ui.theme.TextSecondary

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry.value?.destination

    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = EmeraldPrimary,
        selectedTextColor = EmeraldPrimary,
        indicatorColor = LimeSoft,
        unselectedIconColor = TextSecondary,
        unselectedTextColor = TextSecondary
    )

    Column {
        HorizontalDivider(thickness = 1.dp, color = DividerLight)
        NavigationBar(
            containerColor = CardWhite,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = currentDestination?.hasRoute<HomeRoute>() == true,
                onClick = { navController.navigate(HomeRoute) { launchSingleTop = true } },
                icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                label = { Text("Home", style = MaterialTheme.typography.labelMedium) },
                colors = itemColors
            )
            NavigationBarItem(
                selected = currentDestination?.hasRoute<ActivityRoute>() == true,
                onClick = { navController.navigate(ActivityRoute) { launchSingleTop = true } },
                icon = { Icon(Icons.Filled.Wallet, contentDescription = "Activity") },
                label = { Text("Activity", style = MaterialTheme.typography.labelMedium) },
                colors = itemColors
            )
            NavigationBarItem(
                selected = currentDestination?.hasRoute<UpcomingRoute>() == true,
                onClick = { navController.navigate(UpcomingRoute) { launchSingleTop = true } },
                icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Upcoming") },
                label = { Text("Upcoming", style = MaterialTheme.typography.labelMedium) },
                colors = itemColors
            )
            NavigationBarItem(
                selected = currentDestination?.hasRoute<ProfileRoute>() == true,
                onClick = { navController.navigate(ProfileRoute) { launchSingleTop = true } },
                icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                label = { Text("Profile", style = MaterialTheme.typography.labelMedium) },
                colors = itemColors
            )
        }
    }
}
