package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import com.example.canibuy.ui.theme.YellowWarning
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.CardWhite
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.model.Transaction
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.EmeraldDark
import com.example.canibuy.ui.theme.EmeraldLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.UrbanistFontFamily
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.widgets.GlassIconButton
import com.example.canibuy.ui.widgets.ListRow
import com.example.canibuy.ui.widgets.SectionHeader
import com.example.canibuy.ui.widgets.amountText
import com.example.canibuy.viewmodel.HomeUiState
import com.example.canibuy.viewmodel.HomeViewModel

private val HeroGradient = Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldLight))

@Composable
fun HomeScreen(
    onUpcomingClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadBudget()
    }

    HomeContent(
        uiState = uiState,
        onRetry = viewModel::loadBudget,
        onPriceChange = viewModel::onPriceChange,
        onCheckPrice = viewModel::onCheckPrice,
        onUpcomingClick = onUpcomingClick,
        onNotificationsClick = onNotificationsClick,
        onHistoryClick = onHistoryClick
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onRetry: () -> Unit = {},
    onPriceChange: (String) -> Unit = {},
    onCheckPrice: () -> Unit = {},
    onUpcomingClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundAlabaster)
            .verticalScroll(rememberScrollState())
    ) {
        BalanceHero(
            uiState = uiState,
            onNotificationsClick = onNotificationsClick,
            onRetry = onRetry
        )

        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            CanIBuyCard(
                uiState = uiState,
                onPriceChange = onPriceChange,
                onCheckPrice = onCheckPrice
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Upcoming Bills", onViewAll = onUpcomingClick)
                if (uiState.upcomingPayments.isEmpty()) {
                    EmptyText("No upcoming bills yet")
                }
                uiState.upcomingPayments.forEach { payment ->
                    ListRow(
                        icon = paymentIcon(payment),
                        title = payment.title,
                        subtitle = "${payment.date} · ${payment.status}",
                        amount = payment.amount,
                        onClick = onUpcomingClick
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Transactions", onViewAll = onHistoryClick)
                if (uiState.recentTransactions.isEmpty()) {
                    EmptyText("No transactions yet")
                }
                uiState.recentTransactions.forEach { transaction ->
                    ListRow(
                        icon = transactionIcon(transaction),
                        title = transaction.title,
                        subtitle = "${transaction.date} · ${transaction.category}",
                        amount = transaction.amount,
                        amountColor = if (transaction.isIncome) GreenSuccess else TextPrimary,
                        onClick = onHistoryClick
                    )
                }
            }
        }

        NavBarSpacer()
    }
}

@Composable
private fun BalanceHero(
    uiState: HomeUiState,
    onNotificationsClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(HeroGradient)
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    uiState.userName.take(1),
                    color = Color.White,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.weight(1f))
            GlassIconButton(Icons.Outlined.NotificationsNone, "Notifications", onNotificationsClick)
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Safe to spend today",
            color = Color.White.copy(alpha = 0.75f),
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            amountText(uiState.safeToSpend, Color.White.copy(alpha = 0.55f)),
            color = Color.White,
            style = TextStyle(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = (-1).sp,
                fontFeatureSettings = "tnum",
                textAlign = TextAlign.Center
            )
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.CalendarMonth, null, tint = Color.White, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                "Allowance in ${uiState.daysRemaining}",
                color = Color.White.copy(alpha = 0.9f),
                fontFamily = UrbanistFontFamily,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Prediction",
                color = Color.White,
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                predictionText(uiState),
                color = Color.White.copy(alpha = 0.75f),
                fontFamily = UrbanistFontFamily,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            if (uiState.errorMessage != null) {
                Text(
                    "Try again",
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onRetry)
                        .padding(vertical = 4.dp),
                    color = LimeAccent,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

private fun predictionText(uiState: HomeUiState): String {
    return when {
        uiState.errorMessage != null -> uiState.errorMessage
        uiState.isLoading -> "Calculating your budget..."
        uiState.isOnTrack -> "At your usual pace, you'll still have ${uiState.projectedEndBalance} left when your allowance arrives on ${uiState.nextAllowance}."
        else -> "At your usual pace, you'll be ${uiState.projectedEndBalance} short before your allowance on ${uiState.nextAllowance}. Try spending a little less each day."
    }
}

@Composable
private fun CanIBuyCard(
    uiState: HomeUiState,
    onPriceChange: (String) -> Unit,
    onCheckPrice: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Ask Here!")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardWhite)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = uiState.priceInput,
                    onValueChange = onPriceChange,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(BackgroundAlabaster)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    textStyle = TextStyle(color = TextPrimary, fontFamily = UrbanistFontFamily, fontSize = 15.sp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onCheckPrice() }),
                    decorationBox = { field ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${uiState.currencySymbol} ", color = TextSecondary, fontFamily = UrbanistFontFamily, fontSize = 15.sp)
                            Box {
                                if (uiState.priceInput.isEmpty()) {
                                    Text("Item price", color = TextSecondary, fontFamily = UrbanistFontFamily, fontSize = 15.sp)
                                }
                                field()
                            }
                        }
                    }
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    if (uiState.isChecking) "..." else "Check",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EmeraldPrimary)
                        .clickable(enabled = !uiState.isChecking, onClick = onCheckPrice)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    color = Color.White,
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
            uiState.canIBuy?.let { result ->
                val color = when (result.verdict) {
                    "SAFE" -> GreenSuccess
                    "CAREFUL" -> YellowWarning
                    else -> RedExpense
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(result.title, color = color, fontFamily = UrbanistFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(result.message, color = TextSecondary, fontFamily = UrbanistFontFamily, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(
        text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        color = TextSecondary,
        fontFamily = UrbanistFontFamily,
        fontSize = 15.sp,
        textAlign = TextAlign.Center
    )
}

private fun transactionIcon(transaction: Transaction): ImageVector = when {
    transaction.isIncome -> Icons.Outlined.Payments
    transaction.category == "Food" -> Icons.Outlined.Restaurant
    transaction.category == "Transport" -> Icons.Outlined.DirectionsBus
    transaction.category == "Shopping" -> Icons.Outlined.ShoppingBag
    else -> Icons.AutoMirrored.Outlined.ReceiptLong
}

private fun paymentIcon(payment: UpcomingPayment): ImageVector = when (payment.iconName) {
    "home" -> Icons.Outlined.Home
    "wifi" -> Icons.Outlined.Wifi
    "school" -> Icons.Outlined.School
    else -> Icons.Outlined.MusicNote
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeContentPreview() {
    CanIBuyTheme {
        HomeContent(
            uiState = HomeUiState(),
            onUpcomingClick = {}
        )
    }
}
