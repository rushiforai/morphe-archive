# stats.fm

Patches for **stats.fm for Spotify** (`dev.netlob.spotistats`, "Spotistats" on APKMirror), version `2.19.0`, as an APKM.

## Patches

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes the banner, native and app open ads; the ad SDKs never start. |
| Feature | Fix Spotify login | Makes "Login with Spotify" work by signing in on Spotify's web page inside the app, instead of switching to the Spotify app, which refuses a patched app. |
| Feature | Hide rating prompt | Removes the "Are you enjoying the app?" dialog that asks to rate the app. |
| Premium | Unlock top albums | Unlocks the top albums list. Until you import your streaming history, albums only count the streams stats.fm has synced, and Spotify's top tracks stay at 50. Warning: stats.fm's server can see a free account asking for top albums. Off by default. |
| Premium | Unlock stats without import | Opens the Stats tab, sorting by streams or minutes and the today, this week, year and custom date ranges without an imported streaming history. Also shows plays and minutes in the 4 weeks and 6 months lists. All of these only count the streams stats.fm has synced, so the lists start short on a new account. Lifetime and the cards on Home keep Spotify's order. The Stats tab needs the sort order set to "Number of streams" or "Time played". Needs "Unlock top albums". Warning: stats.fm's server can see an account without an import asking for these stats. Off by default. |
| Privacy | Disable analytics | Stops Revenew (and the AppsFlyer, Mixpanel, Rudderstack, Meta, Purchasely, AppLovin and ironSource SDKs it starts), Sentry, Adjust, Facebook App Events and the Facebook SDK's config downloads at startup, and turns off Firebase Analytics, Crashlytics, Performance and Sessions. |
| Privacy | Spoof device ID | Replaces the device ID and model stats.fm sends with a random per-install ID and a generic phone model. |

## Getting the APK

Download the `2.19.0` APKM from APKMirror.

## Build

See the [repo README](../../README.md).
