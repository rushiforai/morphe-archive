# Ion TV

Patches for **Ion TV** (`com.ion.tv`), version `1.1.11` (versionCode `22`), as an APK from the developer.

## Patches

Every patch is on by default. Morphe Manager lists them under **Feature** and **Privacy**.

| Category | Patch | What it does |
|---|---|---|
| Feature | Channel keys | Makes the CH+ and CH- keys on the remote change the channel, like D-pad up and down. |
| Feature | Fix playlist loading | Lets the channel list load in the patched app, instead of "Connection Lost". |
| Feature | Hide community and donation bar | Removes the Gabung and Saweria buttons and the promo banner under the channel list. |
| Feature | Hide popups | Removes the announcement and promo dialogs shown on startup. |
| Feature | Hide update popup | Removes the update dialog, so the app never offers to replace a patched build. |
| Privacy | Disable analytics | Turns off Firebase Analytics, Crashlytics, Performance and Sessions. |

## How it works

The app hashes its own signing certificate into the id it sends to the server and into the HMAC key of every
request, and `initDrmProvisioningCheck` closes the app when the certificate is not one of two hardcoded values. A
resigned build therefore opens, shows a "Perangkat tidak mendukung" toast or an empty list with "Connection Lost".
Fix playlist loading installs a PackageManager proxy at the start of `IonApplication.onCreate` that returns the
original certificate, so the hash, the HMAC key and the startup check all match what the server expects.

The remote's CH+ and CH- keys (`KEYCODE_CHANNEL_UP` and `KEYCODE_CHANNEL_DOWN`) are not handled outside the error
screen. Channel keys swaps them for D-pad up and down at the top of `MainActivity.dispatchKeyEvent`, the same keys
the app already uses to change the channel.
