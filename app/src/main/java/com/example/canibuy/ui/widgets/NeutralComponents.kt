package com.example.canibuy.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canibuy.ui.theme.CardWhite
import com.example.canibuy.ui.theme.EmeraldPrimary
import com.example.canibuy.ui.theme.TextNeutralMuted

@Composable
fun SegmentedFilter(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(CardWhite)
            .padding(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) EmeraldPrimary else CardWhite)
                    .clickable { onSelect(option) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    option,
                    color = if (isSelected) CardWhite else TextNeutralMuted,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

fun moneyText(money: String, symbolSize: TextUnit = 24.sp): AnnotatedString {
    val start = money.indexOfFirst { it.isDigit() }.coerceAtLeast(0)
    val sep = money.lastIndexOfAny(charArrayOf('.', ','))
    val decimalStart = if (sep > start && money.length - sep == 3) sep else money.length
    return buildAnnotatedString {
        withStyle(SpanStyle(fontSize = symbolSize)) { append(money.substring(0, start)) }
        append(money.substring(start, decimalStart))
        withStyle(SpanStyle(color = TextNeutralMuted)) { append(money.substring(decimalStart)) }
    }
}
