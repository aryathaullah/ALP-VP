package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundNeutral
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.withFontFamily
import com.example.canibuy.ui.widgets.FormButton
import com.example.canibuy.ui.widgets.FormChips
import com.example.canibuy.ui.widgets.FormError
import com.example.canibuy.ui.widgets.FormField
import com.example.canibuy.ui.widgets.FormHeader
import com.example.canibuy.ui.widgets.FormLabel
import com.example.canibuy.ui.widgets.SegmentedFilter
import com.example.canibuy.viewmodel.AddTransactionUiState
import com.example.canibuy.viewmodel.AddTransactionViewModel
import com.example.canibuy.viewmodel.Formatters

@Composable
fun AddTransactionScreen(
    onCancel: () -> Unit,
    onFinish: () -> Unit,
    viewModel: AddTransactionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onFinish()
    }

    AddTransactionContent(
        uiState = uiState,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCategoryChange = viewModel::onCategoryChange,
        onSaveClick = viewModel::onSaveClick,
        onCancel = onCancel
    )
}

@Composable
fun AddTransactionContent(
    uiState: AddTransactionUiState,
    onTypeChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancel: () -> Unit
) {
    val categories = if (uiState.type == "Income") listOf("Income", "Transfer", "Gift") else listOf("Food", "Transport", "Shopping")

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
            FormHeader("Add Transaction", onBack = onCancel)
            SegmentedFilter(listOf("Expense", "Income"), uiState.type, onTypeChange)
            FormField(
                value = uiState.amount,
                onValueChange = onAmountChange,
                placeholder = "0",
                label = "Amount (${Formatters.currencySymbol(uiState.currency)})",
                icon = Icons.Outlined.Payments,
                keyboardType = KeyboardType.Decimal
            )
            FormField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                placeholder = "e.g. Lunch, allowance, transport",
                label = "Description",
                icon = Icons.Outlined.EditNote
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormLabel("Category")
                FormChips(categories.map { it to it }, uiState.category, onCategoryChange)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TextNeutralMuted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Date: Today", color = TextNeutralMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            FormError(uiState.errorMessage)
            FormButton("Save Transaction", onSaveClick, isLoading = uiState.isSaving)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddTransactionContentPreview() {
    CanIBuyTheme {
        AddTransactionContent(
            uiState = AddTransactionUiState(),
            onTypeChange = {},
            onAmountChange = {},
            onDescriptionChange = {},
            onCategoryChange = {},
            onSaveClick = {},
            onCancel = {}
        )
    }
}
