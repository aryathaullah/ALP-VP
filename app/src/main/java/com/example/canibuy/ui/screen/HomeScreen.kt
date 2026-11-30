package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundLight
import com.example.canibuy.ui.theme.BluePrimary
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.HomeUiState
import com.example.canibuy.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onAddTransactionClick: () -> Unit,
    onUpcomingClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onItemNameChange = viewModel::onItemNameChange,
        onItemPriceChange = viewModel::onItemPriceChange,
        onCheckPurchase = viewModel::onCheckPurchase,
        onAddTransactionClick = onAddTransactionClick,
        onUpcomingClick = onUpcomingClick
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onItemNameChange: (String) -> Unit,
    onItemPriceChange: (String) -> Unit,
    onCheckPurchase: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onUpcomingClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Good morning, ${uiState.userName} 👋", style = MaterialTheme.typography.titleLarge)
                Text("Let's check your money today.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = { }) {
                Icon(Icons.Filled.NotificationsNone, contentDescription = "Notifications")
            }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3E8FF)),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = BluePrimary, fontWeight = FontWeight.Bold)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("AVAILABLE BALANCE", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Text(uiState.availableBalance, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(18.dp))
                    Text("  Next allowance: ${uiState.nextAllowance}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(uiState.daysRemaining, color = BluePrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFE9ECFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Wallet, contentDescription = null, tint = BluePrimary)
                    }
                    Column(modifier = Modifier.padding(start = 10.dp).weight(1f)) {
                        Text("Can I Buy This?", style = MaterialTheme.typography.titleLarge)
                        Text("Check before you spend.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = uiState.itemName,
                    onValueChange = onItemNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("What do you want to buy?") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = uiState.itemPrice,
                    onValueChange = onItemPriceChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Price (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = onCheckPurchase,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text("Check affordability")
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                if (uiState.showResult) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF8F1)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("SAFE TO BUY · DEMO PREVIEW", color = GreenSuccess, fontWeight = FontWeight.Bold)
                            Text("This is a sample result screen. Financial calculations are not connected yet.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SAFE TO SPEND TODAY", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(uiState.safeToSpend, style = MaterialTheme.typography.titleLarge, color = GreenSuccess)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("DAYS LEFT", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(uiState.daysRemaining, style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            onClick = onUpcomingClick
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("UPCOMING PAYMENT", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(uiState.upcomingTitle, style = MaterialTheme.typography.titleMedium)
                    Text(uiState.upcomingAmount, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Filled.ArrowForward, contentDescription = "See upcoming payments", tint = BluePrimary)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF0FF))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = BluePrimary)
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text("Money Insight", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Your spending is slightly higher than usual. Try keeping a little more money for the next few days.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeContentPreview() {
    HomeContent(
        uiState = HomeUiState(),
        onItemNameChange = {},
        onItemPriceChange = {},
        onCheckPurchase = {},
        onAddTransactionClick = {},
        onUpcomingClick = {}
    )
}
