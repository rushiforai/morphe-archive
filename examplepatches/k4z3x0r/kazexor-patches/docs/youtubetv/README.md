# YouTube for Android TV X0R (`com.google.android.youtube.tv`)

- **Verified Target Versions:** `8.03.302`, `8.03.300` (`versionCode 803300320`, 3 DEX, `armeabi-v7a`, `minSdk 24`), `8.02.300`, `7.31.300`
- **Live Patch Count:** **12 non-root patches** (Aurora X0R v3.5 Hub + Cobalt `StartupGuardNavigationObserver` / `GEN_JNI` JS Bridge, Skip Video & Banner Ads, SponsorBlock Auto-Skip, Hide Shorts Shelf, Background Audio Playback, Picture-in-Picture Mode, Fix Volume Keys, Disable Start on Boot, Performance Diagnostics HUD, GmsCore/MicroG Support, Custom App Name, Side-by-Side Clone)
- **Extension Module:** `extensions/youtubetv/` -> `extensions/youtubetv.mpe` (`YouTubeTvSettingsActivity`, `zaxor-youtubetv://settings`, D-pad focusable Aurora Hub, 53 languages + 4 RTL, Support Center)
- **Morphe Compatibility Note:** Retains default `FormFactor.MOBILE` so `morphe-desktop` CLI applies patches cleanly to TV APKs/XAPKs.
- **GPL-3.0 Attributions:** `BIRDY141/Birdy-Patches`, `KyVexo/farotv-patches`, `ajstrick81/morphe-androidtv-patches`, `ysamjo/morphe-patches`, `semicoloncolonel/tv-morphe-patches`.
