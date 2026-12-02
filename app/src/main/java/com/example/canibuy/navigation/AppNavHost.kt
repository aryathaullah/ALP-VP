package com.example.canibuy.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.canibuy.ui.screen.ActivityScreen
import com.example.canibuy.ui.screen.AddPaymentScreen
import com.example.canibuy.ui.screen.AddTransactionScreen
import com.example.canibuy.ui.screen.HomeScreen
import com.example.canibuy.ui.screen.NotificationDemoScreen
import com.example.canibuy.ui.screen.ProfileScreen
import com.example.canibuy.ui.screen.UpcomingScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onAddTransactionClick = {
                    navController.navigate(AddTransactionRoute) { launchSingleTop = true }
                },
                onUpcomingClick = {
                    navController.navigate(UpcomingRoute) { launchSingleTop = true }
                },
                onNotificationsClick = {
                    navController.navigate(NotificationDemoRoute) { launchSingleTop = true }
                },
                onHistoryClick = {
                    navController.navigate(ActivityRoute) { launchSingleTop = true }
                }
            )
        }

        composable<ActivityRoute> {
            ActivityScreen(
                onAddTransactionClick = {
                    navController.navigate(AddTransactionRoute) { launchSingleTop = true }
                }
            )
        }

        composable<UpcomingRoute> {
            UpcomingScreen(
                onAddPaymentClick = {
                    navController.navigate(AddPaymentRoute) { launchSingleTop = true }
                }
            )
        }

        composable<ProfileRoute> {
            ProfileScreen(
                onNotificationDemoClick = {
                    navController.navigate(NotificationDemoRoute) { launchSingleTop = true }
                }
            )
        }

        composable<NotificationDemoRoute> {
            NotificationDemoScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable<AddTransactionRoute> {
            AddTransactionScreen(
                onCancel = { navController.popBackStack() },
                onFinish = { navController.popBackStack() }
            )
        }

        composable<AddPaymentRoute> {
            AddPaymentScreen(
                onCancel = { navController.popBackStack() },
                onFinish = { navController.popBackStack() }
            )
        }
    }
}
