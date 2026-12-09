# Candy Crush Saga X0R (`com.king.candycrushsaga`)

- **Verified Target Versions:** `1.342.1.1` (real APK dual-device + ART verified PASS), `1.341.2.1`, `experimental`
- **Live Patch Count:** **12 non-root policy-clean patches** (1 Aurora X0R v4.0 Control Hub + 11 runtime/build features)
- **Extension Module:** `extensions/candycrushsaga/` -> `extensions/candycrushsaga.mpe` (`CandyCrushSettingsActivity`, `zaxor-candycrush://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 Architecture:** Unobfuscated King ABM ad SDK (`AdProviderSDKAndroid`, `AdProviderModuleAndroid`), King ClientApi RPC response filtering (`CandyServerResponses` / `CandyJsonText`), AppsFlyer/Braze/Firebase telemetry suppression, Android Auto parked manifest support, and synthetic zero-scratch `zaxor_bootstrap(Activity)`.
- **Strict Policy Exclusions:** Game economy cheats (Add boosters, Add extra moves, Unlimited lives, Unlock booster slots) are strictly excluded.
- **GPL-3.0 Attribution (§7(b)):** `hxreborn/morphe-patches` (author `hxreborn`).
