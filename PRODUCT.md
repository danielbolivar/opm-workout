# Product

<!-- impeccable:product-schema 1 -->

> **Status:** Locked Production Spec — **D3: Pocket Dojo Base + Z-City 10-District World** (Zero Gacha, Icon-Only Floating Navigation).

## Platform

adaptive

*(One open-source Kotlin Multiplatform + Compose Multiplatform mobile app shipping natively to Android and iOS, respecting each OS's safe areas, gestures, haptics, typography scaling, and motion accessibility.)*

## Stack

delegated: Kotlin Multiplatform (KMP) + Compose Multiplatform (`:shared`, `:androidApp`, `:iosApp`) targeting native Android and iOS, with local-first offline storage (zero mandatory cloud account), native platform `HapticEngine`, disableable `NotificationScheduler`, `UrlOpener`, `AppClock`, and `GitHubUpdateChecker` targeting `danielbolivar/opm-workout`.

## Users

- **Primary users:** Anime fans, everyday beginners, and busy developers/students inspired by the One-Punch Man training challenge who want a joyful, injury-safe daily bodyweight & running habit they genuinely look forward to opening.
- **Situation & job:** At home, in a local park, or traveling (often with minimal or no gym equipment), spending 15–80 minutes on training days to check off 5 balanced daily pillars, earn Dojo milestones, build an unbroken streak, and journey across all 10 Z-City districts from Level 1 to Level 10.
- **Secondary users:** Intermediate calisthenics practitioners looking for a crisp, fast, offline-first tracker for balanced 100-rep endurance milestones (including pulling work).

## Product Purpose

OPM Workout turns the iconic One-Punch Man challenge into a **scientifically balanced, injury-safe, 10-level daily training companion set in a warm Pocket Dojo and Z-City 10-District world**. It exists because raw "100/100/100/10 km every day" apps cause shoulder imbalances, spine strain, shin splints, and Day-3 burnout. Success means a user completes their first Level 1 session minutes after installing, honors their 2 locked weekly rest days without losing momentum, earns deterministic Dojo milestones through real consistency, and steadily climbs all 10 Z-City districts.

## Positioning

Unlike grim dark-neon gym loggers, manipulative gacha/loot-box habit apps, or naive One-Punch Man counters that prescribe 100 sit-ups and 10 km daily with zero pulling or rest:

1. **Balanced 5-Pillar Science:** Adds a dedicated **Pull** pillar (Rows → Pull-ups, plus zero-equipment swaps), defaults to **Dr. Stuart McGill spine-safe core** (with a purist Classic Sit-ups toggle), and scales cardio from **1 km → 10 km** (with indoor swaps and `km`/`mi` unit support).
2. **2 Locked Variable Rest Days:** Users pick any 2 days of the week during onboarding and permanently lock them via an `800ms` Hold-to-Commit ceremony—preventing both overtraining and daily self-bargaining while automatically protecting streaks.
3. **Co-Pilot Level-Up:** Combines objective consistency (`5+` or `10+` sessions) with a 1-tap post-workout Effort Check-In (`Too Easy` / `Just Right` / `Tough!`) to suggest promotions or kind step-downs while always letting the user decide.
4. **Honest Progression, Zero Gacha:** Replaces intimidating gym dashboards and random reward boxes with a sunlit **Pocket Dojo Base**, **10 Z-City Districts** (`L1 Apartment Balcony` → `L10 Sky Limit Summit`), and **Earned Dojo Milestones** unlocked purely by showing up.

## Operating Context

- **Daily ritual:** Open your **Pocket Dojo** → glance at your 7-day strip and 5 balanced daily pillars (`Push`, `Pull`, `Core`, `Legs`, `Run`) → tap **START TRAINING →** → complete guided sets with an automatic rest timer → celebrate with your Hero Mascot, tap your 1-tap Effort Check-In, and watch your streak and Z-City district progress grow.
- **Rest day ritual:** Open the app on a locked rest day → greeted by the **Cozy Rest Day Tea Sanctuary** → streak automatically protected → optional 5–10 minute gentle recovery walk & stretches.
- **Environment:** Offline-first on personal phones (bedroom floor, local park, sidewalk run, living room). Built for sweaty hands mid-workout: generous touch targets, crisp icon-only dock navigation, and zero clutter.

## Capabilities and Constraints

### Confirmed Capabilities
- **10-Level Balanced Progression & 10 Z-City Districts:** Level 1 (*Apartment Balcony*) through Level 10 (*Sky Limit Summit*) across 5 balanced pillars (`Push`, `Pull`, `Core`, `Legs`, `Run`). Full progression in [docs/WORKOUT_SCIENCE.md](docs/WORKOUT_SCIENCE.md).
- **2 Variable Rest Days + Permanent Commitment Lock:** Selected during onboarding, sealed via `800ms` Hold-to-Commit press, immutable afterward (enforced in both domain model and UI); automatically protects streaks and switches Tab 1 into the Cozy Rest Day Tea Sanctuary.
- **Active Workout Mode & 1-Tap Swaps:** Guided set breakdown (`5×10`, `5×20`, `10×10`), one-tap set completion, configurable rest timer (`45s` / `60s` / `+15s` / `Skip`), and instant swaps (No-Equipment Pull, Classic Sit-ups purist mode, Indoor Cardio minutes, `km`/`mi` toggle).
- **Earned Dojo Milestones (Zero Gacha):** 12 deterministic milestones earned through real streaks and Z-City district milestones (Sneakers at Day 3, Pull-Up Bar at Level 2, Golden Streak Trophy at Day 7, Hero Cape Rack at Level 5, Sky Limit Crown at Level 10, etc.)—displayed in your Pocket Dojo and Z-City Map tab.
- **Co-Pilot Level-Up & 1-Tap Effort Check-In:** Post-workout `Too Easy` / `Just Right` / `Tough!` check-in feeds the readiness advisor (`5+` sessions + `3` recent `Too Easy` fast-track; `10+` steady sessions standard; `2+` consecutive `Tough!` warm recovery offer). The user always decides (`Level Up Now!` vs `Stay Here for Now`, or manual district/level switching anytime in Tab 2).
- **3-Tab Icon-Only Floating Dock (Strict Requirement):** Floating Anime Navy pill with Hero Gold active highlight and **3 icons ONLY, zero text labels** (`Pocket Dojo`, `Z-City Map & History`, `Settings`) with full accessibility descriptions.
- **Local Notifications & In-App Updates:** Master-toggleable (100% disableable) native daily reminders (respecting locked rest days), plus live **GitHub Releases** in-app update checking (`danielbolivar/opm-workout`) from Settings.
- **Local-First & Open Source:** MIT licensed, strictly English UI & repo docs, zero accounts, zero ads, zero paywalls, zero gacha.

### Confirmed Constraints
- **Strictly English:** All code comments, UI copy, and repository documentation must be in English.
- **Zero Text Labels in Bottom Nav:** Strict user requirement—`OpmIconDock` must remain strictly icon-only (`contentDescription` still required for screen readers).
- **Zero Gacha / Zero Randomness:** Every Dojo milestone and district unlock is transparent and 100% earned by consistent training.

## Brand Commitments

- **Personality:** Warm, honest, anime-joyful, disciplined-but-kind, zero-snark.
- **Voice:** Short, upbeat English microcopy ("Start Training →", "Set 3 crushed!", "Rest day locked — streak safe!"). Never shaming or aggressive.
- **Visual Direction (Locked):** **D3: Pocket Dojo Base + Z-City 10-District World** — flat cel-shaded anime clarity, Porcelain/Warm Tatami + Anime Navy Ink (`#182038`) + Midnight Z-City dark mode (`#121629`), `M PLUS Rounded 1c` + `JetBrains Mono`, zero AI slop.

## Evidence on Hand

- Workout science synthesis, 10-level balanced table & 10 Z-City districts: [docs/WORKOUT_SCIENCE.md](docs/WORKOUT_SCIENCE.md).
- Locked design system, tokens, Screenrove references & wireframes: [DESIGN.md](DESIGN.md).
- Bundled assets in `shared/src/commonMain/composeResources/`: `drawable/scene_pocket_dojo.jpg`, `drawable/scene_rest_dojo.jpg`, `drawable/scene_zcity_riverside.jpg`, `drawable/mascot_hero_pop.jpg`, and self-hosted `M PLUS Rounded 1c` + `JetBrains Mono` fonts.
- Repository license: MIT (`LICENSE`).
- **Absences not to fabricate:** No external store ratings, user testimonials, or clinical trials exist; do not invent social proof.

## Product Principles

1. **Consistency Beats Heroics:** Starting at 10 incline push-ups and 1 km beats quitting on Day 2 after 100 sloppy reps.
2. **Rest Is Part of the Discipline:** Locking 2 rest days up front removes willpower fatigue and makes recovery a proud rule.
3. **Co-Pilot Guidance, User Sovereignty:** Give smart readiness nudges from real sessions + effort check-ins, and always let the user make the final call.
4. **Honest Effort Over Randomness:** Zero gacha, zero tricks—every milestone and Z-City district is earned by showing up.
5. **Native Speed, Zero Clutter:** Feel unmistakably native, fast, and uncluttered on both Android and iOS.

## Accessibility & Inclusion

- **Icon-Only Dock Accessibility:** Every icon-only navigation item exposes an explicit `contentDescription` (`"Pocket Dojo"`, `"Z-City Map and History"`, `"Settings"`) and meets `>=48×48 dp` (Android) / `>=44×44 pt` (iOS) touch targets.
- **Contrast:** Minimum `4.5:1` for body text and `3:1` for large headings/controls in both Light and Midnight Z-City Dark themes (Anime Navy `#182038` on Hero Gold `#FFCE2B`, never white on gold).
- **Dynamic Typography:** Uses `sp` (Android) and Dynamic Type scaling (iOS), reflowing cleanly at `1.3×+` scale.
- **Motion & Haptics:** Honors Android Remove Animations and iOS Reduce Motion with crisp opacity fallbacks; haptics and notifications are independently toggleable in Settings.
- **Beginner-Friendly Day 1:** Level 1 (*Apartment Balcony*) starts with incline/knee push-ups, high-incline table rows, dead bugs, chair-optional squats, and a 1 km walk/jog.
