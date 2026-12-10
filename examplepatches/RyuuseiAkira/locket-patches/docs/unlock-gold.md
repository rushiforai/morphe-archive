# Unlock Gold

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1` (version code `632`, universal `.apkm`)
- **Runtime:** React Native Hermes bytecode (`assets/index.android.bundle`, HBC v96) + `LocketPatchesRuntime`

## Mechanism

1. **Signature spoofing (`spoofSignaturePatch`):**
   Locket's Firebase Auth, Firebase Remote Config, and Play Services clients inspect `PackageManager.getPackageInfo` / `SigningInfo` to populate `X-Android-Package` and `X-Android-Cert`. Depending on `spoofSignaturePatch` preserves the original Play Store certificate hash so login and remote config requests continue working after re-signing.

2. **Hermes HBC v96 runtime-guarded overrides (`HermesHbc96`):**
   - Guards `androidGoldSubscriptionOverride` via `GuardWithRNFBConfig` reading `global.nativeModuleProxy.RNFBConfigModule.android_gold_subscription_override` (`true` when active, falling through to stock Remote Config when toggled off or paused in **Akira Patches** settings).
   - Guards `GoldSubscriptionWatcher` (`null` when active) so Locket does not reset your custom Gold App Icon, Widget Frame, or Camera Theme back to Default on cold start.
   - Guards `androidYearOfTheHorseIconEnabled` (`true` when active) to unlock the hidden seasonal **Year of the Horse** app icon.
   - Recomputes the trailing 20-byte SHA-1 footer over `bytes[0 .. size - 20)`.

## Client / Server Scope

- **Client-side unlocked:** Local subscription override gate (`androidGoldSubscriptionOverride`) and Gold UI/client features controlled by that override.
- **Server-controlled:** Backend entitlement validation, receipt verification, and server-enforced API limits remain governed by Locket's servers.
