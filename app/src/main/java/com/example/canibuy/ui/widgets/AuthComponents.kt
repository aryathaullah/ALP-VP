package com.example.canibuy.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.DividerLight
import androidx.compose.ui.graphics.compositeOver
import com.example.canibuy.ui.theme.EmeraldLight
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.LimeAccent
import com.example.canibuy.ui.theme.LimeSoft
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.TextPrimary
import com.example.canibuy.ui.theme.TextSecondary
import com.example.canibuy.ui.theme.UrbanistFontFamily

@Composable
fun AuthAvatar(showAddBadge: Boolean = false) {
    Box(modifier = Modifier.size(104.dp)) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .align(Alignment.Center)
                .clip(CircleShape)
                .background(LimeSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(56.dp)
            )
        }
        if (showAddBadge) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(EmeraldPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AuthHeader(title: String, subtitle: String, fontFamily: FontFamily = UrbanistFontFamily) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.5).sp,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            fontFamily = fontFamily,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    fontFamily: FontFamily = UrbanistFontFamily
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val textStyle = TextStyle(fontFamily = fontFamily, fontSize = 15.sp, color = TextPrimary)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = textStyle,
            placeholder = { Text(text = placeholder, style = textStyle, color = TextSecondary) },
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = TextSecondary
                        )
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = EmeraldLight,
                unfocusedBorderColor = DividerLight,
                cursorColor = EmeraldPrimary
            )
        )
    }
}

@Composable
fun AuthErrorText(message: String?, fontFamily: FontFamily = UrbanistFontFamily) {
    if (message != null) {
        Text(
            text = message,
            fontFamily = fontFamily,
            fontSize = 12.sp,
            color = RedExpense,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AuthButton(text: String, isLoading: Boolean, onClick: () -> Unit, fontFamily: FontFamily = UrbanistFontFamily) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldPrimary,
            contentColor = Color.White,
            disabledContainerColor = EmeraldPrimary.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        ),
        elevation = null
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = text,
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun AuthFooter(question: String, action: String, onActionClick: () -> Unit, fontFamily: FontFamily = UrbanistFontFamily) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$question ",
            fontFamily = fontFamily,
            fontSize = 15.sp,
            color = TextSecondary
        )
        Text(
            text = action,
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = EmeraldLight,
            modifier = Modifier.clickable(onClick = onActionClick)
        )
    }
}

val SpendableBackground = Brush.verticalGradient(
    0f to EmeraldLight,
    0.3f to EmeraldLight.copy(alpha = 0.55f).compositeOver(CardWhite),
    0.6f to CardWhite
)
