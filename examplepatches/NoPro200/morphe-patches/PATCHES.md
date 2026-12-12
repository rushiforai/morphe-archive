# Patches

> Generated from `patches-list.json` — **v1.3.6** (`main`) · **7 patches** across **1 app** · back to [README](README.md)

---

## Carly — OBD2 car scanner (com.iViNi.bmwhatLite)

**Supported versions:** `50.08`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Turns the app's navy and grey backgrounds, gradients and input fields pure black so they use less power on OLED screens. Text and accent colours stay as they are. |
| **Disable analytics** | Stops Carly from setting up its tracking SDKs (Adjust, Firebase, Crashlytics, Segment, Mixpanel, Customer.io, Facebook, Zendesk and TikTok). Tracking calls made later by the app are already null-safe and simply do nothing. |
| **Disable notification reminder** | Stops the app from reminding you to enable notifications on the dashboard and after a successful scan. Notifications themselves can still be enabled in the system settings. |
| **GmsCore support** | Runs the app with GmsCore (microG) instead of Google Play Services, so Google sign-in works without Play Services. |
| **Settings** | Adds the Morphe settings, reachable from the app. |
| **Unlock premium** | Unlocks the Pro feature set, the battery check and every car make. |

---

## Universal

| Patch | Details |
|---|---|
| **Clone app** | Changes the app package name to allow installing the same app multiple times. By default ".morphe" is appended to the package name. Each cloned install must use a unique package name. Cloning does not work with all apps and using this patch may cause app crashes or other unexpected behavior.<br><sub>Options: Package name, Update permissions, Update providers</sub> |
