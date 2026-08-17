# Digital Saathi

**Basic Computer Skills for Rural School Students** — a CEP (Community
Engagement Project) educational Android app.

Native Android app built with **Kotlin + Jetpack Compose**. Fully offline —
no internet permission, no backend, no server. All lesson progress, XP,
levels, and badges are saved on-device using Jetpack DataStore.

## What's built so far (Phase 3, part 1)

- Full project setup (Gradle, manifest, theme, launcher icon)
- Navigation shell (Splash → Dashboard → Module screens)
- **Dashboard**: XP counter, current level + progress bar, 10-module grid
- **Module 1 — Computer Basics**: short lesson + an interactive
  "identify the computer part" activity (tap the correct name for each
  part: Monitor, Keyboard, Mouse, Speakers, Printer, Webcam, USB Drive),
  instant "Great job! / Try again!" feedback, and a Mark Complete button
  that awards XP and saves progress
- Gamification data model: 7 levels (Computer Explorer → Computer Expert),
  XP thresholds, badge storage — ready for the remaining modules to plug into

**Not yet built** (next Phase 3 sessions): Modules 2–10 (Mouse Skills,
Keyboard Skills, Desktop Skills, Files & Folders, Word Processing, Internet
Basics, Internet Safety, Shortcuts, Final Quiz), plus the Progress,
Achievements, and Help screens. Each follows the exact same
lesson → activity → feedback → complete skeleton as Module 1, so they're
fast to add once you're ready — just say the word.

## How to open and run this project

1. **Install Android Studio** (Hedgehog / 2023.1.1 or newer recommended) —
   free at [developer.android.com/studio](https://developer.android.com/studio)
2. **Open the project**: Android Studio → `File > Open` → select the
   `DigitalSaathi` folder (the one containing `settings.gradle.kts`)
3. **Let Gradle sync** — Android Studio will download the Gradle wrapper
   and dependencies automatically on first open (needs internet the first
   time only, for setup — the app itself runs fully offline afterward)
4. **Run it**:
   - On an emulator: `Tools > Device Manager` → create a device (e.g.
     Pixel 5, API 30) → click the green ▶ Run button
   - On a real Android phone: enable Developer Options + USB Debugging on
     the phone, connect via USB, select it as the run target, click ▶

## How to test Module 1 (Computer Basics)

1. Launch the app → tap **Start Learning** on the splash screen
2. On the Dashboard, tap the **💻 Computer Basics** card
3. Read the short lesson, then answer all 7 "which part is this?"
   questions — tapping the correct name advances to the next part;
   an incorrect tap shows "Try again!" and lets you retry
4. After all 7 are answered correctly, tap **Mark Module Complete**
5. Back on the Dashboard, confirm: XP increased by 20, the Computer
   Basics card shows "✓ Complete", and the level progress bar moved

## Project structure

```
DigitalSaathi/
├── app/src/main/java/com/digitalsaathi/app/
│   ├── MainActivity.kt
│   ├── navigation/NavGraph.kt
│   ├── data/
│   │   ├── AppState.kt          # modules, levels, progress model
│   │   └── ProgressRepository.kt # DataStore persistence
│   └── ui/
│       ├── screens/              # SplashScreen, DashboardScreen, ComputerBasicsScreen
│       ├── components/           # ModuleCard, AppProgressBar, BadgeChip, FeedbackDialog
│       └── theme/                # Color.kt, Type.kt, Theme.kt
└── app/src/main/res/             # strings, launcher icon, base theme
```

## Why this tech stack (for your presentation)

- **Kotlin + Jetpack Compose**: modern, native, professional-looking —
  installs as a real `.apk`, not a wrapped webpage
- **No internet/backend required**: fits rural deployment where
  connectivity can't be assumed
- **Jetpack DataStore**: lightweight local storage, no database server,
  survives app restarts
- **minSdk 24 (Android 7.0)**: keeps the app usable on older, lower-cost
  Android devices common in rural school settings
