package com.example.canibuy.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import java.time.ZoneOffset
import java.time.LocalDate
import java.time.Instant
import com.example.canibuy.viewmodel.Formatters
import com.example.canibuy.ui.theme.UrbanistFontFamily
import com.example.canibuy.ui.theme.withFontFamily
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.canibuy.ui.theme.BorderNeutral
import com.example.canibuy.ui.theme.ButtonBlack
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.QuicksandFontFamily
import com.example.canibuy.ui.theme.RedExpense
import com.example.canibuy.ui.theme.TextNeutral
import com.example.canibuy.ui.theme.TextNeutralMuted
import com.example.canibuy.ui.theme.TextNeutralSoft

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector? = null,
    label: String? = null,
    iconScaleX: Float = 1f,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null
) {
    val inputFont = if (keyboardType == KeyboardType.Decimal) UrbanistFontFamily else QuicksandFontFamily
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) FormLabel(label)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(color = TextNeutral, fontFamily = inputFont, fontWeight = FontWeight.Medium, fontSize = 15.sp),
            cursorBrush = SolidColor(TextNeutral),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardWhite)
                        .border(1.dp, BorderNeutral, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(icon, contentDescription = null, tint = ButtonBlack, modifier = Modifier.size(22.dp).graphicsLayer(scaleX = iconScaleX))
                        Spacer(Modifier.width(12.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(placeholder, color = TextNeutralMuted, fontFamily = inputFont, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                        }
                        inner()
                    }
                    if (trailing != null) {
                        Spacer(Modifier.width(12.dp))
                        trailing()
                    }
                }
            }
        )
    }
}

@Composable
fun FormLabel(text: String) {
    Text(
        text,
        modifier = Modifier.padding(start = 4.dp),
        color = TextNeutralSoft,
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormChips(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (key, label) ->
            val isSelected = key == selected
            Text(
                label,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) EmeraldPrimary else CardWhite)
                    .border(1.dp, if (isSelected) EmeraldPrimary else BorderNeutral, CircleShape)
                    .clickable { onSelect(key) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                color = if (isSelected) CardWhite else TextNeutral,
                fontFamily = QuicksandFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun FormButton(text: String, onClick: () -> Unit, isLoading: Boolean = false, enabled: Boolean = true) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(if (enabled) EmeraldPrimary else TextNeutralMuted)
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = CardWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Text(text, color = CardWhite, fontFamily = QuicksandFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun FormTextButton(text: String, onClick: () -> Unit, color: androidx.compose.ui.graphics.Color = TextNeutralSoft) {
    Text(
        text,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        color = color,
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    )
}

@Composable
fun FormError(message: String?) {
    if (message != null) {
        Text(
            message,
            modifier = Modifier.padding(start = 4.dp),
            color = RedExpense,
            fontFamily = QuicksandFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp
        )
    }
}

@Composable
fun FormHeader(title: String, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(CardWhite)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ButtonBlack, modifier = Modifier.size(22.dp))
        }
        Text(
            title,
            modifier = Modifier.align(Alignment.Center),
            color = TextNeutralSoft,
            fontFamily = QuicksandFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp
        )
    }
}

@Composable
fun FormDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean = true,
    deleteText: String? = null,
    onDelete: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CardWhite)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                color = ButtonBlack,
                fontFamily = QuicksandFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            content()
            Spacer(Modifier.height(4.dp))
            FormButton(confirmText, onConfirm, enabled = confirmEnabled)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                if (deleteText != null) FormTextButton(deleteText, onDelete, RedExpense)
                FormTextButton("Cancel", onDismiss)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormDateField(value: String, onValueChange: (String) -> Unit, label: String? = null) {
    var picking by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) FormLabel(label)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardWhite)
                .border(1.dp, BorderNeutral, RoundedCornerShape(16.dp))
                .clickable { picking = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = ButtonBlack, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                value.ifEmpty { "Select a date" },
                modifier = Modifier.weight(1f),
                color = if (value.isEmpty()) TextNeutralMuted else TextNeutral,
                fontFamily = QuicksandFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = TextNeutralMuted, modifier = Modifier.size(22.dp))
        }
    }

    if (picking) {
        val initial = Formatters.parseDateInput(value) ?: LocalDate.now()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        val colors = DatePickerDefaults.colors(
            containerColor = CardWhite,
            titleContentColor = TextNeutralSoft,
            headlineContentColor = ButtonBlack,
            weekdayContentColor = TextNeutralMuted,
            dayContentColor = TextNeutral,
            selectedDayContainerColor = EmeraldPrimary,
            selectedDayContentColor = CardWhite,
            todayContentColor = EmeraldPrimary,
            todayDateBorderColor = EmeraldPrimary,
            selectedYearContainerColor = EmeraldPrimary,
            selectedYearContentColor = CardWhite,
            currentYearContentColor = EmeraldPrimary,
            navigationContentColor = ButtonBlack,
            dividerColor = BorderNeutral
        )
        MaterialTheme(typography = MaterialTheme.typography.withFontFamily(QuicksandFontFamily)) {
            DatePickerDialog(
                onDismissRequest = { picking = false },
                confirmButton = {
                    FormTextButton("Select", color = EmeraldPrimary, onClick = {
                        state.selectedDateMillis?.let { millis ->
                            onValueChange(Formatters.displayDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()))
                        }
                        picking = false
                    })
                },
                dismissButton = { FormTextButton("Cancel", onClick = { picking = false }) },
                shape = RoundedCornerShape(28.dp),
                colors = colors
            ) {
                DatePicker(state = state, colors = colors, showModeToggle = false)
            }
        }
    }
}
