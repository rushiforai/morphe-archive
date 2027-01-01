# CallReel

- Package: `io.github.fluxism.callreel`
- APK type: APK
- Source tested: `CallReel-1.3.5.apk` (versionCode `13`, versionName `1.3.5`, compiled against upstream `https://github.com/fluxism/CallReel`)
- Supported targets (`Constants.kt`): `1.3.5`

## Patches

| Patch | Source | Target | Summary |
|---|---|---|---|
| Unlock CallReel Pro | `patches/src/main/kotlin/app/template/patches/callreel/CallReelProUnlockPatch.kt` | `com.kitsumed.shizucallrecorder.billing.BillingManager.computeEffectiveTier()` | Forces the effective subscription tier to `SubscriptionTier.PRO` |
| Bypass CallReel Disclaimer | `patches/src/main/kotlin/app/template/patches/callreel/CallReelDisclaimerBypassPatch.kt` | `com.kitsumed.shizucallrecorder.onboarding.OnboardingStatus.getStatus()` (R8-inlined as `rikka.sui.Sui.getStatus`) | Forces `disclaimerAccepted = true` so the disclaimer/countdown screen is skipped while permissions onboarding remains |
| Change installer source (universal, optional) | `patches/src/main/kotlin/app/template/patches/all/ChangeInstallerSourcePatch.kt` | `PackageManager.getInstallerPackageName`, `InstallSourceInfo.getInstallingPackageName` / `getInitiatingPackageName` / `getPackageSource` | Official Morphe universal patch from `morphe-patches-library`; default-disabled, spoofs the installer package as `com.android.vending` |

## Anchors

### `computeEffectiveTier` entitlement gate

- Class/method: `com.kitsumed.shizucallrecorder.billing.BillingManager.computeEffectiveTier()Lcom/kitsumed/shizucallrecorder/billing/SubscriptionTier;`
- Fingerprint: `patches/src/main/kotlin/app/template/patches/callreel/CallReelProUnlockPatch.kt`
- Selectors: `definingClass`, `name = "computeEffectiveTier"`, return type `SubscriptionTier`, and strings `subscription_tier`, `is_pro_unlocked`, `free`, `pro`.
- Observed original behavior: reads the `subscription_tier` string preference, falls back to `is_pro_unlocked` (`"pro"` when true, otherwise `"free"`), maps the key case-insensitively to `SubscriptionTier`, and returns `FREE` when no key matches.
- Patch effect: prepends `sget-object v0, SubscriptionTier->PRO; return-object v0`, bypassing the preference lookup so every tier check sees `PRO`.
- Why stable: the app package and billing class/method names are unobfuscated in 1.3.5, and the preference keys are persisted app state. The patch still uses stable strings in addition to the class/method anchor.
- Drift symptoms: fingerprint finds zero methods or more than one method (`Failed to match the fingerprint`); patch build fails with a missing class/field if `SubscriptionTier.PRO` relocates.
- Why this gate: upstream `ProEntitlement.resolveTier(...)` is inlined by R8 into `BillingManager.reconcilePurchases(...)` in the APK, so it does not exist as a callable method. `computeEffectiveTier()` is the single shared entitlement gate used by `BillingManager`'s `ProState` initialization/refresh/reconcile, `currentTier()`, `hasPlusAccess()`, `hasProAccess()`, `isProUnlocked()`, `RecordingForegroundService`, and the PIN lock checks. Returning `PRO` therefore unlocks unlimited recording, Google Drive saving, AI transcription, PIN lock, and VIP support, including after a Play Billing refresh.
- Dead ends: patching `ProEntitlement.resolveTier` directly (absent from the DEX because R8 inlined it). Patching only `reconcilePurchases` would not cover initial `ProState` or `currentTier()` checks when Play Billing has not completed its query. Patching `SubscriptionTier.getHasProAccess` alone would leave the Plus gate (`hasPlusAccess`) free.
- Re-verify: extract `classes.dex`, disassemble/decompile `BillingManager`, confirm `computeEffectiveTier` reads `subscription_tier` and `is_pro_unlocked`; build the bundle, apply to `CallReel-1.3.5.apk`, then re-disassemble the patched `BillingManager` and confirm the inserted `sget-object`/`return-object` at the start of `computeEffectiveTier`.

### `OnboardingStatus.getStatus` disclaimer gate

