# ForgePatches

Morphe patches by gimmejimmi.

## AdGuard: indefinite pause duration

Adds **Indefinitely** to the pause duration menu for AdGuard for Android 4.16.3. It uses the same paused state and resume controls as the existing timed pauses, without scheduling an automatic resume.

## AttaPoll: local VPN detection

Changes local VPN status checks in AttaPoll and AppsFlyer for AttaPoll 6.6.3. Server-side checks may still apply.

Use Morphe patches. Doesn't work alone. Google sign-in won't work, tried microgre - didnt work 🫤; use email sign-in instead.

To add the patch source in Morphe, use `https://github.com/taee0/ForgePatches`.

Using patches from multiple sources together may cause conflicts.

## Build

Run `./gradlew buildAndroid` to build the patch bundle.
