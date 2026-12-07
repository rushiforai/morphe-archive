# Into the Dead 2 (`com.pikpok.dr2.play`)

| Property | Value |
|---|---|
| **Package Name** | `com.pikpok.dr2.play` |
| **Current Target Version** | `1.89.0` |
| **Distribution Format** | Split APK bundle (XAPK / APKMirror `.zip`) |
| **Engine / Architecture** | Unity IL2CPP (`lib/arm64-v8a/libil2cpp.so`) + Java bridges (`classes*.dex`) |
| **Patch Source Root** | `patches/src/main/kotlin/app/intothedead2/` |
| **Local APK Drop Folder** | `apps/intothedead2/apks/` *(gitignored)* |

---

## 1. Quick Start (Local Patching)

1. Drop the original unpatched XAPK or APKMirror `.zip` bundle into `apps/intothedead2/apks/`.
2. Run the one-command patch + align + sign script (add `--install` to push directly to a connected device via ADB):
   ```bash
   ./scripts/patch-app.sh intothedead2 --install
   ```
   Or pass a bundle from any path without moving it:
   ```bash
   ./scripts/patch-app.sh intothedead2 --input /path/to/com.pikpok.dr2.play_1.89.0.zip --install
   ```
3. Signed split APKs are output to `apps/intothedead2/output/signed/`.

---

## 2. Patch Breakdown (4 Patches)

### 2.1 `AD Instant Rewards` (`ads/AdsPatch.kt` + `ads/Fingerprints.kt`)
Grants rewarded-video rewards instantly without loading video and suppresses cold-start interstitial ads cleanly so Unity never stalls waiting for a close callback.

- **LevelPlay Rewarded Ads (`com.ironsource.unity.androidbridge.RewardedAd`, `classes7`)**:
  - `isAdReady()Z` -> returns `true`.
  - `isPlacementCapped(String)Z` -> returns `false`.
  - Adds synthetic private field `mUnityRewardedAdListener` and captures the C# proxy inside `setupRewardedListener(...)`.
  - `loadAd()V` -> immediately fires `onAdLoaded("{}")` on the captured listener.
  - `showAd(String placement)V` -> resolves the real reward live via `getReward(placement)` (falling back to `LevelPlayReward(placement, 1)`), builds `{"placementName":"<p1>"}`, and invokes `onAdDisplayed` -> `onAdRewarded` -> `onAdClosed`.
- **LevelPlay Interstitial Ads (`com.ironsource.unity.androidbridge.InterstitialAd`, `classes7`)**:
  - Adds `mUnityInterstitialAdListener`, captures the C# proxy in `setupInterstitialListener(...)`, and fires `onAdDisplayed` + `onAdClosed` in `showAd(String)` *(note: v1.89.0 renamed `onAdOpened` to `onAdDisplayed`)*.
- **Tapjoy (`com.tapjoy.TJPlacement.showContent()V`, `classes3`)**:
  - Reads the obfuscated listener field `b: Lcom/tapjoy/TJPlacementListener;` *(note: `getListener()` was stripped in v1.89.0)*, invokes `onContentDismiss(this)`, and returns early.
- **Meta Audience Network (`com.facebook.ads.InterstitialAd.show`, `classes4`)**:
  - Both `show()` and `show(InterstitialShowAdConfig)` return `false` immediately.

**Verified Register Budgets (v1.89.0):**
| Method | Original `.registers` | `cloneMutable` delta | Final |
|---|---:|---:|---:|
| `RewardedAd.loadAd` | 2 | +2 | 4 |
| `RewardedAd.showAd` | 4 | +6 | 10 |
| `RewardedAd.setupRewardedListener` | 4 | 0 | 4 |
| `InterstitialAd.setupInterstitialListener` | 4 | 0 | 4 |
| `InterstitialAd.showAd` | 4 | +4 | 8 |
| `TJPlacement.showContent` | 4 | +2 | 6 |

---

### 2.2 `Full IAP Unlock` (`billing/FreeIap.kt` + `billing/Fingerprints.kt`)
Intercepts all four Java-side Google Play Billing 7 gates in `com.pikpok.AndroidStore` (`classes7`):

1. **`PurchaseUIThread(String productId, boolean isSubscription)`**: Replaces Google Play's `launchBillingFlow` with a fabricated receipt JSON using the live `productId` (`p1`) and calls `PurchaseSuccess(json, "morphe-signature")`.
2. **`ConsumeUIThread(String token, String productId, String extra)`**: Short-circuits directly to `ConsumeSuccess(p1, p2, p3)` so consumables grant without Google Play rejecting `"morphe-token"` with response code `5`.
3. **`AcknowledgeUIThread(String token, String productId, String extra)`**: Short-circuits directly to `AcknowledgeSuccess(p1, p2, p3)` for durables and subscriptions.
4. **`Verify(String purchaseData, String signature, String key)`**: Returns `true` early to pass Java-side `SHA1withRSA` receipt verification.

---

### 2.3 `PlayCore Bypass` (`il2cpp/PatchPlayCore.kt`)
Re-signing split APKs causes Google Play's `AssetPackManager` to fail with error `-5` (`API_NOT_AVAILABLE`), triggering an `InvalidOperationException` and `NullReferenceException` in `GameBalancingManager.ApplyNewConfig` that permanently freezes the splash screen.

