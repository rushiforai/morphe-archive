# Third-Party Notices & License Compliance — Messenger X0R (`kazexor-patches`)

`kazexor-patches` is distributed under **GNU General Public License v3.0 (GPL-3.0)**.
In compliance with Morphe Section 7(c) Project Name Restriction, this suite is branded strictly as **Messenger X0R / KazeXor Patches** (never using the Morphe name in product branding).

## Upstream Research & GPL-3.0 / MIT Attributions

1. **SysAdminDoc/HushMessenger** (`v0.32.0`, GPL-3.0)
   - Repository: https://github.com/SysAdminDoc/HushMessenger
   - Adapted/studied concepts: Meta shared permission coexistence strategy, `PackageSignersFingerprint` / `FbnsPackageCheckFingerprint` / Threads & Instagram family link trust restoration (`RestoreTrustPatch`, derived from Hushfacebook / Andrew Liang `morphe-patches`), Redex string-table decoding, plugin composite kill-switch sentinel preservation, `DefaultMediaTranscoder` original photo/video passthrough and xHE-AAC audio fix, `AppearOffline` 4-surface outbound presence cloak, `NewMessageNotification` local message logging, `NotesCreationFragment` character limit, `OverScrollActionBehavior` disappearing swipe guard, `Analytics2`/`XAnalytics`/`LatStatusJob`/`inbox2_vr`/`fb_ads_fine_grained_dwell`/`/mqtt_health_stats`/`GET_PHONE_ID` tracking blockers, `HeroPlayerSetting`/Groot TextureView chat-head video fix, and local read-state comparison seam (`ThreadSummary` unread `cmp-long` + community `A0N` early return, DiffUtil settling window, live MSYS/ModularSync inbox supplier refresh, and `UnreadInboxItemsCalculator` debounced badge recount).
   - Major `kazexor-patches` improvements: Eliminated all 20-versionCode hard locks, eliminated ~130 hardcoded `LX/*` class profile pins, eliminated all 25 hardcoded 64-bit MobileConfig IDs, eliminated whole-APK `Context.getColor` / integer bit-pattern rewriting (fixing CPU spin #320), added lock-free volatile preference caching, added null-safety guards on injected hooks, fixed `M4aAppComponentFactory` cold-start splash hijacking for `MessengerSettingsActivity`, restored Inbox Ads filtering on Messenger 589+, and added bilingual VI/EN `Messenger X0R` Control Hub with live search, conflict guards, and JSON backup/restore.

2. **RookieEnough/De-Vanced** (GPL-3.0, incorporating ReVanced lineage)
   - Repository: https://github.com/RookieEnough/De-Vanced
   - Adapted/studied techniques: Dynamic Meta AI MobileConfig 7-digit prefix extraction (`SearchAiagentImplementationsKillSwitch` + `MobileConfigUnsafeContext`), `GetInAppBrowserSkipReasonFingerprint` (`no_capability`, `user_prefers_external`), `CreateInboxSubTabsFingerprint` (`InboxSubtabsItemSupplierImplementation$onSubscribe$1`), `ConversationTypingContext$sendActiveStateRunnable$1`, and `FriendsInboxUnitKillSwitch`.
   - Improvements: Converted static permanent returns into live runtime-toggleable hooks with Master Pause & Safe Mode support.

3. **YMGPwcca/FacebookGoodies** (Apache-2.0 — independent public reference only; no source code copied)
   - Repository: https://github.com/YMGPwcca/FacebookGoodies
   - Studied concepts: Messenger 588/589 `ThreadListItemSupplierImplementation` + `ThreadSummary.AdContextData` sponsored inbox row filtering and E2EE `SHIMThreadWriterQuery.nativeSHIMTransportHybridThreadMarkThreadRead` read-receipt path.
   - Improvements: Implemented clean-room as pure non-root Morphe bytecode patching with dynamic field-type reflection (zero Xposed/LSPosed requirement, zero hardcoded `X.*` class maps).

4. **mnhqngl/quang-patches** (GPL-3.0)
   - Repository: https://github.com/mnhqngl/quang-patches
   - Adapted techniques: `GooglePhotosPickerFingerprint` (`Change Photos picker package`) and `BypassMediaPickerIntentScopePatch` (`LaunchExternalMediaPickerEvent` + `SecureContextHelper` IntentScope bypass for both xapp and legacy media pickers).

5. **Prophet1218/Facebook-patches** (`v1.2.2`, GPL-3.0)
   - Repository: https://github.com/Prophet1218/Facebook-patches
   - Studied concepts: Version-independent `MainActivity` hierarchy hook (`declaredInHierarchy`) and floating translucent glass bottom tab bar styling with self-healing fallback.

6. **rushiforai/morphe-patches** (`v1.23.1`, GPL-3.0)
   - Repository: https://github.com/rushiforai/morphe-patches
   - Studied concepts: `ActivityManager.isLowRamDevice()` Chat Heads gate and screenshot observer anchors; avoided its live-DOM manifest bug, empty `HideInboxAdsPatch`, and hardcoded instruction indices.

7. **C10udburst/MessengerEx** (MIT)
   - Studied concept: `Analytics2` upload service class entrypoints.

8. **Just-a-lurker/messenger-morphe-patches** (GPL-3.0, Wave M)
   - Repository: https://github.com/Just-a-lurker/messenger-morphe-patches
   - Adapted concepts: `Disable Audience Network` manifest disabling (`default-state=false`) and structural zero-Redex `Remove QuickSnap` patch (`MessengerSupersetPatches.kt`).
