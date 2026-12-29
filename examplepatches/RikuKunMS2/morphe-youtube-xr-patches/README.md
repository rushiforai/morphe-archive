# 📦🧩 YouTube XR Patches

Patches for YouTube XR (Android XR / Snapdragon XR headsets), for use with
[Morphe](https://morphe.software) — an independent, unaffiliated project.

# If you came here from morphe, you need to follow the below instructions, adding this as a repo to the morphe app won't work due to permission issues.

## ❓ About

Patches for `com.google.android.apps.youtube.xr`, verified on an Android XR headset against
**1.94.08** (current) and **1.91.10**. The stock app cannot enumerate Google accounts on XR (the OS gates
`getAccountsByTypeForPackage` and the headset's signing cert is not registered on Google's API
console), so this bundle:

- redirects account enumeration and sign-in through **MicroG RE**
  (`app.revanced.android.gms` 7.3.1+), which answers the auth-accounts provider under its own UID;
- spoofs the **Daydream YouTube VR identity** (package + signing SHA-1 + OAuth2 client) so
  MicroG RE mints a token Google's backend registers to the `ANDROID_VR` (client 28) client,
  which InnerTube then accepts across every RPC — sign-in, home, subscriptions and playback
  all work;
- neutralises the telemetry-lock deadlock that ANRs the stock app on startup.

A store update the bundle doesn't cover yet is *skipped*, not broken — the versioning policy is
in [docs/VERSIONING.md](docs/VERSIONING.md).

### How to use these patches

Add this bundle to Morphe: https://morphe.software/add-source?github=RikuKunMS2/morphe-youtube-xr-patches

Apply it to your own copy of the YouTube XR APK — the easiest source is Morphe Manager itself:
**Use installed app** at the APK step patches the build already on the headset. If Manager is not
an option, see [docs/GETTING-THE-APK.md](docs/GETTING-THE-APK.md). **The defaults are the
recommended configuration.**

#### Pull the stock APK from your own headset (adb)

Same procedure on any Android XR headset — a dev kit (Puck) or a Samsung Galaxy XR. YouTube XR
ships as **split APKs** (a `base.apk` plus config splits), so `pm path` prints several paths. Pull
all of them: the patcher consumes the base, and the splits travel with the patched app at install
time.

```bash
# 1. Connect (USB-C, or wireless adb once developer mode is on), then list the install:
adb shell pm path com.google.android.apps.youtube.xr
#    package:/data/app/~~.../com.google.android.apps.youtube.xr-.../base.apk
#    package:/data/app/~~.../com.google.android.apps.youtube.xr-.../split_arm64_v8a.apk
#    package:/data/app/~~.../com.google.android.apps.youtube.xr-.../split_en.apk
#    package:/data/app/~~.../com.google.android.apps.youtube.xr-.../split_hdpi.apk

# 2. Pull every listed path into the current folder:
mkdir -p youtube-xr && cd youtube-xr
adb shell pm path com.google.android.apps.youtube.xr |
  sed 's/^package://' | while read -r path; do adb pull "$path" .; done
```

Patch the pulled `base.apk` with the bundle — Morphe Manager's **Use installed app** handles the
split set for you; the CLI route is the `patch-and-install.ps1` command below. Installing the
patched result by hand is one command, because a split set must go in together:

```bash
adb install-multiple -g -r -t \
  clone-base.signed.apk \
  clone-split_arm64_v8a-ytvr.signed.apk \
  clone-split_en-ytvr.signed.apk \
  clone-split_hdpi-ytvr.signed.apk
```

The `-g` flag is required, not optional: it grants the patched app's runtime **Accounts**
permission at install, which automatic sign-in depends on (see
[Automatic sign-in: grant the Accounts permission](#-automatic-sign-in-grant-the-accounts-permission)).
Without it the app installs and runs but does not sign itself in.

The full re-sign sequence behind those filenames (manifest package rewrite, zipalign, v2-only
apksigner) is documented in [docs/INTERNALS.md](docs/INTERNALS.md).

Sign-in needs **MicroG RE** (and a signed-in Google account in it) installed on the headset
alongside the patched app.

### 🔑 Automatic sign-in: grant the Accounts permission

For the app to sign itself in from MicroG, **the patched app itself** must hold the Android
**Accounts** permission (`GET_ACCOUNTS` — "Allow apps to find accounts on the device"). MicroG's
own Self-Check / permissions screen does **not** cover this: it governs MicroG, not the app, and
granting it there does nothing for sign-in. The permission belongs to the patched clone.

`GET_ACCOUNTS` is a *runtime* (dangerous) permission, so it is **not** granted by simply installing
the APK — on Android XR nothing prompts for it, so an install that skips the grant leaves the app
signed out even with MicroG fully signed in. Pick whichever install path you used:

- **adb / the CLI script** — install with the `-g` flag (as in the command above). This grants the
  permission automatically; no headset tap is needed. Verified on a Samsung Galaxy XR: installing
  the same build *without* `-g` leaves `GET_ACCOUNTS: granted=false` and the app does not sign in;
  the same build installed *with* `-g` signs in on first launch, through MicroG's auth-accounts
  provider.
- **Morphe Manager (on-headset)** — Manager installs without granting runtime permissions, so after
  patching, open **Settings → Apps → YouTube XR (patched) → Permissions** on the headset and set
  **Accounts / Find accounts on the device** to **Allow**, then launch the app once.

Once granted, sign-in sticks across restarts and reinstalls of the same signing key (the app's
visibility to the MicroG account is remembered). This is independent of the account's name or the
custom package name you chose — any clone name works as long as the permission is granted.

<sub>If you previously installed a build **without** `-g`, you do not need to re-patch — either
reinstall with `adb install-multiple -g -r -t …`, or grant it on-device from
**Settings → Apps → YouTube XR (patched) → Permissions → Accounts → Allow** and relaunch the app
once.</sub>

By default the patched app installs as a **second app** beside the store's YouTube XR, listed as
**YouTube XR (patched)** — change the name with `-AppName` (or the **App name** patch). From the
command line, one command applies the bundle and installs over `adb`:

```powershell
pwsh -File scripts/patch-and-install.ps1 -Apk <path-to-youtube-xr.apk> `
  -AppName "YouTube XR (patched)" -PackageName app.morphe.android.ytvr
```

Note: the app ships as config splits, and a split set must be installed together
(`adb install-multiple`); Morphe Manager cannot install split sets itself, so the split re-patching
route lands via adb (see [docs/INTERNALS.md](docs/INTERNALS.md)). Do not also tick the official
*Clone app* patch in Morphe Manager — with both renamers selected, the official one wins.

Feature details, fingerprints and the versioning workflow live in
[`docs/`](docs/README.md).

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;16 patches total
<details open>
<summary>📦 YouTube XR&nbsp;&nbsp;•&nbsp;&nbsp;16 patches</summary>
<br>

**🎯 Supported versions:**

| 1.94.08 | 1.91.10 |
| :---: | :---: |
| Verified on an Android XR headset: every fingerprint was re-derived against this build, and sign-in, the home and subscriptions feeds and playback were verified on device. | Verified on an Android XR headset: every fingerprint was re-derived against this build, and sign-in, the home and subscriptions feeds and playback were verified on device. |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| **App name** | Changes the app name shown in the headset's library and in app info. The stock name is just "YouTube", which is easy to confuse with the store app. | App name |
| **Bypass package verification** | Keeps the app playing when Play services refuses this build's signature. |  |
| **Default video quality** | Starts every video at one resolution instead of the app's per-video choice; a resolution the video lacks falls back to its highest available (8K included when the stream spoof provides it). | Default video quality |
| **Extension** | Injects the extension the other patches run through: its streaming spoof is what removes the pre-roll (ad-free playback) and provides the 8K format support. Turning this patch off restores ads. | Ad-free streaming spoof, Verbose diagnostics, Force verbose logging, Force the native fallback, Probe identity matrix, Native formats without SABR, 8K: accept the AV1 8K HDR tier as SDR |
| **Hide ads** | Hides video ads, including the pre-roll when the streaming spoof is unavailable and the app falls back to its own player response. |  |
| **Install as clone** | Installs the patched app as a separate app by default, so it sits alongside the store's YouTube XR instead of replacing it. | Package name, Update permissions, Update providers |
| **Patch settings** | Builds the in-headset "Patch settings" hub and the SponsorBlock settings screen. The resource half of the SponsorBlock patch, which mines what this patch restructures the XML with. |  |
| **QUIC (HTTP/3)** | Adds the in-headset switch for QUIC, the transport under HTTP/3: TLS over UDP, used for this app's API and media requests. | QUIC |
| **Remove viewer discretion dialog** | Removes the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. |  |
| **SponsorBlock** | Automatically skips SponsorBlock segments (sponsors, self-promos, intros, ...). On by default (sponsors: skip once); configure per-category behaviour below or in the headset's Patch settings screen. | SponsorBlock API base, Sponsor, Self-promotion, Interaction reminder, Intermission/intro, Outro/endcards, Preview/recap, Hook, Filler tangent, Music: non-music, Highlight |
| **Spoof app version** | Adds an option to trick the app into thinking you are running a different version; the option ships set to the app's current version, so selecting the patch alone changes nothing. | Spoofed version name |
| **Spoof package name in User-Agent** | Adds an option to report a different app package name in the Cronet User-Agent; the option ships set to the original package name, so selecting the patch alone changes nothing. | Spoofed package name |
| **Use microG GmsCore** | Routes Play-services binds to ReVanced MicroG (app.revanced.android.gms), which does not refuse this build's signature. |  |
| **Use microG GmsCore (manifest)** | Adds the ReVanced microG spoofing metadata (spoofed Google package name + certificate hash, default: the Daydream YouTube VR pair bound to ANDROID_VR client 28 that Google's token endpoint accepts)… | Spoofed Google package name, Spoofed Google signature |
| **Use microG accounts** | Points the app's Google-account handling at the account type its MicroG registers (app.revanced), so a microG account shows the app as signed in even beside real Play services, whose own accounts are… |  |
| **microG identity probe (diagnostic)** | Development-only: logs the app's persisted identity state, every auth scope op, the sign-in controller, the gated accounts_list fetcher, the identity store and whether the accounts_list RPC is built. |  |

</details>

<!-- PATCHES_END -->

## 🧰 Building locally

- **JDK 21 is required** (newer JDKs break the Gradle/AGP/Kotlin toolchains).
- `./gradlew buildAndroid` — build, plus Spotless, detekt and the JUnit suite in `patches/src/test`.
- The extension needs `android.jar` and `r8.jar`: pass `-PandroidJar=<path>` / `-Pr8Jar=<path>`,
  or export `ANDROID_JAR` / `R8_JAR`, or keep them at `$TOOLS_DIR` (defaults
  `android/android.jar` and `r8/r8.jar`). No path is baked into the repository.
- The Morphe patches Gradle plugin resolves either from a sibling clone at `../morphe-plugin-src`
  (local-only toolchain) or from the GitHub Packages registry with a PAT (`read:packages`) via
  `gpr.user`/`gpr.key` or `GITHUB_TOKEN` — CI uses the token.
- Before pushing, `pwsh -NoProfile -File scripts/check-apk.ps1 -Apk <path-to-youtube-xr.apk>`
  patches the stock APK headlessly — the version-bump gate, without a device.
- The bundle lands in `patches/build/libs/patches-*.mpp`; apply it with
  [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

## Acknowledgements

This project is a **derivative of [commit-regrets/morphe-youtube-vr-patches](https://github.com/commit-regrets/morphe-youtube-vr-patches)**
(GPL-3.0), which is itself a derivative of
[WalkTheEarth/morphe-ytvr-patches](https://github.com/WalkTheEarth/morphe-ytvr-patches), and
builds on the [Morphe patcher framework](https://github.com/MorpheApp/morphe-patcher).
Full attribution: [ACKNOWLEDGEMENTS.md](ACKNOWLEDGEMENTS.md).

## 📜 License

GNU General Public License v3.0 — see [LICENSE](LICENSE).
