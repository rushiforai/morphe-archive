# Target analysis: One4Wall

| | |
|---|---|
| App | One4Wall: 4K Wallpapers & Live |
| Package | `one4studio.wallpaper.one4wall` (cloned to `one4studio.wallpaper.one4wall.morphe` with GmsCore support) |
| File type | APKS (split bundle) |
| Billing / Gating | `AccessState` (`AccessStatus.ConfirmedPro`) + RevenueCat entitlements |
| Auth | Firebase Auth + Google Play Services (`GmsCore support` via `app.revanced.android.gms`) |

## Model

1. **Entitlement & Pro gating**:
   - One4Wall tracks client-side access through an R8-obfuscated `AccessState` class (`toString()` starts with `"AccessState(status="`) backed by an `AccessStatus` enum (`Unknown`, `MigratedProPending`, `ConfirmedPro`, `StreakPro`, `ConfirmedFree`, `TrialPro`).
   - For free accounts with no prior purchase, RevenueCat's `CustomerInfo.entitlements.all` map is empty `{}`, so hooking only `EntitlementInfo.isActive()` is insufficient.
   - `Unlock Pro` dynamically resolves the `ConfirmedPro` enum field from `AccessStatus.<clinit>` and overwrites the `status` parameter (`p1`) in `AccessState.<init>`, while keeping `EntitlementInfo.isActive()` and `EntitlementInfos.getActive()` as optional fallbacks.
2. **MicroG / GmsCore support**:
   - Re-signing the APK invalidates Google Play Services OAuth SHA-1 verification on unrooted devices.
   - `GmsCore support` bypasses `GooglePlayUtility` and `ServiceCheck`, rewrites GMS strings/permissions/actions/authorities/`content://` URIs to `app.revanced.android.gms`, adds `<queries>` visibility, and injects `SPOOFED_PACKAGE_NAME` / `SPOOFED_PACKAGE_SIGNATURE` manifest metadata.

## Not covered

- Credit balance and per-account quota enforced by the backend.
- Restore purchases and subscription management screens show real state.
- Play Integrity attestation.
