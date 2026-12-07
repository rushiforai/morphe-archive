# Swellnet (`com.app.swellnet`)

| Property | Value |
|---|---|
| **Package Name** | `com.app.swellnet` |
| **Current Target Version** | `5.3.1` |
| **Distribution Format** | Multi-split XAPK (`com.app.swellnet.apk` + `config.arm64_v8a.apk` + `config.xxhdpi.apk` + locale splits) |
| **Engine / Architecture** | React Native (Hermes JS bundle) + RevenueCat (`react-native-purchases` Java/Kotlin SDK) |
| **Patch Source Root** | `patches/src/main/kotlin/app/swellnet/` |
| **Local APK Drop Folder** | `apps/swellnet/apks/` *(gitignored)* |

---

## 1. Quick Start (Local Patching)

1. Drop the original unpatched `.xapk` bundle into `apps/swellnet/apks/`.
2. Run the one-command patch + align + sign script (add `--install` to push directly to a connected device via ADB):
   ```bash
   ./scripts/patch-app.sh swellnet --install
   ```
   Or pass an XAPK or base APK from any path:
   ```bash
   ./scripts/patch-app.sh swellnet --input /path/to/Swellnet_5.3.1.xapk --install
   ```
3. Signed split APKs are written to `apps/swellnet/output/signed/`.

---

## 2. Technical Architecture & Patch Breakdown

Swellnet ships its JavaScript UI compiled into a Hermes bytecode bundle, making JS-level editing fragile across releases. Instead, `Unlock Premium` (`premium/SwellnetPremiumPatch.kt` + `premium/Fingerprints.kt`) intercepts **all three Java/Kotlin layers** of the RevenueCat Android SDK inside the base DEX:

```mermaid
flowchart TD
    JS["Swellnet Hermes JS Bundle"] -->|"NativeModule calls (Promise)"| RN["Layer 3: RNPurchasesModule"]
    RN -->|"Hybrid Common calls (OnResult)"| Common["Layer 2: CommonKt"]
    Common -->|"Core SDK HTTP/JSON parsing"| Factory["Layer 1: CustomerInfoFactory"]
```

### Layer 1 — Core SDK JSON Deserialization (`CustomerInfoFactory`)
Mutates the raw `org.json.JSONObject` payload **in place** before RevenueCat constructs a `CustomerInfo` model:
- `CustomerInfoFactory.buildCustomerInfo(JSONObject, Date, VerificationResult, CustomerInfoOriginalSource, boolean)`
- `CustomerInfoFactory.buildCustomerInfo(HTTPResult)` (reads `p1.getBody()`)

Ensures all required fields (`request_date`, `subscriber.first_seen`, `subscriber.original_app_user_id`, `subscriber.non_subscriptions`, `subscriber.is_sandbox = false`), active entitlements (`Swellnet Pro`, `swellnet_pro`, `pro`, `premium` expiring `2099-01-01T00:00:00Z`), and subscriptions (`swellnet_pro_yearly`, `swellnet_pro.prepaid_199_24`) are populated.

### Layer 2 — RevenueCat Hybrid Common (`CommonKt`)
Short-circuits 12 static bridge methods (each expanded with `+12` local registers via `cloneMutable`):

| Method | Synthesized Callback Payload |
|---|---|
| `getCustomerInfo`, `restorePurchases`, `logOut`, `syncPurchases` | Full 20-key `CustomerInfo` `HashMap` via `OnResult.onReceived(Map)` |
| `logIn` | `{ "customerInfo": <CustomerInfo>, "created": false }` via `OnResult.onReceived(Map)` |
| `getOfferings`, `syncAttributesAndOfferingsIfNeeded` | Valid `Offerings` `HashMap` (`default` offering + `$rc_annual` package priced at `$0.00 AUD`) |
| `getCurrentOfferingForPlacement` | Single `Offering` `HashMap` via `OnNullableResult.onReceived(Object)` |
| `canMakePayments` | `Boolean.TRUE` via `OnResultAny.onReceived(Object)` |
| `purchasePackage`, `purchaseProduct`, `purchaseSubscriptionOption` | `{ "customerInfo", "productIdentifier", "transaction" }` `PurchaseResult` `HashMap` via `OnResult.onReceived(Map)` |

