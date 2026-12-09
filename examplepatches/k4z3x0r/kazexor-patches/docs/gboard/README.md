# Gboard X0R (`com.google.android.inputmethod.latin`)

- **Verified Target Version:** `18.8.3.1022711984-release-arm64-v8a` (`versionCode 176125038`, 4 DEX)
- **Live Patch Count:** **38 non-root patches** (1 Aurora X0R v3.5 Control Hub + 37 runtime/build features)
- **Extension Module:** `extensions/gboard/` -> `extensions/gboard.mpe` (`GboardSettingsActivity`, `zaxor-gboard://settings`, 53 languages + 4 RTL, 5-mode Theme Studio, Support Center)
- **Zero-R8 Architecture:** Dynamic Phenotype flag interceptor resolves the obfuscated flag class structurally via `<init>(String, Class)V` + `"Invalid flag: "` without hardcoding any R8 class/method descriptors.
- **Verification:** `:extensions:gboard:testDebugUnitTest`, `GboardExtensionSyncTest`, `ExtensionBridgeVerificationTest`, `:patches:checkAndroidApi` (API 26+), live APK patch (`33/33` applied, `apksigner RC=0`, `dexdump 6/6 PASS`).
- **GPL-3.0 Attributions:** `jasonwu1994/Gboard-patches`, `havaem/Gboard-patches`, `johninnld/nl-morphe-patches`, `JZ6/Flexboard`, `kveld9/kveld-morphe-patches`, `ImNoammm/Noams-Morphe-Patches`, `lokesh-sparrow/loki-patches`, `Akshayykadam/PixelBoard`, `muhib-karim/Rambler-Bangla`, `vortexnode/GboardSamsung`, `bin0culars/bin0culars-patches`, `abotmaker/gboard-rambler-enhancements`, `JacksonJones2003/immersive-keyboard-patches`, `leverageinventions/GboardTweaks`.
