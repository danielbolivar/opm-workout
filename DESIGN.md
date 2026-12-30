---
name: OPM Workout
description: D3 Pocket Dojo Base + Z-City 10-District World flat anime-tactile KMP design system with floating icon-only navigation for the 10-level balanced One-Punch Man training companion.
colors:
  canvas-tatami: "#FFFDF8"
  surface-porcelain: "#FFFFFF"
  surface-tint: "#F5F1E6"
  border-ink: "#182038"
  border-soft: "#E6E0D0"
  ink-navy: "#182038"
  ink-slate: "#626A85"
  hero-gold: "#FFCE2B"
  hero-gold-lip: "#D4A100"
  streak-red: "#FF4757"
  streak-red-lip: "#C92A3A"
  streak-red-tint: "#FFEBEF"
  matcha-mint: "#22C984"
  matcha-mint-lip: "#179A63"
  matcha-mint-tint: "#E4FAF0"
  zcity-sky: "#38B6FF"
  zcity-sky-lip: "#1B8CD8"
  zcity-sky-tint: "#E8F7FF"
  pull-coral: "#FF8A3D"
  pull-coral-lip: "#D4651D"
  pull-coral-tint: "#FFF1E6"
  canvas-midnight: "#121629"
  surface-midnight: "#1B213B"
  elevated-midnight: "#242C4D"
  border-midnight: "#39436B"
  ink-midnight: "#F7F9FF"
  ink-muted-midnight: "#9BA4C4"
typography:
  display:
    fontFamily: "M PLUS Rounded 1c, sans-serif"
    fontSize: "2rem"
    fontWeight: 800
    lineHeight: 1.15
    letterSpacing: "-0.02em"
  headline:
    fontFamily: "M PLUS Rounded 1c, sans-serif"
    fontSize: "1.5rem"
    fontWeight: 800
    lineHeight: 1.2
    letterSpacing: "-0.01em"
  title:
    fontFamily: "M PLUS Rounded 1c, sans-serif"
    fontSize: "1.125rem"
    fontWeight: 700
    lineHeight: 1.25
    letterSpacing: "0em"
  body:
    fontFamily: "M PLUS Rounded 1c, sans-serif"
    fontSize: "0.9375rem"
    fontWeight: 500
    lineHeight: 1.45
    letterSpacing: "0em"
  label:
    fontFamily: "M PLUS Rounded 1c, sans-serif"
    fontSize: "0.75rem"
    fontWeight: 700
    lineHeight: 1.2
    letterSpacing: "0.02em"
  numeric:
    fontFamily: "JetBrains Mono, monospace"
    fontSize: "3rem"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "-0.02em"
    fontFeature: "tnum"
rounded:
  sm: "10px"
  md: "16px"
  lg: "20px"
  xl: "24px"
  pill: "999px"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "24px"
  xxl: "32px"
components:
  button-primary:
    backgroundColor: "{colors.hero-gold}"
    textColor: "{colors.ink-navy}"
    typography: "{typography.title}"
    rounded: "{rounded.md}"
    padding: "14px 24px"
    height: "56px"
  button-complete:
    backgroundColor: "{colors.matcha-mint}"
    textColor: "{colors.surface-porcelain}"
    typography: "{typography.title}"
    rounded: "{rounded.md}"
    padding: "14px 24px"
    height: "56px"
  button-commit:
    backgroundColor: "{colors.streak-red}"
    textColor: "{colors.surface-porcelain}"
    typography: "{typography.title}"
    rounded: "{rounded.md}"
    padding: "14px 24px"
    height: "56px"
  button-secondary:
    backgroundColor: "{colors.surface-porcelain}"
    textColor: "{colors.ink-navy}"
    typography: "{typography.title}"
    rounded: "{rounded.md}"
    padding: "12px 20px"
    height: "48px"
  pillar-card:
    backgroundColor: "{colors.surface-porcelain}"
    textColor: "{colors.ink-navy}"
    rounded: "{rounded.lg}"
    padding: "16px"
  streak-pill:
    backgroundColor: "{colors.streak-red-tint}"
    textColor: "{colors.streak-red}"
    typography: "{typography.label}"
    rounded: "{rounded.pill}"
    padding: "6px 12px"
  icon-dock:
    backgroundColor: "{colors.ink-navy}"
    textColor: "{colors.hero-gold}"
    rounded: "{rounded.pill}"
    padding: "8px 12px"
    height: "64px"
---

# Design System: OPM Workout

> **Status:** Locked Production Spec — **D3: "Pocket Dojo Base + Z-City 10-District World"** (Zero Gacha, Strictly Icon-Only Floating Navigation).

## Overview

**Creative North Star: "Pocket Dojo Base + Z-City 10-District World"**

