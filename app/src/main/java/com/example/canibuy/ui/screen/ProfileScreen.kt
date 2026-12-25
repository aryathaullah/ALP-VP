package com.example.canibuy.ui.screen

import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.ui.res.vectorResource
import com.example.canibuy.ui.widgets.FormChips
import com.example.canibuy.ui.widgets.FormField
import com.example.canibuy.ui.widgets.FormDialog
import com.example.canibuy.viewmodel.Formatters
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.example.canibuy.R
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.scale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.widgets.NavBarSpacer
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.DividerNeutral
import com.example.canibuy.ui.theme.GreenToggle
import com.example.canibuy.ui.theme.IconNeutral
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.TextNeutral
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.TextNeutralSoft
import com.example.canibuy.ui.theme.withFontFamily
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.viewmodel.ProfileEditField
import com.example.canibuy.viewmodel.ProfileUiState
import com.example.canibuy.viewmodel.ProfileViewModel
import com.example.canibuy.viewmodel.currencyNames

@Composable
fun ProfileScreen(
    onNotificationDemoClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    ProfileContent(
        uiState = uiState,
        onNotificationChange = viewModel::onNotificationChange,
        onOpenEdit = viewModel::onOpenEdit,
        onDismissEdit = viewModel::onDismissEdit,
        onSaveUserInfo = viewModel::onSaveUserInfo,
        onSaveCurrency = viewModel::onSaveCurrency,
        onSaveAllowanceCycle = viewModel::onSaveAllowanceCycle,
        onSaveEmergencyReserve = viewModel::onSaveEmergencyReserve,
        onNotificationDemoClick = onNotificationDemoClick,
        onLogoutClick = onLogout
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onNotificationChange: (Boolean) -> Unit,
    onOpenEdit: (ProfileEditField) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveUserInfo: (String, String) -> Unit,
    onSaveCurrency: (String) -> Unit,
    onSaveAllowanceCycle: (String) -> Unit,
    onSaveEmergencyReserve: (String) -> Unit,
    onNotificationDemoClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    MaterialTheme(typography = MaterialTheme.typography.withFontFamily(QuicksandFontFamily)) {
        ProfileBody(
            uiState = uiState,
            onNotificationChange = onNotificationChange,
            onOpenEdit = onOpenEdit,
            onDismissEdit = onDismissEdit,
            onSaveUserInfo = onSaveUserInfo,
            onSaveCurrency = onSaveCurrency,
            onSaveAllowanceCycle = onSaveAllowanceCycle,
            onSaveEmergencyReserve = onSaveEmergencyReserve,
            onNotificationDemoClick = onNotificationDemoClick,
            onLogoutClick = onLogoutClick
        )
    }
}

@Composable
private fun ProfileBody(
    uiState: ProfileUiState,
    onNotificationChange: (Boolean) -> Unit,
    onOpenEdit: (ProfileEditField) -> Unit,
    onDismissEdit: () -> Unit,
    onSaveUserInfo: (String, String) -> Unit,
    onSaveCurrency: (String) -> Unit,
    onSaveAllowanceCycle: (String) -> Unit,
    onSaveEmergencyReserve: (String) -> Unit,
    onNotificationDemoClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val profile = uiState.profile
    val initialLetter = profile.name.firstOrNull()?.uppercase() ?: "U"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundNeutral)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profile",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            color = TextNeutralSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 8.dp)
        )
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(CardWhite)
                .clickable { onOpenEdit(ProfileEditField.USER_INFO) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(EmeraldPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(initialLetter, color = LimeAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = TextNeutral)
                Text(profile.email, color = TextNeutralMuted, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
            }
            Icon(RoundedChevron, contentDescription = "Edit Profile", tint = TextNeutralMuted, modifier = Modifier.size(16.dp))
        }

        ProfileMenuGroup {
            ProfileMenuRow(painterResource(R.drawable.ic_currency), "Currency", iconTint = Color.Unspecified, iconSize = 18.dp) { onOpenEdit(ProfileEditField.CURRENCY) }
            ProfileMenuDivider()
            ProfileMenuRow(painterResource(R.drawable.ic_allowance_cycle), "Allowance Cycle", iconTint = Color.Unspecified, iconSize = 20.dp) { onOpenEdit(ProfileEditField.ALLOWANCE_CYCLE) }
            ProfileMenuDivider()
            ProfileMenuRow(Icons.Outlined.Shield, "Emergency Reserve") { onOpenEdit(ProfileEditField.EMERGENCY_RESERVE) }
        }

        ProfileMenuGroup {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_notifications), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(18.dp))
                Text(
                    text = "Notifications",
                    style = ProfileMenuTextStyle(),
                    color = TextNeutral,
                    modifier = Modifier.weight(1f).padding(start = 12.dp)
                )
                Switch(
                    checked = profile.notificationsEnabled,
                    onCheckedChange = onNotificationChange,
                    modifier = Modifier.scale(0.8f),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = GreenToggle,
                        checkedBorderColor = GreenToggle,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = DividerNeutral,
                        uncheckedBorderColor = DividerNeutral
                    )
                )
            }
            // ProfileMenuDivider()
            // ProfileMenuRow(Icons.Outlined.Science, "Notification grabber demo", onClick = onNotificationDemoClick)
        }

        ProfileMenuGroup {
            ProfileMenuRow(painterResource(R.drawable.ic_help_support), "Help & Support", iconTint = Color.Unspecified, iconSize = 18.dp) {}
            ProfileMenuDivider()
            ProfileMenuRow(Icons.AutoMirrored.Outlined.Logout, "Log out", color = RedExpense, showChevron = false, onClick = onLogoutClick)
        }
        NavBarSpacer()
    }

    when (uiState.activeEditField) {
        ProfileEditField.USER_INFO -> {
            var name by remember { mutableStateOf(profile.name) }
            var email by remember { mutableStateOf(profile.email) }
            FormDialog(title = "Edit Profile", onDismiss = onDismissEdit, confirmText = "Save", onConfirm = { onSaveUserInfo(name, email) }) {
                FormField(name, { name = it }, "Full Name", label = "Full Name", icon = ImageVector.vectorResource(R.drawable.ic_person_line))
                FormField(email, { email = it }, "Email", label = "Email", icon = Icons.Rounded.MailOutline, keyboardType = KeyboardType.Email)
            }
        }

        ProfileEditField.CURRENCY -> {
            var selectedCurrency by remember { mutableStateOf(currencyNames.values.firstOrNull { profile.currency.startsWith(it) } ?: profile.currency) }
            FormDialog(title = "Select Currency", onDismiss = onDismissEdit, confirmText = "Save", onConfirm = { onSaveCurrency(selectedCurrency) }) {
                FormChips(currencyNames.values.map { it to it }, selectedCurrency) { selectedCurrency = it }
            }
        }

        ProfileEditField.ALLOWANCE_CYCLE -> {
            var cycle by remember { mutableStateOf(profile.allowanceCycle) }
            FormDialog(title = "Allowance Cycle", onDismiss = onDismissEdit, confirmText = "Save", onConfirm = { onSaveAllowanceCycle(cycle) }) {
                FormField(cycle, { cycle = it }, "e.g. 20", label = "Day of the month", icon = Icons.Outlined.CalendarToday, keyboardType = KeyboardType.Number)
            }
        }

        ProfileEditField.EMERGENCY_RESERVE -> {
            var reserve by remember { mutableStateOf(profile.emergencyReserveInput) }
            FormDialog(title = "Emergency Reserve", onDismiss = onDismissEdit, confirmText = "Save", onConfirm = { onSaveEmergencyReserve(reserve) }) {
                FormField(
                    reserve,
                    { reserve = Formatters.cleanAmountInput(it, profile.currencyRate) },
                    "0",
                    label = "Amount (${Formatters.currencySymbol(profile.currencyRate)})",
                    icon = Icons.Outlined.Payments,
                    keyboardType = KeyboardType.Decimal
                )
            }
        }

        null -> Unit
    }
}

