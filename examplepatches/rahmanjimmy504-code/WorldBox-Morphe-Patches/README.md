# WorldBox Morphe Patches

Morphe patches for **WorldBox - Sandbox God Sim** (`com.mkarpenko.worldbox`),
published as its own bundle/repository. In Morphe Manager, add this
repository as a source, or use the direct bundle JSON URL:

- WorldBox bundle JSON: `https://raw.githubusercontent.com/rahmanjimmy504-code/WorldBox-Morphe-Patches/main/patches-bundle.json`

## Status — what 0.51.4 allows (and what it doesn't)

Analysis of the WorldBox 0.51.4 (725) APKM bundle (base + arm64/armv7 splits,
190,320,343 bytes, SHA-256 `62db0491bcdac06e52af9be60aab848178f13a9d6059e8878b72e78b1bec2373`):

- **Unity IL2CPP build**: `libil2cpp.so` + `global-metadata.dat` (12.9 MB;
  note its header does not carry the standard IL2CPP magic, though the
  string heap is readable). Gameplay and the premium entitlement check
  (`PremiumElementsChecker`, `PremiumWindow`, `PurchaseListener` in C#) are
  native — a smali patch cannot flip the real premium flag.
- **Billing/ads are Java**: Unity IAP (Google Play) over an unobfuscated
  `BillingClientImpl`, plus a Java mediation stack (LevelPlay, Unity Ads,
  AppLovin MAX, InMobi, AdMob). Those layers are patchable.

Two patches ship against this, both pinned to **0.51.4** and best-effort per
hook (a hook whose target is missing in a build is skipped):

### Premium unlock (experimental — may not take effect)

Fakes ownership at the Play Billing layer: `launchBillingFlow` returns OK,
acknowledge/consume reply OK, `Purchase` getters report owned purchases, and
fabricated purchases (candidate SKUs: `premium`, `no_ads`, `remove_ads`,
`premium_unlock`, `unlock_premium`, and full-package forms) are prepended to
the purchase list inside Unity Purchasing's
`PurchasesResponseListenerProxy.onQueryPurchasesResponse` — the exact point
where restored purchases enter C#.

Register note: WorldBox's `BillingClientImpl.queryPurchasesAsync` is a
3-register delegate with zero locals, too starved to build fake purchases in
directly (the BitLife approach) — hence the proxy injection point.

**Caveat:** the proxy forwards each purchase's original JSON + signature to
C#. If WorldBox validates Google Play receipt signatures natively, the fake
purchases are rejected and premium stays locked. Device testing decides; if
validation blocks it, the fallback is a native IL2CPP mod (WBoxLoader-style),
which is a separate project.

### No ads

Neuters the public load/show entry points of Unity Ads, LevelPlay
interstitial/rewarded/banner, AdMob, AppLovin MAX and InMobi, so no ad is
loaded or presented. Mediation-adapter networks are covered transitively.
(If premium unlocks, ads usually disappear through the game's own flag too;
this patch covers the case where it doesn't.)

## Building

```bash
./gradlew buildAndroid generatePatchesList
```

## Releasing

`.github/workflows/worldbox.yml`: pushes/PRs touching the build files only
verify the build. Publishing is manual (`workflow_dispatch`, optional version
input; default is `version` in `gradle.properties`). The workflow builds the
bundle, creates the `v<version>` GitHub release with the `.mpp` asset, and
commits the updated `patches-bundle.json` / `patches-list.json` (`[skip ci]`).

Pinned to WorldBox **0.51.4** — other versions are untested (hook targets are
verified against this build's dex).
