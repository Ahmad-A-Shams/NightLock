# NightLock

A lightweight Android sleep timer that locks your phone's screen after a customizable countdown, even while another app is in the foreground.

## Features

- Quick presets: 15, 30, 45, and 60 minutes.
- Custom countdown from 1 to 720 minutes.
- Persistent notification showing the live remaining time.
- Prominent 10-second warning screen when the timer expires.
- Add any extension from 1 to 720 minutes, or lock immediately.
- Light and dark appearance follows the Android system setting.
- Custom moon-and-lock launcher icon.
- No account, analytics, ads, or internet permission.

## Install and use

1. Install the APK attached to the **Latest release** on the [Releases page](https://github.com/Ahmad-A-Shams/NightLock/releases).
2. Open NightLock and tap **Enable screen-lock permission**.
3. Approve the Android Device Administrator request.
4. Grant notification permission when prompted.
5. On Android 14 or newer, allow full-screen notifications for NightLock for the best chance of showing the warning over other apps and on the lock screen.
6. Choose a duration and tap **Start sleep timer**.

The timer keeps running while you use other apps. When it expires, NightLock attempts to show a full-screen 10-second warning with **Add time** and **Lock now** actions. If you do nothing, the screen locks.

## Android behavior and limitations

Android controls whether full-screen notifications can appear. On Android 14+, the user may need to grant the special full-screen notification permission. Do Not Disturb, notification settings, and manufacturer-specific power management can also affect presentation. If Android does not allow the full-screen activity, the warning remains available through the high-priority notification.

NightLock uses a user-started foreground service and Android's Device Administrator API (DevicePolicyManager.lockNow()). You must activate its screen-lock administrator permission before using the timer. To uninstall, first deactivate NightLock under Android Settings → Security/Privacy → Device admin apps (the exact menu varies).

## Build

GitHub Actions builds a debug APK on pushes to main and manual workflow runs. The APK is attached to each successful workflow run and published with tagged releases.

For a local build, install JDK 17, Gradle 8.9, and Android SDK Platform 35, then run:

```bash
gradle assembleDebug
```

Output: app/build/outputs/apk/debug/app-debug.apk.

## Permissions

- POST_NOTIFICATIONS: show the countdown and warning.
- FOREGROUND_SERVICE and FOREGROUND_SERVICE_SPECIAL_USE: keep the user-started timer running in the background.
- USE_FULL_SCREEN_INTENT: request the full-screen warning presentation on supported Android versions.
- Device Administrator (force-lock): lock the screen when the countdown ends.

NightLock does not request internet access, accessibility access, overlay access, or root access.

## Version

**1.1.0** — refreshed launcher icon, system-aware dark mode, live countdown notification, and full-screen warning flow.

## License

MIT
