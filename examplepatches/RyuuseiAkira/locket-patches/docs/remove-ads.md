# Remove ads

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed version:** `1.247.1` (version code `632`)
- **Runtime:** React Native Hermes bytecode (`assets/index.android.bundle`, HBC v96) + Dalvik bytecode (`classes*.dex`)

## Mechanism

Rewrites client-side ad configuration and eligibility checks in `assets/index.android.bundle` via [`HbcMutations`](../patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcMutations.kt) and prevents native Nimbus ad SDK initialization:

1. `androidHistoryAdsEnabled` (`getBoolean("android_history_ads_enabled")`) -> `LoadConstFalse; Ret; Unreachable` (`false`)
2. `androidHistoryAdsReportingEnabled` (`getBoolean("android_history_ads_reporting_enabled")`) -> `LoadConstFalse; Ret; Unreachable` (`false`)
3. `isUserEligibleForAds` (`historyAdsEarliestLegalNoticeDate`) -> early return `LoadConstFalse r0; Ret r0` (`false`)
4. `Lcom/locket/Locket/Ads/NimbusAdsModule;->initialize()V` -> returns early (`return-void`) so the Nimbus SDK is never initialized at React Native startup.

Depends on `spoofSignaturePatch` so Firebase Auth and Remote Config stay functional on re-signed builds.