OPM Workout pairs the warm calm of a sunlit **Pocket Japanese Dojo** (your daily training home and cozy rest sanctuary) with the forward adventure of **Z-City's 10 Districts**—from *L1 Apartment Balcony* through *L5 Half-Saitama Park* all the way up to *L10 Sky Limit Summit*. Progress is honest and earned: **zero gacha mechanics, zero random loot boxes, zero paywalls**. Showing up consistently unlocks **Earned Dojo Milestones** (Sneakers at Day 3, Pull-Up Bar at Level 2, Golden Streak Trophy at Day 7, Hero Cape Rack at Level 5, and more).

Visually, the app embraces flat anime cel-shaded clarity: Porcelain White and Warm Tatami canvases, bold Anime Navy Ink (`#182038`) frames on key scenes, chunky tactile buttons with a physical `4dp` press-down lip, zero blurred drop shadows, zero purple-blue gradients, zero glassmorphism, zero nested cards, and a signature **floating Anime Navy icon-only bottom dock (`OpmIconDock`)** with zero text labels.

**Key Characteristics:**
- **Bundled Anime Scene & Mascot Assets (`shared/src/commonMain/composeResources/`):**
  - `drawable/scene_pocket_dojo.jpg` — Tab 1 Today indoor training Dojo window.
  - `drawable/scene_rest_dojo.jpg` — Tab 1 Today Cozy Rest Day Tea Sanctuary.
  - `drawable/scene_zcity_riverside.jpg` — Tab 2 Z-City 10-District Panorama header & Cardio Run banner.
  - `drawable/mascot_hero_pop.jpg` — Onboarding Welcome, Victory Celebration & Active Set cheer.
  - `font/mplus_rounded_medium.ttf`, `font/mplus_rounded_bold.ttf`, `font/mplus_rounded_extrabold.ttf`, `font/jetbrains_mono_bold.ttf`.
- **Clean 5-Pillar Daily Training Checklist:** Scannable flat cards for `Push`, `Pull`, `Core`, `Legs`, and `Run` with instant set chips, 1-tap swaps, and a chunky Hero Gold `START TRAINING →` CTA.
- **Earned Dojo Milestones (Zero Randomness):** Deterministic, honest rewards tied to real training streaks and Z-City district promotions.
- **Strictly Icon-Only Floating Dock (`OpmIconDock`):** Floating Anime Navy (`#182038`) pill with a Hero Gold (`#FFCE2B`) active pill highlight and **3 crisp icons ONLY, ZERO text labels** (backed by full TalkBack / VoiceOver `contentDescription` strings).

---

## Colors

High-contrast flat cel-shaded colors anchored on Warm Tatami (`#FFFDF8`) and Porcelain White (`#FFFFFF`) with crisp Anime Navy Ink (`#182038`) in Light Mode, transitioning to **Midnight Z-City** (`#121629`) in Dark Mode. Every foreground/background pair meets WCAG AA (`>=4.5:1` body text, `>=3:1` large text and controls).

### Primary
- **Hero Gold** (`#FFCE2B`): Primary CTA buttons (`START TRAINING →`, `LEVEL UP NOW!`), active icon dock highlight pill, active district marker, and mascot suit.
- **Hero Gold Lip** (`#D4A100`): Solid `4dp` bottom border lip on Hero Gold tactile buttons.

### Secondary
- **Streak Red** (`#FF4757`): Streak flame badge, permanent Rest Day Commitment Lock button & seal, and mascot cape.
- **Streak Red Lip** (`#C92A3A`): Solid `4dp` bottom lip on Hold-to-Commit and critical confirmation buttons.
- **Streak Red Tint** (`#FFEBEF`): Flat pill fill for the streak counter and locked-day indicator.

### Tertiary & Pillar Semantics
- **Matcha Mint** (`#22C984`) / **Lip** (`#179A63`) / **Tint** (`#E4FAF0`): Completed pillars, `COMPLETE SET` workout CTA, Cozy Rest Day Tea Sanctuary accents, and spine-safe badges.
- **Z-City Sky** (`#38B6FF`) / **Lip** (`#1B8CD8`) / **Tint** (`#E8F7FF`): Run/Cardio pillar, rest timer countdown ring, `Too Easy` effort check-in chip, and in-app update highlights.
- **Pull Coral** (`#FF8A3D`) / **Lip** (`#D4651D`) / **Tint** (`#FFF1E6`): Pull pillar (Rows / Pull-ups balance fix) and `Tough!` effort check-in chip.

### Neutral (Light Mode — Default)
- **Warm Tatami** (`#FFFDF8`): Root screen background across all tabs.
- **Porcelain White** (`#FFFFFF`): Elevated flat cards, checklist rows, district cards, and modal sheets.
- **Soft Tatami Tint** (`#F5F1E6`): Progress tracks, unselected day pills, and quiet inset chips.
- **Anime Navy Ink** (`#182038`): Primary typography, key scene & focus frame outlines (`2dp`), floating icon dock background, and icon strokes (>15:1 contrast on Tatami).
- **Muted Slate** (`#626A85`): Subtitles, set breakdowns, and secondary copy (>5.3:1 contrast on Tatami).
- **Soft Divider Border** (`#E6E0D0`): `1.5dp–2dp` structural borders on checklist cards and settings groups.

