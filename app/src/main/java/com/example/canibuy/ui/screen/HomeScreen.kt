package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.model.UpcomingPayment
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.EmeraldDark
import com.example.canibuy.ui.theme.EmeraldLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSoftBg
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.RedSoftBg
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.PlusJakartaSansFontFamily
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.ui.widgets.GlassIconButton
import com.example.canibuy.ui.widgets.ListRow
import com.example.canibuy.ui.widgets.PillAction
import com.example.canibuy.ui.widgets.RoundAction
import com.example.canibuy.ui.widgets.SectionHeader
import com.example.canibuy.ui.widgets.amountText
import com.example.canibuy.viewmodel.HomeUiState
import com.example.canibuy.viewmodel.HomeViewModel
import com.example.canibuy.viewmodel.RecentTransactionUi

private val HeroGradient = Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary, EmeraldLight))

@Composable
fun HomeScreen(
    onAddTransactionClick: () -> Unit,
    onUpcomingClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Reload balance, budget, recent transactions and bills from the backend every time Home is shown.
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    HomeContent(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onItemNameChange = viewModel::onItemNameChange,
        onItemPriceChange = viewModel::onItemPriceChange,
        onCheckPurchase = viewModel::onCheckPurchase,
        onAddTransactionClick = onAddTransactionClick,
        onUpcomingClick = onUpcomingClick,
        onNotificationsClick = onNotificationsClick,
        onHistoryClick = onHistoryClick
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onRetry: () -> Unit = {},
    onItemNameChange: (String) -> Unit,
    onItemPriceChange: (String) -> Unit,
    onCheckPurchase: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onUpcomingClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        BalanceHero(
            uiState = uiState,
            onItemNameChange = onItemNameChange,
            onItemPriceChange = onItemPriceChange,
            onCheckPurchase = onCheckPurchase,
            onNotificationsClick = onNotificationsClick
        )

        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillAction(Icons.Outlined.Add, "Add", onAddTransactionClick, Modifier.weight(1f))
                RoundAction(Icons.AutoMirrored.Outlined.ReceiptLong, "Transaction history", onHistoryClick)
                PillAction(Icons.Outlined.CalendarMonth, "Upcoming", onUpcomingClick, Modifier.weight(1f))
            }

            CashflowSection(uiState)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Recent transactions", onViewAll = onHistoryClick)
                if (uiState.recentTransactions.isEmpty()) {
                    Text(
                        if (uiState.isCashflowLoading) "Loading…"
                        else "No transactions yet. Add one, or they show up here when a bank notification comes in.",
                        color = TextSecondary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }
                uiState.recentTransactions.forEach { transaction ->
                    ListRow(
                        icon = if (transaction.isIncome) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                        title = transaction.title,
                        subtitle = transaction.subtitle,
                        amount = transaction.amount,
                        amountColor = if (transaction.isIncome) GreenSuccess else RedExpense,
                        onClick = onHistoryClick
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("Upcoming Payments", onViewAll = onUpcomingClick)
                if (uiState.upcomingPayments.isEmpty()) {
                    Text(
                        "No upcoming payments.",
                        color = TextSecondary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.sp
                    )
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BackgroundAlabaster)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Prediction",
                    color = TextPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(
                    predictionText(uiState),
                    color = TextSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
                if (uiState.budgetError != null || uiState.cashflowMessage != null) {
                    Text(
                        "Try again",
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onRetry)
                            .padding(vertical = 4.dp),
                        color = EmeraldPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CashflowSection(uiState: HomeUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("Cashflow")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CashflowCard(
                label = "Income",
                amount = uiState.totalIncome,
                icon = Icons.Outlined.ArrowDownward,
                tint = GreenSuccess,
                background = GreenSoftBg,
                modifier = Modifier.weight(1f)
            )
            CashflowCard(
                label = "Expense",
                amount = uiState.totalExpense,
                icon = Icons.Outlined.ArrowUpward,
                tint = RedExpense,
                background = RedSoftBg,
                modifier = Modifier.weight(1f)
            )
        }
        uiState.cashflowMessage?.let { message ->
            Text(
                message,
                color = TextSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun CashflowCard(
    label: String,
    amount: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, color = TextSecondary, fontFamily = PlusJakartaSansFontFamily, fontSize = 12.sp)
        }
        Text(
            amount,
            color = TextPrimary,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
private fun BalanceHero(
    uiState: HomeUiState,
    onItemNameChange: (String) -> Unit,
    onItemPriceChange: (String) -> Unit,
    onCheckPurchase: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(HeroGradient)
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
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
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.weight(1f))
            GlassIconButton(Icons.Outlined.NotificationsNone, "Notifications", onNotificationsClick)
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Available balance",
            color = Color.White.copy(alpha = 0.75f),
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            amountText(uiState.availableBalance, Color.White.copy(alpha = 0.55f)),
            color = Color.White,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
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
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(28.dp))
        CanIBuyStack(uiState, onItemNameChange, onItemPriceChange, onCheckPurchase)
    }
}

/**
 * The reference's stacked bank cards, reused as the Can I Buy panel:
 * two thin glass layers peek out behind the front card.
 */
@Composable
private fun CanIBuyStack(
    uiState: HomeUiState,
    onItemNameChange: (String) -> Unit,
    onItemPriceChange: (String) -> Unit,
    onCheckPurchase: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Color.White.copy(alpha = 0.08f))
        )
        Box(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(Color.White.copy(alpha = 0.12f))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    "Can I buy this?",
                    modifier = Modifier.weight(1f),
                    color = Color.White,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = (-0.5).sp
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Safe today",
                        color = Color.White.copy(alpha = 0.6f),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.sp
                    )
                    Text(
                        uiState.safeToSpend,
                        color = Color.White,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Check a purchase against your bills, savings and next allowance.",
                color = Color.White.copy(alpha = 0.7f),
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))
            GlassField(uiState.itemName, onItemNameChange, "What do you want to buy?")
            Spacer(Modifier.height(8.dp))
            GlassField(uiState.itemPrice, onItemPriceChange, "Price (Rp)", KeyboardType.Number)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(LimeAccent)
                    .clickable(onClick = onCheckPurchase),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (uiState.isChecking) "Checking..." else "Check affordability",
                    color = EmeraldDark,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = EmeraldDark,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (uiState.showResult) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            uiState.resultTitle,
                            color = Color.White,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            uiState.resultMessage,
                            color = Color.White.copy(alpha = 0.7f),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(placeholder, color = Color.White.copy(alpha = 0.6f), fontFamily = PlusJakartaSansFontFamily, fontSize = 15.sp)
        },
        textStyle = TextStyle(fontFamily = PlusJakartaSansFontFamily, fontSize = 15.sp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White.copy(alpha = 0.16f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.10f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

private fun predictionText(uiState: HomeUiState): String = when {
    uiState.budgetError != null -> uiState.budgetError
    uiState.isBudgetLoading && uiState.nextAllowance == "-" -> "Calculating your budget..."
    uiState.isOnTrack -> "At your usual pace, you'll still have ${uiState.projectedEndBalance} left when your allowance arrives on ${uiState.nextAllowance}."
    else -> "At your usual pace, you'll be ${uiState.projectedEndBalance} short before your allowance on ${uiState.nextAllowance}. Try spending a little less each day."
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
            uiState = HomeUiState(
                userName = "Arya",
                availableBalance = "Rp3.450.000",
                safeToSpend = "Rp85.000",
                daysRemaining = "11 days",
                nextAllowance = "25 Dec 2026",
                projectedEndBalance = "Rp420.000",
                upcomingPayments = com.example.canibuy.data.CanIBuySampleData.upcomingPayments,
                totalIncome = "Rp5.000.000",
                totalExpense = "Rp1.550.000",
                isCashflowLoading = false,
                recentTransactions = listOf(
                    RecentTransactionUi("1", "Kopi Kenangan", "Belanja · 07 Des, 13:45", "-Rp20.000", false),
                    RecentTransactionUi("2", "BUDI SANTOSO", "Transfer Rekening · 06 Des, 09:10", "+Rp500.000", true)
                )
            ),
            onItemNameChange = {},
            onItemPriceChange = {},
            onCheckPurchase = {},
            onAddTransactionClick = {},
            onUpcomingClick = {}
        )
    }
}
