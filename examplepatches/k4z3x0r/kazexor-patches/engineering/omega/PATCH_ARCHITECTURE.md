# KazeXor Omega — Unified 19-Application Patch & Extension Architecture

- **Generated:** `2026-12-15T20:49:30Z`

## Architectural Layers
1. **Bytecode & Resource Patch Layer (`patches/src/main/kotlin/app/zaxor/patches/<app>/`):**
   - Structural DEX fingerprinting & `SafeMethodHook` register/lifecycle-verified bytecode transformations.
   - Smart Recommended Defaults: runtime-toggleable patches declare `default = true` in Morphe while their in-app switches default to `false` (or safe non-destructive behavior); packaging/clone/coexistence/label patches declare `default = false`.
2. **Shared Aurora UI & Runtime Foundation (`shared-ui/src/main/java/app/zaxor/aurora/`):**
   - `AuroraExclusiveSettingsEntry` (native host-Settings embedded card + `ShortcutManager` launcher shortcut; floating `X0R` pill strictly `OFF` by default across all 19 apps).
   - `AuroraReflectCache` (concurrent cached reflection; zero raw reflection in extensions).
   - `AuroraBackExitGuard`, `AuroraOemBadgeSync`, `AuroraI18n` + `AuroraMultiLangDictionary` + per-app `AuroraAppL10nGenerated` (63 full-sentence offline languages + 222-language chrome + Tofu/BiDi shields).
3. **Isolated Per-App Runtime Extensions (`extensions/<app>/` -> `<app>.mpe`):**
   - R8-minified, API-26 desugared `.mpe` DEX bundles verified at build time against Kotlin patch descriptors by `ExtensionBridgeVerificationTest` across all 19 modules.
   - Strict `isApplied(...)` / bitmask gating so unselected Morphe patches never expose dead controls in Aurora Hub.