### Neutral (Dark Mode — "Midnight Z-City", First-Class)
- **Deep Navy Canvas** (`#121629`): Root dark screen background (never pure `#000000`).
- **Midnight Surface** (`#1B213B`): Flat cards, checklist rows, and bottom sheets.
- **Midnight Elevated** (`#242C4D`): Floating dock surface, inset pills, and progress tracks.
- **Midnight Border** (`#39436B`): Crisp `2dp` frame and card outlines.
- **Midnight Ink** (`#F7F9FF`) & **Muted Midnight** (`#9BA4C4`): Warm crisp primary and secondary text.
- *Accent consistency:* Hero Gold (`#FFCE2B` with `#182038` ink), Streak Red (`#FF4757`), Matcha Mint (`#22C984`), Z-City Sky (`#38B6FF`), and Pull Coral (`#FF8A3D`) remain vibrant in dark mode; soft tints shift to deep solid fills (`#381E2B` red, `#16332D` mint, `#182E45` sky, `#3A2820` coral).

### Named Rules
- **The Navy-on-Gold Rule.** Never put white text or white icons on Hero Gold (`#FFCE2B`). Always pair Hero Gold with Anime Navy Ink (`#182038`) for sharp comic legibility (>11:1 contrast).
- **The Ink Frame Rule.** Key world windows (`scene_pocket_dojo`, `scene_rest_dojo`, `scene_zcity_riverside`) and active hero panels carry crisp `2dp` `#182038` outlines (light) or `#39436B` (dark); quiet checklist and settings containers use `#E6E0D0` soft dividers.
- **The Rest-Day Sanctuary Shift Rule.** On locked rest days, Tab 1 swaps `scene_pocket_dojo.jpg` for `scene_rest_dojo.jpg` and tints the recovery banner in Matcha Mint (`#E4FAF0` light / `#16332D` dark) so recovery feels unmistakably calm and earned.

---

## Typography

**Display, Headings & Body Font:** **`M PLUS Rounded 1c`** (bundled: `mplus_rounded_medium.ttf`, `mplus_rounded_bold.ttf`, `mplus_rounded_extrabold.ttf`). Friendly rounded Japanese signage feel with clean Latin legibility at every size and `1.3×+` dynamic font scaling.
**Numeric, Timers & Badges Font:** **`JetBrains Mono`** (bundled: `jetbrains_mono_bold.ttf`). Crisp tabular monospace (`tnum`) for rep targets, rest timers (`00:45`), streak counts, and version tags (`v1.0.0`).

### Hierarchy
- **Numeric Hero** (`JetBrains Mono`, `700`, `48sp`, line-height `1.0`, tracking `-0.02em`, `tnum`): Active workout rep targets (`20`), rest timer (`00:45`), and big streak numbers.
- **Display** (`M PLUS Rounded 1c`, `800`, `32sp`, line-height `1.15`, tracking `-0.02em`): Onboarding titles, Victory Celebration headline, and Cozy Rest Day greeting.
- **Headline** (`M PLUS Rounded 1c`, `800`, `24sp`, line-height `1.2`, tracking `-0.01em`): District titles, Hero Rank banners, and Active Exercise headings.
- **Title** (`M PLUS Rounded 1c`, `700`, `18sp`, line-height `1.25`): Tactile button labels, pillar card titles, and milestone names.
- **Body** (`M PLUS Rounded 1c`, `500`, `15sp`, line-height `1.45`): Coaching hints, Co-Pilot explanations, and settings descriptions.
- **Label / Mono Pill** (`M PLUS Rounded 1c` `700` or `JetBrains Mono` `700`, `12sp`, line-height `1.2`, tracking `+0.02em`): Streak pill counts, day initials (`M T W T F S S`), district tags (`L3 · RIVERSIDE TRACK`), and swap chips.

### Named Rule
- **The Zero-Jitter Counter Rule.** Every numeric counter, timer, and streak badge uses `JetBrains Mono` with `fontFeatureSettings = "tnum"` so numbers never jump horizontally while counting down or rolling up.

---

## Layout

### Spacing Rhythm & Adaptive Shell
- `4dp` base grid; `20dp` outer horizontal phone padding (`24dp` expanded), `16dp–20dp` vertical section rhythm, `12dp` list card spacing.
- **Edge-to-Edge & Safe Areas:** Android edge-to-edge (`statusBarsPadding`, `navigationBarsPadding`, `imePadding`) + predictive Back; iOS safe-area compliance (clear of Dynamic Island & home indicator) + left-edge swipe back. Scrollable content adds bottom clearance (`96dp+`) so the floating `OpmIconDock` never obscures the last card or CTA.
- **Strict 3-Tab Icon-Only Floating Dock (`OpmIconDock`):**
  - Compact phones: Floating Anime Navy (`#182038` light / `#242C4D` dark) pill dock anchored above the bottom safe-area inset (`12dp` margin), housing **3 icon-only tabs — ZERO text labels**:
    1. **Pocket Dojo / Today** (Home Dojo vector icon, `contentDescription = "Pocket Dojo"`).
    2. **Z-City 10-District Map & History** (Map vector icon, `contentDescription = "Z-City Map and History"`).
    3. **Settings** (Gear vector icon, `contentDescription = "Settings"`).
  - Active tab sits inside a Hero Gold (`#FFCE2B`) rounded pill (`56×40 dp`) with an Anime Navy (`#182038`) filled icon; inactive tabs render crisp Porcelain/Slate icons (`>=48×48 dp` Android / `>=44×44 pt` iOS hit target).
  - Expanded tablets/foldables: Compact icon-only floating vertical dock rail (`72dp` wide) with a centered `560dp` max-width content column.

