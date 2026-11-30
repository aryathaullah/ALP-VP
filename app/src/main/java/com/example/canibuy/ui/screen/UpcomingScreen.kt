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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.ui.theme.BackgroundLight
import com.example.canibuy.ui.theme.BluePrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.UpcomingUiState
import com.example.canibuy.viewmodel.UpcomingViewModel

@Composable
fun UpcomingScreen(
    onAddPaymentClick: () -> Unit,
    viewModel: UpcomingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UpcomingContent(uiState = uiState, onAddPaymentClick = onAddPaymentClick)
}

@Composable
fun UpcomingContent(
    uiState: UpcomingUiState,
    onAddPaymentClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Upcoming", style = MaterialTheme.typography.headlineSmall)
                Text("Payments you don't want to forget.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = onAddPaymentClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(" Add")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEDEFFF))
        ) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(30.dp))
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("Next 30 days", fontWeight = FontWeight.SemiBold)
                    Text("4 payments · Rp1.505.000", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Text("Your payments", style = MaterialTheme.typography.titleLarge)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp)) {
                uiState.payments.forEachIndexed { index, payment ->
                    PaymentRow(payment)
                    if (index != uiState.payments.lastIndex) {
                        androidx.compose.material3.HorizontalDivider(color = Color(0xFFF0F1F5))
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentRow(payment: UpcomingPayment) {
    val icon = when (payment.iconName) {
        "home" -> Icons.Filled.Home
        "wifi" -> Icons.Filled.Wifi
        "school" -> Icons.Filled.School
        else -> Icons.Filled.MusicNote
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFF0F2FF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = BluePrimary)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(payment.title, fontWeight = FontWeight.SemiBold)
            Text(payment.date, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(payment.status, color = BluePrimary, style = MaterialTheme.typography.labelSmall)
        }
        Text(payment.amount, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UpcomingContentPreview() {
    UpcomingContent(UpcomingUiState(), {})
}
