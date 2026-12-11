# KazeXor Sovereign — Engineering Decisions Log (`DECISIONS.md`)

## D01 — Focused 4-App Clean-Room Portfolio (Retained & Reinforced)
- **Decision:** Keep the focused 4-application portfolio (**Zalo** 141p, **Locket Widget** 132p, **Netflix** 71p, **Google Photos** 34p = **378 patches**) and do NOT restore any of the 45 previously retired/overlapping apps (including Gboard, CapCut, Chess.com, Discord, Facebook, Instagram, Messenger, Spotify, TikTok, etc.).
- **Rationale:** Satisfies Morphe administrator originality and anti-fragmentation requirements while concentrating deep clean-room engineering (`shared-ui/` Aurora X0R v4.0, per-app declarative policy kernels, `libkxguard.so`, zero R8 pins, 0/378 exact patch-name collisions).

## D02 — Eliminate Remaining Hardcoded R8 Class Pins (`SearchRecentContactsGridPatch`)
- **Decision:** Replace the repository's final 5 hardcoded R8 class pins (`Lecl;`, `Lun1;`, `Llvb;`, `Lwub;`, `Lytb;`) in `SearchRecentContactsGridPatch.kt` with 100% structural resolution anchored on resource names (`global_search_tab_contact_prestate_contact`, `layout_global_search_contact_horizontal_item`) and RecyclerView/adapter bytecode patterns, scoping `submitList` strictly to the matched section branch.
- **Rationale:** Eliminates fragile version-locked obfuscated class names and resolves the live Zalo `26.12.01` `Collection contains more than one matching element` crash.

## D03 — Fix All 5 Live Zalo `26.12.01` Real-APK Failures
- **Decision:** Constrain `ZaloMessagesBoxAnchor.BoxRowBuilderFingerprint` parameters (fixing `Hide Business inbox folder` & `Hide Media inbox folder`), disambiguate R8-merged `()Lorg/json/JSONObject;` and remove Smali descriptor commas in `UnlimitedQuickMessagesPatch.kt`, walk full superclass chain (`Lhx0;` -> `Lge1;` -> `Lddc;`) in `ChatAvatarCometPatch.kt`, and adopt zero-clobber `beginRowDraw`/`drawActiveRowAvatarAndRestore`.
- **Verification:** Zalo `26.12.01` real-APK `--validate` jumped from `136/141` (`5` failed) to **`141/141` (`0` failed)**, and 131-patch Clone passed Android 15 ART `art_verify_gate.py` + cold start with `0` fatal exceptions.

## D04 — Google Photos Issue #66: Fix Local MicroG-RE Phenotype/MDD Routing & Communicate Server-Side Boundary Honestly
- **Decision:**
  1. Route all 28 verified MicroG-RE `.service.START` / intent actions in `PhotosPatchKernel.MicroGRouteTable` (`phenotype.service.START`, `mdd.service.START`, `auth.service.START`, `ModuleInstallService.START`, etc.) while preserving AIDL interface descriptors (`IPhenotypeService`), broadcast action `com.google.android.gms.phenotype.UPDATE`, and registration prefixes.
  2. Strip stock GMS signature permission `com.google.android.gms.permission.PHENOTYPE_UPDATE_BROADCAST` on receivers under `photosGmsCoreSupportPatch` and preserve `"com.google.android.apps.photos"` in `PhenotypeFlagCommitter` + all 6 Persephone MDD populators under Clone.
  3. Add bounded once-per-boot `PhotosRuntime.scheduleMicroGPhenotypeBootstrap(app)` (2.5s delay) so both standard and Clone MicroG-RE installs auto-sync `com.google.android.apps.photos.phenotype.xml` (`218,169` bytes, `2,445` live Heterodyne flags verified on Android 15).
  4. Update `NOTICE` and `PhotosMicroGNotice.java` to accurately describe `PhotosDeviceProfileEngine` and MicroG-RE Phenotype/MDD boundaries.
  5. Do **NOT** fabricate `Portrait blur (0 MB)` download success or inject hardcoded/bypassed Google model URLs; transparently explain on Issue `#66` that Google's Heterodyne server still omits flags `3016` (`portrait_segmenter`) and `3019` (`portrait_preprocessed_image`) from flag `3015` under MicroG-RE `7.5.0`'s device profile.

## D05 — Dev Branch Governance & 24–48h Observation Period
- **Decision:** Keep all new commits strictly targeting `dev`. Do NOT force-push `main`, do NOT repeat the historical one-time `dev` reset (clean development has already resumed and `v1.99.0` shipped cleanly via PR `#70`), and hold our new `v1.99.1-dev.1` pre-release in `AWAITING_STABLE_VALIDATION` for the Morphe-recommended 24–48 hour observation window before promoting the automatic `dev -> main` PR.
