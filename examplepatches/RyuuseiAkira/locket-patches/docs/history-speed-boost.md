# History speed & cache boost

**Patch name:** `History speed & cache boost` · **Default:** `ON` · **In-App Settings:** `Restart` (under **FEED & PRIVACY**)

Accelerates History and Gallery loading with 128/24 parallel OkHttp CDN downloads, a 768 MiB Glide disk cache, a 5,000-moment / 90-day History archive window, wider gallery and friend batch sizes, deeper offline journal caching, and zero-stall App Check fast-fail on re-signed builds.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:**
  - Dalvik: `okhttp3.Dispatcher.<init>()V`, Glide `InternalCacheDiskCacheFactory.<init>(Context)`, `ReactNativeFirebaseAppCheckModule` (`isAppCheckTokenRefreshEnabled` & `setTokenAutoRefreshEnabled`), `RNFBAppCheck` `Provider::getToken()`, and `FirebaseContextProvider.getAppCheckToken(Z)` → `LocketPerformanceBoost`
  - Hermes HBC v96 (`assets/index.android.bundle`): 11 Remote Config pagination, archive, gallery, friend-batch, and journal getters guarded under `android_history_manager_v4_page_size`

## Options

| Option | Key | Default | Range | Description |
|---|---|---|---|---|
| **History journal cache depth (months)** | `journalCachedMonths` | `36` | `12–60` | Months of History journal calendar kept cached locally (`android_journaling_cached_months`). |

## How it works

1. **128 / 24 OkHttp CDN concurrency (`LocketPerformanceBoost.configureOkHttpDispatcher`):** Raises `maxRequests` from `64` → `128` and `maxRequestsPerHost` from `5` → `24`, with an R8 field-reflection fallback that rewrites both `64 -> 128` and `5 -> 24` when public setters are shrunk.
2. **768 MiB Glide photo disk cache:** Dynamically rewrites Glide's `250 MiB` (`262144000L`) disk cache size literal via `LocketPerformanceBoost.resolveGlideDiskCacheBytes(J)J`.
3. **Zero-stall App Check fast-fail on re-signed builds:**
   - Disables background App Check auto-refresh in `ReactNativeFirebaseAppCheckModule` (`isAppCheckTokenRefreshEnabled` & `setTokenAutoRefreshEnabled`).
   - Fast-fails `RNFBAppCheck` `Provider::getToken()` immediately (`Tasks.forException(IllegalStateException(...))`) and short-circuits `FirebaseContextProvider.getAppCheckToken(Z)` with `Tasks.forResult(null)`, eliminating 600–900 ms per-RPC Play Integrity attestation stalls and logcat spam.
4. **Deeper History, Gallery, Friends & Journal caches (11 HBC v96 getters):**
   - `androidHistoryManagerV4PageSize` → `72`
   - `androidHistoryManagerMaxWindowSize` → `5000`
   - `androidHistoryManagerV3SnapshotSize` → `150`
   - `androidHistoryManagerV4MinResults` → `120`
   - `androidGalleryInitialNum` → `30`
   - `androidGalleryWindowSize` → `15`
   - `androidFetchUsersBatchSize` → `100`
   - `androidHistoryCacheMaxWindowAgeMs` → `90 days` (`7,776,000,000 ms`)
   - `androidHistoryCacheIgnoreReachedEnd` → `true`
   - `androidFriendsCacheThresholdMs` → `7 days` (`604,800,000 ms`)
   - `androidJournalingCachedMonths` → configured `journalCachedMonths` (`default: 36`)

## Attribution

Concept inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
