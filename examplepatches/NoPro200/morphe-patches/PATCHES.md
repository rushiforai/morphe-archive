# Patches

> Generated from `patches-list.json` — **v1.4.1** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## AirConsole — Multiplayer games (com.airconsole.controller)

**Supported versions:** `2.8.27`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Turns the black and grey surfaces of the controller into pure black, so they use less power on OLED screens. Text, the green accent and the red error banner stay as they are. |
| **Unlock premium** | Reports the controller as an AirConsole Hero device, so premium-only games start, more than two players can join and the session has no ad breaks. The flag is shared through the game console, so it also applies to everyone in the lobby and the screen, for as long as this device is connected. No Play purchase is involved, so the account itself stays free. |

---

## Carly — OBD2 car scanner (com.iViNi.bmwhatLite)

**Supported versions:** `50.08`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Turns the app's navy and grey backgrounds, gradients and input fields pure black so they use less power on OLED screens. Text and accent colours stay as they are. |
| **Disable analytics** | Stops Carly from setting up its tracking SDKs (Adjust, Firebase, Crashlytics, Segment, Mixpanel, Customer.io, Facebook, Zendesk and TikTok). Tracking calls made later by the app are already null-safe and simply do nothing. |
| **Disable notification reminder** | Stops the app from reminding you to enable notifications on the dashboard and after a successful scan. Notifications themselves can still be enabled in the system settings. |
| **GmsCore support** | Runs the app with GmsCore (microG) instead of Google Play Services, so Google sign-in works without Play Services. |
| **Unlock premium** | Unlocks the Pro feature set, the battery check and every car make. |

---

## Universal

| Patch | Details |
|---|---|
| **Clone app** | Changes the app package name to allow installing the same app multiple times. By default ".morphe" is appended to the package name. Each cloned install must use a unique package name. Cloning does not work with all apps and using this patch may cause app crashes or other unexpected behavior.<br><sub>Options: Package name, Update permissions, Update providers</sub> |
