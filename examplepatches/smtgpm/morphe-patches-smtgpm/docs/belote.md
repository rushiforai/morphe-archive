# Belote.com patches: technical notes

Tested: **Belote.com 2.12.9 (versionCode 2216), arm64-v8a**; newer versions are resolved by name, package `com.gameduell.mobile.belote`.
Input is the Play Store split set (`base.apk` + `split_config.arm64_v8a.apk`) as an `.apkm`.

| Item | Value |
|---|---|
| Signer certificate SHA-256 | `bf4878918606c0d31601400aea006f25ec223ca0eacf219ad5ac67d510d51e93` |
| Signer certificate SHA-1 (MicroG spoofing) | `8be911a94d207f9ae65d4e25ecc872748eec3dd5` |
| `lib/arm64-v8a/libil2cpp.so` SHA-256 | `47d5c37ff848231a98e6a0a2400f5f3d28f54d6525fbed8c03ac36554c1240b1` |
| Engine | Unity 2022.3.62f2, IL2CPP, metadata v31 (not encrypted) |

There is no PairIP and no Play Integrity check. `libsigner.so` belongs to the Adjust SDK and does
not check the APK.

## Patches

| Patch | Source | How | Tested |
|---|---|---|---|
| Claim daily wheel automatically (claim) | `dailybonus/ClaimDailyWheelPatch.kt` | Hooks after `MenuUIViewController.Show(bool)` and `RefreshDailyBonus`. Once per launch they call `ActivityBonusManager.Claim(4, slot, "WHEEL", null, onError)` (the wheel's own request, the server picks the reward slot), then `InventoryManager.FetchServerData`. A hook after `MenuUIViewController.RefreshShop` puts the previous value back on the chip counter (`VirtualCurrencyUIElement`) and calls its `AnimateAmount(new, 0.5 s)`, the income count-up used after games, so the claim is visible. `onError` is a real `System.Action` built through the exported IL2CPP API, because the game calls it without a null check. | Emulator: claim granted, counter 2000 → 2100, wheel never opened. Phone: installed. |
| Claim daily wheel automatically (opened wheel) | `dailybonus/ClaimDailyWheelPatch.kt` | Hooks after `FortuneWheelUIViewController.Show` (→ `OnFreeClicked`), `OnFreeSpinCompleted` (→ `OnCollectFreeClicked`) and `<CollectFree>b__55_0` (→ `OnCloseClicked`). | Emulator: spin granted, chips collected, wheel closed. |
| Open packs automatically (auto open) | `collections/OpenPacksPatch.kt` | `CollectionManager.IsDebugAutoPackOpeningActive` returns true, and the debug delay goes from 3.0 s to 0.25 s. The same flag makes `AlbumCompleteAnimation`/`CollectionCompleteAnimation` continue on their own. | Phone: 9 packs opened in a row. |
| Open packs automatically (fast) | `collections/OpenPacksPatch.kt` | Zeroes the `WaitForSeconds` of `<ShowPackOpening>d__19`, `<ShowGrantedItems>d__19` (0.35 s per card), `<ContAnim>d__22` and the album hand-over `<DistributePackRewards>d__32` (including the 1 s before the next pack). Card flights go from 0.5 s to 0.125 s. The star pack flow (duplicates exchange) gets the same: `CollectionDuplicatesUIView` `<ShowRewards>d__53` and `<AnimateNewPacksToIcon>d__59` (pack flight 0.6 s → 0.125 s) and `CollectionDuplicatesUIViewController` `<ContAnim>d__39`. The packs' own Animator clips still play. | Phone: normal packs. Star pack waits added afterwards. |
| Remove full-screen ads | `ad/RemoveAdsPatch.kt` | `InterstitialAdTask.Load` returns immediately, so no interstitial is requested anywhere. In this version the only placement is before Solo (training) games, and `MenuUIViewController.OnTableTileTraining` also always takes its "no ad loaded" branch. Rewarded videos (opt-in) are unchanged. | Emulator: Solo game started directly, no ad activity. |
| Fast startup on VPN | `misc/network/FastStartupPatch.kt` | `assets/aa/settings.json`: `m_CatalogRequestsTimeout` 0 (none) → 10 s, `m_maxConcurrentWebRequests` 500 → 8. Startup waits in `Belote.AssetManager.Initialize` for the album catalogs on the CDN, which could stall for minutes behind a VPN.  Hook `asset_init_step` on `StartupSpi.<AssetManagerInitialize>d__*.MoveNext`: when the online `AssetManagerInitializeProcess.Execute` set the closure's `isError` (download of `assetManager-*.xml` failed), the coroutine is restarted once with `online` false, i.e. `ExecuteOffline` with the config bundled in the APK, instead of the "cannot sync" error and a full startup restart. | Phone behind VPN: catalog step 2 s (was a hang). Emulator without VPN: ~1 s. |
| MicroG-RE support | `misc/gms/MicroGSupportPatch.kt` | Same string transform as the official GmsCore patch for the `com.google` account type, the GMS package, `*.START` service actions, sign-in intents and authorities. Adds MicroG-RE spoofing metadata with the original signer. `isGooglePlayServicesAvailable` returns 0 and `ensurePlayServicesAvailable` returns early. c2dm/FCM push is left alone. | Phone: Google login works. |
| Rotate in both landscape directions | `misc/orientation/RotateLandscapePatch.kt` | The manifest already allows both landscape directions (`userLandscape`), but the Unity engine requests a fixed landscape through `Activity.setRequestedOrientation` (over JNI). A new `setRequestedOrientation(int)` override in `BeloteActivity` turns `LANDSCAPE` (0) and `REVERSE_LANDSCAPE` (8) into `SENSOR_LANDSCAPE` (6). | Emulator: requested orientation `SENSOR_LANDSCAPE`, display follows a flipped accelerometer (90° ↔ 270°). Control without the patch: `LANDSCAPE`, stays at 90°. |
| Claim missions automatically | `missions/ClaimMissionsPatch.kt` | Hooks after both `MissionManager.OnNotificationManagerMessage` overloads, which write the progress the server sends during a game into `<Missions>` (`MissionModel[]`, built with `ToArray`: 64-bit length at `+0x18`, elements from `+0x20`; `+0x10` → `GraphQlMissionModel`: claimed `+0x10`, goal `+0x1c`, id `+0x28`, progress `+0x30`). Every finished, unclaimed mission is claimed with `MissionManager.ClaimMission(id)` and marked claimed locally to avoid a duplicate request. The reply's handlers only reload the missions and fire signals (no popup). The same check runs after `UpdateDataMissions` (mission list loaded at launch or after a claim) for missions finished earlier. First version read the array as a `List` and never claimed anything. | Emulator: no crash; the guest account has no missions, so the claim path is untested. |
| Fast game end | `game/FastGameEndPatch.kt` | `GameViewController` `<GameEndDelayed>d__26` waits 1 s before the table resets and `GameManager.OnGameEnded` lets the result show. The wait is set to 0. The last round's score overlay still plays. Not changed: the team-match ("play again with your partner") countdown on the result screen, which is coordinated with the partner through the server. | Emulator Solo game: no crash, result shown. Time saved not measured against a control. |
| Keep the game connection in the background | `game/KeepConnectionPatch.kt`, extension `KeepConnectionPatch.java` / `KeepConnectionService.java` | A few seconds after another app comes to the front, Android 14 freezes the cached process (`do_freezer_trap`), network threads included, so the server drops the table WebSocket; back in the game `GameServer.ClosedWithError` retries once and `Kicked(7)` after 30 s. `UnityPlayer.onPause` starts a `specialUse` foreground service with a notification for up to 5 min (stopped in `onResume`), so the process is not frozen. Unity pauses and resumes as usual: deferring its pause left the game frozen on return on a real phone (the surface is recreated and needs the resume). | Emulator, menu, 70 s in the background: process not frozen (`do_epoll_wait`), sockets still established. Not yet tested in an online game. |

### Hidden dependency: re-signing fix

`shared/ResignFixPatch.kt` is applied with every patch. Login with Amazon checks its API key
against the signing certificate, so in a re-signed APK `LoginWithAmazon.logout` throws
"Invalid API Key" when "Play as guest" is pressed, and the startup flow restarts forever. The fix
reports a successful sign-out instead (nobody can be signed in to Amazon with the new signature).

## Native code

Nothing is tied to one game version: every native patch finds its targets by **name**, from
[`targets.txt`](../patches/src/main/resources/belote/targets.txt), at patch time.

- `shared/il2cpp/` reads `libil2cpp.so` (ELF, relocations, exports) and `global-metadata.dat`
  (IL2CPP metadata v29/v31), and resolves each target: method addresses (method token →
  CodeGenModule method pointers), field offsets (metadata registration), lazy-init flags,
  hook sites, and instruction edits found by pattern (a float literal loaded into a register,
  a `movz` of a float, the conditional branch after a call).
- `shared/NativeLibrary.kt` resolves everything once (`resolveTargetsPatch`), then each patch
  installs its hooks (`installHooks`) or edit group (`applyEditGroup`). Every edit checks the
  original instruction first; a missing target stops only the patches that need it, with the reason.
- `tools/belote_targets.py` is the same resolver in Python, and `tools/check_update.py` runs it
  on a new game version. See [UPDATING.md](UPDATING.md).

[`native/belote`](../native/belote) holds the hook payload:

- `hooks.c`: the hooks, freestanding C. It reaches the game only through `belote_table`: one
  slot per `method`/`export`/`flag`/`field`/`const` line of `targets.txt`, filled at patch time
  (addresses relative to their slot, offsets as numbers). Field offsets therefore follow updates too.
- `build.py`: generates the table and the trampolines (`orig_<id>`, two words written at patch
  time: the hooked method's first instruction, then a branch back to the second) from
  `targets.txt`, compiles position-independent code (`-fPIC -mcmodel=tiny`, hidden symbols, no
  `adrp`), links it at two different addresses and refuses it unless the bytes are identical.
  It regenerates `shared/NativeData.kt`. Needs `clang-18` and `ld.lld`.

The payload is compiled with normal floating-point registers: game methods take `float` arguments
in `s0`–`s7` (a soft-float build passed `0.5f` as a pointer and crashed).

The cave is `StartupManagerFsmWeb::DefineFsm`, the startup flow of the WebGL build that never runs
on Android; the payload goes at its first 8-byte aligned address. Its lazy-init flag byte (`.bss`)
stores the daily claim state. IL2CPP calls are `(this, args..., MethodInfo*)` and the hooks pass
`null` for `MethodInfo*`.

For 2.12.9 the resolver reproduces exactly the addresses, field offsets and 38 instruction edits
that were found by hand; nothing outside the cave and the 9 hook sites differs from the earlier
fixed-address build.

## Notes on IL2CPP

Metadata usage slots are pointers to `TypeInfo` variables (two dereferences to reach the class).
String literal usages are encoded as `(5 << 29) | (index << 1) | 1` before first use. Fields of a
generic base class have no offset in the metadata registration; `const` lines keep them, checked
against the code of a method that reads them.

## Installing

The patched APK has a different signature, so the original must be uninstalled first. Link the
game account to Google or Facebook before doing that. Later builds signed with the same key
install over the patched one and keep the data.
