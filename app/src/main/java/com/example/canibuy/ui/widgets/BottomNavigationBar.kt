package com.example.canibuy.ui.widgets

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.canibuy.R
import com.example.canibuy.navigation.ActivityRoute
import com.example.canibuy.navigation.HomeRoute
import com.example.canibuy.navigation.ProfileRoute
import com.example.canibuy.navigation.UpcomingRoute
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.TextSecondary

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry.value?.destination

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .shadow(16.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.08f))
                .clip(CircleShape)
                .background(CardWhite)
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                label = "Home",
                selected = currentDestination?.hasRoute<HomeRoute>() == true,
                icon = { selected -> painterResource(if (selected) R.drawable.ic_nav_home_filled else R.drawable.ic_nav_home) },
                onClick = { navController.navigate(HomeRoute) { launchSingleTop = true } }
            )
            NavItem(
                label = "Transaction",
                selected = currentDestination?.hasRoute<ActivityRoute>() == true,
                icon = { selected -> painterResource(if (selected) R.drawable.ic_nav_receipt_filled else R.drawable.ic_nav_receipt) },
                onClick = { navController.navigate(ActivityRoute) { launchSingleTop = true } }
            )
            NavItem(
                label = "Bills",
                selected = currentDestination?.hasRoute<UpcomingRoute>() == true,
                icon = { selected -> painterResource(if (selected) R.drawable.ic_nav_card_filled else R.drawable.ic_nav_card) },
                onClick = { navController.navigate(UpcomingRoute) { launchSingleTop = true } }
            )
            NavItem(
                label = "Profile",
                selected = currentDestination?.hasRoute<ProfileRoute>() == true,
                icon = { rememberVectorPainter(Icons.Rounded.Person) },
                onClick = { navController.navigate(ProfileRoute) { launchSingleTop = true } }
            )
        }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    selected: Boolean,
    icon: @Composable (Boolean) -> Painter,
    onClick: () -> Unit
) {
    val background by animateColorAsState(if (selected) EmeraldPrimary else Color.Transparent, label = "navBackground")
    val content by animateColorAsState(if (selected) CardWhite else TextSecondary, label = "navContent")

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon(selected), contentDescription = label, tint = content, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = content,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