- Class/method: source `com.kitsumed.shizucallrecorder.onboarding.OnboardingStatus.getStatus(Context, AppPreferences): Status`; compiled in 1.3.5 as `rikka.sui.Sui.getStatus(Landroid/content/Context;Lcom/kitsumed/shizucallrecorder/data/AppPreferences;)Lcom/kitsumed/shizucallrecorder/onboarding/OnboardingStatus$Status;` (R8 moved/merged the object into `rikka.sui.Sui`).
- Fingerprint: `patches/src/main/kotlin/app/template/patches/callreel/CallReelDisclaimerBypassPatch.kt`
- Selectors: return type `OnboardingStatus$Status`, parameters `Context` and `AppPreferences`, and the stable string `disclaimer_accepted`. No obfuscated defining class or method name is pinned.
- Observed original behavior: reads `AppPreferences.prefs.getBoolean("disclaimer_accepted", false)` into the `disclaimerAccepted` field of `OnboardingStatus.Status`. `AppNavigationScreen.resolveScreen` shows `AppScreen.Disclaimer` when `!status.disclaimerAccepted`; `Status.isComplete()` also requires `disclaimerAccepted`.
- Patch effect: locates the `disclaimer_accepted` string constant, the following `SharedPreferences.getBoolean` invoke, and its `move-result` destination register; inserts `const/4 v<result>, 0x1` immediately after `move-result`. The status object reports the disclaimer as accepted, so `resolveScreen` falls through to `Permissions`/`Home`/`Settings` while all other onboarding checks remain intact.
- Why stable: the preference key string and the `OnboardingStatus$Status` return type are app state/API, and the source method is public Kotlin; the compiled container is resolved by shape and string rather than by the obfuscated `Sui` name. The patch derives the result register from the matched instruction instead of hardcoding `v4`.
- Drift symptoms: fingerprint finds zero or multiple methods; `PatchException` if `disclaimer_accepted`, the following `SharedPreferences.getBoolean`, or its `move-result` is missing.
- Why this gate: `OnboardingStatus.getStatus` is the single producer of the `Status.disclaimerAccepted` value consumed by both the navigation resolver and `isComplete()`. Patching the producer covers initial load, resume refresh, and settings refresh.
- Dead ends: patching `DisclaimerScreen` UI only (screen selection happens in `resolveScreen` before composition); patching `AppPreferences.isDisclaimerAccepted` directly (inlined into `getStatus` in the compiled APK); modifying `resolveScreen` alone (would leave `isComplete()` reporting incomplete). Do not pin `rikka/sui/Sui` or `getStatus` as the only anchor because R8 may relocate the merged object again.
- Re-verify: build the bundle, apply to `CallReel-1.3.5.apk` with `--validate`, extract `classes*.dex`, disassemble, and confirm `const/4 v4, 0x1` appears immediately after the `move-result` following `SharedPreferences.getBoolean("disclaimer_accepted", ...)` in `rikka/sui/Sui.getStatus`.

## Universal installer source patch

`Change installer source` is enabled from the official `morphe-patches-library` dependency (`2.5.0-dev.4`) in `ChangeInstallerSourcePatch.kt`; it is not scoped to CallReel and defaults to disabled. It replaces the result of `getInstallerPackageName`, `InstallSourceInfo.getInstallingPackageName`, `getInitiatingPackageName`, and `getPackageSource` with `com.android.vending` (or the selected store).

CallReel `1.3.5` has no calls to any of those four methods in source, `jadx`, smali, or DEX strings. Applying the universal patch to `CallReel-1.3.5.apk` logs `No installer source checks found, no changes applied`, so it is a no-op for this version. If the device still shows a blocking “installed from Google Play” check, capture the exact screen/log and re-investigate; this mechanism cannot explain it in the 1.3.5 bytecode.

## Verification matrix

| Version | Static | Packaging | Runtime | Notes |
|---|---|---|---|---|
| `1.3.5` | pass (`computeEffectiveTier` and `OnboardingStatus.getStatus`/`disclaimer_accepted` confirmed in decompiled APK; both fingerprints designed against it; no installer-source calls found in the APK) | pass (bundle built and applied to the real APK with `--validate`; patched DEX re-disassembled to confirm the inserted `SubscriptionTier.PRO` return and the `const/4 v4, 0x1` after the disclaimer `move-result`; universal installer-source patch logs no installer-source checks found) | unverified (no device/emulator attached) | Unlocks all tiers at the shared effective-tier gate and skips the disclaimer/countdown while keeping permission onboarding; billing state remains locally persisted but is ignored by the gate. |