### Screen-by-Screen Wireframes (D3)

#### 1. Onboarding Flow (3 Fast Steps — Under 45 Seconds to First Value)
*(Informed by Screenrove `duolingo-mobile-super` & `duolingo-mobile-home`: zero nav chrome, centered mascot hero, full-width primary CTA above the fold.)*
```text
Step 1: Welcome Hero            Step 2: Starting District       Step 3: Lock 2 Rest Days
┌─────────────────────────┐     ┌─────────────────────────┐     ┌─────────────────────────┐
│ [■■■■░░░░░░]  1 / 3     │     │ [■■■■■■■░░░]  2 / 3     │     │ [■■■■■■■■■■]  3 / 3     │
│                         │     │                         │     │                         │
│ ┌─────────────────────┐ │     │  Pick Your Start Level  │     │   Lock 2 Rest Days      │
│ │   mascot_hero_pop   │ │     │                         │     │   Rest protects joints  │
│ │   (Chibi Hero Pop!) │ │     │ ┌─────────────────────┐ │     │   & keeps streaks safe. │
│ └─────────────────────┘ │     │ │ ★ L1 Apartment Balc │ │     │                         │
│                         │     │ │ 10 reps · 1.0 km    │ │     │  [M] [T] [W★] [T] [F]   │
│   Train Like a Hero,    │     │ └─────────────────────┘ │     │      [S]  [S★]          │
│   Without Burnout.      │     │ ┌─────────────────────┐ │     │   Selected: Wed & Sun   │
│                         │     │ │ L3 Riverside Track  │ │     │                         │
│  5 balanced pillars.    │     │ │ 30 reps · 3.0 km    │ │     │ ┌─────────────────────┐ │
│  10 Z-City districts.   │     │ └─────────────────────┘ │     │ │ 🔒 Locks permanently  │ │
│  2 locked rest days.    │     │ [L5 Half-Saitama Park]  │     │ │ No daily bargaining!  │ │
│ ┌─────────────────────┐ │     │ ┌─────────────────────┐ │     │ └─────────────────────┘ │
│ │   ENTER THE DOJO    │ │     │ │      CONTINUE       │ │     │ ┌─────────────────────┐ │
│ ╘═════════════════════╛ │     │ ╘═════════════════════╛ │     │ │ 🔒 HOLD TO COMMIT   │ │
└─────────────────────────┘     └─────────────────────────┘     └─────────────────────────┘
```

#### 2. Tab 1 — Pocket Dojo / Today (Training Day vs. Cozy Rest Day)
*(Informed by Screenrove `habitify-mobile-team` & `hevy-mobile-home`: compact status header, Dojo window, clean 5-pillar checklist, chunky CTA above floating icon-only dock.)*
```text
Training Day (Pocket Dojo)                    Cozy Rest Day (Locked Rest Day)
┌─────────────────────────┐                   ┌─────────────────────────┐
│ L3 Riverside Track 🔥12 │                   │ L3 Riverside Track 🔥12 │
│ ┌─────────────────────┐ │                   │ ┌─────────────────────┐ │
│ │  scene_pocket_dojo  │ │                   │ │   scene_rest_dojo   │ │
│ │  Sunlit Dojo Base   │ │                   │ │ Cozy Tea Sanctuary  │ │
│ │  (Earned Badges 👟🏆)│ │                   │ │ Streak Protected 🛡️ │ │
│ └─────────────────────┘ │                   │ └─────────────────────┘ │
│  M  T [W🔒] T (F) S [S🔒]                   │  M  T [W🔒] T  F  S [S🔒]
│                         │                   │                         │
│  TODAY'S 5 PILLARS  2/5 │                   │  Rest Day Active        │
│ ┌─────────────────────┐ │                   │  Your streak stays warm │
│ │ ✓ Push · 30 Pushups │ │                   │  and safe automatically!│
│ │ ✓ Pull · 30 Rows    │ │                   │                         │
│ │ ○ Core · 30 BirdDog │ │                   │  Optional Recovery Bonus│
│ │ ○ Legs · 35 Squats  │ │                   │ ┌─────────────────────┐ │
│ │ ○ Run  · 3.0 km     │ │                   │ │ ○ 10-min Easy Walk  │ │
│ └─────────────────────┘ │                   │ │ ○ Calf/Shin Stretch │ │
│ ┌─────────────────────┐ │                   │ │ ○ Shoulder Opener   │ │
│ │  START TRAINING  →  │ │ ← Hero Gold CTA   │ └─────────────────────┘ │
│ ╘═════════════════════╛ │                   │                         │
│    ╭───────────────╮    │                   │    ╭───────────────╮    │
│    │ [⛩]  🗺   ⚙  │    │ ← ICON-ONLY DOCK  │    │ [⛩]  🗺   ⚙  │    │
│    ╰───────────────╯    │                   │    ╰───────────────╯    │
└─────────────────────────┘                   └─────────────────────────┘
```

