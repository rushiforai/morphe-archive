# Surf-Forecast (`com.snowfore.surfforecast.com`)

## Target Info
- **Package**: `com.snowfore.surfforecast.com`
- **Target Version**: `3.0.2`
- **Bundle Type**: `.xapk` (multi-split bundle: `com.snowfore.surfforecast.com.apk` + `config.arm64_v8a.apk` + density + locale splits)

## How the Patch Works
Surf-Forecast is a React Native (Hermes) app that manages Pro subscriptions and ad-free entitlements via **RevenueCat** (`com.revenuecat.purchases.*` + `RNPurchasesModule`).

1. **Core JSON Layer (`CustomerInfoFactory`)**:
   Injects active `"membership"`, `"surf_pro"`, and `"pro"` entitlements (matching `toMembershipStatus`'s `customerInfo.entitlements.active["membership"]` check, product `"surf_pro_annual"`, expiring `2099-01-01T00:00:00Z`) into every parsed `CustomerInfo` payload.
2. **Hybrid Common Layer (`CommonKt`)**:
   Short-circuits `getCustomerInfo`, `restorePurchases`, `logIn`, `logOut`, `syncPurchases`, `getOfferings`, `syncAttributesAndOfferingsIfNeeded`, `getCurrentOfferingForPlacement`, `canMakePayments`, `purchasePackage`, `purchaseProduct`, and `purchaseSubscriptionOption`.
3. **React Native Bridge Layer (`RNPurchasesModule`)**:
   Converts synthesized payloads using `RNPurchasesConverters.convertMapToWriteableMap` and resolves JS `Promise`s directly.
4. **`extractNativeLibsPatch`**:
   Sets `android:extractNativeLibs="true"` in `AndroidManifest.xml` for 16 KB page-size device compatibility.

## Local Patch & Install
```bash
# Drop the .xapk into apps/surfforecast/apks/ (or pass --input /path/to/surfforecast.xapk)
./scripts/patch-app.sh surfforecast --install
```

## Updating for a New Surf-Forecast Version
1. Update `TARGET_VERSION` in `patches/src/main/kotlin/app/surfforecast/patches/shared/Constants.kt`.
2. Run `./scripts/patch-app.sh surfforecast --input /path/to/new_surfforecast.xapk` — all fingerprints target RevenueCat's public bridge signatures.