private val RoundedChevron = ImageVector.Builder("RoundedChevron", 24.dp, 24.dp, 24f, 24f)
    .path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        moveTo(9f, 5.5f)
        lineTo(12.4f, 8.9f)
        quadTo(15.5f, 12f, 12.4f, 15.1f)
        lineTo(9f, 18.5f)
    }
    .build()

@Composable
private fun ProfileMenuGroup(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardWhite)
            .padding(vertical = 4.dp)
    ) {
        content()
    }
}

@Composable
private fun ProfileMenuTextStyle() = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)

@Composable
private fun ProfileMenuDivider() {
    HorizontalDivider(color = DividerNeutral, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    color: Color = TextNeutral,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    ProfileMenuRow(rememberVectorPainter(icon), title, color, if (color == TextNeutral) IconNeutral else color, 18.dp, showChevron, onClick)
}

@Composable
private fun ProfileMenuRow(
    icon: Painter,
    title: String,
    color: Color = TextNeutral,
    iconTint: Color = color,
    iconSize: Dp = 18.dp,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(iconSize))
        Text(
            text = title,
            style = ProfileMenuTextStyle(),
            color = color,
            modifier = Modifier.padding(start = 30.dp - iconSize)
        )
        Spacer(modifier = Modifier.weight(1f))
        if (showChevron) {
            Icon(
                RoundedChevron,
                contentDescription = null,
                tint = TextNeutralMuted,
                modifier = Modifier.padding(start = 4.dp).size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileContentPreview() {
    CanIBuyTheme {
        ProfileContent(
            uiState = ProfileUiState(),
            onNotificationChange = {},
            onOpenEdit = {},
            onDismissEdit = {},
            onSaveUserInfo = { _, _ -> },
            onSaveCurrency = {},
            onSaveAllowanceCycle = {},
            onSaveEmergencyReserve = {}
        )
    }
}