#### 3. Active Workout Screen & Victory + 1-Tap Effort Check-In Sheet
```text
Active Workout Screen                         Victory + 1-Tap Effort Check-In
┌─────────────────────────┐                   ┌─────────────────────────┐
│ ← Back   Pull (2 of 5)  │                   │ ┌─────────────────────┐ │
│ [■■■■■■■■░░░░░░░░░░░░░] │                   │ │   mascot_hero_pop   │ │
│                         │                   │ │ TRAINING COMPLETE!  │ │
│   Inverted Rows         │                   │ │   🔥 13-Day Streak  │ │
│   [Swap: Towel Rows ⇄]  │                   │ └─────────────────────┘ │
│                         │                   │  🏅 Earned: Golden Cup  │ ← When milestone hit
│          10             │ ← 48sp JetBrains  │                         │
│     reps this set       │   Mono (tnum)     │  How did today feel?    │
│   Set 2 of 3 · 30 total │                   │ [Too Easy] [Just Right] │
│                         │                   │        [Tough!]         │
│  [✓10]  [●10]  [ 10]    │                   │                         │
│                         │                   │ ┌─────────────────────┐ │ ← Co-Pilot Card
│  ┌───────────────────┐  │                   │ │ ★ Ready to Level Up?│ │   (when triggered)
│  │ ⏱ Rest 00:42 +15s │  │                   │ │ 5 sessions + 3 Easy │ │
│  └───────────────────┘  │                   │ │ [Level Up!] [Stay]  │ │
│ ┌─────────────────────┐ │                   │ └─────────────────────┘ │
│ │  ✓ COMPLETE SET 2   │ │ ← Matcha Mint     │ ┌─────────────────────┐ │
│ ╘═════════════════════╛ │                   │ │   RETURN TO DOJO    │ │
└─────────────────────────┘                   │ ╘═════════════════════╛ │
                                              └─────────────────────────┘
```

#### 4. Tab 2 — Z-City 10-District Map & History + 5. Tab 3 — Settings
- **Tab 2 — Z-City 10-District Map & History:**
  - Full-bleed rounded **Z-City Panorama Header** (`scene_zcity_riverside.jpg`) displaying `Z-CITY · 10 DISTRICTS` and your current district badge.
  - Segmented pill toggle (`10 Districts` | `History`) using `interior-tabs` sliding spring:
    - *10 Districts:* Current district highlight card + **Co-Pilot Readiness Card** (when triggered) + interactive vertical 10-District Hero Ladder (`L1 Apartment Balcony` → `L10 Sky Limit Summit`). Tapping any district inspects exact 5-pillar reps/swaps and allows **switching level manually anytime**; shows unlocked **Earned Dojo Milestones** alongside their exact consistency/level requirement.
    - *History:* Monthly Streak Calendar distinguishing Completed Training Days (Hero Gold dot), Locked Rest Days (Matcha Mint leaf), and Missed Days (quiet ring), plus lifetime reps/distance totals.
- **Tab 3 — Settings:** Clean flat grouped sections:
  1. **Locked Rest Days Card:** Permanently read-only seal showing your 2 locked days (e.g., `Wed & Sun 🔒 Permanently Locked`).
  2. **Notifications:** Master toggle (100% disableable!) + daily reminder time picker + Cozy Rest Day greeting toggle.
  3. **Appearance & Feel:** Theme (`System` / `Light` / `Dark Midnight Z-City`), Haptic Feedback toggle, Rest Timer default (`45s` / `60s` / `90s`).
  4. **Balanced Exercise Swaps & Units:** Toggles for *Spine-Safe Core (vs. Classic Sit-ups)*, *No-Equipment Pull (Towel Rows / Y-T-W)*, *Indoor Cardio (Minutes vs. Distance)*, and *Distance Unit (`km` / `mi`)*.
  5. **In-App Updates & Open Source:** Live **GitHub Releases** card (`danielbolivar/opm-workout`) showing current version (`JetBrains Mono`), "Check for Updates" button, changelog preview, and direct update link, plus MIT license note.

---

## Elevation & Depth

OPM Workout uses **zero blurred drop shadows** (`shadowElevation = 0.dp`). Depth is strictly flat, cel-shaded, and tactile:

