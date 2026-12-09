# YouTube TV Mobile X0R (`com.google.android.apps.youtube.unplugged`)

- **Target Versions:** `10.49.0` (`210490010`), `10.47.0` (`210470010`), `10.46.0` (`minSdk 26`)
- **Live Patch Count:** **16 non-root patches** (Aurora X0R v3.5 Hub, Skip VOD & DVR Ads via Google DAI Disabler, Mask Live Ad Breaks, Block Telemetry preserving watch history/resume, Fix PiP, Hide Rating Prompt, Hide Prompts & Promos, Hide Membership Upsell, Disable Live Previews, Change Skip Interval, Set Playback Speed, Press & Hold Speed Up, Start at High Quality, Volume & Brightness Sliders, GmsCore/MicroG Support, Change App Name)
- **Extension Module:** `extensions/youtubeunplugged/` -> `extensions/youtubeunplugged.mpe` (`YouTubeUnpluggedSettingsActivity`, `zaxor-youtubeunplugged://settings`, 53 languages + 4 RTL, Support Center)
- **Stock APK Acquisition Note:** Un-gated direct HTTP acquisition of the stock `com.google.android.apps.youtube.unplugged` APKM was blocked by Cloudflare Turnstile on public mirrors (strictly zero anti-bot bypass attempted). Verified via full Gradle compilation, `:extensions:youtubeunplugged:testDebugUnitTest`, `YouTubeUnpluggedExtensionSyncTest`, `ExtensionBridgeVerificationTest`, and `:patches:checkAndroidApi`.
- **GPL-3.0 Attributions:** `semicoloncolonel/mobile-morphe-patches`, `MorpheApp/morphe-patches`.
