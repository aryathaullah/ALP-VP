package com.example.canibuy.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.ui.theme.BackgroundAlabaster
import com.example.canibuy.ui.widgets.AuthAvatar
import com.example.canibuy.ui.widgets.AuthButton
import com.example.canibuy.ui.widgets.AuthErrorText
import com.example.canibuy.ui.widgets.AuthFooter
import com.example.canibuy.ui.widgets.AuthHeader
import com.example.canibuy.ui.widgets.AuthTextField
import com.example.canibuy.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onLoginSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundAlabaster)
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            AuthAvatar()
            Spacer(modifier = Modifier.height(24.dp))
            AuthHeader(
                title = "Welcome to CanIBuy",
                subtitle = "Sign in to see how much you can safely spend today."
            )
            Spacer(modifier = Modifier.height(32.dp))
            AuthTextField(
                label = "Email",
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                placeholder = "Enter your email",
                keyboardType = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(16.dp))
            AuthTextField(
                label = "Password",
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                placeholder = "Enter your password",
                isPassword = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            AuthErrorText(uiState.errorMessage)
            Spacer(modifier = Modifier.height(20.dp))
            AuthButton(text = "Sign In", isLoading = uiState.isLoading, onClick = viewModel::onLogin)
            Spacer(modifier = Modifier.height(24.dp))
        }
        AuthFooter(question = "Don't have an account?", action = "Sign Up", onActionClick = onRegisterClick)
    }
}