1. **Anime Ink Frames:** Key world windows, the floating `OpmIconDock`, and highlighted district/Co-Pilot cards wear crisp `2dp` `#182038` outlines (light) or `#39436B` (dark); routine list cards use `#E6E0D0` soft borders.
2. **The Tactile Press-Down Lip Rule:** Every primary button carries a solid `4dp` darker bottom lip (`#D4A100`, `#179A63`, `#C92A3A`, `#E6E0D0`). On press, the button face translates down `4dp` so the lip collapses completely beneath your thumb.

---

## Shapes

- **World Windows & Cards:** `20dp` (`rounded.lg`) rounded containers; celebration & district detail sheets use `24dp` (`rounded.xl`).
- **Tactile Buttons:** `16dp` (`rounded.md`) chunky rounded corners.
- **Floating Icon Dock & Pills:** Full pill `999dp` (`rounded.pill`) for `OpmIconDock`, active tab highlight, streak flame badge, day pills, and effort check-in chips.
- **Vector Iconography:** Consistent `2.25dp–2.5dp` rounded-cap vector strokes (`StrokeCap.Round`, `StrokeJoin.Round`)—never raw Unicode emoji standing in for chrome or bottom-bar icons.

---

## Components

### 1. Pocket Dojo & Z-City Scene Window (`OpmSceneWindow`)
- **Anatomy:** `172dp–192dp` tall `20dp`-rounded frame with `2dp` `#182038` ink outline (`#39436B` dark), rendering `scene_pocket_dojo.jpg` (training day), `scene_rest_dojo.jpg` (locked rest day), or `scene_zcity_riverside.jpg` (Tab 2 panorama & Cardio run header) with a clean, high-contrast title/district badge overlay and unlocked Earned Dojo Milestone chips.

### 2. Floating Icon-Only Bottom Dock (`OpmIconDock`)
- **Strict Rule:** **ZERO text labels.** Floating Anime Navy (`#182038` light / `#242C4D` dark) full-pill bar centered `12dp` above the bottom safe-area inset (`height = 64dp`, `2dp` border in dark mode). Houses 3 crisp icons (`Pocket Dojo`, `Z-City Map`, `Settings`). The active destination wears a sliding Hero Gold (`#FFCE2B`) pill (`56×40 dp`) with an Anime Navy (`#182038`) icon; every item exposes an explicit accessibility `contentDescription` and `>=48×48 dp` hit area.

### 3. Tactile Lip Button (`OpmTactileButton`)
- **Anatomy:** `56dp` height (`48dp` secondary), `16dp` radius, solid `4dp` darker bottom lip.
- **Variants:** `Primary` (Hero Gold `#FFCE2B` / `#D4A100` / `#182038` ink), `Complete` (Matcha Mint `#22C984` / `#179A63` / `#FFFFFF` ink), `Commit` (Streak Red `#FF4757` / `#C92A3A` / `#FFFFFF` ink), `Secondary` (Porcelain `#FFFFFF` / `#E6E0D0` lip / `#182038` ink).

### 4. Hold-to-Commit Lock Button (`OpmHoldCommitButton`)
- **Behavior:** `800ms` press-and-hold ceremony for permanently locking the 2 weekly rest days (adapted from Screenrove `interior-long-press`). Sweeps a stepped Streak Red fill left-to-right, springs back if released early or dragged `>8dp`, pops to `1.045×` on completion with strong confirmation haptic, and permanently seals the 2 rest days in domain storage.

### 5. Pillar Training Row (`OpmPillarRow`)
- **Anatomy:** Single flat card (`Porcelain White`, `1.5dp` `#E6E0D0` border, `20dp` radius, `16dp` padding) with a colored flat icon badge (`Push` Hero Gold, `Pull` Pull Coral, `Core` Streak Red, `Legs` Anime Navy, `Run` Z-City Sky; turns Matcha Mint when complete), exercise name + set/rep target + active swap tag, and a `48dp`-target completion check circle. Zero nested cards.

### 6. Earned Dojo Milestones (`DojoMilestoneCatalog`)
Honest, deterministic milestones unlocked purely through real training consistency & Z-City district promotions (zero randomness, zero gacha):
- **Day 1 (`First Spark`)**: First completed workout
- **Rest Day 1 (`Tatami Tea Cushion`)**: First locked Cozy Rest Day honored
- **Level 2 (`Pull-Up Bar`)**: Reach District L2 Quiet Alleyway
- **3-Day Streak (`Red Running Sneakers`)**: 3 consecutive active days
- **5 Workouts (`Ramen Desk Lamp`)**: 5 total training sessions
- **7-Day Streak (`Golden Streak Trophy`)**: Full week of unbroken rhythm
- **10 Workouts (`Iron Kettlebell`)**: 10 total training sessions
- **Level 5 (`Hero Cape Rack`)**: Reach District L5 Half-Saitama Park
- **14-Day Streak (`Riverside Lantern`)**: 2-week unbroken streak
- **30-Day Streak (`Bonsai Recovery Tree`)**: 30-day unbroken rhythm
- **Level 8 (`Hero Plaza Pennant`)**: Reach District L8 Hero Plaza
- **Level 10 (`Sky Limit Crown`)**: Conquer District L10 Sky Limit Summit

