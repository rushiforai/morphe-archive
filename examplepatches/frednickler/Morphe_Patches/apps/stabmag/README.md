# Stab Premium / StabMag (`com.maz.combo3891`)

## Target Info
- **Package**: `com.maz.combo3891`
- **Target Version**: `5.2` (versionCode `5003`)
- **Bundle Type**: `.xapk` (`com.maz.combo3891.apk` + `config.arm64_v8a.apk` + `config.xxhdpi.apk`)

## How the Patch Works
StabMag is built on the **MAZ Systems** (`core2.maz.com.core2`) Android framework, where subscription checks, content lock walls, free-view limits, and ad flags are evaluated client-side:

1. **Subscriber & Entitlement Status**:
   - `PurchaseHelper.checkSubscriber()`, `checkOnlyDigitalSubscriber()`, `isAnySubcriptionPurchasedByUser()` -> `true`
   - `GenericUtilsKt.isSubscriptionOnFromEntitlements(...)`, `isItemFreeToWatch(...)` -> `true`
2. **Paywall & Free-View Limit Bypass**:
   - `PurchaseHelper.isLocked(...)`, `isLockedCheckedForDisplayCta(...)` -> `false`
   - `BaseClass.isLocked(...)`, `isRegistrationLocked(...)`, `isViewedCountEqualToFreeViews()` -> `false`
   - `GenericUtilsKt.isTVODLocked(...)` -> `false`
3. **Ad Removal**:
   - `Menu.isShowAd()`, `Menu.isShowVideoAd()`, `BaseItemResponseModel.isShowAd()`, `isShowVideoAd()` -> `false`
4. **16 KB Compatibility**:
   - `extractNativeLibsPatch` sets `android:extractNativeLibs="true"` in `AndroidManifest.xml`.

## Local Patch & Install
```bash
# Drop the .xapk into apps/stabmag/apks/ (or pass --input /path/to/Stab+Premium_5.2_APKPure.xapk)
./scripts/patch-app.sh stabmag --install
```

## Updating for a New StabMag Version
1. Update `TARGET_VERSION` in `patches/src/main/kotlin/app/stabmag/patches/shared/Constants.kt`.
2. Run `./scripts/patch-app.sh stabmag --input /path/to/new_stabmag.xapk` — all 16 fingerprints match unobfuscated `core2.maz.com.core2` class and method names.
