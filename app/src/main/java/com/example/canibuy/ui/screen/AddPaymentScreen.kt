package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundLight
import com.example.canibuy.ui.theme.BluePrimary
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.viewmodel.AddPaymentUiState
import com.example.canibuy.viewmodel.AddPaymentViewModel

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
            Text("Add payment", style = MaterialTheme.typography.headlineSmall)
        }
        Text("Add a bill or expense you need to remember.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)

        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Payment name") },
            placeholder = { Text("e.g. Rent, internet, tuition") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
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
            value = uiState.dueDate,
            onValueChange = onDateChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Due date") },
            placeholder = { Text("e.g. 15 Dec 2026") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Text("Status", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Planned", "Confirmed").forEach { status ->
                FilterChip(
                    selected = uiState.status == status,
                    onClick = { onStatusChange(status) },
                    label = { Text(status) }
                )
            }
        }

        Text("Category Icon", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("home" to "Home", "wifi" to "Internet", "school" to "School", "music" to "Other").forEach { (key, label) ->
                FilterChip(
                    selected = uiState.iconName == key,
                    onClick = { onIconChange(key) },
                    label = { Text(label) }
                )
            }
        }

        if (uiState.errorMessage != null) {
            Text(uiState.errorMessage, color = RedExpense, style = MaterialTheme.typography.bodyMedium)
        }

        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
        ) {
            Text("Save payment")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddPaymentContentPreview() {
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