### 7. Effort Check-In & Co-Pilot Readiness Card (`OpmEffortCheckIn` & `OpmCoPilotCard`)
- **1-Tap Effort Check-In:** Three `48dp` pill chips on the Victory sheet (`Too Easy` in Z-City Sky Tint, `Just Right` in Matcha Mint Tint, `Tough!` in Pull Coral Tint) with `0.96×` `150ms` tactile press scale + medium haptic click.
- **Co-Pilot Readiness Card:** Surfaces on the Victory sheet (and Tab 2 Z-City Map until acted upon) explaining *why* readiness triggered (`5+` sessions + `3` recent `Too Easy`, or `10+` steady sessions) with **`Level Up Now!`** vs **`Stay Here for Now`**. After `2+` consecutive `Tough!` ratings, shows a warm Matcha Mint recovery card offering **`Stay Put & Build`** or **`Step Down 1 Level`** with zero guilt.

---

## Motion, Screenrove References & Haptics

### Screenrove Reference Citations
All mobile layout ergonomics and motion physics cite real captures and specs queried from **Screenrove MCP** (`https://screenrove.com/mcp`):

| Reference ID | Type & Source | Captured / License | What OPM Workout Adopts |
|---|---|---|---|
| `duolingo-mobile-super` | Mobile Screen (390×844) | 2026-12-08 | Zero-menu onboarding header, centered bold headline, full-width primary CTA inside first screen. |
| `duolingo-mobile-math` | Mobile Screen (390×844) | 2026-12-08 | Compact expandable swaps & form hints without cluttering the workout screen. |
| `duolingo-mobile-home` | Mobile Screen (390×844) | 2026-12-08 | Mascot-centered hero framing above a single unmistakable CTA. |
| `habitify-mobile-team` | Mobile Screen (390×844) | 2026-12-08 | Compact pinned top status bar + clear primary CTA for daily habit execution. |
| `hevy-mobile-home` | Mobile Screen (390×844) | 2026-12-08 | Focused, uncluttered workout-first mobile density. |
| `interior-press-depth` | Motion Spec (`interior.dev`) | MIT | Chunky `4dp` press-down lip travel on `spring(stiffness = 520f, damping = 34, mass = 0.45)` (~`dampingRatio = 0.95f`). |
| `interior-long-press` | Motion Spec (`interior.dev`) | MIT | `800ms` Hold-to-Commit Lock ceremony: stepped fill, early-release spring-back (`stiffness = 520f`), `1.045×` commit pop (`stiffness = 640f, damping = 22, mass = 0.7`), `>8dp` drift cancel, commit haptic. |
| `interior-tabs` | Motion Spec (`interior.dev`) | MIT | Segmented tab & floating dock active pill spring (`stiffness = 620f`, critically damped) + directional `12dp` panel slide (`stiffness = 460f`). |
| `beautifului-button` | Motion Spec (`beautifului`) | MIT | `0.96×` subtle press scale over `150ms` ease-out for effort check-in pills, swap chips, and dock icons. |
| `dgui-2050035525013127238` | Motion Spec (Damn Good UI) | Reference | Victory card rising cleanly with crisp flat stamp + celebratory confetti burst behind top edge. |
| `dgui-1965702387445960891` | Motion Spec (Damn Good UI) | Reference | Staggered geometric particle burst on District Level-Up or Milestone unlock. |
| `get_motion_guidelines` | Motion Guidelines (M3 / Apple / NN/g / Emil Kowalski) | Measured Rules | Routine UI `<300ms`; exit at `~70%` duration; never scale from `0` (start `>=0.93` + alpha); interruptible springs; Reduce Motion swaps spatial travel for crisp opacity fades. |

### Compose Multiplatform Motion Tokens (`OpmMotion`)
```kotlin
object OpmMotion {
    val TactilePress = spring<Dp>(dampingRatio = 0.95f, stiffness = 520f)       // interior-press-depth
    val CelebratePop = spring<Float>(dampingRatio = 0.62f, stiffness = 640f)   // interior-long-press commit pop
    val TabSlide = spring<Float>(dampingRatio = 1.0f, stiffness = 620f)        // interior-tabs plateau & dock pill
    val DigitRoll = spring<Float>(dampingRatio = 0.92f, stiffness = 280f)      // motion-primitives digit roll
    const val SheetEnterMs = 260
    const val SheetExitMs = 180
    const val MicroFeedbackMs = 120
    const val HoldCommitDurationMs = 800
}
```

