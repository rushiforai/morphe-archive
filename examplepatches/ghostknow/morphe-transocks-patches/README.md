# ghostknow Patches for Morphe

Unofficial patch bundle for the **穿梭**, **LIHKG**, **myTV SUPER** (mobile & Android TV), **OpenRice 開飯喇** and **App Cloner Premium & Add-ons** Android apps, built on the
[Morphe](https://morphe.software) patcher. Not affiliated with Morphe.

## ❓ About

Seven patches targeting the free-tier limitations of these apps:

**穿梭** (`com.fobwifi.normal`):

1. **Disable ads** — removes all client-side ads by reporting the account as VIP everywhere the app checks.
2. **Skip connect ad and claim reward** — skips the post-connect interstitial ad and immediately triggers the free-hours reward.

**LIHKG** (`com.lihkg.app`):

3. **Always plus member** — reports the signed-in account as an LIHKG+ member everywhere the app checks.

**myTV SUPER** (`com.tvb.mytvsuper`, mobile):

4. **Disable ads** — removes all client-side ads by reporting the account as a subscriber everywhere the app checks.

**myTV SUPER (Android TV)** (`com.tvb.mytvsuper.atv`, formFactor TV):

5. **Disable ads** — removes all client-side ads by reporting the account as a subscriber everywhere the app checks.

**OpenRice 開飯喇** (`com.openrice.android`):

6. **Disable ads** — removes all ads by disabling the full-screen and in-feed ad loaders.

**App Cloner Premium & Add-ons** (`com.applisto.appcloner.premium`):

7. **Bypass signature check** — skips the DexProtector certificate self-check so the app runs after Morphe re-signs it.

### How to use these patches

Add this repo URL to Morphe Manager:
`https://github.com/ghostknow/morphe-patches`

<a href="https://morphe.software/add-source?github=ghostknow/morphe-patches&name=ghostknow%20Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

<!-- PATCHES_START EXPANDED -->
> **[v1.5.0](https://github.com/ghostknow/morphe-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;8 patches total
<details open>
<summary>📦 LIHKG&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.lihkg.app`

**🎯 Supported versions:**

| 19.1.4 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Always plus member](#always-plus-member) | Reports the signed-in account as an LIHKG+ member everywhere the app checks. |  |

</details>

<details open>
<summary>📦 App Cloner Premium & Add-ons&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.applisto.appcloner.premium`

**🎯 Supported versions:**

| 4.1.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass signature check](#bypass-signature-check) | Skips the DexProtector certificate self-check so the app runs after Morphe re-signs it. |  |

</details>

<details open>
<summary>📦 myTV SUPER&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.tvb.mytvsuper`

**🎯 Supported versions:**

| 8.3.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Removes all client-side ads by reporting the account as a subscriber everywhere the app checks. |  |

</details>

<details open>
<summary>📺 myTV SUPER (Android TV) (Android TV)&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.tvb.mytvsuper.atv`

**🎯 Supported versions:**

| 4.3.6 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Removes all client-side ads by reporting the account as a subscriber everywhere the app checks. |  |

</details>

<details open>
<summary>📦 OpenRice 開飯喇&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.openrice.android`

**🎯 Supported versions:**

| 7.22.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Removes all ads by disabling the full-screen and in-feed ad loaders. |  |

</details>

<details open>
<summary>📦 穿梭&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.fobwifi.normal`

**🎯 Supported versions:**

| 4.4.6 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Removes all client-side ads and VIP dialogs by reporting the account as VIP everywhere the app checks. |  |
| [Skip connect ad and claim reward](#skip-connect-ad-and-claim-reward) | Skips the post-connect interstitial ad and immediately triggers the free-hours reward. |  |

</details>

<details open>
<summary>📦 香港遠足路線&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `tsoiyatshing.hikingtrailhk`

**🎯 Supported versions:**

| 10.33 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Paid version](#paid-version) | Unlocks the paid version by forcing the premium check to return true. Removes ads and unlocks premium features. |  |

</details>

<!-- PATCHES_END -->

## 📝 Notes on these patches

### Disable ads

- Target: `com.fobwifi.normal`, tested against **4.4.6** (versionCode 1056, minSdk 24).
- The app stores VIP status as a SharedPreferences boolean, key `isVip`, written from the
  login/refresh API response (`LoginResponse.expired == false`) and read back through
  `AppPreferences.isVip()`. The patch forces that reader to `true`, which disables:
  all full-screen interstitial ads, splash/restart open ads, in-feed banners, and the
  `isNeedUseAdLogic` AtomicBoolean.
- **Server-side VIP line access is not unlocked.** The `Authorization` token still identifies
  the account; connecting to a paid proxy line will return `MEMBERSHIP_EXPIRED`.

### Skip connect ad and claim reward

- After connecting to a free line, the app calls `checkIsNeedShowConnectAd(onAdStatus)`,
  displays an interstitial, and when dismissed fires `onAdStatus(DISMISSED)`.
- That callback calls `reportInviteAccelerationSuccess()`, which POSTs to
  `api/1/app/invite/accelerate` with an AES-CBC encrypted payload
  (key `2C3d4E5f6G7h8I9j` / IV `C3d4E5f6G7h8I9j0`, both hardcoded in
  `InviteAccelerateCipher`) claiming `acceleration_status=1`.
- The server responds with `accelerate_hours` and credits the account.
- The patch replaces `checkIsNeedShowConnectAd` with a stub that immediately fires
  `DISMISSED` — no ad is shown, but the reward call still goes out on every connect.
- **The server enforces a daily cap on credited hours.** The patch does not bypass that limit.

### Disable ads (OpenRice)

- Target: `com.openrice.android`, tested against **7.22.1** (versionCode 7107, minSdk 24).
- OpenRice has no client-side ad switch, so the patch neutralizes the three ad loader
  entry points instead:
  - `GoogleAdsManager.showInterstitial()` — every full-screen ad request (the splash ad
    on app start and the in-app interstitials) funnels through this method, which loads a
    TradPlus `TPInterstitial` or falls back to a DFP `AdManagerInterstitialAd`. Stubbing
    it blocks both paths.
  - `AdsManager.loadBanner()` (`chr_`) — the base banner dispatcher called by the in-feed
    `ADListItem` row and the search/reel adapters. The `ad_row` layout is `wrap_content`,
    so the emptied row collapses to zero height and no gap remains.
  - `GoogleAdsManager.loadBanner()` (`chz_`) — the concrete TradPlus/DFP banner loader that
    `chr_` delegates to, stubbed as well for direct callers.
- With all three stubbed, the TradPlus mediation and the Google DFP/Ad Manager requests
  never fire, and no ad view is ever attached to the UI.
- **Server-side promoted content is not touched.** Restaurant listings marked as business
  partners come from the server and are not ads in the app's ad system.

### Bypass signature check (App Cloner Premium & Add-ons)

- Target: `com.applisto.appcloner.premium`, tested against **4.1.1** (versionCode 26120402, minSdk 23).
- The app is packed with **DexProtector 17.0.2**. The real app classes (`MainActivity`,
  `PurchaseActivity`, the billing/premium logic, …) live in the encrypted
  `assets/assets.dat` payload (entropy 7.9998) and are decrypted at runtime by
  `libdexprotector.so`; only two host classes remain visible in the DEX:
  `ProtectedMainApplication` (the `Application`) and `ha` (a 57-method native dispatcher).
- `ProtectedMainApplication.b()V` is the certificate self-check, called from
  `attachBaseContext()`. It computes the SHA-256 of the APK's signing certificate and
  compares it against the hard-coded AppListo certificate digest
  `f76b40a563b1d9d3f6afbb7944c9fa09e5a20ca84573349c54f33c8c32f5827d`. On a mismatch it throws
  `RuntimeException("Certificate mismatch …")`, aborting the app before any Activity starts.
- Because Morphe re-signs the patched APK with its own key, the certificate no longer matches
  AppListo's and the app would crash on launch. The patch prepends `return-void` to `b()`,
  making the check a no-op so the app starts under any signature.
- **The paid/premium state is not forced by this patch.** The actual premium logic is inside
  the encrypted payload and is not visible in the DEX, so it cannot be patched statically.
  This patch makes the app *runnable* after re-signing; the companion app's own purchases are
  read through Google Play Billing at runtime and are unaffected.

## 🛠 Files

```
patches/src/main/kotlin/app/ghostknow/patches/
  shared/Constants.kt                     Compatibility + app targets for all supported apps
  transocks/DisableAdsPatch.kt            forces isVip() to return true
  transocks/SkipConnectAdPatch.kt         replaces checkIsNeedShowConnectAd with DISMISSED stub
  transocks/Fingerprints.kt              fingerprints for the two patched methods
  lihkg/PlusMembershipPatch.kt            reports account as LIHKG+ member everywhere
  lihkg/Fingerprints.kt                   fingerprints for the patched methods
  mytvsuper/DisableAdsPatch.kt            reports account as subscriber to disable ads (mobile)
  mytvsuper/Fingerprints.kt               fingerprints for the patched methods
  mytvsuper_atv/DisableAdsPatch.kt        reports account as subscriber to disable ads (Android TV)
  mytvsuper_atv/Fingerprints.kt           fingerprints for the patched methods
  openrice/DisableAdsPatch.kt             disables the full-screen and in-feed ad loaders
  openrice/Fingerprints.kt                fingerprints for the three ad loader methods
  appcloner/BypassSignatureCheckPatch.kt  skips the DexProtector certificate self-check
  appcloner/Fingerprints.kt               fingerprint for the certificate-check method
```

## 📄 License

GPLv3, with the additional conditions in [NOTICE](NOTICE). This bundle is derived from and
built on the [Morphe](https://github.com/MorpheApp) project; it is not authored by Morphe.
