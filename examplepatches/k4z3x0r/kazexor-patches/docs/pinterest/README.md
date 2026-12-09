# Pinterest X0R (`com.pinterest`)

- **Verified Target Versions:** `14.46.0`, `14.45.0`, `14.44.0`, `14.41.0`, `experimental`
- **Live Patch Count:** **16 non-root policy-clean patches (1 Aurora X0R v4.0 Control Hub + 15 ad/feed/privacy/UX/system patches)**
- **Extension Module:** `extensions/pinterest/` -> `extensions/pinterest.mpe` (`PinterestSettingsActivity`, `zaxor-pinterest://settings`, 96 languages + 9 RTL, 5-mode Theme Studio, Support Center)
- **Verification & Real-APK Evidence:** Full Gradle + JUnit + AnimalSniffer Android API 26 + `portfolio_quality_gate --strict-warnings` + `support_center_gate --strict` PASS; stock `14.46.0` APK honestly documented as `APK_SOURCE_GATED` (Cloudflare/403).
- **Strict Policy & Security Boundaries:** Zero login/paywall bypasses; `MobileAdsInitProvider` safely disabled via `android:enabled="false"` (preserving `APPLICATION_ID` metadata); return hooks guarded with `ReturnHookSafety.isParamIntact()`.
- **Attributions:** `SysAdminDoc/HushPinterest`, `browzomje/browzomje-patches`, `WaggBR/Wagg13Patch_Morphe`, `ineednotitle/Proteus-Patches`, `sabopura/sabopura-morphe-patches`, `archivesteak/Quest`, `SouBryan/pinterest-morphed`, `binarymend/morphe-patches`, `Mubelotix/my-morphe-patches` (GPL-3.0 / MIT).
