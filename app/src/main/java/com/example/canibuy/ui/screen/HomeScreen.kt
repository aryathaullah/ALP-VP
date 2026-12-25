package com.example.canibuy.ui.screen

import com.example.canibuy.R
import androidx.compose.runtime.getValue
import com.example.canibuy.ui.theme.DividerNeutral
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import android.app.Activity

import androidx.compose.foundation.background
import com.example.canibuy.ui.theme.YellowOnDark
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.EmeraldDark
import com.example.canibuy.ui.theme.EmeraldLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.GreenSuccess
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.RedSoftBg
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.TextNeutral
import com.example.canibuy.ui.theme.UrbanistFontFamily
import com.example.canibuy.ui.widgets.NavBarSpacer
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
            .background(BackgroundNeutral)
            .verticalScroll(rememberScrollState())
    ) {
        BalanceHero(
            uiState = uiState,
            onNotificationsClick = onNotificationsClick,
            onRetry = onRetry,
            onPriceChange = onPriceChange,
            onCheckPrice = onCheckPrice
        )

        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            HomeSection("Upcoming Bills", onViewAll = onUpcomingClick, emptyText = "No upcoming bills yet".takeIf { uiState.upcomingPayments.isEmpty() }) {
                uiState.upcomingPayments.forEachIndexed { index, payment ->
                    if (index > 0) HomeDivider()
                    HomeRow(
                        title = payment.title,
                        subtitle = "${payment.date} · ${payment.status}",
                        amount = payment.amount,
                        onClick = onUpcomingClick
                    )
                }
            }

            HomeSection("Transactions", onViewAll = onHistoryClick, emptyText = "No transactions yet".takeIf { uiState.recentTransactions.isEmpty() }) {
                uiState.recentTransactions.forEachIndexed { index, transaction ->
                    if (index > 0) HomeDivider()
                    HomeRow(
                        title = transaction.title,
                        subtitle = "${transaction.category} · ${transaction.date}",
                        amount = transaction.amount,
                        amountColor = if (transaction.isIncome) GreenSuccess else TextNeutral,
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
    onRetry: () -> Unit,
    onPriceChange: (String) -> Unit,
    onCheckPrice: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        val controller = WindowCompat.getInsetsController((view.context as Activity).window, view)
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = true }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(HeroGradient)
            .padding(start = 20.dp, end = 20.dp, top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable(onClick = onNotificationsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_notifications), contentDescription = "Notifications", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Safe to Spend Today",
            color = Color.White.copy(alpha = 0.75f),
            fontFamily = QuicksandFontFamily,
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
                fontFamily = QuicksandFontFamily,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = uiState.priceInput,
                    onValueChange = onPriceChange,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardWhite)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    textStyle = TextStyle(color = TextNeutral, fontFamily = UrbanistFontFamily, fontSize = 15.sp),
                    cursorBrush = SolidColor(EmeraldPrimary),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onCheckPrice() }),
                    decorationBox = { field ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${uiState.currencySymbol} ", color = TextNeutralMuted, fontFamily = UrbanistFontFamily, fontSize = 15.sp)
                            Box {
                                if (uiState.priceInput.isEmpty()) {
                                    Text("Check Here...", color = TextNeutralMuted, fontFamily = UrbanistFontFamily, fontSize = 15.sp)
                                }
                                field()
                            }
                        }
                    }
                )
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LimeAccent)
                        .clickable(enabled = !uiState.isChecking, onClick = onCheckPrice),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isChecking) {
                        CircularProgressIndicator(color = EmeraldDark, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Check", tint = EmeraldDark, modifier = Modifier.size(24.dp))
                    }
                }
            }
            uiState.canIBuy?.let { result ->
                val color = when (result.verdict) {
                    "SAFE" -> LimeAccent
                    "CAREFUL" -> YellowOnDark
                    else -> RedSoftBg
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(result.title, color = color, fontFamily = QuicksandFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(result.message, color = Color.White.copy(alpha = 0.75f), fontFamily = QuicksandFontFamily, fontSize = 15.sp, lineHeight = 22.sp)
                }
            }
            uiState.errorMessage?.let { error ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        error,
                        color = Color.White.copy(alpha = 0.75f),
                        fontFamily = QuicksandFontFamily,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Try again",
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onRetry)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        color = LimeAccent,
                        fontFamily = QuicksandFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSection(title: String, onViewAll: () -> Unit, emptyText: String?, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                color = TextNeutral,
                fontFamily = QuicksandFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Text(
                "View All",
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onViewAll)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = TextNeutralMuted,
                fontFamily = QuicksandFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
        if (emptyText != null) {
            EmptyText(emptyText)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardWhite)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun HomeRow(title: String, subtitle: String, amount: String, amountColor: Color = TextNeutral, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextNeutral, fontFamily = QuicksandFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
            Text(subtitle, color = TextNeutralMuted, fontFamily = QuicksandFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
        Text(
            amount,
            color = amountColor,
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Composable
private fun HomeDivider() {
    HorizontalDivider(color = DividerNeutral, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun EmptyText(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        color = TextNeutralMuted,
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        textAlign = TextAlign.Center
    )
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
