package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.theme.CanIBuyTheme
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.TextPrimary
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
        onSaveClick = viewModel::onSaveClick,
        onCloseMessage = viewModel::onCloseMessage,
        onCancel = onCancel,
        onFinish = onFinish
    )
}

@Composable
fun AddPaymentContent(
    uiState: AddPaymentUiState,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCloseMessage: () -> Unit,
    onCancel: () -> Unit,
    onFinish: () -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = DividerLight,
        focusedContainerColor = CardWhite,
        unfocusedContainerColor = CardWhite
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundAlabaster)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Add payment", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        }
        Text("Add a bill or expense you need to remember.", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Payment name") },
            placeholder = { Text("e.g. Rent, internet, tuition") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Amount (Rp)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        OutlinedTextField(
            value = uiState.dueDate,
            onValueChange = onDateChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Due date") },
            placeholder = { Text("e.g. 15 Dec 2026") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors
        )
        Button(
            onClick = onSaveClick,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
        ) {
            Text("Save payment", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Text(
            "This is a static UI prototype. Payment details will not be stored.",
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall
        )
    }

    if (uiState.showPreviewMessage) {
        AlertDialog(
            onDismissRequest = onCloseMessage,
            title = { Text("UI preview only") },
            text = { Text("The payment form is ready for the design prototype, but saving has not been connected.") },
            confirmButton = {
                TextButton(onClick = onFinish) { Text("Got it", color = EmeraldPrimary) }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddPaymentContentPreview() {
    CanIBuyTheme {
        AddPaymentContent(
            uiState = AddPaymentUiState(),
            onNameChange = {},
            onAmountChange = {},
            onDateChange = {},
            onSaveClick = {},
            onCloseMessage = {},
            onCancel = {},
            onFinish = {}
        )
    }
}
