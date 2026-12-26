# PatchLab Repository Audit & Baseline

- **Repository:** `https://github.com/stivencop-lab/PatchLab`
- **Base Commit:** `ad44bd9` (Release `v0.16.0`, `main`)
- **Feature Branch:** `feature/obsidian-advanced`
- **Morphe Patcher:** `2.4.0` (`app.morphe.patches` Gradle plugin `2.1.1`, Manager floor `2.6.0`, Kotlin `2.4.21`, Gradle `9.9.1`, JDK 21)
- **Existing Apps Preserved Untouched (Zero Regression):** Ditu (7), TV Colombia Play (3), ViX (11), YouTube (19) = 40 existing patches + **56 new Obsidian patches** (1 core + 55 selectable) = **96 total patches**.
- **Core Utilities Audited & Reused:**
  - `AppCompatibilities.kt` — Added `AppCompatibilities.obsidian()` with exact `md.obsidian`, `1.15.1`, `versionCode=404`, `minSdk=23`, `ApkFileType.XAPK`, and verified signer SHA-256.
  - `CheckedInstructions.kt`, `BytecodeUtils.kt` — Used for strict register-checked Smali injection.
  - `ExtensionSmaliCheck.kt` — Extended to validate `obsidianExtensionDex` alongside all 8 YouTube DEX extensions (`rc=0`).
  - `PatchListGenerator.kt` & `.github/scripts/generate_patches_readme.py` — Executed to regenerate `patches-list.json`, `README.md`, and `PATCHES.md`.
