package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundLight
import com.example.canibuy.ui.theme.BluePrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.AddTransactionUiState
import com.example.canibuy.viewmodel.AddTransactionViewModel

@Composable
fun AddTransactionScreen(
    onCancel: () -> Unit,
    onFinish: () -> Unit,
    viewModel: AddTransactionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AddTransactionContent(
        uiState = uiState,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCategoryChange = viewModel::onCategoryChange,
        onSaveClick = viewModel::onSaveClick,
        onCloseMessage = viewModel::onCloseMessage,
        onCancel = onCancel,
        onFinish = onFinish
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
    onCloseMessage: () -> Unit,
    onCancel: () -> Unit,
    onFinish: () -> Unit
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
            IconButton(onClick = onCancel) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Add transaction", style = MaterialTheme.typography.headlineSmall)
        }

        Text("Choose transaction type", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = uiState.type == "Expense",
                onClick = { onTypeChange("Expense") },
                label = { Text("Expense") }
            )
            FilterChip(
                selected = uiState.type == "Income",
                onClick = { onTypeChange("Income") },
                label = { Text("Income") }
            )
        }

        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Amount (Rp)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description") },
            placeholder = { Text("e.g. Lunch, allowance, transport") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Text("Category", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Food", "Transport", "Shopping").forEach { category ->
                FilterChip(
                    selected = uiState.category == category,
                    onClick = { onCategoryChange(category) },
                    label = { Text(category) }
                )
            }
        }

        Text("Date: Today", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text("Payment method: Cash / Bank / E-Wallet", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)

        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Save transaction")
        }
    }

    if (uiState.showPreviewMessage) {
        AlertDialog(
            onDismissRequest = onCloseMessage,
            title = { Text("UI preview only") },
            text = { Text("The form is ready for the design prototype, but saving to a transaction list has not been connected.") },
            confirmButton = {
                TextButton(onClick = onFinish) { Text("Got it") }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddTransactionContentPreview() {
    AddTransactionContent(
        uiState = AddTransactionUiState(),
        onTypeChange = {},
        onAmountChange = {},
        onDescriptionChange = {},
        onCategoryChange = {},
        onSaveClick = {},
        onCloseMessage = {},
        onCancel = {},
        onFinish = {}
    )
}
