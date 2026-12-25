package com.example.canibuy.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.canibuy.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.canibuy.ui.theme.AuthGradientBottom
import com.example.canibuy.ui.theme.AuthGradientTop
import com.example.canibuy.ui.theme.BorderNeutral
import com.example.canibuy.ui.theme.ButtonBlack
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.LinkBlue
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.TextNeutral
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.TextNeutralSoft
import com.example.canibuy.ui.widgets.FormField
import com.example.canibuy.viewmodel.LoginViewModel

val LoginTopGradient = Brush.verticalGradient(listOf(AuthGradientTop, AuthGradientBottom))

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onLoginSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CardWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(LoginTopGradient)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(360.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(CardWhite)
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Welcome Back! \uD83D\uDC4B",
                    color = ButtonBlack,
                    fontFamily = QuicksandFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Spacer(Modifier.height(32.dp))
                FormField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = "Email",
                    icon = Icons.Rounded.MailOutline,
                    keyboardType = KeyboardType.Email
                )
                Spacer(Modifier.height(16.dp))
                FormField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = "Password",
                    icon = Icons.Outlined.Lock,
                    iconScaleX = 1.25f,
                    keyboardType = KeyboardType.Password,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailing = {
                        Icon(
                            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password",
                            tint = ButtonBlack,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { showPassword = !showPassword }
                        )
                    }
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        uiState.errorMessage.orEmpty(),
                        modifier = Modifier.weight(1f),
                        color = RedExpense,
                        fontFamily = QuicksandFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
//                    Text(
//                        "Forgot Password?",
//                        color = LinkBlue,
//                        fontFamily = QuicksandFontFamily,
//                        fontWeight = FontWeight.SemiBold,
//                        fontSize = 12.sp
//                    )
                }
//                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary)
                        .clickable(enabled = !uiState.isLoading, onClick = viewModel::onLogin),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(color = CardWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Login", color = CardWhite, fontFamily = QuicksandFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BorderNeutral)
                    Text(
                        "or",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = TextNeutralMuted,
                        fontFamily = QuicksandFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BorderNeutral)
                }
                Spacer(Modifier.height(20.dp))
                SocialButton(R.drawable.ic_google, "Continue with Google")
                Spacer(Modifier.height(12.dp))
                Text(
                    buildAnnotatedString {
                        append("Don't have an account?  ")
                        withStyle(SpanStyle(color = LinkBlue, fontWeight = FontWeight.SemiBold)) { append("Register") }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onRegisterClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    color = TextNeutralSoft,
                    fontFamily = QuicksandFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SocialButton(@DrawableRes icon: Int, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .border(1.dp, BorderNeutral, RoundedCornerShape(16.dp)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = ButtonBlack, fontFamily = QuicksandFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}
