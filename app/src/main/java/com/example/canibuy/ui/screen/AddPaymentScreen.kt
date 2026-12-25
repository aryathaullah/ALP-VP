package com.example.canibuy.ui.screen

import com.example.canibuy.ui.widgets.FormDateField
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.withFontFamily
import com.example.canibuy.ui.widgets.FormButton
import com.example.canibuy.ui.widgets.FormChips
import com.example.canibuy.ui.widgets.FormError
import com.example.canibuy.ui.widgets.FormField
import com.example.canibuy.ui.widgets.FormHeader
import com.example.canibuy.ui.widgets.FormLabel
import com.example.canibuy.ui.widgets.SegmentedFilter
import com.example.canibuy.viewmodel.AddPaymentUiState
import com.example.canibuy.viewmodel.AddPaymentViewModel
import com.example.canibuy.viewmodel.Formatters

@Composable
fun AddPaymentScreen(
    onCancel: () -> Unit,
    onFinish: () -> Unit,
    viewModel: AddPaymentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AddPaymentContent(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onAmountChange = viewModel::onAmountChange,
        onDateChange = viewModel::onDateChange,
        onStatusChange = viewModel::onStatusChange,
        onIconChange = viewModel::onIconChange,
        onSaveClick = { viewModel.onSaveClick(onFinish) },
        onCancel = onCancel
    )
}

@Composable
fun AddPaymentContent(
    uiState: AddPaymentUiState,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancel: () -> Unit
) {
    MaterialTheme(typography = MaterialTheme.typography.withFontFamily(QuicksandFontFamily)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundNeutral)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            FormHeader("Add Bill", onBack = onCancel)
            FormField(
                value = uiState.name,
                onValueChange = onNameChange,
                placeholder = "e.g. Rent, internet, tuition",
                label = "Bill name",
                icon = Icons.AutoMirrored.Outlined.ReceiptLong
            )
            FormField(
                value = uiState.amount,
                onValueChange = onAmountChange,
                placeholder = "0",
                label = "Amount (${Formatters.currencySymbol(uiState.currency)})",
                icon = Icons.Outlined.Payments,
                keyboardType = KeyboardType.Decimal
            )
            FormDateField(uiState.dueDate, onDateChange, label = "Due date")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormLabel("Status")
                SegmentedFilter(listOf("Planned", "Confirmed"), uiState.status, onStatusChange)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormLabel("Category")
                FormChips(listOf("home" to "Home", "wifi" to "Internet", "school" to "School", "music" to "Other"), uiState.iconName, onIconChange)
            }
            FormError(uiState.errorMessage)
            FormButton("Save Bill", onSaveClick, isLoading = uiState.isSaving)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddPaymentContentPreview() {
    CanIBuyTheme {
        AddPaymentContent(
            uiState = AddPaymentUiState(
                name = "Internet Bill",
                amount = "150000",
                dueDate = "12 Dec 2026",
                status = "Confirmed",
                iconName = "wifi"
            ),
            onNameChange = {},
            onAmountChange = {},
            onDateChange = {},
            onStatusChange = {},
            onIconChange = {},
            onSaveClick = {},
            onCancel = {}
        )
    }
}
