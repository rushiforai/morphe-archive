# ghostknow Patches for Morphe

Unofficial patch bundle for the **穿梭**, **LIHKG**, **myTV SUPER** (mobile & Android TV), **OpenRice 開飯喇**, **香港遠足路線**, **Fly Fish**, **Rummikub**, **VPN Cat Master** and **Ultrasurf VPN** Android apps, built on the
[Morphe](https://morphe.software) patcher. Not affiliated with Morphe.

## ❓ About

Fifteen patches targeting the free-tier limitations of these apps:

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

**香港遠足路線** (`tsoiyatshing.hikingtrailhk`):

7. **Paid version** — unlocks the paid version by forcing the premium check to return true. Removes ads and unlocks premium features.

**Fly Fish** (`com.vm.shadowsocks.sockhome`):

8. **Always high-speed member** — reports the account as a high-speed (VIP) member everywhere the app checks, so the high-speed line and VIP UI are always used.
9. **Skip ads** — skips the ad prompt dialog and the rewarded video and connects directly, while still running the post-ad continuation (connect).

**Rummikub** (`com.rummikubfree`):

10. **Remove ads** — removes all ads (interstitial, rewarded video and rewarded interstitial) while keeping the reward flow that runs after each ad.
11. **Boost rewarded video reward** — changes the coins granted per rewarded video from 100 to 10000.

**VPN Cat Master** (`com.vpncat.master.safesecure`):

12. **Skip Google Play license check** — skips the PairIP license check so the patched app starts without the "not from Google Play" error dialog or paywall.
13. **Unlock pro servers** — selects a Premium server immediately when tapped, skipping the premium dialog and the rewarded-ad unlock gate.
14. **Disable ads** — forces the ad-free switch to true so no banner, interstitial, app-open or native ads load, regardless of remote config.

**Ultrasurf VPN** (`us.ultrasurf.mobile.ultrasurf`):

15. **Paid version** — forces the global premium flag to true everywhere, unlocking premium features and skipping banner, interstitial and app-open ads.

### How to use these patches

Add this repo URL to Morphe Manager:
`https://github.com/ghostknow/morphe-patches`

<a href="https://morphe.software/add-source?github=ghostknow/morphe-patches&name=ghostknow%20Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

<!-- PATCHES_START EXPANDED -->
> **[v1.10.0](https://github.com/ghostknow/morphe-patches/releases/tag/v1.10.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;15 patches total
<details open>
<summary>📦 Fly Fish&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.vm.shadowsocks.sockhome`

**🎯 Supported versions:**

| 86.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Always high-speed member](#always-high-speed-member) | Reports the account as a high-speed (VIP) member everywhere the app checks, so the high-speed line and VIP UI are always used. |  |
| [Skip ads](#skip-ads) | Skips the ad prompt dialog and the rewarded video and connects directly, while still running the post-ad continuation (connect). |  |

</details>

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
<summary>📦 Rummikub&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.rummikubfree`

**🎯 Supported versions:**

| 4.14.18 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Boost rewarded video reward](#boost-rewarded-video-reward) | Changes the coins granted per rewarded video from 100 to 10000. |  |
| [Remove ads](#remove-ads) | Removes all ads (interstitial, rewarded video and rewarded interstitial) while keeping the reward flow that runs after each ad. |  |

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
<summary>📦 VPN Cat Master&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.vpncat.master.safesecure`

**🎯 Supported versions:**

| 1.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Forces the ad-free switch to true so no banner, interstitial, app-open or native ads load, regardless of remote config. |  |
| [Skip Google Play license check](#skip-google-play-license-check) | Skips the PairIP license check (installer source + Play licensing service) so the patched app starts without the "not from Google Play" error dialog or paywall. |  |
| [Unlock pro servers](#unlock-pro-servers) | Selects a Premium server immediately when tapped, skipping the premium dialog and the rewarded-ad unlock gate. |  |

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

<details open>
<summary>📦 Ultrasurf VPN&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `us.ultrasurf.mobile.ultrasurf`

**🎯 Supported versions:**

| 3.3.6 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Paid version](#paid-version) | Forces the global premium flag to true everywhere, unlocking premium features and skipping banner, interstitial and app-open ads. Rewarded videos still work. |  |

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

### Always high-speed member (Fly Fish)

- Target: `com.vm.shadowsocks.sockhome`, tested against **86.0** (minSdk 24).
- Fly Fish stores membership as an integer `MEMBER_TYPE` (2 = Normal, 4/6 = High-speed
  member). The patch forces all three readers to `6`: the `com.backcn.ss.cache.g.d()`
  SharedPreferences getter, the `UserInfoData.getMemberType()` API-model getter (which
  `MainActivity` persists back into the cache on every `/asset/v1/u-property` refresh),
  and the offline fallback `MainActivity.f0()` that downgrades to `2` when the cached
  member id is `0`. The high-speed line pool (`e.c()`) is then always selected.
- **Server-side line distribution is not changed.** The machine list from
  `/distribute/v1/m-list` is whatever the backend sends, and the Shadowsocks servers
  only check a shared password — not per-user VIP.

### Skip ads (Fly Fish)

- Fly Fish's only ad is a Google RewardedAd reached through the connect button: `X()`
  calls `V()`, and when true shows the `AdSubsFragment` "watch ad / subscribe" dialog
  whose "watch ad" button calls `MainActivity.d()` to load and show the ad. The
  post-ad continuation (`MainActivity$b.c()`) resets the status and calls `Y(C)` to
  connect.
- The patch forces `V()` to `false` (connect directly, no dialog) and replaces `d()`
  with a direct call to the continuation, so no ad is shown but the connect still runs.

### Remove ads (Rummikub)

- Target: `com.rummikubfree`, tested against **4.14.18** (versionCode 20261202, minSdk 32).
- Rummikub is a Unity IL2CPP game, so its game logic is native ARM64 code inside
  `lib/arm64-v8a/libil2cpp.so` rather than DEX. The patch edits the raw library
  bytes: `BaseAdsMaster.Init` and `LoadAds` become a bare `ret` (the ad SDK,
  consent and dynamic settings are never initialized), the delayed loader and
  the interstitial coroutine end immediately, and the three reward coroutines
  set `AdsMaster.RewardPending = true` before ending. The post-ad flow in
  `BaseFlowMaster.ShowAnyAdPreferRewarded` therefore still runs and coins are
  still credited, exactly like after a real video.
- Every byte site is verified against the exact 4.14.18 build before it is
  replaced; patching any other build fails fast with a clear error instead of
  corrupting the library.
- **The reward amount is not changed by this patch** — use "Boost rewarded video reward" for that.

### Boost rewarded video reward (Rummikub)

- `BaseGameSettings.GetRewardedVideoAdReward` normally reads the reward from
  the settings table (100 coins), scaled by the player's coins and level. The
  patch replaces its prologue with `mov w0, #10000; ret`, so both the UI that
  offers the reward and the actual credit (`DatabaseMaster.ModifyCoins`) use
  10000.
- Combined with "Remove ads" the reward is credited immediately without
  watching a video; on its own it applies after every real rewarded video.

### Paid version (Ultrasurf VPN)

- Target: `us.ultrasurf.mobile.ultrasurf`, tested against **3.3.6** (versionCode 336, minSdk 32).
- Ultrasurf gates its premium features and every ad surface on one static boolean,
  `UltraVpnService.D`. It is written from the `mIsPro` SharedPreferences value at
  startup, the RevenueCat customer-info callback (the `"premium"` entitlement or the
  earned-premium expiry timestamp), the purchase/restore callbacks, and the
  reward-expiry reset in `onResume`. The patch rewrites every read of the field:
  all 17 `sget-boolean` instructions become `const 1`, so the whole app behaves as
  a paid member regardless of the subscription state.
- The ad entry point returns immediately while the flag is set, so banner,
  interstitial (the START1/2/3_AD chain) and app-open (OPEN1_AD) ads never load
  or show. The user-initiated rewarded videos on the Rewards screen are untouched.
- The scan matches the field by reference, not by method name, so re-obfuscation
  of methods between releases does not break it; a renamed field fails fast with
  a clear error instead of silently doing nothing.
- **The backend still sees the account as a free user.** Only the client-side
  gates are removed; server-distributed data (e.g. the country list) is whatever
  the backend sends.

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
  hikingtrailhk/PaidVersionPatch.kt       forces the premium check to return true
  hikingtrailhk/Fingerprints.kt           fingerprints for the two premium gates
  flyfish/ForceVipPatch.kt                forces MEMBER_TYPE to high-speed (VIP) everywhere
  flyfish/SkipAdsPatch.kt                 skips the ad prompt and RewardedAd, connects directly
  flyfish/Fingerprints.kt                 fingerprints for the five patched methods
  rummikub/RemoveAdsPatch.kt              native IL2CPP byte patches removing all ads
  rummikub/BoostRewardPatch.kt            native IL2CPP byte patch raising the coin reward to 10000
  rummikub/Il2CppNativePatches.kt         shared byte-site table and verifier for libil2cpp.so
  ultrasurf/PaidVersionPatch.kt           rewrites every read of the premium flag to true
```

## 📄 License

GPLv3, with the additional conditions in [NOTICE](NOTICE). This bundle is derived from and
built on the [Morphe](https://github.com/MorpheApp) project; it is not authored by Morphe.
