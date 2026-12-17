# Lunar Calendar (Lịch Âm)

A native Android lunisolar calendar app built with Kotlin and Jetpack Compose, offering full **English** and **Vietnamese (Tiếng Việt)** localization, astronomical moon phase tracking, two-way date conversion, customizable in-app wallpapers, and fold-aware adaptive layouts.

## Features

- **Lunisolar Calendar & Daily Almanac**
  - Monthly calendar grid displaying both Gregorian and Lunar dates, leap-month indicators, and holiday highlights.
  - Daily details including Heavenly Stems & Earthly Branches (*Can Chi*), 24 Solar Terms (*24 Tiết Khí*), auspicious hours (*Giờ Hoàng Đạo*), and traditional festivals.
- **Bilingual Support (Vietnamese Default / English)**
  - Launches in **Vietnamese (Tiếng Việt)** by default, with a one-tap in-app language switcher updating calendar terms, almanac labels, holidays, moon phases, wallpaper themes, and the home screen widget simultaneously.
- **Moon Phase Tracker**
  - Custom Canvas lunar disc visualization showing real-time illumination, lunar age, zodiac/phase name, and upcoming major moon phases.
- **Two-Way Date Converter & Festivals**
  - Convert dates seamlessly between Solar (Gregorian) and Lunar calendars, plus browse upcoming Lunar holidays and solar terms.
- **In-App Wallpapers & Holiday Auto-Switch**
  - Apply curated themes (*Celestial Observatory*, *Lunar New Year / Tết*, *Mid-Autumn Moon*, *Spring Dawn*, *Summer Twilight*, *Winter Aurora*) or pick a custom photo using the zero-permission Android Photo Picker (`PickVisualMedia`).
  - Adjust readability with **Subtle**, **Balanced**, and **Vivid** backdrop intensity presets, toggle a live Moon overlay badge, or clear the wallpaper at any time.
  - Optional automatic holiday wallpaper switching powered by `WorkManager`.
- **Home Screen Widget (Jetpack Glance)**
  - Responsive Android home screen widget (compact 2×2, medium 4×2, and expanded 4×3+ sizes) displaying uppercase weekday, Gregorian date, Lunar date with *Can Chi*, live moon phase, and highlighted current or upcoming festivals.
  - Automatically syncs with the app's **language** (Vietnamese by default) and **active wallpaper** (curated themes, custom photo, and backdrop intensity), plus supports tap-to-open, manual refresh, and one-tap **Add Widget to Home Screen** pinning.
- **Fold & Flip Adaptive Design**
  - Fold-aware layouts powered by Jetpack WindowManager (`androidx.window`) supporting standard phones, narrow Flip cover screens, Tabletop/Flex postures, Book postures, unfolded Fold displays, tablets, and multi-window mode.
  - Supports Light, Dark, and System Material 3 themes.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3 (`enableEdgeToEdge`, custom Canvas artwork), Jetpack Glance AppWidgets
- **Architecture:** MVVM with `ViewModel` and `StateFlow`
- **Persistence & Background Work:** Jetpack DataStore Preferences, WorkManager
- **Adaptive Layouts:** `androidx.window:window` (`WindowInfoTracker` / `FoldingFeature`)
- **Testing:** JUnit, Kotlin Coroutines Test, Robolectric, Compose UI Test
- **Android SDK:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`

## Building & Testing

Run unit and Robolectric UI tests:

```bash
./gradlew :app:testDebugUnitTest
```

Build a debug APK:

```bash
./gradlew :app:assembleDebug
```
