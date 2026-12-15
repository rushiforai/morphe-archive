# OmeTV client-side filter

Supported target: `omegle.tv`, version name/code 605120, arm64, min SDK 32.

The BeginDialog receive path calls Filter.decide after storing reported gender and before normal video setup. Accepted matches continue unchanged. Rejected matches use the app's ordinary Next method; duplicate rejected pair IDs are consumed once. Unknown metadata uses Stop. There is no artificial skip budget, concurrent matching, entitlement change, or bad-connection filter.

The shared Compose settings column gains a row after Language. A tiny adapter implements this build's obfuscated Function0 and returns its existing Unit singleton. `stubs/` contains only compile-time signatures; these must never be bundled. Both relevant activities initialize the helper using range invokes for high parameter registers.

Preferences are private to the app (`jb_client_filters`: `gender`, `skip_toasts`). Reads/writes use a serial executor; updates take effect immediately and a revision guard protects edits against a delayed initial read. Skip toasts run on the main thread and are rate-limited.

## Validation

The manually patched implementation passed on-device selection, toast, restart-persistence, duplicate and unknown-metadata tests. The user confirmed live matching. The Android-ready bundle passed CI compilation, Morphe Desktop unique-fingerprint validation and actual-APK regression checks: four original classes changed, the callback/helper were added, target signature stubs were absent and all unrelated original classes were preserved. Actual reboot persistence and network fault attribution remain unverified.

`tests/FilterSelfTest.java` runs against a patched APK through Android app_process/DexClassLoader without initiating matches. Compile with android.jar, dex with D8, then run with the patched APK path and a writable optimized-dex directory as arguments. It checks the decision policy for every mode, duplicates and unknown metadata.

`tools/verify_ometv_patch.py` checks original/patched baksmali output directories (combine or nest all DEX disassemblies). It checks hooks, target class uniqueness and stub preservation. Morphe Desktop validation must additionally report success; compilation alone does not establish runtime correctness.
