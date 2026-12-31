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

To add the patch source in Morphe, use `https://github.com/taee0/ForgePatches`.

Using patches from multiple sources together may cause conflicts.

## Build

Run `./gradlew buildAndroid` to build the patch bundle.
