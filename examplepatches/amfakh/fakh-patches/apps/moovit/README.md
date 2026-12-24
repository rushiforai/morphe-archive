# Moovit

Patches for **Moovit** (`com.tranzmate`), version `5.207.1.1819`, as an APKM from APKMirror.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | Default | What it does |
|---|---|---|---|
| Ads & promotions | Hide Moovit+ upsell | On | Removes the My Moovit+ banner and the Ad-Free Version item from the menu, and the Moovit+ tab from the navigation bar. |
| Ads & promotions | Hide menu web links | On | Removes the web links the server adds to the menu, such as the eSIM offer and Improve your city. |
| Fix | Fix maps | On | Fixes the maps that stay blank in the patched app. Shows Moovit's own OpenStreetMap map, or Google Maps with your own API key. Adds a **Fakh Patches** row to the menu, between Settings and Help & Support, to pick one. |
| Premium | Premium unlock | On | Unlocks Moovit Plus (ad-free and every locked feature), removes its paywall screen and promo banner and does not start the ad networks. |
| Privacy | Disable analytics | On | Turns off analytics and tracking (Moovit's own event recorder, Firebase, Facebook App Events, AppsFlyer, Braze, the Button SDK and RevenueCat). |

## Known limits

- On OpenStreetMap, tapping a Street View photo opens the panorama in Google Maps, or in the browser without it, instead of inside Moovit. A stop without Street View has nothing to show there.
- On OpenStreetMap, route search opened from a saved route or an external link still uses the new Trip planner, whose map stays blank.
- On OpenStreetMap, Google-only map features such as the traffic layer are not available.
- With place suggestions off, search shows only Moovit's own places and stops.
- **Remind me to leave** fails with "Something is not working properly". The cause is not found.
- **Safe Ride** asks for a phone number to sign in and was not tested.
- **Fairtiq** (ticketing) still reads device identifiers and location when its features are used. It is not patched.

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o moovit-patched.apk <Moovit 5.207.1.1819 bundle>
```