<div align="center">

<h1>Pinned</h1>

<p><strong>Minimal Android app that pins reminders to your notification shade and keeps them there until you mark them done.</strong></p>

<p>
  <a href="https://github.com/rohitsinghcoder/Pinned/releases/latest">
    <img src="https://img.shields.io/github/v/release/rohitsinghcoder/Pinned?label=Download%20APK&color=FF895F&style=flat-square" alt="Download Latest APK">
  </a>
  <a href="https://github.com/rohitsinghcoder/Pinned/actions/workflows/ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/rohitsinghcoder/Pinned/ci.yml?branch=main&label=Android%20CI&style=flat-square" alt="Android CI">
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin%20%2B%20Compose-Material%203-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose Material 3">
  <img src="https://img.shields.io/badge/Offline-Zero%20Internet%20Permission-196749?style=flat-square" alt="100% Offline, Zero Internet Permission">
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/rohitsinghcoder/Pinned?style=flat-square" alt="MIT License">
  </a>
</p>

<p>
  <a href="#features">Features</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#how-it-works">How It Works</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#permissions">Permissions</a> ·
  <a href="#build-from-source">Build from Source</a> ·
  <a href="https://rohit-singh-dev.vercel.app/#project/Pinned">Portfolio ↗</a>
</p>

<br>

<a href="docs/screens/cover.webp">
  <img src="docs/screens/cover.webp" width="780" alt="Pinned on Android showing the active reminders board in light theme alongside the dark new pin composer">
</a>

</div>

---

## Why Pinned

Standard Android notifications vanish the moment you swipe them or tap *Clear All*, and OEM skins such as ColorOS and OxygenOS silently expire ongoing notifications after 72 hours. **Pinned** anchors your reminders in the notification shade until you deliberately confirm them done inside the app, and pairs them with silent, vibration-only full-screen alerts when timing matters.

It is **100% offline**, requests **zero internet permission**, has no accounts or ads, and uses **zero third-party libraries** — built purely with Kotlin, Jetpack Compose, and Material 3 (~1.3 MB release APK).

---

## Features

- **Self-healing persistent notifications** — Swipe a pin away or tap *Clear All* and it quietly re-posts itself (healing any dropped siblings too) until you mark it done in the app. Notification banners omit inline action buttons to prevent accidental 1-tap dismissal.
- **Survives reboots, updates & OEM timeouts** — Restores active pins and reschedules pending alarms after a reboot or app update, backed by a persisted 6-hour `JobScheduler` watchdog that silently refreshes pins older than 24 hours so OEM auto-expiry timers (like ColorOS/OxygenOS 72-hour `PT72H` expiry) never clear them.
- **Timed full-screen reminders** — Set a quick preset (`5m`, `10m`, `15m`, `30m`, `1h`), pick a clock time on the radial dial (with keyboard input), or enter a custom `hh:mm:ss` timer down to the second. Scheduled with `AlarmManager.setAlarmClock` to fire on time through Doze.
- **Vibration-only takeover with accidental-tap protection** — Fires over the lock screen or directly over your active app while unlocked with full-intensity vibration and zero sound (auto-stops after 60s). Includes tap-to-silence, snooze (`+5m`, `+10m`, `+15m`, or `Custom`), *Keep pinned*, and a **0.8-second hold-to-mark-done** button.
- **1-tap capture from anywhere** — Add the **Pinned** Quick Settings tile to see your active pin count and open the keyboard-attached composer from any screen, or **Share-to-Pin** (`ACTION_SEND`) selected text and links from any app.
- **Search, filter & 60-day history** — Search titles and notes, switch between **All pins** and **Timed** (with live countdown badges), tap a pin's bell icon to edit its timer, hold and drag to reorder in **All pins**, and search or restore completed pins from the last **60 days** (*Today*, *Yesterday*, *This week*, *Earlier*).
- **Four handcrafted themes** — Tap the half-filled circle in the top-right to switch between **System**, **Light** (warm paper), **Dark** (warm charcoal), and **AMOLED black**.

---

## Screenshots

<sub>Sample reminders are shown below; screenshots are cropped to keep personal reminders private. Click any image to view full resolution.</sub>

<div align="center">

