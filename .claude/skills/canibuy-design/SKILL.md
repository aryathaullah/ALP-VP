---
name: canibuy-design
description: Modern, minimalist visual style for the CanIBuy Android app (Jetpack Compose). Use whenever creating, redesigning, restyling or polishing any CanIBuy screen or component - layout, colors, typography, cards, charts, lists, buttons - or when the user shares a design reference or says a screen looks generic, cluttered or "AI-looking".
---

# CanIBuy design: modern minimalist

The target look comes from two reference shots in `references/`:
- `ref-balance-transactions.png`: gradient balance hero, glass buttons, pill actions, plain transaction list.
- `ref-chart-categories.png`: segmented toggle, big number, area chart with a black tooltip, soft category cards.

**Open both images before designing.** Copy their *structure, spacing and restraint*, not their orange colour. CanIBuy uses its own brand (Emerald + Lime) from `ui/theme`.

## Hard boundaries

- **Never change the bottom navbar** (`ui/widgets/BottomNavigationBar.kt`) unless the user explicitly asks. This includes the floating dark pill navbar in the references.
- **Keep app features and navigation callbacks.** Restyle what exists. Don't drop features, and don't invent new features or fake data the user didn't ask for. If the new layout has no place for an existing feature, ask the user first.
- **Use tokens from `ui/theme`** (`Color.kt`, `Type.kt`). If a token is missing, add it there once and don't hardcode `Color(0xFF...)` inside screens. Allowed exception: white/black with alpha for glass effects.

## The style in one paragraph

One rich gradient block at the top holds the single most important number. Everything below sits on plain white, uses flat soft-grey surfaces, and is told apart by size and weight rather than borders, shadows or colour. There is one accent colour, used sparingly. The look relies on generous space, big confident numbers with quiet decimals, thin outline icons and rounded pills.

## Building blocks

### 1. Hero block
- **Shape:** full-bleed, edge to edge, with **bottom corners only** rounded at 32–40dp.
- **Background:** a vertical gradient from dark to brighter: `EmeraldDark → EmeraldPrimary → a lighter emerald`. Use no other hues.
- **Content:** white only. Secondary text is white at 60–75% alpha.
- **What it holds:**
  - 1 headline number
  - 1 change chip
  - at most 2 glass icon buttons
  - optionally a segmented toggle, a chart, or stacked "cards"
  - nothing else
- **Glass elements** (toggle, icon buttons, chips): white at 10–20% alpha, `CircleShape`, **no border, no shadow**.
  - Selected segment: white 20%. Container: white 10%.
  - Icon buttons: 44–56dp circles.

### 2. Big numbers
- **Size and weight:** 34–40sp, Bold, letter-spacing −0.5 to −1sp, tabular figures (`fontFeatureSettings = "tnum"`).
- **Dim the trailing part:** the part after the last separator gets 50–60% alpha. For Rupiah that means `Rp1.842` normal and `.560` dimmed.
- **Place a chip right next to it:** a pill holding a ↗/↘ arrow (`NorthEast`/`SouthEast`), the value, and a short context, e.g. "8% vs last cycle".

### 3. Chart (if a screen has one)
- **Line:** a single 2dp white line with smooth curves.
- **Area:** filled below the line with a white 30% → 0% vertical gradient.
- **Leave out:** no grid, no axis lines, no y-axis labels.
- **X labels:** small, white 60%, and only about 5 of them.
- **Interaction:** tap or drag selects a point.
  - The point gets a white dot with a dark centre.
  - The **black tooltip** (radius 14dp) shows the value with dimmed decimals, a small caption, and an optional white mini-chip.
- **Reference line (optional):** one dashed Lime line, e.g. the safe limit. Use only one.