### Layer 3 — React Native Module (`RNPurchasesModule`)
Directly converts synthesized Java `HashMap` payloads into React Native `WritableMap` using `RNPurchasesConverters.convertMapToWriteableMap(...)` (matching `RNPurchasesModule.java`) and resolves the trailing `com.facebook.react.bridge.Promise` parameter (`p{method.parameters.size}` since instance methods occupy `p0 = this`):

- `getCustomerInfo`, `restorePurchases`, `syncPurchasesForResult`, `logOut` -> resolves `Promise` with `CustomerInfo` `WritableMap`
- `logIn` -> resolves `Promise` with `{ "customerInfo": ..., "created": false }` `WritableMap`
- `getOfferings`, `getCurrentOfferingForPlacement` -> resolves `Promise` with `Offerings` / `Offering` `WritableMap`
- `purchasePackage`, `purchaseProduct`, `purchaseSubscriptionOption` -> resolves `Promise` with `PurchaseResult` (`customerInfo`, `productIdentifier`, `transaction`) `WritableMap`

### Synthesized Product & Entitlement Format
Swellnet's Hermes bundle (`_getFormattedInAppPurchases` & `getInAppEntitlementAsync`) parses `productIdentifier` by splitting on `_` into 4 fields: `<brand>_<plan>_<price>_<period>`, where:
- `<plan>` must equal `"pro"` (so `getInAppEntitlementAsync`'s `.includes("pro")` check returns `{ plan: "pro", status: "active" }`)
- `<period>` must be one of `{"1w", "1m", "2m", "3m", "6m", "1y"}`

Using `productIdentifier = "swellnet_pro_000_1y"` with active entitlement `"pro"` unlocks 16-day forecasts, HD live surfcams, and forecaster notes immediately on startup without tapping purchase.

---

## 3. Updating for a New App Version (Checklist)

Because Swellnet requires **no native `.so` hex patches**, version bumps are usually fast:

1. **Download the new `.xapk`** into `apps/swellnet/apks/`.
2. **Run the local patcher**:
   ```bash
   ./scripts/patch-app.sh swellnet --install
   ```
   - Watch the console output for `[Swellnet] Matched Lcom/revenuecat/purchases/react/RNPurchasesModule;#...` lines confirming all 18 hooks resolved cleanly.
3. **If a fingerprint fails after a major RevenueCat SDK upgrade**:
   - Inspect `CustomerInfoFactory`, `CommonKt`, and `RNPurchasesModule` in the new base APK using `jadx` or `dexdump`.
   - Check whether `CustomerInfoFactory.buildCustomerInfo` added/removed a parameter (e.g., a new `VerificationResult` or `Boolean` flag) and update `Fingerprints.kt` accordingly.
   - Check whether `RNPurchasesModule` changed method names or moved the `Promise` parameter position.
4. **Verify on device**:
   - Check HD surf cams, extended Pro forecasts, and ad-free state.
   - Inspect logs if anything shows locked:
     ```bash
     adb logcat | grep -iE "Purchases|RevenueCat|Swellnet|ReactNativeJS"
     ```
   - If Swellnet introduces a new RevenueCat entitlement identifier, add it to `ENTITLEMENT_ALIASES` in `patches/src/main/kotlin/app/swellnet/patches/premium/SwellnetPremiumPatch.kt`.
5. **Bump `TARGET_VERSION`** in `patches/src/main/kotlin/app/swellnet/patches/shared/Constants.kt`, run `./gradlew generatePatchesList`, and commit with `bump(swellnet): update target support to vX.Y.Z`.
