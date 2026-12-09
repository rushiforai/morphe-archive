# RBTV+

Patches for **RBTV+** (`com.rblive.app`), version `3.0.324` (versionCode `324`), as an APK.

## Patches

Every patch is on by default. Morphe Manager lists them under **Ads** and **Privacy**.

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes the ad link that opens in the browser before a match plays. |
| Privacy | Disable P2P sharing | Stops the app from sharing your connection with other viewers while you watch. |
| Privacy | Disable analytics | Turns off Firebase Analytics, Crashlytics, Performance and Sessions. |

## How it works

The app has no ad SDK. `ADManager.isEnableAD()` is its own switch (activated users get `disableAD()`), and
`DirectLinkManager` opens the ad link in a browser only while it is on. Hide ads makes it return false.

The player wraps every stream in the SwarmCloud P2P SDK, which joins a tracker and signal servers and swaps video
segments with other viewers over WebRTC, so peers see your IP address and use your upload. Disable P2P sharing makes
`P2pConfig.isP2pEnabled()` return false, the state the app's own P2P switch leaves.
