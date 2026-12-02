# CanIBuy — UI/UX Design Guide (AI & Team Reference)

> **Purpose:** Use this document as the single source of truth for **CanIBuy**'s visual direction, color tokens, typography, and component patterns so every new screen or feature stays consistent.

---

## 1. Visual Direction & Vibe

**Theme:** Calm, high-trust fintech (inspired by *Saku* and *Finora*).
- **Canvas:** Warm off-white (`BackgroundAlabaster`) instead of stark white or cool gray.
- **Cards:** Pure white (`CardWhite`) with subtle `1.dp` hairline borders (`DividerLight`) and soft rounded corners (`18.dp`–`24.dp`), avoiding heavy drop shadows.
- **Hero Moments:** Deep Forest Emerald (`EmeraldPrimary` → `EmeraldDark` gradient) for primary balance / summary hero cards and primary CTAs.
- **AI & Positive Accents:** Electric Lime (`LimeAccent` / `LimeSoft`) for highlights *on* dark emerald surfaces, active navigation pills, and AI-generated badges.

---

## 2. Color Palette (`ui/theme/Color.kt`)

| Token | Hex | Role & Usage |
| :--- | :--- | :--- |
| `EmeraldPrimary` | `#0E4B35` | Primary buttons, active chips, icons, hero card gradient start |
| `EmeraldDark` | `#093525` | Hero card gradient end, dark text on `LimeSoft` badges |
| `LimeAccent` | `#A3E635` | High-contrast accents on dark emerald (avatar initial, pill badges, AI spark) |
| `LimeSoft` | `#DDF7A6` | Active bottom-nav pill indicator, `"AI suggested"` badge background |
| `BackgroundAlabaster` | `#F4F6F2` | Main screen background |
| `CardWhite` | `#FFFFFF` | Standard cards, text fields, bottom navigation bar |
| `SurfaceStone` | `#ECEFE9` | Secondary icon containers, table headers, neutral status pills, AI insight card |
| `DividerLight` | `#E8ECE4` | `1.dp` card borders, list dividers, chip outlines |
| `TextPrimary` | `#141C18` | Headings, monetary amounts, primary titles |
| `TextSecondary` | `#6B756F` | Subtitles, dates, field labels, micro-label headers |
| `GreenSuccess` / `GreenSoftBg` | `#16A34A` / `#E6F5EA` | `"Safe to Buy"`, income amounts, `"Confirmed"` / `"Connected"` badges |
| `YellowWarning` / `YellowSoftBg` | `#D97706` / `#FEF3C7` | `"Tight Budget"`, caution states, missing permission warnings |
| `RedExpense` / `RedSoftBg` | `#DC2626` / `#FEE2E2` | `"Not Recommended"`, expense amounts, over-budget alerts |

### Rules for Color Usage
- **Do not** reintroduce default Material purple or indigo (`#5865F2`).
- **One dark hero card per screen max** (e.g., Balance card on Home, 30-day summary on Upcoming) so the layout stays airy.
- **Purchase Verdict Colors** (for *"Can I Buy This?"*):
  - **Safe:** `GreenSuccess` on `GreenSoftBg`
  - **Caution:** `YellowWarning` on `YellowSoftBg`
  - **Risky / Don't Buy:** `RedExpense` on `RedSoftBg`

---

## 3. Typography (`ui/theme/Type.kt`)

- **Font Family:** **Plus Jakarta Sans** (loaded via `androidx.compose.ui:ui-text-google-fonts` in `Type.kt` with `res/values/font_certs.xml`).
- **Tabular Numerals:** `headlineMedium` and `headlineSmall` use `fontFeatureSettings = "tnum"` so `Rp` amounts align cleanly.
- **Type Scale & Conventions:**
  - **Hero Balances (`headlineMedium`):** `30.sp`, `Bold`, `-0.8.sp` letter spacing.
  - **Screen Titles (`headlineSmall`):** `24.sp`, `Bold`, `-0.5.sp` letter spacing.
  - **Section / Card Titles (`titleLarge` / `titleMedium`):** `18.sp` / `16.sp`, `SemiBold`, tight tracking (`-0.3.sp` / `-0.2.sp`).
  - **Micro-Labels (`labelSmall`):** `11.sp`, `SemiBold`, uppercase, `+0.8.sp` tracking (e.g., `AVAILABLE BALANCE`, `SAFE TO SPEND TODAY`, `AI MONEY INSIGHT`).
  - **Body Text (`bodyMedium` / `bodySmall`):** `13.sp` / `12.sp`, `Normal`.

---

## 4. Component Patterns

- **Standard Cards:** `RoundedCornerShape(18.dp)` or `20.dp`, `containerColor = CardWhite`, `border = BorderStroke(1.dp, DividerLight)`, `0.dp` shadow elevation.
- **Primary Buttons:** Full-width `height(50.dp)` (or `48.dp`), `RoundedCornerShape(14.dp)`, `containerColor = EmeraldPrimary`, white `titleMedium` text.
- **Outlined Inputs:** `RoundedCornerShape(14.dp)`, `focusedBorderColor = EmeraldPrimary`, `unfocusedBorderColor = DividerLight`, `CardWhite` container.
- **Filter Chips & Status Pills:** `RoundedCornerShape(50)` (full pill). Selected filter chips use `EmeraldPrimary` with white text; unselected use `CardWhite` with `DividerLight` border.
- **Bottom Navigation Bar:** `CardWhite` with a `1.dp` `DividerLight` top border, `LimeSoft` pill indicator, and `EmeraldPrimary` active icon/label. Hidden on modal/detail flows (`AddTransactionRoute`, `AddPaymentRoute`, `NotificationDemoRoute`).

---

## 5. Current Screens & Notification Grabber Demo

- **Home (`HomeScreen.kt`):** Greeting header + bell icon (opens Notification Grabber Demo) + avatar, Emerald hero balance card, *"Can I Buy This?"* affordability form, 2-column daily health cards, upcoming payment shortcut, and AI Money Insight card.
- **Activity (`ActivityScreen.kt`):** Income/Expense summary cards, `All` / `Income` / `Expense` pill filters, and transaction list.
- **Upcoming (`UpcomingScreen.kt`):** Emerald 30-day summary banner and scheduled bills list with status pills (`Confirmed`, `AI suggested`, `Planned`).
- **Profile (`ProfileScreen.kt`):** User summary, financial settings, notification toggle, and link to the Notification Grabber Demo.
- **Notification Grabber Demo (`NotificationDemoScreen.kt`):** Playground using Android `NotificationListenerService` (`CanIBuyNotificationListener`) + `TestNotificationSender` to post sample e-wallet/bank notifications and display captured notification data in a live output table.
