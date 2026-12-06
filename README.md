# Math Genius — Math Kangaroo Grade 2 for Android TV

An interactive, **100% offline** Math Kangaroo Olympiad (Grade 2) adventure & mock-exam app by **[AstyLabs](https://astylabs.com)** (`astylabs.com`). Designed for Android TV, Google TV, and Fire TV remote navigation — works standalone on any Android TV or as a [CleanYourTV](https://github.com/Gathin23/cleanyourtv) module card.

![Math Genius on TV](screenshot.jpg)

---

## Features

- **630 Verified Grade 2 Problems across 6 Illustrated Math Worlds (105 per world):**
  1. **🌲 Number Forest** (*Numbers & Operations*) — Skip counting, missing-number equations, place value, fence-post & page counting.
  2. **⛰️ Shape Mountain** (*Geometry & Spatial*) — 3D stacked cube counting, lines of symmetry, 3D shape properties, paper-folding cuts, triangle counting.
  3. **🌈 Pattern Valley** (*Patterns & Sequences*) — Repeating shape cycles, growing number sequences, bead patterns.
  4. **🏰 Mystery Castle** (*Logic & Deduction*) — Two-pan balance scales, ordering/ranking clues, Venn overlap puzzles.
  5. **⚓ Time Harbor** (*Time, Money & Measure*) — Analog clocks & elapsed time, coin counting, calendar math.
  6. **🏡 Story Village** (*Word Problems & Fractions*) — Visual fractions, *"NOT"* / age-gap / backwards-sharing story problems.
- **Draco Dragon Mascot & Daily Adventure:**
  - **Draco** grows across 5 stages (`Mystery Dragon Egg` → `Golden Math Dragon`) as problems are solved, offers hints, and celebrates progress.
  - **Today's Quest:** Quick 3–5 minute daily adventure checklist with **🎁 Mystery Box** rewards.
- **Fruit Tree, My Fruit Book & Skill Kingdoms:**
  - Unlock 1 fruit every 10 solved questions (25 fruits total at 250 Qs) + 6 tree decorations + **🐿️ Squirrel Friend** weekly streak rescue.
  - Each world upgrades visually through 5 Kingdom tiers (`Small Hut` → `Golden Castle`).
- **4 Disjoint Mock Exams + Quick 15m Sprint:**
  - **Exams 1–4:** 24 questions (`8 × 3-pt`, `8 × 4-pt`, `8 × 5-pt` = **96 pts max**, Grade 2 no negative marking), unlocked progressively across all 6 worlds. Configurable timer (`30m`–`90m`).
  - **Quick 15m Sprint:** Always unlocked; 10 rotating questions outside Mock Exams 1–4.
  - **Skip & Pre-Submit Review:** Skip any question and review/jump back to skipped items before submitting.
- **TV Accessibility & Audio:** `A-` / `A+` 5-level text scaling (including diagrams), optional offline Voice Read-Aloud (`🔊` with 4 soft voice presets), procedural sound chimes, and **Reduced Motion** support.

---

## How to Install on Android TV / Google TV

Download the latest APK from **[GitHub Releases](https://github.com/anujmishra11/mathgenius/releases)** (or build from source below), then install using any of the 3 methods below:

### Method 1: Downloader App (Easiest — TV Only, No Computer Needed)
1. On your TV, open **Google Play Store** and install **Downloader** (by AFTVnews).
2. Enable unknown app installs for Downloader:
   - Go to **Settings → Apps → Security & restrictions** (or **Special app access → Install unknown apps**) → turn **ON** for **Downloader**.
3. Open **Downloader**, enter the APK link from **[Releases](https://github.com/anujmishra11/mathgenius/releases)**, and select **Go**.
4. When the download finishes, click **Install** → **Open**.

### Method 2: Phone or USB Drive (No Computer Needed)
1. Download the `.apk` from **[Releases](https://github.com/anujmishra11/mathgenius/releases)** onto your phone or copy it to a USB flash drive.
2. **Via Phone:** Install **Send Files to TV** on both your phone and TV, send the APK to the TV, and open it from your TV's file manager to install.
3. **Via USB:** Plug the USB drive into your TV, open a file manager app on the TV, select the `.apk`, and click **Install**.

### Method 3: ADB over Wi-Fi (For Developers)
1. On your TV, go to **Settings → System (or Device Preferences) → About**, click **Android TV OS build** **7 times** to enable Developer Options.
2. Under **Developer options**, turn **ON** **USB / Network / ADB debugging**, and note your TV's IP under **Settings → Network & Internet**.
3. From your computer:
   ```sh
   adb connect <tv-ip>:5555
   adb install -r mathgenius.apk
   ```
4. *(Recommended)* Turn **ADB debugging** back **OFF** when done.

### Opening the App
- Launch **Math Genius** directly from your TV's **Apps** row.
- If using the **CleanYourTV** launcher, approve **Math Genius** when prompted or enable it under **Settings → Module cards**.

---

## Build from Source

Requires **JDK 17** and **Android SDK 34**:

```sh
./gradlew --no-daemon testReleaseUnitTest lintRelease assembleRelease
```

The minified release APK (~62 KB) is written to `app/build/outputs/apk/release/app-release.apk`.

---

## Privacy & Permissions

- **Zero permissions requested.**
- **100% offline:** No `INTERNET` permission, no ads, no analytics, no telemetry, and no leaderboards.

---

## Maintainer

Built by **[AstyLabs](https://astylabs.com)** · [@anujmishra11](https://github.com/anujmishra11)
