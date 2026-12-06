# Math Genius (Math Kangaroo Grade 2)

An interactive, 100% offline **Math Kangaroo (Grades 1–2)** Olympiad practice & mock-exam app and CleanYourTV module card for Android TV (`com.gathin.mathtutor`).

![Math Genius on TV](screenshot.jpg)

## Features

- **630 Verified Grade 2 Problems across 6 Math Worlds (105 per world):**
  1. **🌲 Number Forest** (*Numbers & Operations*): Skip counting, missing-number equations, place value, fence-post & page counting.
  2. **⛰️ Shape Mountain** (*Geometry & Spatial*): 3D stacked cube counting, lines of symmetry, 3D shape properties, paper-folding cuts, triangle counting.
  3. **🌈 Pattern Valley** (*Patterns & Sequences*): Repeating shape cycles, growing number sequences, bead patterns.
  4. **🏰 Mystery Castle** (*Logic & Deduction*): Two-pan balance scales, ordering/ranking clues, Venn overlap puzzles.
  5. **⚓ Time Harbor** (*Time, Money & Measure*): Analog clocks & elapsed time, coin counting, calendar math.
  6. **🏡 Story Village** (*Word Problems & Fractions*): Visual fractions (including unshaded-part traps), *"NOT"* / age-gap / backwards-sharing stories.
- **Draco Dragon Mascot, Daily Adventure & Fruit Tree:**
  - **Draco** grows through 5 stages (`Egg` → `Golden Math Dragon`), gives hints, and celebrates progress.
  - **Fruit Tree & My Fruit Book:** Unlock 1 fruit every 10 solved questions (25 fruits total) + **🎁 Mystery Box** tree decorations & **🐿️ Squirrel Friend** weekly streak rescue.
  - **Skill Kingdoms:** Each world upgrades visually (`Small Hut` → `Golden Castle`).
- **Learning-First Practice Mode:**
  - **5 choices (`A–E`)** matching official Math Kangaroo format.
  - Always-available **Hint 1 (Concept)** and **Hint 2 (Visual Guide)** with Canvas diagram highlights.
  - **Step-by-step explanation** after every answer, advancing only when the student presses **Next**.
  - **Non-repeating tracker:** Prioritizes unseen problems first across all 105 problems per section.
- **4 Disjoint Mock Exams + Quick 15m Sprint:**
  - **Exams 1–4:** 24 questions (`8 × 3-pt`, `8 × 4-pt`, `8 × 5-pt` = **96 pts max**, no negative marking) from non-overlapping pools.
  - **Configurable Exam Timer:** `30`, `45`, `60` (default), `75`, or `90` minutes (`15m` steps).
  - **Quick 15m Sprint:** 10 mixed-tier questions (`4 × 3-pt`, `3 × 4-pt`, `3 × 5-pt`).
  - **Post-Exam Review:** Step through missed questions with Hints & Step-by-Step Explanations.
- **TV Accessibility:** `A-` / `A+` 5-level text scaling and optional offline Voice Read-Aloud (`🔊`).

## Build & Install via ADB

Requires JDK 17 and Android SDK 34:

```sh
./gradlew --no-daemon testReleaseUnitTest assembleRelease
adb connect <tv-ip>:5555
adb install -r app/build/outputs/apk/release/app-release.apk
```

On CleanYourTV Home, approve **Math Genius** when prompted or enable it under **Settings → Module cards**.

## Permissions

None requested. Runs 100% offline with zero network access, zero analytics, and zero tracking.

## Maintainer

[@anujmishra11](https://github.com/anujmishra11)