This patch spoofs `com.unity3d.player.PlayAssetDeliveryUnityWrapper` so Unity believes every asset pack is already downloaded (`status = 4 / COMPLETED`, `errorCode = 0 / NO_ERROR`, `progress = 100%`) and reads asset bundles from the local APK splits (`Application.dataPath + "!/assets/"`):

- `playCoreApiMissing()` -> `false`
- `a()V` -> no-op
- `getAssetPackPath(String)` -> `""`
- `getAssetPackState` / `getAssetPackStates` -> fires `IAssetPackManagerStatusQueryCallback.onStatusResult` with status `4` and error `0`
- `downloadAssetPack` / `downloadAssetPacks` -> fires `IAssetPackManagerDownloadStatusCallback.onStatusUpdate` with status `4`, progress `100%`, error `0`
- `requestToUseMobileData`, `removeAssetPack`, `cancelAssetPackDownload`, `cancelAssetPackDownloads` -> no-op

---

### 2.4 `Native IAP Patch` (`il2cpp/NativeIapStaticPatch.kt`)
Statically patches 12 ARM64 decision points inside `lib/arm64-v8a/libil2cpp.so` (72,465,488 bytes in v1.89.0) at build time — zero runtime `.so` injection required.

| Anchor | v1.89.0 File Offset | Original | Patched | Purpose |
|---|---:|---|---|---|
| `verdict` | `0x1D76420` | `tbz w8, #0, ...` (`36000448`) | `nop` | Approve purchase verdict |
| `rcptst-dr2` | `0x1D76440` | `str w8, [x20, #0x18]` | `str wzr, [x20, #0x18]` | Force receipt status = `0` (DR2) |
| `rcptst-base` | `0x202832C` | `str w8, [x20, #0x18]` | `str wzr, [x20, #0x18]` | Force receipt status = `0` (base) |
| `complete-gate` | `0x2028BC8` | `ldr w8, [x8, #0x18]` | `mov w8, #0` | Pass purchase-complete gate |
| `subs-verdict` | `0x202B5F4` | `tbz w0, #0, ...` (`36000520`) | `nop` | Approve subscription verdict |
| `vip-gate-0/1` | `0x1DC4910` | function prologue | `mov w0, #1 ; ret` | Force VIP active |
| `no-expiry` | `0x1DC1C10` | function prologue | `ret` | Disable VIP expiry check |
| `subs-rewards-0/1` | `0x1DC2930` | function prologue | `mov w0, #1 ; ret` | Enable subscription rewards |
| `busy-0/1` | `0x20297A0` | function prologue | `mov w0, #0 ; ret` | Prevent store busy-lock |

---

## 3. Updating for a New Game Version (Checklist)

When PikPok releases a new version (e.g., `1.90.0`):

1. **Download the new bundle** (XAPK or APKMirror `.zip`) into `apps/intothedead2/apks/`.
2. **Verify all 12 native ARM64 anchors immediately** (takes ~2 seconds):
   ```bash
   python3 scripts/verify-anchors.py intothedead2 apps/intothedead2/apks/<new_bundle>.zip
   ```
   - If all 12 report `OK` (`Matches = 1`), `libil2cpp.so` needs **zero** hex changes!
   - If any anchor reports `BROKEN`:
     1. Extract `lib/arm64-v8a/libil2cpp.so` and `assets/bin/Data/Managed/Metadata/global-metadata.dat`.
     2. Run **Il2CppDumper** to recover method RVAs for PikPok's IAP/VIP/subscription classes.
     3. Inspect surrounding instructions with `objdump`/`rizin`/Ghidra, capture a unique 12–24 byte window around each target instruction, and update `INTO_THE_DEAD_2_NATIVE_ANCHORS` in `patches/src/main/kotlin/app/intothedead2/patches/il2cpp/NativeIapStaticPatch.kt`.
     4. Re-run `verify-anchors.py` until all 12 report `OK`.
3. **Test patching and check for DEX/fingerprint changes**:
   ```bash
   ./scripts/patch-app.sh intothedead2 --install
   ```
   - If a Morphe fingerprint fails, inspect the new DEX with `jadx`/`dexdump` and check `AdsPatch` (LevelPlay/Tapjoy obfuscation) or `AndroidStore` (Play Billing API changes).
4. **Monitor cold boot on device**:
   ```bash
   adb logcat -c && adb logcat | grep -E "AndroidRuntime|Unity|PlayCore|NoSuchMethodError|AndroidStore"
   ```
   - Splash freeze + `PlayAssetDelivery` error -> check `PlayAssetDeliveryUnityWrapper` register/method changes in `PatchPlayCore.kt`.
   - `NoSuchMethodError` in LevelPlay or Tapjoy -> inspect `IUnityInterstitialAdListener` / `TJPlacement` fields in the new DEX.
5. **Bump `TARGET_VERSION`** in `patches/src/main/kotlin/app/intothedead2/patches/shared/Constants.kt`, rebuild (`./gradlew generatePatchesList`), and commit using `bump(intothedead2): update target support to vX.Y.Z`.
