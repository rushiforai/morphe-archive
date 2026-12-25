# Patches

Preset icon packs, headers and button styles for YouTube and YT Music, plus anti-tamper bypasses for TradingView and the Aadhaar app (`in.gov.uidai.pehchaan`).

<p align="center">
  <a href="https://morphe.software/add-source?github=sahilwasgood/patches">
    <img src=".github/assets/add-to-manager.svg" alt="Add to Morphe" width="380">
  </a>
</p>

## Preview

### YouTube

<img src=".github/assets/preview-yt.png" alt="YouTube logo pack previews" width="720">

### YT Music

<img src=".github/assets/preview-ytm.png" alt="YT Music logo pack previews" width="720">

## Quickstart

1. Tap the button above to add this source in Morphe Manager.
2. Pick YouTube or YT Music and select the patches.
3. Choose a preset in each App icon or Button style option, then patch and install.

<details>
<summary>Contents, patch list, custom art, build, license</summary>

## Included

Logo packs. 21 for YouTube and 14 for YT Music, including Vanced Light and
Vanced Black. The notification icon matches the pack, never stock.

Overlay buttons. Bold, Rounded and Thin player button styles for YouTube.

Shorts buttons. Cairo, Outline, Outline Circle, Round and YouTube Outline
styles for YouTube Shorts. Stock leaves the app untouched.

Header packs. Preset header logo (top left) matched to each logo pack, for
YouTube and YT Music. Turn off Morphe's Change header patch, both replace
the same files. Stock leaves the header untouched.

Aadhaar. Five anti-tamper bypasses for the Aadhaar app (`in.gov.uidai.pehchaan`
v1.5.8): PairIP signature/license checks, the Splash security gates, the merged
security engine, the Xposed-module marker scan, and Compose dialog FLAG_SECURE.
Patch from Morphe Manager on Android (desktop CLI also works). Pehchaan ships as
a split bundle — use the full `.apks` from Play; Morphe Manager merges splits.

TradingView. Analytics/ad removal, badge unlock, layout unlock and watchlist sync.

## Preview files

previews/ holds one PNG per logo pack, shown beside each preset name by tools
that read this bundle. Layout: previews/<package>/<optionKey>/<pack>.png.
Video clips (mp4, webm) in the same path play as a muted loop instead; a pack
opts in by adding a clip and dropping its PNG.

## Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.6.1](https://github.com/sahilwasgood/patches/releases/tag/v1.6.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;16 patches total
<details open>
<summary>📦 Aadhaar&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 1.5.8 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Allow screenshots](#allow-screenshots) | Removes the FLAG_SECURE restriction Compose dialogs apply (androidx.compose.ui.window secure flag), so screenshots and screen recordings of the app's dialogs are no longer blocked or captured black. |  |
| [Disable PairIP signature and license checks](#disable-pairip-signature-and-license-checks) | Stops the PairIP startup layer from rejecting a re-signed build: signature verification becomes a no-op and the Play license check never starts. VMRunner context setup is kept, which the encrypted code paths need. |  |
| [Disable Splash security gates](#disable-splash-security-gates) | Forces the five SplashActivity checks (root-tool blacklist, Xposed/frida presence, debugger/TracerPid, maps/tmp/stack scan, HTTP proxy) to return false, so startup proceeds with debugging/root signals present. |  |
| [Disable Xposed-module marker scan](#disable-xposed-module-marker-scan) | Forces general.e (the scan of every installed app for Xposed-module markers) to return false, so merely having an Xposed-module app installed - even disabled - no longer trips the security violation dialog. |  |
| [Disable merged security engine](#disable-merged-security-engine) | Forces the merged engine (fb.a) to report no violation, retiring all 34 shuffled checks (native bitmask, Java re-implementations and the Xposed-module marker scan) in one edit. |  |

</details>

<details open>
<summary>📦 TradingView&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 1.20.86.0.1002565 | 1.20.85.0.1002535 | 1.20.84.0.1002505 | 1.20.83.0.1002475 | 1.20.82.0.1002445 | 1.20.81.1.1002420 | 1.20.81.0.1002415 | 1.20.80.0.1002385 | 1.20.75.0.1002235 | 1.20.74.0.1002205 | 1.20.70.0.1002085 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable analytics](#disable-analytics) | Disables telemetry, screen tracking, and analytics reporting to Firebase and SnowPlow. |  |
| [Hide ads and upgrade promotions](#hide-ads-and-upgrade-promotions) | Hides AdMob ads, GoPro ads in feed, promotional banners in profile and watchlists, and paywall sheets. |  |
| [Ultimate user badge](#ultimate-user-badge) | Forces the Ultimate badge on the current user profile. Visual only. |  |
| [Unlock multi-chart layouts](#unlock-multi-chart-layouts) | Unlocks chart layouts with up to 8 charts on one screen. |  |
| [Watchlist Cloud Sync & Manager](#watchlist-cloud-sync-manager) | Replaces TradingView's watchlist backend with our Cloudflare synced storage directly in the native TradingView watchlist UI. |  |

</details>

<details open>
<summary>📦 YouTube Music&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;9.40.51 | 🧪&nbsp;9.39.52 | 🧪&nbsp;9.38.51 | 9.20.53 | 9.15.51 |
| :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Header packs](#header-packs) | Applies a preset header logo matched to the logo packs. Turn off Morphe's Change header patch, both replace the same header resources. Stock leaves the header untouched. | • Header style |
| [Logo packs](#logo-packs) | Applies a preset app icon (all packs incl. Vanced Light). Turn off Morphe's Custom branding patch, both set the launcher icon. | • App icon<br>• Custom icon |

</details>

<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;21.41.525 | 🧪&nbsp;21.40.161 | 🧪&nbsp;21.39.522 | 🧪&nbsp;21.38.130 | 🧪&nbsp;21.28.208 | 🧪&nbsp;21.23.492 | 21.20.405 | 21.16.256 | 20.51.39 | 20.21.37 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Header packs](#header-packs) | Applies a preset header logo (top left) matched to the logo packs. Turn off Morphe's Change header patch, both replace the same header resources. Stock leaves the header untouched. | • Header style |
| [Logo packs](#logo-packs) | Applies a preset app icon (all packs incl. Vanced Light). Turn off Morphe's Custom branding patch, both set the launcher icon. Use Custom icon with a folder for your own art. | • App icon<br>• Custom icon |
| [Overlay button style](#overlay-button-style) | Player overlay button style (Bold, Rounded, Thin). Covers different buttons than Morphe's Player icon style, keep both on. Files that reference renamed drawables are skipped, so new app versions degrade to fewer styled buttons instead of failing. | • Button style |
| [Shorts button style](#shorts-button-style) | Shorts action button style. Stock leaves the app untouched. Turn off Morphe's Shorts icon style patch, both style the same buttons. | • Button style |

</details>

<!-- PATCHES_END -->

## Custom art

Bring your own icon folder and header folder instead of a preset.
See the Custom icon and Custom header options inside each patch. Ready made
Vanced Light folders live in folders/ in this repo.

## Build it yourself

Needs Java 21 and `./gradlew buildAndroid`. The bundle lands in
`patches/build/libs`. Details live in the
[Morphe documentation](https://github.com/MorpheApp/morphe-documentation).

## License

GPLv3. See [LICENSE](LICENSE).

</details>