### 4. Content area (below the hero)
- **Base:** white background, horizontal padding 16–20dp.
- **Section header:** title at 22sp Bold `TextPrimary` on the left, "View All" at 15sp Medium `TextSecondary` on the right. No icons, no ALL-CAPS labels.
- **Soft cards:** background `BackgroundAlabaster` (very light grey), radius 20–24dp, padding 16dp, **no border, no shadow, no elevation**.
  - Category card layout: small label at the top-left, thin outline icon at the top-right, big amount with dimmed decimals, then a trend line.
  - Trend line: coloured arrow and %, then grey "from last cycle". For spending, up is red and down is green.
- **Action pills:** height 52dp, `CircleShape`, light grey background, icon + label in `TextPrimary`.
  - The usual pattern is two wide pills with a round icon-only button between them.
- **Lists** (transactions, payments):
  - **No cards around rows and no dividers.** Space separates the rows.
  - Row: a 40–44dp circle avatar/icon on light grey, then the title (15sp Medium) and subtitle (12sp `TextSecondary`), then the amount on the right (15sp SemiBold).
  - Income gets `GreenSuccess`; expenses stay `TextPrimary`, not red.

### 5. Typography
- **One family:** `PlusJakartaSansFontFamily`.
- **At most 4 sizes per screen,** roughly 36 / 22 / 15 / 12.
- **Weights:** Regular and Medium for text, SemiBold and Bold for titles and numbers.
- **Hierarchy comes from size and weight.** Colour is only `TextPrimary` or `TextSecondary` (plus white in the hero).

### 6. Colour budget per screen
- Brand gradient: hero only.
- `LimeAccent`: **one** thing per screen, either the primary action or the key prediction number.
- Red and green: only for trends and income/expense meaning, never decoration.
- Everything else: white, light grey, `TextPrimary`, `TextSecondary`.

### 7. Spacing and shape
- **Spacing:** a 4dp grid: 4, 8, 12, 16, 20, 24, 32. Avoid odd values like 13, 18 or 22.
- **Radius scale:**
  - 12: small chips and fields
  - 20–24: cards
  - 32–40: hero bottom
  - `CircleShape`: pills and buttons
- **Section gaps:** 24–32dp. Content needs room to breathe.

## Never do this (it reads as "AI slop")
- Emoji in titles or greetings ("Good morning 👋").
- Sparkle/`AutoAwesome` icons, "AI INSIGHT" badges, or a "magic" gradient used as decoration. Show AI value through the numbers instead.
- Wrapping everything in `Card` with borders, or nesting cards inside cards.
- A tiny ALL-CAPS label above every value.
- Purple/blue gradients, glows, heavy shadows, `tonalElevation` tints.
- Mixing Filled, Outlined and Rounded icons. Use **Outlined** everywhere, except a selected navbar item.
- Generic filler copy. Use realistic Indonesian student data instead (Kos, makan siang, GoPay, ojol, UKT, uang saku), formatted as `Rp1.250.000`.
- Centering everything. Only the balance hero may be centred; everything else is left-aligned to the same edge.
- More than one primary button on a screen.

## Workflow

1. **Read first.** Read the current screen file, its ViewModel/UiState, and `ui/theme`. List the features and callbacks that must survive.
2. **Plan from the references.** Before coding, write 3–5 concrete decisions taken from the references, e.g. "hero holds balance + chip + 2 glass buttons; transactions become a divider-less list". Confirm with the user if the change is large.
3. **Implement.** Put reusable pieces (glass button, amount text with dimmed decimals, soft card, list row) in `ui/widgets/` so other screens match. See `references/compose-recipes.md`.
4. **Compile:** `./gradlew :app:compileDebugKotlin`. If `JAVA_HOME` is missing, use Android Studio's bundled `jbr`.
5. **Look at it.** Check the @Preview, or take a device screenshot (`adb exec-out screencap -p > shot.png`) and open it.
6. **Critique against this file:**
   - Is there exactly one focal number?
   - Is there any border, shadow, emoji or ALL-CAPS label?
   - Do colours stay within budget?
   - Do edges align?
   - Fix at least one issue before calling the work done.
7. **Report.** Tell the user what changed, what was kept, and what was not verified on a device.
