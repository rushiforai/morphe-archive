# Patches

> Generated from `patches-list.json` — **v1.6.0** (`main`) · **18 patches** across **4 apps** · back to [README](README.md)

---

## 360° online 2.0 (de.degener.clicklearn.forms)

**Supported versions:** `25.2.9`

| Patch | Details |
|---|---|
| **Allow portrait orientation** | Removes the landscape lock of the app, so it rotates with the device and can be used in portrait. |
| **Portrait question filter layout** | Shows the tiles of the question filter page below each other in portrait, instead of in one row. Landscape stays as it is. |
| **Portrait question layout** | Shows the picture or video of a question above the answers in portrait, in full width, instead of beside them. Landscape stays as it is.<br><sub>Options: Picture height in portrait</sub> |
| **Portrait start page layout** | Shows the tiles of the start page below each other in portrait, instead of in one row. Landscape stays as it is. |

---

## 3CX (com.tcx.sipphone14)

**Supported versions:** `20.8.0`

| Patch | Details |
|---|---|
| **AMOLED black theme** | Makes the backgrounds of the dark theme true black, so AMOLED screens turn those pixels off.<br><sub>Options: Black surfaces</sub> |
| **Custom Firebase configuration** | Replaces the Firebase project of the app, which 3CX uses for push notifications and crash reports, with the one of a google-services.json. Push notifications from a 3CX phone system then no longer arrive, unless something sends them with this Firebase project. Without push, turn on "Keep active" in 3CX so it stays connected. Not tested on a device.<br><sub>Options: google-services.json</sub> |

---

## Fully Kiosk Browser (de.ozerov.fully)

**Supported versions:** `62`

| Patch | Details |
|---|---|
| **Block third-party cookies** | Reject third-party cookies in kiosk WebViews. Embedded sign-in flows may require them. |
| **Disable crash reporting** | Skip Fully's Sentry crash reporter initialization even if a reporting URL is configured. |
| **Local PLUS** | Use PLUS mode locally, hide the trial watermark and PIN hint, and report PLUS to local integrations. Does not grant cloud access. |
| **Require tap for media** | Require a user gesture before WebView media playback. Leave disabled for autoplay signage. |
| **Restrict local file pages** | Prevent file URL scripts from reading other files or arbitrary origins. May break offline dashboards. |

---

## School Planner (daldev.android.gradehelper)

**Supported versions:** `9.1.0`

| Patch | Details |
|---|---|
| **Disable Firebase Analytics** | Deactivates Firebase Analytics collection in School Planner. |
| **Disable automatic crash reports** | Turns off automatic Firebase Crashlytics uploads. Crash reports may still be stored locally. |
| **Hide iOS and Mac promotion** | Removes the Get on iOS &amp; Mac entry from the navigation drawer. |
| **Hide rating prompt** | Stops School Planner from asking you to rate the app on Google Play. |
| **Local and WebDAV backups** | Adds local file backups and automatic one-way WebDAV sync. Choose a WebDAV folder, a sender or a read-only receiver, a background interval and whether to upload after edits. Receiving replaces local data. |
| **Prevent Play Store redirect** | Skips the Google Play installation check that can redirect a patched app to the store at launch. |
| **Remove ads and Premium prompts** | Stops full-screen ads and hides Premium offers on the home screen, in the drawer, in Account and in Cloud Sync. Keeps subscription management and paid feature requirements unchanged. |

---