### Native Haptic Feedback Map
| Interaction | Android (`HapticEngine`) | iOS (`HapticEngine`) |
|---|---|---|
| Tactile Button / Dock Icon Tap | `EFFECT_TICK` | `UIImpactFeedbackGenerator(.light)` |
| Complete Set / Effort Check-In Tap | `EFFECT_CLICK` | `UIImpactFeedbackGenerator(.medium)` |
| Hold-to-Commit Progress Tick | Subtle tick every 150ms | `UISelectionFeedbackGenerator.selectionChanged()` |
| Rest Day Lock Sealed / Workout Complete | `EFFECT_HEAVY_CLICK` | `UINotificationFeedbackGenerator(.success)` |
| Rest Timer Hits `00:00` | Gentle double pulse | `UINotificationFeedbackGenerator(.warning)` |

### Kotlin / Compose Multiplatform Color Tokens (`OpmTheme`)
```kotlin
object OpmColorsLight {
    val Canvas = Color(0xFFFFFDF8)          // Warm Tatami
    val Surface = Color(0xFFFFFFFF)         // Porcelain White
    val SurfaceTint = Color(0xFFF5F1E6)     // Soft Tatami Tint
    val BorderInk = Color(0xFF182038)       // Anime Navy Ink Frame
    val BorderSoft = Color(0xFFE6E0D0)      // Soft Divider Border
    val Ink = Color(0xFF182038)             // Anime Navy Ink
    val InkMuted = Color(0xFF626A85)        // Muted Slate

    val HeroGold = Color(0xFFFFCE2B)
    val HeroGoldLip = Color(0xFFD4A100)
    val StreakRed = Color(0xFFFF4757)
    val StreakRedLip = Color(0xFFC92A3A)
    val StreakRedTint = Color(0xFFFFEBEF)
    val MatchaMint = Color(0xFF22C984)
    val MatchaMintLip = Color(0xFF179A63)
    val MatchaMintTint = Color(0xFFE4FAF0)
    val ZCitySky = Color(0xFF38B6FF)
    val ZCitySkyLip = Color(0xFF1B8CD8)
    val ZCitySkyTint = Color(0xFFE8F7FF)
    val PullCoral = Color(0xFFFF8A3D)
    val PullCoralLip = Color(0xFFD4651D)
    val PullCoralTint = Color(0xFFFFF1E6)
}

object OpmColorsDark {
    val Canvas = Color(0xFF121629)          // Midnight Z-City Deep Navy
    val Surface = Color(0xFF1B213B)
    val Elevated = Color(0xFF242C4D)
    val Border = Color(0xFF39436B)
    val Ink = Color(0xFFF7F9FF)
    val InkMuted = Color(0xFF9BA4C4)

    val HeroGold = Color(0xFFFFCE2B)
    val HeroGoldLip = Color(0xFFD4A100)
    val StreakRed = Color(0xFFFF4757)
    val StreakRedLip = Color(0xFFC92A3A)
    val StreakRedTint = Color(0xFF381E2B)
    val MatchaMint = Color(0xFF22C984)
    val MatchaMintLip = Color(0xFF179A63)
    val MatchaMintTint = Color(0xFF16332D)
    val ZCitySky = Color(0xFF38B6FF)
    val ZCitySkyLip = Color(0xFF1B8CD8)
    val ZCitySkyTint = Color(0xFF182E45)
    val PullCoral = Color(0xFFFF8A3D)
    val PullCoralLip = Color(0xFFD4651D)
    val PullCoralTint = Color(0xFF3A2820)
}
```

---

## Do's and Don'ts

### Do:
- **Do** keep the 3-tab floating bottom dock (`OpmIconDock`) **strictly icon-only** (zero text labels) with explicit accessibility `contentDescription` strings and `>=48dp` / `>=44pt` touch targets.
- **Do** pair Hero Gold (`#FFCE2B`) exclusively with Anime Navy Ink (`#182038`), never white text or white icons.
- **Do** keep rewards 100% deterministic and earned (**Earned Dojo Milestones** & **10 Z-City Districts**)—never introduce random gacha or loot boxes.
- **Do** use `M PLUS Rounded 1c` for display/body and `JetBrains Mono` (`tnum`) for counters, timers, and version badges.
- **Do** honor platform conventions: Android edge-to-edge + predictive Back; iOS safe areas + edge-swipe back + Reduce Motion opacity fallbacks.
- **Do** keep all copy warm, concise, and strictly in English.

### Don't:
- **Don't** put text labels anywhere in the bottom navigation dock.
- **Don't** add gacha capsules, random prize mechanics, purple-blue gradients, glassmorphism, blurry drop shadows (`shadowElevation > 0.dp`), or nested cards.
- **Don't** use raw Unicode emoji in place of custom vector UI chrome or navigation icons.
- **Don't** animate popups or badges from `scale(0f)`—always start at `>=0.93f` with alpha fade, and keep routine transitions under `300ms`.
- **Don't** allow casual editing of the 2 locked rest days after the `800ms` Hold-to-Commit ceremony.
- **Don't** add eyebrow/kicker labels above headings or one-sided decorative bars on cards.
