# Compose recipes for the CanIBuy minimalist style

These are starting points. Adjust them to the screen, but keep the proportions.
All colours come from `com.example.canibuy.ui.theme`.

## Hero gradient container

```kotlin
val HeroGradient = Brush.verticalGradient(
    listOf(EmeraldDark, EmeraldPrimary, Color(0xFF2E8B62)) // move the light stop into Color.kt if reused
)

Column(
    modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
        .background(HeroGradient)
        .padding(horizontal = 20.dp, vertical = 16.dp)
) { /* white content only */ }
```

## Glass icon button

```kotlin
@Composable
fun GlassIconButton(icon: ImageVector, description: String, onClick: () -> Unit, size: Dp = 46.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}
```

## Segmented toggle (glass)

The container is white at 10%. The selected segment is white at 20%. Both are 56dp tall and use `CircleShape` with 5dp inner padding.
Each segment holds an outline icon (18dp) and a label (15sp SemiBold). Unselected labels use white at 75% alpha.

## Amount with dimmed decimals

```kotlin
fun amountText(formatted: String, dim: Color): AnnotatedString {
    val cut = formatted.lastIndexOf('.')
    return buildAnnotatedString {
        if (cut <= 0) append(formatted) else {
            append(formatted.substring(0, cut))
            withStyle(SpanStyle(color = dim)) { append(formatted.substring(cut)) }
        }
    }
}

Text(
    amountText("Rp1.842.560", Color.White.copy(alpha = 0.55f)),
    color = Color.White,
    fontFamily = PlusJakartaSansFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 38.sp,
    letterSpacing = (-1).sp,
    fontFeatureSettings = "tnum"
)
```

On white backgrounds, pass `TextSecondary` as the dim colour.

## Change chip

```kotlin
Row(
    Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.14f))
        .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Icon(Icons.Outlined.NorthEast, null, tint = Color.White, modifier = Modifier.size(13.dp))
    Spacer(Modifier.width(4.dp))
    Text("8% vs last cycle", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
}
```

## Soft card (below the hero)

```kotlin
Column(
    modifier = modifier
        .clip(RoundedCornerShape(22.dp))
        .background(BackgroundAlabaster)
        .padding(16.dp)
) { /* label + outline icon row, big amount, trend line */ }
```

No `Card`, no `border`, no elevation.

## Action pills row

```kotlin
Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
    PillAction(Icons.Outlined.Add, "Add", onAdd, Modifier.weight(1f))
    // 52dp circle, icon only, same grey background
    PillAction(Icons.Outlined.CalendarMonth, "Upcoming", onUpcoming, Modifier.weight(1f))
}
// PillAction: Row with height 52dp, CircleShape, BackgroundAlabaster, centred 20dp icon + 8dp gap + 14sp Medium label
```

## List row (no card, no divider)

```kotlin
Row(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { }.padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Box(Modifier.size(44.dp).clip(CircleShape).background(BackgroundAlabaster), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Restaurant, null, tint = TextPrimary, modifier = Modifier.size(20.dp))
    }
    Column(Modifier.padding(start = 12.dp).weight(1f)) {
        Text("Makan siang kantin", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        Text("Hari ini, 12:30", fontSize = 12.sp, color = TextSecondary)
    }
    Text("-Rp25.000", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
}
```

## Area chart with tooltip (outline)

- Draw it in a `Canvas` that is about 200–220dp tall. Reserve about 70dp at the top for the tooltip and about 26dp at the bottom for the x labels.
- The line is a `Path` with cubic segments: for each pair of points, both control points sit at the midpoint x.
- Fill the area with `Path` (line + bottom corners) using `Brush.verticalGradient(white 30% → 0%)`.
- Draw text with `rememberTextMeasurer()` and `drawText(...)`.
- Select points with `pointerInput { detectTapGestures }` and `detectHorizontalDragGestures`, mapping x to the nearest index.
- Tooltip: `drawRoundRect` in near-black (`0xFF0F1512`), radius 14dp, with a small triangle pointing at the dot.

## Device screenshot for self-review

```bash
adb exec-out screencap -p > shot.png
```

Open `shot.png` and compare it side by side with the reference images in this folder.
