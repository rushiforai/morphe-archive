# Engineering Checkpoint — Google Photos 8.4.0.1038368332 Deep Structural Upgrade

- **Date:** 2026-12-12
- **Target APK:** `com.google.android.apps.photos` `8.4.0.1038368332` (`versionCode=52841751`, `arm64-v8a` `nodpi`, `186,824,430` bytes, SHA-256 `7ae6a0cf7006e3cb819551e151aca7d5315839938452df2abfbb130880640a2f`)
- **Backward Compatibility Retained:** `8.3.0.1035852144` + experimental wildcard

## Root Causes Caught & Permanently Fixed (Zero Hardcoded R8)

1. **Media3 / ExoPlayer Structural Discovery (`Video playback speed, loop & autoplay guard` + `Disable grid video autoplay previews`):**
   - `PhotosHookEngine.ensurePhotosVideoPlaybackHooked()` previously matched `"setPlayWhenReady"`, `"setRepeatMode"`, and `"setVolume"` by literal method name, which missed silently on R8-minified `ExoPlayerImpl` (`8.4.0` `Litl;`).
   - Upgraded to pure structural Media3 opcode/constant discovery (`setPlayWhenReady` delegates `(Z)V -> (ZI)V` with `USER_REQUEST=1`; `setRepeatMode` sends `MSG_SET_REPEAT_MODE=11` & `EVENT_REPEAT_MODE_CHANGED=8`; `setVolume` sends `MSG_SET_VOLUME=32` & `EVENT_VOLUME_CHANGED=22`) with hard `PatchException` invariant.
   - Extended `photos_exo_bridge` to 5 fields (`paramsClass|setParams|setRepeat|setVolume|setPlayWhenReady`) and fixed `PhotosVideoPlaybackController.pauseActiveVideoForHeadphoneDisconnect()` to invoke the resolved minified method.
   - Verified in patched `8.4.0` DEX: `photos_exo_bridge=icq|aF|aH|aO|aE`, `onExoSetPlayWhenReady` injected at `Litl;->aE(Z)V`.

2. **Real `BackupQueue` + `QueueItem` Filter (`4K video upload cap & smart backup filter` + `Charging-only, battery & anti-roaming backup guard`):**
   - Previous `ensurePhotosBackupQueueHooked()` searched for `(String)Z` predicates containing exact `"BackupQueue"`/`"BackupUpload"`/`"backup_item"`, returning `0` hits on `8.4.0`.
   - Upgraded to structurally discover `BackupQueue` (`<clinit>` `"BackupQueue"` + `"BackupQueue.hasItems"` + cursor decoder `"dedup_key"`/`"size_bytes"`/`"upload_attempt_count"`) and `QueueItem` (`toString()` `"QueueItem{dedupKey: "`/`", contentUri: "`/`", isImage: "`), extracting exact `isImage|sizeBytes|contentUri` fields (`f|d|b` on `8.4.0`) with hard `PatchException` guards.
   - Wired `PhotosHooks.filterBackupQueueList(List<?>)` (via `AuroraReflectCache.findField`) onto all `BackupQueue` `List<QueueItem>` batch loaders (`q` & `c` on `8.4.0`) and `shouldDeferBackupByPowerOrNetwork` onto `BackupQueue.hasItems` (`i` on `8.4.0`).

3. **`Customize bottom navigation tabs` on `8.4.0` Floating M3 Pill & Classic TabBar:**
   - Added real `8.4.0` resource IDs (`tab_aura`, `tab_creations`, `tab_updates_hub`, `search_destination`, `search_fab`, `tab_collections`) to `KNOWN_BOTTOM_NAV_TAB_RESOURCES` with hard `PatchException` guard.
   - Upgraded `PhotosBottomNavController` to recognize `TabBarButtonsLayout`, `FloatingTabBarLayout`, `id/floating_tab_bar_buttons_layout`, sibling `id/search_fab`, and `OWNED_HIDDEN_TABS` tracking so Google Photos' own `GONE` tabs (e.g. `tab_spatial`) are never un-hidden.

4. **`Hide AI & Gemini tools` `1d` AuraTab Shortcuts & `8.4.0` AI Promo Words:**
   - Added structural `8.4.0` AuraTab `"fallback_section_tools"` `List` constructor interception (`Lton;->a` on `8.4.0`, keeping `8.3.0` fallback) with hard `PatchException` guard.
   - Upgraded `PhotosHooks.hasAnyIntField` to inspect 1-hop nested non-JDK title wrappers (`Ltho; -> Lthz;.a`) and expanded `AI_PROMO_WORDS` (`aura_tab`, `auratab`, `veo`, `nano_banana`, `me_meme`, `poptart`).

5. **Hybrid 4K+AI Hard Assertions + Cast/Memories `8.4.0` IDs + CI Feature Gap Sync:**
   - Added hard `PatchException` assertions on `PixelGeneration` enum/provider & `aiBuildOverrideClasses`.
   - Added `action_bar_cast` to `PhotosWindowController.isCastButtonCandidate` and `gridhighlights_carousel` to `isMemoriesCarouselCandidate`.
   - Synced stale `com.netflix.mediaclient` names (`30 -> 71`) in `docs/FEATURE_GAP_MATRIX.json` so `feature_gap_gate.py --strict` passes cleanly repo-wide.

## Verification Evidence
- `:extensions:photos:test` (`89/89` PASS), `:patches:test` (`141/141` PASS), `:patches:checkAndroidApi` (API 26 PASS), `:patches:buildAndroid` PASS.
- Morphe CLI `v2.7.0 --validate`: `36/36` all patches PASS (`39.2s`), `32/32` Recommended PASS (`24.7s`), `dexdump -c` `12/12` DEX `TOTAL_DEX_ERRORS=0`.
- Physical device `49d8c506` (`Xiaomi 22081212G`, Android 15 / API 35, `/system/bin/su` present): `apksigner` v2/v3 PASS, `ART verify` PASS, Cold launch `527 ms`, live `zaxor-photos://settings` Hub render `HUB_RENDERED=True` (`PID 21431`), non-exported `SecurityException` guard PASS, `FATAL_OR_LINKAGE_HITS=0`, QA clone cleanly uninstalled.
