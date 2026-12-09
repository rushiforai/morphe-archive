# 穿梭 patches for Morphe

Unofficial patch bundle for the **穿梭** (`com.fobwifi.normal`) Android VPN app, built on the
[Morphe](https://morphe.software) patcher. Not affiliated with Morphe or with 穿梭.

## ❓ About

Two patches targeting the free-tier limitations of 穿梭 4.4.6:

1. **Disable ads** — forces `AppPreferences.isVip()` to always return `true`, disabling every client-side ad gate.
2. **Skip connect ad and claim reward** — replaces `checkIsNeedShowConnectAd` with a stub that fires `DISMISSED` immediately, skipping the post-connect interstitial while still triggering `reportInviteAccelerationSuccess()` to credit the account with free hours.

### How to use these patches

Add this repo URL to Morphe Manager:
`https://github.com/ghostknow/morphe-transocks-patches`

<a href="https://morphe.software/add-source?github=ghostknow/morphe-transocks-patches&name=%E7%A9%BF%E6%A2%AD%20patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

<!-- PATCHES_START EXPANDED -->
> **[v1.0.0](https://github.com/ghostknow/morphe-transocks-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;2 patches total
<details open>
<summary>📦 穿梭&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.fobwifi.normal`

**🎯 Supported versions:**

| 4.4.6 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Removes all client-side ads by reporting the account as VIP everywhere the app checks. |  |
| [Skip connect ad and claim reward](#skip-connect-ad-and-claim-reward) | Skips the post-connect interstitial ad and immediately triggers the free-hours reward. |  |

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

## 🛠 Files

```
patches/src/main/kotlin/app/ghostknow/patches/
  shared/Constants.kt                     Compatibility + app targets for com.fobwifi.normal
  transocks/DisableAdsPatch.kt            forces isVip() to return true
  transocks/SkipConnectAdPatch.kt         replaces checkIsNeedShowConnectAd with DISMISSED stub
  transocks/Fingerprints.kt              fingerprints for the two patched methods
```

## 📄 License

GPLv3, with the additional conditions in [NOTICE](NOTICE). This bundle is derived from and
built on the [Morphe](https://github.com/MorpheApp) project; it is not authored by Morphe.
