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

## How the patches work

**Premium unlock** makes the subscription bridge (`SubscriptionBridgeImpl`) report an active subscription, and forces the entitlement state the RevenueCat stream writes. Ad-free, the locked features and the package states read it. It stubs the paywall intent and the promo banner state, skips the ad network setup (Google Ads, Audience Network, Vungle, BidMachine) and disables their content providers.

**Fix maps** is on **OpenStreetMap** until you change it in Fakh Patches. A change applies after a restart. OpenStreetMap makes `MapFragment` use Moovit's built-in Nutiteq map instead of the Google map its server configuration asks for. It also opens Moovit's older route search screen in place of the new Trip planner, which draws a Google map of its own, and sends a tap on a Street View photo to Google Maps. Moovit's Google Maps API key is rejected when the APK is resigned.

**Google Maps** leaves Moovit's map and screens as they are and hands your API key to the Maps SDK when the app starts, in place of the one in the manifest. The key comes from a Google Cloud project with **Maps SDK for Android** turned on. **How to get and restrict an API key** on the page lists the steps, with links to Google Cloud and the package and SHA-1 to restrict the key to. **Save** checks the key with one request to Places API (New) that has no search text, and keeps it only when Google accepts it for this app. Google Maps can be picked once a key is saved, and Google suggestions once the key also works with Places API (New). Then it opens a Google map nobody sees for up to five seconds, in a process of its own, to learn whether the Maps SDK takes the key. A key it refuses keeps Google Maps greyed out. This second check needs Android 9 and does not run on mount installs, where the page shows a dash next to Maps SDK for Android. The key is saved only on the phone, and the page hides it until you tap the eye. Loading the Street View panorama counts against Google's free monthly quota and is billed above it.

**Place suggestions** picks where search takes extra places from. It is off by default and separate from the map, except that Google suggestions need Google Maps as the map, since Google allows its places only next to its own map.

**OpenStreetMap** suggestions need no key. While they are on, what you type (from three characters) and your location rounded to about a kilometer go to [Photon](https://photon.komoot.io), a free search service by komoot. Only places inside the area of the city chosen in Moovit show up, with bus stops, construction sites and repeats left out. Photon has no uptime guarantee and slows down heavy use; without an answer within a few seconds, search shows Moovit's own results.

**Google** suggestions bring back the places from Google in search. They make search ask Places API (New) with your key instead of the legacy Places API with Moovit's key, which is rejected when the APK is resigned. Turn on **Places API (New)** in the Google Cloud project and allow it for the key. Every refresh of the suggestions while you type is one request against Google's free monthly quota and is billed above it.

**Disable analytics** stubs the analytics recorder every Moovit event goes through, the AppsFlyer init and start, and the tracker classes that send events to AppsFlyer, Firebase and Braze. It also turns off Firebase through its manifest switches, turns off Facebook App Events and removes the Button SDK startup entry. It also makes the RevenueCat billing SDK's one HTTP request method fail before a connection is opened, so the SDK keeps working from its cached state.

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