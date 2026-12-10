# NightLock

NightLock is a lightweight Android sleep timer that automatically locks your phone after a customizable countdown, even while you are using another app.

## Features

- Quick timer presets: 15, 30, 45, and 60 minutes.
- Custom countdowns from 1 to 720 minutes.
- Persistent notification with a live countdown.
- A 30-second warning before the screen locks.
- Choose any extension from 1 to 720 minutes, or lock immediately.
- Light and dark appearance follows your Android system setting.
- Custom moon-and-lock launcher icon.
- No account, ads, analytics, internet access, or root access.

## Install

Download the APK from the [Latest release](https://github.com/Ahmad-A-Shams/NightLock/releases).

## First-time setup

1. Install and open NightLock.
2. Tap **Enable screen-lock service** in the app.
3. In Android Accessibility settings, open **NightLock** under installed/downloaded apps and turn the service on. The exact menu names vary by device.
4. Return to NightLock and grant notification permission if Android asks.
5. On Android 14 or newer, allow full-screen notifications for NightLock if you want the warning to appear over other apps and on the lock screen.
6. Choose a timer duration and tap **Start sleep timer**.

**Why Accessibility access is needed:** When the timer finishes, NightLock uses Android's built-in screen-lock accessibility action. It does not request permission to inspect window content, and it does not read or collect what is displayed on your screen. Android requires you to enable this service manually.

## How the timer works

The timer continues while you use other apps. When it expires, NightLock presents a 30-second warning with **Add time** and **Lock now** actions. You can add a custom amount of time (1–720 minutes). If you take no action, NightLock asks Android to lock the screen.

NightLock uses Android's accessibility screen-lock action rather than the Device Administrator `lockNow()` method. This is intended to avoid the biometric re-authentication restriction that can follow a Device Administrator lock. Fingerprint and other unlock behavior can still vary by Android version and device manufacturer, so test it on your phone after enabling the service.

## Notifications and Android limitations

Android controls whether full-screen notifications can appear. On Android 14+, you may need to grant NightLock the special full-screen notification permission. Do Not Disturb, notification settings, and manufacturer-specific background restrictions can also affect how the warning is presented. If Android does not allow the full-screen warning, the warning notification remains available.

## Permissions

- **Accessibility service:** performs Android's built-in screen-lock action when the timer ends. It is configured without window-content retrieval.
- **Notifications:** displays the countdown and warning.
- **Foreground service:** keeps the user-started timer running while other apps are in use.
- **Full-screen intent:** requests full-screen presentation of the warning where supported.

NightLock does not request internet access, overlay access, or root access.

## Build

GitHub Actions builds a debug APK on pushes to `main` and on manual workflow runs. Successful tagged builds publish an APK on the [Releases page](https://github.com/Ahmad-A-Shams/NightLock/releases).

For a local build, install JDK 17, Gradle 8.9, and Android SDK Platform 35, then run:

```bash
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Current version

**1.1.4** — replaces Device Administrator screen locking with Android's Accessibility screen-lock action, with a 30-second warning and customizable timer extensions.

## License

MIT