<table>
  <tr>
    <td width="50%" align="center" valign="top">
      <a href="docs/screens/pinned-light.webp">
        <img src="docs/screens/pinned-light.webp" width="290" alt="Pinned light theme showing the daily summary card, active sample reminders, and a timed reminder badge">
      </a><br>
      <sub><b>Light theme</b> — Daily summary, active pins &amp; timed badge</sub>
    </td>
    <td width="50%" align="center" valign="top">
      <a href="docs/screens/pinned-dark.webp">
        <img src="docs/screens/pinned-dark.webp" width="290" alt="Pinned dark theme showing warm charcoal cards and a live countdown reminder badge">
      </a><br>
      <sub><b>Dark theme</b> — Warm charcoal board &amp; live countdown</sub>
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center" valign="top">
      <a href="docs/screens/pinned-add.webp">
        <img src="docs/screens/pinned-add.webp" width="420" alt="New pin composer sheet with quick timer presets from 5m to 1h, time picker, and custom timer">
      </a><br>
      <sub><b>New pin composer</b> — Keyboard-attached sheet with quick presets (<code>5m</code>–<code>1h</code>), clock picker &amp; custom <code>hh:mm:ss</code> timer</sub>
    </td>
  </tr>
  <tr>
    <td colspan="2" align="center" valign="top">
      <a href="docs/screens/pinned-alert.webp">
        <img src="docs/screens/pinned-alert.webp" width="600" alt="Android notification shade showing persistent grouped sample reminders pinned by Pinned">
      </a><br>
      <sub><b>Notification shade</b> — Clean, button-free persistent pins that return if swiped away</sub>
    </td>
  </tr>
</table>

</div>

---

## How It Works

Pinned keeps state in private local `SharedPreferences` JSON and reconciles active notifications and exact alarms across swipes, OEM timeouts, app updates, and device reboots:

```mermaid
flowchart TD
    Capture["Capture: Composer / Quick Settings Tile / Share-to-Pin"] --> Store["Store (Private JSON in SharedPreferences)"]

    Store --> Notifier["Notifier.sync() + Ongoing Notification"]
    Notifier --> Shade["Android Notification Shade"]
    Shade -- "Swiped away / Clear All" --> Repost["RepostReceiver"]
    Repost --> Notifier

    Boot["BootReceiver (Reboot / App Update)"] --> Notifier
    Boot --> Resched["Reminders.rescheduleAll()"]
    Watchdog["SyncJobService (6h Watchdog, refreshes 24h+ pins)"] --> Notifier

    Store -- "Timed pin" --> Alarm["Reminders.schedule() (AlarmManager.setAlarmClock)"]
    Resched --> Alarm
    Alarm --> Fire["ReminderReceiver"]
    Fire -- "Unlocked + Overlay granted" --> Overlay["ReminderOverlayService (TYPE_APPLICATION_OVERLAY)"]
    Fire -- "Locked or fallback" --> Activity["ReminderActivity (Full-Screen Intent)"]
```

<details>
<summary><strong>Codebase layout</strong> (10 Kotlin files in <code>app/src/main/java/com/pinned/app/</code>)</summary>

<br>

| File | Responsibility |
|---|---|
| `MainActivity.kt` | Active pin list (long-press drag reorder, swipe/tap confirm-before-done with Undo, live countdowns), keyboard-attached composer, clock dial & custom timer numpad, 60-day History screen, Share-to-Pin (`ACTION_SEND`), and permission prompts |
| `Board.kt` | Top bar, inline search field, daily summary card, and **All pins** / **Timed** / **History** tabs |
| `Theme.kt` | Shared Material 3 color schemes (Light, Dark charcoal, AMOLED black, System), tabular typography, and edge-to-edge system bars |
| `Notifier.kt` | Ongoing notification posting (`BigTextStyle`, no inline actions) and `sync()` reconciliation that heals missing pins and silently refreshes notifications ≥ 24h old |
| `Receivers.kt` | `RepostReceiver` (re-post on swipe + sibling healing), `BootReceiver` (restore on reboot/update), and `SyncJobService` / `PinWatchdog` (persisted 6h `JobScheduler` watchdog) |
| `Reminders.kt` | Exact alarm scheduling (`setAlarmClock`), reboot rescheduling (with 12h missed-alarm window), vibration-only lock-screen channel (`pinned_reminder_v2`), and unlocked overlay routing |
| `ReminderActivity.kt` | Lock-screen / fallback full-screen reminder UI, `ReminderVibrator` (alarm-cadence waveform, 60s auto-stop), snooze pickers, and 0.8s `HoldToDoneButton` |
| `ReminderOverlayService.kt` | `TYPE_APPLICATION_OVERLAY` service rendering the shared `FullScreenReminder` Compose UI reliably over any app while unlocked |
| `QuickPinTileService.kt` | Quick Settings `TileService` showing active pin count and launching directly into the composer |
| `Store.kt` | Active pins, 60-day completed history, monotonic IDs, and theme preference persisted as JSON in `MODE_PRIVATE` `SharedPreferences` |

