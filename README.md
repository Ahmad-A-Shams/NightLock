# NightLock

A lightweight Android sleep timer that locks the phone's screen after a user-selected period, even while another app is in the foreground.

## Features
- Start a sleep timer with presets or a custom duration.
- Keep the timer running while using other apps.
- Receive a high-priority 10-second warning when time expires.
- Choose **Add time** from the warning to enter a custom extension (1–720 minutes).
- Choose **Lock now** to lock immediately.
- No account, analytics, ads, or network permission.

## How it works
NightLock runs a user-started foreground service and uses Android's Device Administrator API (DevicePolicyManager.lockNow()) to lock the device. Android requires the user to explicitly activate the app as a device administrator before screen locking can work.

The final warning is delivered as a high-importance notification with actions. Android may suppress heads-up presentation due to notification settings, Do Not Disturb, or OEM-specific behavior; enable NightLock notifications for the most visible warning.

## Install and use
1. Install the APK.
2. Open NightLock and tap **Enable screen-lock permission**.
3. Approve the Android Device Administrator request.
4. Grant notification permission when prompted.
5. Set a duration and tap **Start sleep timer**.
6. You can now switch to YouTube, Instagram, a browser, or another app. NightLock will warn you when time expires and lock the phone if you do not extend the timer.

To uninstall, first deactivate NightLock under Android Settings → Security/Privacy → Device admin apps (the exact menu varies by device).

## Build
The repository includes a GitHub Actions workflow at .github/workflows/android.yml. Push to main or manually run the workflow to build a debug APK. The APK is published as the NightLock-debug-apk workflow artifact.

For a local build, install JDK 17, Gradle 8.9, and Android SDK Platform 35, then run:

```bash
gradle assembleDebug
```
Output: app/build/outputs/apk/debug/app-debug.apk.

## Permissions
- POST_NOTIFICATIONS: show timer status and the final warning.
- FOREGROUND_SERVICE and FOREGROUND_SERVICE_SPECIAL_USE: keep the user-started timer alive while other apps are in use.
- Device Administrator (force-lock policy): lock the screen on expiry.

NightLock does not request internet access, accessibility access, overlay access, or root access.

## Current limitations
- The warning is a notification, not a guaranteed full-screen overlay. Android controls heads-up visibility.
- The timer is not yet restored after a device reboot.
- This initial build is a debug APK, not a Play Store release build.

## License
MIT
