# ForgePatches

Morphe patches by gimmejimmi.

## AdGuard: indefinite pause duration

Adds **Indefinitely** to the pause duration menu for AdGuard for Android 4.16.3. It uses the same paused state and resume controls as the existing timed pauses, without scheduling an automatic resume.

## AttaPoll: local VPN detection

Changes local VPN status checks in AttaPoll and AppsFlyer for AttaPoll 6.6.3. Server-side checks may still apply.

Use Morphe patches. Doesn't work alone. Google sign-in won't work, tried microgre - didnt work 🫤; use email sign-in instead.

## Redact: local patches

These patches target the Redact **0.27.1 XAPK** and are enabled by default:

- **Bundled local runtime and modules** — packages the runtime, platform modules, and supporting files in the app instead of downloading them.
- **Local helper classes** — adds supporting code for local assets and Discord functionality.
- **Local profile and startup** — creates a device-local profile, skips Redact login, and marks the bundled runtime as ready.
- **Local premium and Play license** — maps the app to its Ultimate plan locally and skips Play license checks.
- **Discord Leave servers** — adds **Leave servers** to Discord’s New cleanup scope using Redact’s native cleanup workflow.

## BeFriend: client patches

These patches target **BeFriend 11.7.3**:

- **Hide online status and read receipts** — prevents the app from uploading read-receipt timestamps and forces the profile’s “show online” setting off. The presence connection itself remains active; this changes the profile setting, not the connection.
- **MicroG support** — adapts the app’s Google Play services references and checks for Morphe MicroG, including the Google sign-in token option. Morphe MicroG must be installed and configured. This patch does not supply a Google account, grant app access, or guarantee that Google sign-in will succeed.
- **Bypass PairIP license check** — skips PairIP’s local check that the app was installed by the Play Store. It does not grant a server-side license or subscription.
- **Upload photo for pose verification** — replaces the live camera capture step with a photo picker and passes the selected image through the app’s normal pose-verification upload flow.
- **Unlock BeFriend+ and BeFriendX** — makes the client’s role decoder return every role, bypassing the app’s local subscription feature checks. It does not grant server-side entitlements or guarantee that subscription services will work.

## purp: client patches

These patches target **purp 8.0.2** (package `com.hubolabs.hubo`):

- **MicroG support** — adapts the app’s Google Play services references and signature/availability checks for Morphe MicroG, and enables its Google ID-token option. Morphe MicroG must be installed and configured. This patch does not supply a Google account or guarantee that sign-in or other Google-dependent services will succeed.
- **Bypass face verification** — changes the client’s onboarding route to skip the video face-scan screens and marks the client-side verification gate as unnecessary. It does not capture or submit a scan, or change the account’s server-side verification status; server-side requirements may still prevent account setup or access to features.

These patches modify client-side behavior only; they do not override server-side checks, verification requirements, or entitlements.

To add the patch source in Morphe, use `https://github.com/taee0/ForgePatches`.

Using patches from multiple sources together may cause conflicts.

## Build

Run `./gradlew buildAndroid` to build the patch bundle.