</details>

---

## Installation

**Requires Android 8.0 (API 26) or higher.**

1. Open the **[Latest Release](https://github.com/rohitsinghcoder/Pinned/releases/latest)** page on your Android phone.
2. Under **Assets**, tap **`Pinned-v1.0.apk`** (or the latest version) to download it.
3. Open the downloaded `.apk` from your browser or Files app.
4. If prompted, tap **Settings** and enable **Allow from this source** for your browser or Files app, then go back and tap **Install**.
5. If **Google Play Protect** warns that the developer is unrecognized, tap **More details → Install anyway**. *(This prompt appears for any independent APK installed outside the Play Store. Pinned is open source and declares zero internet permission.)*
6. Open **Pinned** and grant **Notifications** permission when prompted. For timed full-screen reminders and maximum persistence across reboots, follow the in-app banners for **Unrestricted battery**, **Display over other apps**, **Full-screen notifications**, and **Exact alarms**.

### Updating

Download the newer `.apk` from **[Releases](https://github.com/rohitsinghcoder/Pinned/releases/latest)** and install it directly over your existing version — all active pins and your 60-day history are preserved.

---

## Permissions

Pinned declares **no internet permission** (`android.permission.INTERNET` is absent from [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml)) — your reminders never leave your device.

| Permission | Scope | Why it's used |
|---|---|---|
| `POST_NOTIFICATIONS` | Required (Android 13+) | Post your pinned reminders into the notification shade |
| `RECEIVE_BOOT_COMPLETED` | Automatic | Restore active pins and reschedule timers after a reboot or app update |
| `SCHEDULE_EXACT_ALARM` | Optional (timed pins) | Fire timed reminders at the exact minute/second through Doze via `setAlarmClock` |
| `USE_FULL_SCREEN_INTENT` | Optional (timed pins) | Wake the device and show full-screen timed reminders on the lock screen |
| `SYSTEM_ALERT_WINDOW` | Optional (timed pins) | Display full-screen timed reminders over your active app while unlocked |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Optional (recommended) | Prevent aggressive OEM battery killers from blocking reposts or the 6-hour watchdog |
| `VIBRATE` | Automatic | Run the silent alarm-cadence vibration waveform when a timed reminder fires |
| `WAKE_LOCK` | Automatic | Briefly hold a partial wake lock (up to 5s) while launching a due reminder |

---

## Build from Source

### Prerequisites

- **JDK 17**
- **Android SDK** (`compileSdk 36`, `build-tools 36.0.0`)

### Debug APK

```bash
git clone https://github.com/rohitsinghcoder/Pinned.git
cd Pinned
./gradlew assembleDebug
```

> On Windows PowerShell / CMD, run `.\gradlew.bat assembleDebug`.
> To build, install over ADB, and launch in one step (including automatic Termux `aapt2` detection), run `./run.sh`.

### Signed Release APK

Create a gitignored `keystore.properties` file in the project root (or pass the equivalent environment variables `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`):

```properties
storeFile=/path/to/your-release.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

Then build the minified release APK:

```bash
./gradlew assembleRelease
```

The output APK is written to `app/build/outputs/apk/release/app-release.apk`.

<details>
<summary><strong>Build &amp; stack details</strong></summary>

- **Language & UI:** Kotlin `2.2.10`, Jetpack Compose BOM `2025.08.00`, Material 3
- **Android Gradle Plugin:** `8.12.0` (`minSdk 26`, `targetSdk 36`, `compileSdk 36`)
- **Dependencies:** Only AndroidX (`core-ktx`, `activity-compose`, `compose.material3`, `compose.material:material-icons-core`, `compose.ui`) — zero third-party packages
- **Release optimization:** R8 code minification (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`)
- **CI:** Verified on every push and pull request via [`.github/workflows/ci.yml`](.github/workflows/ci.yml) (`assembleDebug` + `assembleRelease`)

</details>

---

## License

[MIT](LICENSE) © 2026 Rohit Singh
