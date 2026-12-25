package com.example.canibuy

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Alignment
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.canibuy.repository.NotificationTransactionSync
import com.example.canibuy.service.Session
import com.example.canibuy.navigation.AddPaymentRoute
import com.example.canibuy.navigation.AddTransactionRoute
import com.example.canibuy.navigation.AppNavHost
import com.example.canibuy.navigation.HomeRoute
import com.example.canibuy.navigation.LoginRoute
import com.example.canibuy.navigation.NotificationDemoRoute
import com.example.canibuy.navigation.RegisterRoute
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.widgets.BottomNavigationBar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        Session.init(this)
        NotificationTransactionSync.start(this)

        setContent {
            CanIBuyTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination

                val showBottomBar =
                    currentDestination?.hasRoute<AddTransactionRoute>() != true &&
                    currentDestination?.hasRoute<AddPaymentRoute>() != true &&
                    currentDestination?.hasRoute<NotificationDemoRoute>() != true &&
                    currentDestination?.hasRoute<LoginRoute>() != true &&
                    currentDestination?.hasRoute<RegisterRoute>() != true

                Box(modifier = Modifier.fillMaxSize().background(BackgroundNeutral)) {
                    AppNavHost(
                        navController = navController,
                        modifier = Modifier
                            .then(if (currentDestination?.hasRoute<LoginRoute>() == true || currentDestination?.hasRoute<RegisterRoute>() == true || currentDestination?.hasRoute<HomeRoute>() == true) Modifier else Modifier.statusBarsPadding())
                            .then(if (showBottomBar) Modifier else Modifier.navigationBarsPadding())
                    )
                    if (showBottomBar) {
                        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                            BottomNavigationBar(navController)
                        }
                    }
                }
            }
        }
    }
}
