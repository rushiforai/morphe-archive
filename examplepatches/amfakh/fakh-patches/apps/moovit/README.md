# Moovit

Patches for **Moovit** (`com.tranzmate`), version `5.207.1.1819`, as an APKM from APKMirror.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | Default | What it does |
|---|---|---|---|
| Ads & promotions | Hide Moovit+ banner | On | Removes the My Moovit+ banner and the Ad-Free Version item from the menu. |
| Ads & promotions | Hide menu web links | On | Removes the web links the server adds to the menu, such as the eSIM offer and Improve your city. |
| Navigation bar | Hide Moovit+ tab | On | Removes the Moovit+ tab from the navigation bar. |
| Premium | Premium unlock | On | Unlocks Moovit Plus (ad-free and every locked feature), removes its paywall screen and promo banner and does not start the ad networks. |
| Privacy | Disable analytics | On | Turns off analytics and tracking (Moovit's own event recorder, Firebase, Facebook App Events, AppsFlyer, Braze, the Button SDK and RevenueCat). |

## How the patches work

**Premium unlock** makes the subscription bridge (`SubscriptionBridgeImpl`) report an active subscription, and forces the entitlement state the RevenueCat stream writes. Ad-free, the locked features and the package states read it. It stubs the paywall intent and the promo banner state, skips the ad network setup (Google Ads, Audience Network, Vungle, BidMachine) and disables their content providers.

**Disable analytics** stubs the analytics recorder every Moovit event goes through, the AppsFlyer init and start, and the tracker classes that send events to AppsFlyer, Firebase and Braze. It also turns off Firebase through its manifest switches, turns off Facebook App Events and removes the Button SDK startup entry. It also makes the RevenueCat billing SDK's one HTTP request method fail before a connection is opened, so the SDK keeps working from its cached state.

## Known limits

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