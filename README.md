# Pinned

Minimal Android app that pins reminders directly into your notification shade and keeps them there until you mark them done.

100% offline, zero internet permission, no account, no ads, and zero third-party libraries — built purely with Kotlin and Jetpack Compose (Material 3).

[![Download Latest APK](https://img.shields.io/github/v/release/rohitsinghcoder/Pinned?label=Download%20APK&style=for-the-badge)](https://github.com/rohitsinghcoder/Pinned/releases/latest)

<p align="center">
  <img src="docs/screens/cover.webp" width="720" alt="Pinned on Android showing the active reminders list and new timed reminder sheet">
</p>

These sample reminders show the list, the timer picker and the notification shade. The images are cropped to keep personal reminders private.

<table>
  <tr>
    <td align="center" valign="bottom" width="240">
      <a href="docs/screens/pinned-light.webp"><img src="docs/screens/pinned-light.webp" width="210" alt="Pinned light theme showing active sample reminders and a timed reminder badge"></a><br>
      <sub><b>Light theme</b><br>Active pins &amp; timed badge</sub>
    </td>
    <td align="center" valign="bottom" width="240">
      <a href="docs/screens/pinned-dark.webp"><img src="docs/screens/pinned-dark.webp" width="210" alt="Pinned dark theme showing active sample reminders with a countdown badge"></a><br>
      <sub><b>Dark theme</b><br>Warm charcoal list &amp; countdown</sub>
    </td>
    <td align="center" valign="bottom" width="240">
      <a href="docs/screens/pinned-add.webp"><img src="docs/screens/pinned-add.webp" width="210" alt="New pin bottom sheet with quick timer presets, date and time picker, and custom timer"></a><br>
      <sub><b>New reminder</b><br>Quick presets &amp; custom timer</sub>
    </td>
  </tr>
  <tr>
    <td colspan="3" align="center">
      <a href="docs/screens/pinned-alert.webp"><img src="docs/screens/pinned-alert.webp" width="640" alt="Android notification shade showing three persistent sample reminders pinned by Pinned"></a><br>
      <sub><b>Notification shade</b> · Sample reminders stay pinned until marked done</sub>
    </td>
  </tr>
</table>

[View Pinned in the portfolio ↗](https://rohit-singh-dev.vercel.app/#project/Pinned)

## Features

- **Persistent pinned notifications** — Swipe a pin away (or hit *Clear All*) and it quietly re-posts itself until you mark it done in the app.
- **Survives reboots & OS timeouts** — Automatically restores pins after a reboot or app update, with a 6-hour background watchdog that refreshes pins every 24 hours so aggressive OS notification timeouts (like ColorOS/OxygenOS 72h auto-expiry) never drop them.
- **Timed full-screen reminders** — Set a quick preset, pick a time on the clock dial, or enter a custom timer. When it fires, Pinned shows a full-screen vibration-only alert (over the lock screen or over your active app) with tap-to-silence, snooze (`+5m`, `+10m`, `+15m`, or custom), *Keep pinned*, and a 0.8s *Hold to mark done* button to prevent accidental dismissal.
- **1-tap Quick Settings tile** — Add the **Pinned** tile to your Quick Settings shade to pin a thought from anywhere and see your active pin count.
- **Share-to-Pin** — Select text or a link in any app and share it directly to **Pinned**.
- **Find a pin** — Search titles and notes, or tap **Timed** to see upcoming reminders. Tap the bell on a pin to set or change a reminder.
- **Organize pins** — Hold and drag a card in **All pins** to move it. Tap the circle or swipe to complete it. **History** lets you search and restore pins from the past 60 days.
- **Appearance** — Tap the half-filled circle at the top right to choose System, Light, Dark (warm charcoal), or AMOLED black.

## Download & Install (Android 8.0+)

1. Open the **[Latest Release](https://github.com/rohitsinghcoder/Pinned/releases/latest)** page on your Android phone.
2. Under **Assets**, tap **`Pinned-v1.0.apk`** (or the latest version) to download it.
3. Open the downloaded `.apk` file from your browser or Files app.
4. If Android asks, tap **Settings** and turn on **Allow from this source** (install unknown apps) for your browser or Files app, then go back and tap **Install**.
5. If **Google Play Protect** shows a warning saying the developer is unrecognized, tap **More details → Install anyway**. *(This warning appears for any independent app installed outside the Play Store. Pinned is open source and requests zero internet permission.)*
6. Open **Pinned** and grant **Notifications** permission when prompted. If you want timed full-screen reminders and maximum reliability across reboots, follow the in-app prompts for **Exact alarms**, **Display over other apps**, and **Unrestricted battery**.

### Updating later

Whenever a new version is released, simply download the newer `.apk` from **[Releases](https://github.com/rohitsinghcoder/Pinned/releases/latest)** and install it directly over your existing app—your active pins and history are preserved.

## Permissions Explained

Pinned requests **no internet permission** (`android.permission.INTERNET` is not in the manifest)—your data never leaves your phone.

| Permission | Why it's used |
|---|---|
| `POST_NOTIFICATIONS` | Display your pinned reminders in the notification shade |
| `RECEIVE_BOOT_COMPLETED` | Restore active pins and reschedule timers after a phone reboot |
| `SCHEDULE_EXACT_ALARM` | Fire timed reminders at the exact minute/second you choose |
| `USE_FULL_SCREEN_INTENT` | Show full-screen timed reminders on the lock screen |
| `SYSTEM_ALERT_WINDOW` | Show full-screen timed reminders over your current app while unlocked (optional) |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Prevent OEM battery killers from dropping your pinned notifications (optional) |
| `VIBRATE` & `WAKE_LOCK` | Vibrate and wake the screen briefly when a timed reminder fires |

## Build from Source

### Requirements
- JDK 17
- Android SDK (compileSdk 36, build-tools 36.0.0)

### Build a debug APK
```bash
git clone https://github.com/rohitsinghcoder/Pinned.git
cd Pinned
./gradlew assembleDebug
```
*(On Windows PowerShell/CMD, run `.\gradlew.bat assembleDebug`.)*

### Build a signed release APK
Create a `keystore.properties` file in the project root (already gitignored) or set the equivalent environment variables (`KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`):

```properties
storeFile=/path/to/your-release.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

Then run:
```bash
./gradlew assembleRelease
```

The signed APK is generated at `app/build/outputs/apk/release/app-release.apk`.

## License

[MIT](LICENSE)
