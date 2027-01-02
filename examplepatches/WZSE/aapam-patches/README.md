# aapam patches

Patches for apps I like/use or requested by others.

- A special thanks to [ajstrick81](https://github.com/ajstrick81/morphe-androidtv-patches/) for the cleaver idea behind Prime TV patches 
- I typically wouldn't update the patches to every version updates, unless a new feature is added in major/minor version and we need it. 
- You can mix my patches with other people patches. I wouldn't do all the features, but only the ones that are not best in other patches. (e.g only one patch in Telegram, because most other features from other devs are good enough for me)
- For Cred, the patches would work for UPI. However for NFC support:
  - Your device must meet Strong integrity. Try [Integrity Box](https://github.com/MeowDump/Integrity-Box)
  - You would need to have [TEESimulator](https://github.com/JingMatrix/TEESimulator) installed 
    - Cred package should be part of the scope
    - Operation mode should be 'generation'
  - Need [SigSpoof](https://github.com/oct888/sigspoof) Vector/Lsposed module
    - If your devices is Android 14 or less you need a different version of this module that is yet to be merged. [Build yourself](https://github.com/oct888/sigspoof/pull/1)

  - You would need to configure Cred in the module to return original signature: ```MIIDTzCCAjegAwIBAgIEUJk5TTANBgkqhkiG9w0BAQsFADBYMQswCQYDVQQGEwJJTjESMBAGA1UEBxMJQmFuZ2Fsb3JlMRIwEAYDVQQKEwlEcmVhbVBsdWcxETAPBgNVBAsTCENvbnN1bWVyMQ4wDAYDVQQDEwVEcmVhbTAeFw0xODA1MjcxNDUyNThaFw00MzA1MjExNDUyNThaMFgxCzAJBgNVBAYTAklOMRIwEAYDVQQHEwlCYW5nYWxvcmUxEjAQBgNVBAoTCURyZWFtUGx1ZzERMA8GA1UECxMIQ29uc3VtZXIxDjAMBgNVBAMTBURyZWFtMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAqsXbPmCpuCidGHCM6ntrOXwlfzl5cC9AXolA0pixCv8g2xkPkqqb7/fqMx8ZMkI65rON1ITwJEP9e9tvZ/4fAqszEk2Q/EN7vXKRKc+/wrDWcgg7XVeNSrQzQxDgeFMJfP64r21A+YqrQM9KUwqeYaJqVjAarOttKvOR80w2HuM22dlYXnxQ/zb/uH4UsBW3nSfsuN79XlVi/TxakGvnwi0A5WpYZoIAyWH5EY5hY+3XNEHTukRsaN2LppDPljzeXJiB7TeTELN5aeki0DCBnwn2J75+PHR0bODClG5VzYBGle/DfpAlz0As6BTbqy+pRt1C8lEqXcukUTJB1cKUsQIDAQABoyEwHzAdBgNVHQ4EFgQUi9wcVbE1LYmwfyxQHL3cbHYoIx8wDQYJKoZIhvcNAQELBQADggEBAH4UgaDVbnFDl27ZjjtwzLW4XJN0EgXPkaN9CWJOs0A4Gf31rQc/tiwveNva8IgFmZKY62IpgwklcOwMSvHlVBW+PlCZtGsAET5XcA1jYat+LlkSO92JNo5nS3OqS8yUtmmMbaqd7aLNrBs1VdFlnIaCVMh/vpnUDfMsRfocc+SAddMtRoU3JwJHVf4Wr13LGwPTRJcvia4zdB3y8CtQk/q1dnEiqacyPaY2Z6vU/FEbixG2hJEF5SbcYNVvQedB8IV4K8OMUMWvN3nBXCohxiZvGMGnXIHcx8xYOPezVXHs1N2sVOqZ78HQZQg1gF7hghWGCnDfHuobP+mPB3nhY2Q=```

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=WZSE/aapam-patches

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.16.0](https://github.com/WZSE/aapam-patches/releases/tag/v1.16.0)** · `main` · 44 patches across 15 apps

| App | Supported Versions | Patches |
| :--- | :--- | :---: |
| **JioHotstar** | `26.11.23.1`, `26.12.07.0`, `26.12.07.1` | 12 |
| **Telegram** | `12.8.3`, `12.10.1` | 1 |
| **SonyLIV Android TV** | `6.23.1`, `6.29.13` | 5 |
| **Sun NXT** | `5.1.21` | 2 |
| **Prime Video Android TV** | `6.23.23+v15.5.0.70-armv7a`, `6.24.15+v16.0.1.422-allAbis`, `6.24.8+v16.0.0.361-allAbis`, `6.24.5+v16.0.0.231-allAbis` | 7 |
| **TeraBox** | `4.31.0` | 1 |
| **CheQ** | `5.2.9` | 2 |
| **INDmoney** | `9.9.92` | 2 |
| **CRED** | `6.2.4.228`, `6.2.1.214`, `6.1.9.205`, `6.1.6.170`, `6.1.4.157`, `6.1.2.144` | 3 |
| **MyGate** | `7.37.0`, `7.38.2`, `7.43.0` | 1 |
| **True Phone Dialer & Contacts** | `2.0.24` | 1 |
| **ZEE5 Android TV** | `5.83.2`, `5.92.4` | 3 |
| **Airtel Xstream Play (Android TV)** | `1.43.0` | 2 |
| **Monect PC Link TV** | `8.3.4` | 1 |
| **Coloring and Learn** | Any | 1 |

<details open>
<summary><b>JioHotstar</b> — 12 patches (3 versions)</summary>
<br>

> **26.11.23.1:** Android TV
> **26.12.07.0:** Android TV
> **26.12.07.1:** Mobile app

| Patch | Description | Versions |
| :--- | :--- | :--- |
| **Aapam Extended Settings** | Adds an Aapam Settings menu inside Help & Settings to turn patches on or off. | `26.11.23.1`, `26.12.07.0` |
| **Auto-mute live ads** | Automatically mutes and dims the screen during live ad breaks. Tap to unmute anytime. | `26.12.07.1` |
| **Disable launch sound** | Mutes the splash loading sound and skips the fixed logo wait so the app opens as soon as startup finishes. | `26.11.23.1`, `26.12.07.0` |
| **Enable debug logs** | Enables diagnostic logs for troubleshooting TV patches. | `26.11.23.1`, `26.12.07.0` |
| **Enable logs** | Enables diagnostic logs for troubleshooting mobile patches. | `26.12.07.1` |
| **Hide 4K badge** | Hides the permanent ASLI 4K logo during playback to reduce OLED burn-in risk. | `26.11.23.1`, `26.12.07.0` |
| **Hide live ad tabs** | Hides sponsored tabs and buttons (like Order Food and Shop) during live matches. | `26.12.07.1` |
| **Hide live brand badge** | Hides the JioHotstar and LIVE logo overlay during live matches on Android TV. | All |
| **Hide live view counter** | Hides the live viewer count during live matches on Android TV. | All |
| **Multi account support** | Lets you save and switch between multiple accounts inside Aapam Settings. | `26.11.23.1`, `26.12.07.0` |
| **Pretend as Mobile App** | Makes the Android TV app appear as the mobile app during playback so mobile-only plans work on TV. | `26.11.23.1`, `26.12.07.0` |
| **Remove ads** | Removes video, live-match, and home-screen banner ads. | All |

</details>

<details open>
<summary><b>Telegram</b> — 1 patch (<code>12.8.3</code>, <code>12.10.1</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Anti-disappearing media** | Keeps view-once and self-destructing media viewable forever; the sender sees them as expired. |

</details>

<details open>
<summary><b>SonyLIV Android TV</b> — 5 patches (<code>6.23.1</code>, <code>6.29.13</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Auto skip intro and recap** | Automatically skips the intro, recap and song segments as soon as the 'Skip' button would appear, without waiting for a tap. |
| **Auto-skip Up Next** | Plays the next episode immediately when the "Up Next" card appears, skipping the auto-play countdown. |
| **Disable tracking** | Disables CleverTap, Firebase Analytics/Crashlytics, and AppsFlyer tracking and telemetry exfiltration. |
| **Disable video ads** | Disables client-side Google IMA video ads in the SonyLIV player by forcing the ad eligibility check to false and returning an empty ad tag URL. |
| **Hide promo banners** | Hides the CleverTap-driven subscribe/premium promo banners and promo trays on the home screen. Content rows and CleverTap pop-ups/overlays are not affected. |

</details>

<details open>
<summary><b>Sun NXT</b> — 2 patches (<code>5.1.21</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Auto-mute live ads** | Automatically mutes the TV during live ad breaks and unmutes when the show returns. Use your remote's volume buttons to unmute anytime. Supported on select live channels only (e.g., Sun TV HD, KTV HD, Surya HD). |
| **Auto-skip ad breaks** | Automatically skips past ad breaks to the next part of the show when watching behind live. Supported on select live channels only (e.g., Sun TV HD, KTV HD, Surya HD). |

</details>

<details open>
<summary><b>Prime Video Android TV</b> — 7 patches (4 versions)</summary>
<br>

> **6.23.23+v15.5.0.70-armv7a:** Special thanks to the original author ajstrick81 for the baseline implementation of these patches.

| Patch | Description | Versions |
| :--- | :--- | :--- |
| **Bundle native ad-strip hook** | Packages the Prime Video libignite interception library for this APK's ABIs. | All |
| **Clone Prime Video** | Renames the package to <original>.mod (and its provider authorities / custom permissions) so the patched app installs side-by-side with a non-removable system Prime Video. Opt-in. | All |
| **Disable auto-updates** | Prevents Google Play Store from automatically replacing the patched APK with the official unpatched version. | All |
| **Load native ad-strip hook** | Loads libpvhook.so at startup before Prime Video constructs its media pipeline. | All |
| **Override certificate pinning** | Adds a network_security_config trusting user CAs (no pin sets) so AdGuard Premium can inspect the app's platform-stack HTTPS. Optional adjunct: Prime Video's ad plane is largely native libcurl, so DNS blocking is the primary tool. | All |
| **Prime Video extension** | Integrates the Prime Video ATV extension for ad group skipping. | All |
| **Skip ads** | Multi-layer ad suppression targeting the SSAI schedule, impression reporting, and the Volley network chokepoint. | `6.23.23+v15.5.0.70-armv7a` |

</details>

<details open>
<summary><b>TeraBox</b> — 1 patch (<code>4.31.0</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Bypass save limit** | Automatically saves large file selections and nested folders in smaller batches with progress updates to avoid the free-tier transfer limit. |

</details>

<details open>
<summary><b>CheQ</b> — 2 patches (<code>5.2.9</code>)</summary>
<br>

| Patch | Description | Options |
| :--- | :--- | :--- |
| **Default to Dashboard Tab** | Always opens the Home dashboard on launch instead of the CheQ Credit Card (AU) application tab. |  |
| **Disable Spying & Security Checks** | Removes RootBeer, installed-app spying (QUERY_ALL_PACKAGES & package probing), Developer Options alert, and App-Shield RASP monitoring (UI/input spying, screenshot blocking, and blocking threat dialogs). | • Asset DEX Key + IV (hex) |

</details>

<details open>
<summary><b>INDmoney</b> — 2 patches (<code>9.9.92</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Disable App Inventory Tracking** | Prevents INDmoney from querying installed applications, competitor apps, and UPI handlers. |
| **Suppress App Blocked Screen** | Neutralizes Talsec RASP callbacks, threat dispatchers, memory map checks, and AppExitTracker to prevent access blocked screens and premature process termination. |

</details>

<details open>
<summary><b>CRED</b> — 3 patches (6 versions)</summary>
<br>

| Patch | Description | Options |
| :--- | :--- | :--- |
| **Disable CRED Protect** | Suppresses CRED Protect consent prompts before they open, forces CP consent shown status to true, strips card CP nudge banners, and blocks gmail.readonly OAuth with clean cancellation callbacks. |  |
| **Disable Spying & Security Checks** | Removes other app querying & root checks, for NFC support check the our readme file. |  |
| **Spoof Contacts** | Returns spoofed contacts to CRED even when Contacts permission is granted, so flows requiring contacts keep working without exposing your real address book. | • Spoofed contacts |

</details>

<details open>
<summary><b>MyGate</b> — 1 patch (3 versions)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Disable ads** | Removes ads, promotional banners, and sponsored notice cards. |

</details>

<details open>
<summary><b>True Phone Dialer & Contacts</b> — 1 patch (<code>2.0.24</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Disable ads** | Disables ads and upgrade prompts, removes Meta Audience Network's DEX payload, and strips Meta/Yandex ad SDK manifest components. |

</details>

<details open>
<summary><b>ZEE5 Android TV</b> — 3 patches (<code>5.83.2</code>, <code>5.92.4</code>)</summary>
<br>

| Patch | Description | Versions |
| :--- | :--- | :--- |
| **Disable ads** | Removes Google IMA ad insertion (client-side and server-side DAI) from the ZEE5 player. The media source factory is returned DRM-configured but with ad-insertion components never attached, so content and DRM playback are unaffected. | All |
| **Disable analytics** | Disables third-party analytics (CleverTap, Firebase, Mixpanel, and videoanalytics) by short-circuiting central event dispatch and preventing CleverTap and Firebase Analytics SDKs from initializing. No tracking data or advertising ID (GAID) is sent. | All |
| **Fix Next Episode timing** | Delays the Up Next / Next Episode overlay so it only appears during the last 10 seconds of an episode, preventing bad end-credit markers or UP_NEXT_TIMER_MILLI values from showing the button early, stealing remote focus, and auto-skipping episodes. | `5.92.4` |

</details>

<details open>
<summary><b>Airtel Xstream Play (Android TV)</b> — 2 patches (<code>1.43.0</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Disable tracking and telemetry** | Disables Wynk/Xstream analytics events, tracking pixels, Wi-Fi SSID/scan harvesting, and Firebase Analytics/Crashlytics telemetry. |
| **Disable video and banner ads** | Disables Airtel Ads SDK initialization, Live TV/DTH ad eligibility, and in-stream VAST/VMAP/IMA/DAI ad playback in Airtel Xstream Play. |

</details>

<details open>
<summary><b>Monect PC Link TV</b> — 1 patch (<code>8.3.4</code>)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Unlock Premium** | Unlocks full Premium VIP status across Monect PC Link TV, enabling 4K/2K/1080p remote desktop streaming, up to 10 hosts, unlimited file transfers, custom screen casting ratios, and removing all ads. |

</details>

<details open>
<summary><b>Coloring and Learn</b> — 1 patch (Any version)</summary>
<br>

| Patch | Description |
| :--- | :--- |
| **Unlock ad-free** | Unlocks the ad-free experience and hides promo and ad buttons. |

</details>
<!-- PATCHES_END -->

## 📜 License

aapam Patches are licensed under the [GNU General Public License v3.0](LICENSE)
