# Home Workout Trainer — Android App

A complete, offline-first Android workout app built in Java with MVVM
architecture, Room database, Material Design 3, and a dark/light gym-themed UI.

## Setup

Open the `HomeWorkoutTrainer` folder in Android Studio, or build via the
included GitHub Actions workflow (`.github/workflows/build.yml`), which
restores a permanent debug signing key from `app/debug.keystore.base64`
before building — so every build shares the same signature and future
updates install cleanly over old ones, no uninstalling required.

## Features

- **Splash Screen**, **Home** (6 nav cards), **15 exercises** across 3
  tracking types (reps, duration-hold, and now automatic step-based distance).
- **Walking** is tracked entirely via the device's hardware step-counter
  sensor while the workout is running — no manual distance entry. Steps,
  distance (km/m), pace, and calories are all derived automatically.
- **Plank** uses a start/stop hold timer across multiple attempts, rated by
  best hold time.
- **Personal Best** shown per exercise on its detail screen.
- **Progress** — totals, weekly stats, current vs. previous calendar month,
  and a workout streak with **badge tiers**: 50+ days = Silver, 100+ days =
  Gold, 200+ days = Elite. The streak tolerates exactly one missed day as a
  rest day; two consecutive missed days resets it.
- **Workout History** with per-entry delete.
- **Weekly Plan** — free-text plan per day (Mon–Sun).
- **Settings** — working Dark Mode (real light/dark themes), Sound
  (confirmation tones via ToneGenerator), Notifications (real
  "workout complete" notification), About, Privacy Policy, version.

## Permissions

- `INTERNET` — loads the embedded tutorial video WebView.
- `POST_NOTIFICATIONS` (Android 13+) — requested when the user turns on
  Notifications in Settings.
- `ACTIVITY_RECOGNITION` (Android 10+) — requested when starting a Walking
  workout, needed to read the step-counter sensor.

## Architecture (MVVM)

```
UI (Activities/XML)  →  ViewModel (LiveData)  →  Repository  →  Room DAO  →  SQLite
```

Step counting itself happens in `WorkoutTrackerActivity` (sensor access
needs an Activity-scoped `SensorManager`), but the running total is stored
in `WorkoutViewModel` so it survives rotation. `StepConverter` turns raw
step counts into distance using an average adult stride length (0.762m) —
not personalized to the user's height, but a reasonable general estimate.

## Known simplifications

- Exercise/launcher art is still simple vector placeholders.
- Stride length is a fixed average, not calibrated per user.
- Weekly Plan is a personal reminder list; it doesn't yet auto-launch the
  matching exercise when you tap a day — a good next feature to add.
