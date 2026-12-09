# YouTube VR X0R (`com.google.android.apps.youtube.vr.oculus`)

- **Target Versions:** `1.92.11`, `1.91.10` (`minSdk 26`, Meta Quest Horizon OS `arm64-v8a`)
- **Live Patch Count:** **11 zero-R8 non-root patches** (Extension + Aurora X0R v3.5 Hub, Hide Ads across 5 zero-R8 structural hooks, SponsorBlock, Default Video Quality up to 8K, QUIC HTTP/3 switch, Remove Viewer Discretion Dialog, Spoof App Version, Spoof Package Name in User-Agent, Patch Settings Hub, App Name, Install as Clone)
- **Extension Module:** `extensions/youtubevr/` -> `extensions/youtubevr.mpe` (`YouTubeVrSettingsActivity`, `zaxor-youtubevr://settings`, 53 languages + 4 RTL, Support Center)
- **Stock APK Acquisition Note:** Meta Quest headset store binary `com.google.android.apps.youtube.vr.oculus` is unavailable via un-gated public HTTP mirrors; verified via full Gradle compilation, `:extensions:youtubevr:testDebugUnitTest`, `YouTubeVrExtensionSyncTest`, `ExtensionBridgeVerificationTest`, and `:patches:checkAndroidApi`.
- **GPL-3.0 Attributions:** `commit-regrets/morphe-youtube-vr-patches`, `MorpheApp/morphe-patches`.
