# OPM Workout

**Train like a hero, without burning out.**

OPM Workout is a free, open-source **Kotlin Multiplatform (Android & iOS)** training companion that turns the iconic *One-Punch Man* workout into a safe, balanced, **10-level daily habit**—set in a warm **Pocket Dojo** and a **10-District Z-City World**.

---

## Why a Balanced 10-Level OPM Workout?

The original anime routine—*100 push-ups, 100 sit-ups, 100 squats, and a 10 km run every single day*—is a classic joke about stubborn grit, but doing it raw leads to rounded shoulders, lower-back strain, shin splints, and quick burnout.

OPM Workout keeps the spirit of the quest while fixing its four real-world flaws using sports science (`r/bodyweightfitness`, DAREBEE, and Dr. Stuart McGill's spine research):

1. **Balanced Push & Pull:** Adds a 5th daily pillar (**Inverted Rows → Pull-ups**, plus a zero-equipment Doorway Towel Row / Prone Y-T-W swap) to protect your shoulders and build your back.
2. **Spine-Safe Core by Default:** Uses **Dead Bugs, Bird-Dogs, Planks, and Hollow Holds** instead of high-flexion sit-ups—with an optional **Classic Sit-ups** toggle for purists.
3. **Smooth 10-Level Scaling Across 10 Z-City Districts:** Progress from **Level 1 (Apartment Balcony: 10 reps & 1 km walk/jog)** all the way to **Level 10 (Sky Limit Summit: 100 reps & 10 km run)** with guided set breakdowns and built-in rest timers.
4. **2 Locked Weekly Rest Days:** Pick any 2 rest days during setup and seal them with an `800ms` Hold-to-Commit lock. Rest days protect your joints, stop daily self-bargaining, and **automatically keep your streak alive**.

Read the full 10-level progression table and sports science notes in [docs/WORKOUT_SCIENCE.md](docs/WORKOUT_SCIENCE.md).

---

## Key Features

- **Pocket Dojo Base & Z-City 10-District World:** Train daily inside your sunlit Pocket Dojo, relax in the Cozy Tea Sanctuary on locked rest days, and advance through 10 Z-City districts as your fitness grows.
- **Honest Earned Milestones (Zero Gacha):** Unlock Dojo milestones purely through real streaks and level progress (Red Running Sneakers at Day 3, Pull-Up Bar at Level 2, Golden Streak Trophy at Day 7, Hero Cape Rack at Level 5, and more)—zero loot boxes, zero ads, zero paywalls.
- **Co-Pilot Level-Up System:** Rate how each session felt in one tap (`Too Easy` / `Just Right` / `Tough!`). OPM Workout combines your sessions and effort ratings to suggest when you're ready to level up—or step down guilt-free—while **you always decide** (or switch levels manually anytime).
- **2 Variable Rest Days + Commitment Lock:** Choose your 2 weekly rest days once during onboarding, lock them permanently, and enjoy guilt-free **Cozy Rest Days** with optional gentle stretches and walking.
- **Instant Swaps & Units:** Switch to No-Equipment Pulls, Classic Sit-ups, Indoor Cardio minutes, or `km`/`mi` units anytime without breaking your streak.
- **Clean Icon-Only Dock & Dark Mode:** Floating Anime Navy icon-only navigation dock, chunky tactile press-down buttons, native haptics, and both Light (*Pocket Dojo*) and Dark (*Midnight Z-City*) themes.
- **Disableable Local Reminders & In-App Updates:** Optional native training reminders (respecting your locked rest days) and built-in GitHub Releases update checks (`danielbolivar/opm-workout`)—100% offline-first with no account required.

---

## Documentation

- [docs/WORKOUT_SCIENCE.md](docs/WORKOUT_SCIENCE.md) — Sports science breakdown, full 10-level & 10-district progression table, swaps, Co-Pilot rules, and rest-day lock mechanics.
- [PRODUCT.md](PRODUCT.md) — Product vision, positioning, capabilities, and principles.
- [DESIGN.md](DESIGN.md) — Locked **D3 Pocket Dojo Base + Z-City 10-District World** design system, tokens, Screenrove motion specs, and wireframes.

---

## Getting Started (Kotlin Multiplatform)

Built with **Kotlin Multiplatform + Compose Multiplatform** (`:shared`, `:androidApp`, `:iosApp`).

- **Android (Debug APK):**
  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
- **Shared Unit Tests:**
  ```bash
  ./gradlew :shared:testDebugUnitTest
  ```
- **iOS:** Open `iosApp/iosApp.xcodeproj` in Xcode and run on an iOS Simulator or device.

---

## Open Source & License

OPM Workout is open-source software licensed under the **MIT License** — see [LICENSE](LICENSE) for details. Contributions, form tips, and platform polish PRs are welcome!
