# Harry Potter: Hogwarts Mystery

The experimental QoL patches target Hogwarts Mystery 7.4.2 (7040200) on ARM64 and x86-64. They were ported from the 7.3.4 (7030400) edits described below. Each patch is opt-in. The original APKM also contains an ARMv7 split.

## 7.4.2 port

### Input

- File `com.tinyco.potter_7.4.2-7040200_3arch_7dpi_c7eaf5bff97c88582be9c7f7c3d1c218_apkmirror.com.apkm` (188,725,897 bytes).
- APKM SHA-256 `7f32410f0566a18f41af3b46cdcb760fca48c2c3e1c4196359ee66482452345b`.
- ARM64 `libpotter.so` SHA-256 `c82fce031a89e40db09d706f97bd70e66535d15de5a3094de61b333c816d0b15`.
- x86-64 `libpotter.so` SHA-256 `e9fdbb250c396b7f4d578d11b49bdf8cee6ed733ea9f15713019d2e7a9b58d3a`.
- The 7.3.4 reference APKM matched the SHA-256 recorded below, as did both of its 64-bit libraries.

### Method

- Each 7.3.4 edit was located in its exported function, or in the unnamed region after the nearest symbol. The function was then aligned instruction by instruction with the same symbol in 7.4.2.
- Address operands that differ between builds were normalized before comparison. These are branch targets, `adrp` pages, GOT and data `lo12` offsets, and x86-64 RIP-relative displacements. Float constants were compared by value.
- Every patched function is identical to 7.3.4, apart from relocations, before and after patching. There are two pre-existing differences that the edits do not touch:
  - a vtable slot in `CollectRewardsVC::continueReveal` (`+0x30` → `+0x38`);
  - the `GreetingType` passed by `queuePurchasableGreetingModal` (`0x21` → `0x22`).
- All ARM64 edits outside the greeting hook keep their 7.3.4 bytes at new offsets. The x86-64 float loads point to the same values in the shifted constant pool, which has the same layout:
  - 0.125 at `0x188fb78`;
  - 0.25 at `0x188f804`;
  - 0.1 at `0x188fba8`;
  - 1.0 at `0x188f660`;
  - 0.5 at `0x188f874`.
- **Greeting hook** (replaced since, see "Hide automatic paid greeting"): `tryToDisplay` was rebuilt and its enum values shifted by one. The hooked call is still the fifth of its five `showFeaturedModal` calls, with the same argument setup.
  - **ARM64:** the three 7.3.4 caves exist at the same distances from `CRYPTO_memcmp` and `sha256_block_data_order`, so only the call, the `adrp`/`add` to the IDs and the final PLT branch changed. The `.gcc_except_table` gap is now 4 bytes, so the IDs moved to the zero padding before `.text` (`0x0231b910`).
  - **x86-64:** the 7.4.2 build has no int3 or NOP run of 20 bytes or more, and the `.eh_frame` gap is 4 bytes. The unchanged instruction sequence is therefore split across ten consecutive 15-byte int3 pads after the `cocos2d::PUAffector` stubs (`0x0454c831`–`0x0454c8de`), linked by short jumps. The IDs use the 40-byte gap before `.rodata` (`0x0179e998`).

### Static and emulated checks

- The edits were applied with the same verify-then-write rule as `editPotterLibraries`. This covered all nine patches individually and together, with every `speed` and `tapMode` option (60 selections), with no original-byte mismatch and no overlapping ranges.
- The Kotlin sources were parsed independently and reproduced the reference patched libraries byte for byte.
- The former greeting hook was emulated with Unicorn from the `tryToDisplay` call site, for both ABIs and both 7.3.4 and 7.4.2. There were 223 cases per build:
  - both exact IDs;
  - three bit flips at every byte;
  - shorter and longer lengths;
  - crossovers of the two IDs;
  - short strings and unrelated messages.
- Expected behavior in those cases: the exact IDs return false with the stack and link register intact. Every other input reaches `showFeaturedModal@plt` with `x0`–`x4`/`rdi`–`r8`, callee-saved registers and the return address unchanged.
- As negative controls, the unpatched 7.4.2 library and corrupted ID data both forward the starter IDs.

### Not verified

- I tested every patch of v1.14.0 in the game on 7.4.2, except the gender change, now part of "Change character" (24 December 2026). No detailed results were recorded.
- The two starter campaign IDs come from the server. They may no longer be served in 7.4.2.
- The Gradle build was not run in the porting environment, because the Morphe plugin repositories were unreachable. The Kotlin changes only replace offsets and hex literals in the existing structure.

## Verified input (7.3.4)

- File `com.tinyco.potter_7.3.4-7030400_3arch_7dpi_ab10f870af9fe723064344403bbf2545_apkmirror.com.apkm` (185,758,000 bytes).
- APKM SHA-256 `95f7c3b7540e4b733256c0a38f17def020d0a90fd375b9f1463b637b5daa42dd`.
- Package `com.tinyco.potter`, versionName `7.3.4`, versionCode `7030400`, minSdk 28, targetSdk 36.
- All eleven APK signatures passed Android SDK 36.1.0 `apksigner verify`. The signer certificate SHA-256 is `4b214a464c7365f1317deab3b0fccecd03c051f67fa9161293fac7ed394a62af`.
- Contents comprise `base.apk`, `split_config.{arm64_v8a,armeabi_v7a,x86_64}.apk` and `split_config.{ldpi,mdpi,tvdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}.apk`. The seven DPI splits cover 120–640 dpi. There are no separate locale or asset-pack APKs in this archive. APKMirror metadata, an icon and archive signature files are also present.
- The repository's `scripts/verify_apkm.py` validated the outer archive and each inner APK. Patching used a temporary copy of the input from Windows Downloads.

| Native library | SHA-256 |
|---|---|
| ARM64 `libpotter.so` | `dbf76481e639efebd57beb2ae8c84bd74dab507e4cc029c2f1bd5dfde5c6e22e` |
| x86-64 `libpotter.so` | `dbacc390a56799093562bd356e2d7141038eb826d06813e790d1d829d55658e1` |
| ARMv7 `libpotter.so` (inventory only) | `6ff1c35ea9e6d6198736d48b59a6d84dca863ddab2c2703e3024984212a3cf35` |

Each ABI APK includes `libpotter.so` plus AppLovin, Crashlytics, AndroidX DataStore and Tapjoy native libraries. The base includes four DEX files and the built-in Cocos assets.

## Analysis and scope

Cocos2d-x and the `Bpc`/Griffin gameplay code are compiled together in `libpotter.so`. Exported C++ symbols and ARM64/x86-64 disassembly expose the game code. The Android entry point is `com.tinyco.potter.HPGameActivity`. Cocos view JSON describes buttons, text and presentation. Unity Ads in Android logs is an SDK. The archive contains neither a Unity player nor an IL2CPP gameplay library. The embedded build info reports protobuf schema version `7.3.0.0`.

- `ScenarioHandler::onActionUpdate` calls `EnergyPool::tryRemoveEnergy` and uses the original price for action and quest progress. `EnergyPool` loads and serializes the balance and countdown through `GriffinMessages`. Temporary unlimited-energy bonuses have a separate spend event and persisted state. [Jam City lesson mechanics](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/728-how-can-i-make-my-character-participate-in-class/) · [Energy Toffees](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/4510-what-are-energy-toffees/)
- `No energy consumption` allows local actions at any valid nonnegative energy balance and keeps that balance when the game processes the debit. Its default `One point per tap` option uses the native per-point action flow and shows progress out of the original cost. `Game default` follows the game's tap setting. Finish-action mode uses the full remaining price at any balance. Spend events and regeneration follow the game’s own logic, so spend-based counters such as stamp cards can count a completed action while the balance stays the same. The shop, other currencies, balance serialization and linked-account synchronization use separate paths. Administrative project cancellations can refund nominal project progress, a behavior also present with the earlier patch. [Jam City energy rules](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/718-how-do-i-earn-energy/)
- `HPGoalProgress::start` seeds a local whole-goal wait in seconds after eligibility checks. `Skip local quest waits` zeros that positive countdown inside `HPGoalProgress::passTime` and uses the existing natural-expiry branch and `QuestAvailableNote`. It passes the real elapsed time to other paths. The paid skip uses the same countdown for its price and takes a separate transaction path. TLSQ queue scheduling uses server-anchored time. Objective cooldowns, TLSQ scheduling, active time limits and prerequisite checks keep their original paths. Save synchronization of an accelerated quest remains unverified.
- `FocusVC::onTap` stores the earned grade before scheduling the result screen. `Faster lesson feedback` shortens this 2-second pause to 1 second. It also shortens the ready and learned banner delays from 1.8 and 1.5 seconds to 0.5 seconds, keeping the original close and button-initialization callbacks. The built-in gesture skip directly invokes a success or failure callback. Entire lessons, player timing windows, grade calculation and reward paths remain part of normal play.
- `InteractionActionButton::updateStats` schedules the progress bar and completion callbacks with the same duration. `onAdvanceProgress` builds a local delay, fade and callback in sequence. Each patch changes the duration inputs for its own function.
- `HPTypewriterLabel::applyDefaults` controls the rendered text rate for both the configured and fallback paths. Dialogue choices and manual advancement use the original handlers.
- `CollectRewardsVC::continueReveal` schedules short presentation delays. The patch reduces three delays from 0.5 to 0.125 seconds and keeps the scheduled actions in order.
- The paid offers that open by themselves are described in "Hide automatic paid greeting" below.
- `CharacterViewerNode::updateConstraints` passes a camera duration to `AvatarBuilderSlotTransition`. The patch halves it from 0.2 to 0.1 seconds. The game still determines the target pose and inventory permissions.

All patches share one package/version and clean library hash check. The writer checks expected bytes for both present 64-bit builds before changing either. A missing supported library or mismatched hash stops patching. Morphe raw resources carry the edits without a DEX extension or game assets in the bundle.

## Community references

HMODs advertised Skip Classes and Infinite Energy for 6.5.2 on Sbenny. The download is gated and the public description supplies neither licensed implementation code nor evidence for 7.3.4. A historical 4PDA index mentions Instant Actions for 2.3.1/2.4.0. No inspectable Faster Gameplay implementation for 7.3.4 was found. JoDylan404's public project automates BlueStacks taps externally. This implementation uses disassembly of the supplied APKM. [HMODs thread](https://forum.sbenny.com/thread/harry-potter-hogwarts-mystery-v6-5-2-ultra-mod-menu-free-shop-skip-classes-unlocked-items-infinite-energy-and-more-updated.187419/) · [4PDA](https://4pda.to/forum/index.php?showtopic=885116&st=1720) · [JoDylan404](https://github.com/JoDylan404/hogwarts-mystery-script-auto-clicker)

## Build, patch and install

1. Run `./gradlew :patches:buildAndroid --no-daemon` (Windows `.\gradlew.bat :patches:buildAndroid --no-daemon`). The bundle is under `patches/build/libs/`. Semantic-release generates the published bundle and index.
2. In Morphe Manager, use Sources → + → Local to add the development bundle. Turn on Expert mode. After release, add this repository as a source (`https://github.com/Asphali0n/hogwarts-mystery-morphe-patches`). Select the full original APKM and enable the desired patches. Keep the ARM64 or x86-64 split for the target device. [Local sources](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md) · [Morphe Manager Expert mode](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patching-expert-mode.md)
3. Export the merged APK and install it on a disposable device first. The Morphe Desktop 2.0.0 output passed signature verification and `zipalign -c -P 16 4`. Desktop 1.17.0 produced a working 4 KiB output on the test emulator, but its two patched libraries failed the 16 KiB ZIP alignment check. [Morphe Desktop releases](https://github.com/MorpheApp/morphe-desktop/releases) · [Android ZIP alignment](https://developer.android.com/tools/zipalign)

```powershell
java -jar MORPHE_DESKTOP.jar patch ORIGINAL.apkm "--patches=PATCHES.mpp" --exclusive "--enable=Faster dialogue text" "--keystore=HOGWARTS.keystore" "--out=HOGWARTS.apk"
adb -s TEST_SERIAL install -r HOGWARTS.apk
```

To disable a patch, apply the updated selection to the original APKM and install with the same signing key. Keep that key outside Git. Android rejected updating the official APK with the Morphe signature (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Use an isolated installation or verify save recovery before migrating. [Android app signing](https://developer.android.com/studio/publish/app-signing)

Jam City documents Google linking across Android and PC and a separate Facebook link for recovery. Verify a recoverable link before changing an existing save. A Player ID can assist Jam City support. Google Play Games OAuth clients depend on the registered package and certificate. A linked account was unavailable for testing. [Google linking](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/9406-google-account-linking-faq/) · [Facebook recovery](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/875-how-do-i-load-a-game-that-was-linked-to-facebook/) · [Player ID](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/873-where-can-i-find-my-player-id/) · [Google Play Games client setup](https://developer.android.com/games/pgs/console/setup#generate_an_oauth_20_client_id)

## Repeatable Windows test

Use a dedicated AVD with `-no-window -no-audio`. The host runner checks the AVD name, package version and focused window. Windows OCR processes frames in memory. The runner prints only allowed labels, coordinates and step results. Keep the disposable guest between runs. Use `--from-step` to start at the current stage of a calibrated route. The runner still verifies that stage before tapping. For a different patch selection, use the same key and `adb install -r`. Keep emulator data outside Git.

```powershell
python scripts/hogwarts_smoke.py --serial emulator-5580 status --allow "Rowan"
python scripts/hogwarts_smoke.py --serial emulator-5580 replay scripts/hogwarts_diagon_smoke.json
python scripts/hogwarts_smoke.py --serial emulator-5580 replay scripts/hogwarts_diagon_smoke.json --from-step 2
```

The default AVD is `Morphe_Hogwarts_QoL_API35`. Set `--avd` for another isolated emulator. `--red-channel` is optional and requires Pillow. It compensates for red-only output from the test SwiftShader renderer. A route is a JSON array of steps. Each step checks unique, exact OCR labels. It can then tap a uniquely recognized label or use a coordinate tied to the capture dimensions. Account and purchase screens stop replay.

```json
[
  {"expect": ["Rowan"], "point": [1268, 949], "size": [2400, 1080]},
  {"expect": ["You"]}
]
```

## Verification report

| Patch or behavior | Status | Implementation | Tests | Limits |
|---|---|---|---|---|
| Energy Freedom | TESTED AND WORKING | No energy consumption keeps the original prices and progress while retaining the local energy balance, including at zero. | In the x86-64 Charms lesson, the signed patch processed a price of 4 at a balance of 5 and kept 5. At zero, the earlier implementation gave a 5-energy action a progress step of 0. The revised instructions advanced all 5 points, retained the zero balance at debit time and led to the normal lesson reward. Both ABIs passed native execution tests from the built APK. | Covers the audited local energy pool. Linked-account synchronization and physical ARM64 gameplay remain unverified. |
| Skip Waiting Timers | TESTED AND WORKING | Skip local quest waits uses natural expiry for a positive whole-goal countdown on an eligible quest. | The x86-64 control started a 3600-second wait for Stop Merula and still showed 56m 43s after a restart. A same-key update with the patch enabled preserved the save and made the quest playable. 192 instruction cases passed across both ABIs. | The live positive case covers one whole-goal timer on x86-64. Objective starts, repeat cooldowns, timed-event scheduling and synchronization are outside this result. |
| Skip Classes | TESTED AND WORKING | Faster lesson feedback trims the result pause and two post-fade lesson pauses. | x86-64 Focus awarded a perfect grade with a 1-second pause versus 2 seconds in the control. The learned banner used 0.5 seconds versus 1.5 seconds. The lesson still completed and applied its reward. | The ready banner still needs a runtime test. Full lesson skipping is unimplemented. |
| Instant Actions | TESTED AND WORKING | Faster action feedback changes 300 ms to 125 ms. | x86-64 Potions actions used 125 ms of feedback and consumed their actual energy costs. The control used 300 ms in Charms. | Scope is local button feedback. |
| Faster Animations | TESTED AND WORKING | Faster interaction fades changes local pause and fade durations. | Live x86-64 Fast mode ran 0.25-second pause and fade stages for the four book interactions and in Potions. All options passed binary tests. | Normal and Very Fast still need gameplay timing. Scope is action-button feedback. |
| Faster Dialogues | TESTED AND WORKING | Faster dialogue text configures 100 characters per second. | The x86-64 and translated ARM64 guests passed the Rowan-to-player dialogue route. On x86-64, four memory-only frames captured Rowan before the text and the full 98-character line about one second later. Manual advance reached the next turn. The x86-64 guest also selected a normal response from three Rowan choices and received the matching reply. | Timing is approximate. Later scenes and other languages remain untested. |
| Quick Rewards | TESTED AND WORKING | Quicker reward reveals shortens three local presentation delays. | The x86-64 Postbox gift used a 125 ms reveal and credited 10 energy after collection. Native execution from the APK verified all three changed inputs and normal continuation on both ABIs. | One reveal path exercised in gameplay. |
| Clean UI | BUILT / NOT RUNTIME TESTED | Hide automatic paid greeting suppresses greeting type `0x21` and two exact automatic starter offers. | The old patch still showed Premium Starter Offer! and New Player Offer! on the x86-64 AVD. The rebuilt APK passed 120 native cases on both ABIs. The same-key startup preserved the shop entry. | Neither campaign became eligible again in that follow-up startup. Other campaign IDs and manually opened offers keep the game's behavior. |
| Cosmetics QoL | TESTED AND WORKING | Quicker outfit previews halves the camera transition duration. | A clean x86-64 guest reached the character creator. The live Cocos transition was 0.10 seconds. The preview remained open while switching selections. | Verified in character creation. The later wardrobe remains untested. |

The full Gradle build and `generatePatchesList` passed with Morphe Gradle Plugin 1.3.3. The generated preview indexed Hogwarts Mystery as a ninth app. The seventeen existing patch definitions matched the released metadata exactly. The build kept the existing source, CI and release workflow. The bundle SHA-256 before the zero-cost energy update was `e32839ec4d93eb2a312b646d32e3ebb1a7fb0d02a6564470f78dc58425dad31d`.

Morphe CLI verified the seven original selections and each new selection individually. Desktop 2.0.0 applied all nine together. The independent binary checks verified the 25 existing edit ranges and eight new ranges across ARM64 and x86-64. The nine-patch APK differed from the verified seven-patch APK only at the eight new native ranges. The APK kept all 24 native libraries from the three input ABIs. ARMv7 and the other libraries matched the original payloads. Tests also rejected base-only input and an already modified library without writing a patched APK.

The isolated API 35 x86-64 AVD installed and launched the original split set, then the re-signed combined APK. Same-key upgrade and a cold emulator restart returned to the guest's Diagon Alley progress. Later testing reached Flourish and Blotts and opened the first book interaction. The ARM64-only APK passed signing and 16 KiB checks and launched with `primaryCpuAbi=arm64-v8a` through the x86-64 emulator's native bridge. It loaded the guest's Diagon Alley progress and passed the same dialogue replay. No physical ARM64 device was tested. The nine-patch APK installed as a same-key x86-64 update. The guest completed the four book interactions, answered Rowan, and reached Get Your Wand. The earlier OCR stop occurred at a swipe-only tutorial prompt. A guarded swipe and local highlight detection completed the route. A local read-only probe measured the energy interval and actual Cocos action durations. Linked-account sign-in and cloud recovery remain open.

The calibrated Diagon Alley route passed in four local OCR frames. Resuming at step 2 passed in two frames. The seven synthetic runner tests cover safe replay, resume, unknown screens, OCR ambiguity, sensitive screens and bounds. An emulator snapshot restored offline on this host until cold boot. Resuming with `--from-step` uses the currently running scene and avoids that dependency.

The first-lesson follow-up resumed the same x86-64 guest at Get Your Wand. OCR handled dialogue and the chapter reward screens. A gesture traced along the highlighted wand path earned Ollivander's “Splendid!” response. The guest completed chapter 1 and used `COLLECT`, which opened the chapter 2 start screen. The live energy pool remained at 24/24 with a 30-second interval.

Starting Welcome to Hogwarts stopped at the animated crest twice. The second attempt used the same guest after a process restart with no active probe. The restart restored the final Rowan dialogue in Diagon Alley, so only that exchange and the chapter transition were repeated. The game process remained alive on the crest for over two minutes. Logs showed compressed texture upload errors around the transition and HTTP 403 responses for some static resources during startup. Their relationship to the stall is unconfirmed. With `swangle` and `swiftshader`, the game returned to the Android launcher during startup. Android recorded both as process exits with status 0. After restoring `-gpu host`, a fresh launch after emulator startup returned to Diagon Alley with the same installation and data.

At that checkpoint, the first lesson had yet to exercise energy spending, below-cap refill, action timing, minigame results and reward collection. The chapter 1 reward reached a separate screen from the targeted reward reveal hook.

### Same-key control for the chapter 2 transition

A zero-selection Morphe Desktop 2.0.0 run rebuilt all eleven original APKs as one APK with the same signer as the nine-patch build. SHA-256 comparison of ZIP payloads found differences only in the ARM64 and x86-64 copies of `libpotter.so`. All three control library hashes matched their original splits. The control passed signature and 16 KiB alignment checks. Its APK SHA-256 was `7a5d240138b575d89ed8b3b0f0af9a7b7fcb7b94001d468fdf8e12534111527e`. A private backup preceded `adb install -r` on the same AVD. The app ID and first installation time were preserved.

The zero-selection APK entered the Great Hall twice. The original nine-patch APK also passed on retest from a byte-identical local save at the final Rowan checkpoint. Its transition reached scene completion and left the crest after about 28 seconds. A probe saw no positive quest wait during that run. Nine Cocos cache files appeared during the first successful control transition and remained available for the subsequent runs. The earlier hang has not been reproduced with that cache. The cache change, previous graphics errors and HTTP 403 responses do not establish a cause, so no patch was changed on that evidence.

The zero-selection control completed the first Charms lesson, Lumos, with two stars. Guarded OCR and highlight detection opened the actions. The original button scheduled 300 ms of feedback. The first debit spent 3 energy (24 to 21). The remaining 30-second countdown carried over from the previously installed build and yielded one energy. The following countdown reset to 240 game seconds and also yielded one energy below the cap. The first star reward increased coins from 103 to 203. The Focus minigame received a real touch inside the green timing window, returned a perfect passing grade and used the original 2-second result pause. OCR selected `COLLECT` on the success screen. The game marked the lesson complete, applied the class reward and credited 30 attribute XP.

The nine-patch APK was reinstalled over the control after Lumos. The saved file was byte-identical through the update. Hogwarts Record showed Lumos as learned after relaunch. The separate post-lesson Lumos trace rejected the generated touch paths and was advanced with the game's visible `Skip` button. On the same save, the patched APK completed Cure for Boils with two stars. Watch Merula used 125 ms of feedback, debited 3 energy (24 to 21) and the pool recovered one point about 30 seconds later. All 12 measured debits matched their action costs. Completion pause and fade each took 0.25 seconds. Focus again produced a perfect passing grade after a real tap. The result pause measured 1 second and the learned banner pause 0.5 seconds. The final cauldron trace registered a failed gesture. The game then showed the two-star success screen, applied the class reward of 10 attribute XP on `COLLECT`, recorded project completion and displayed the level-up screen. A cold app launch with the nine-patch APK and the probe detached returned to the selected post-lesson reply. OCR replayed the remaining dialogue and verified the next objective, Report to Angelica.

### Earlier energy implementation and Chapter 3 follow-up

`No energy consumption` replaces `Faster energy regeneration` in the development bundle. The full Gradle build and `generatePatchesList` succeeded. The generated preview had nine Hogwarts definitions and matched the seventeen existing definitions exactly. The new `patches/build/libs/patches-1.39.1.mpp` SHA-256 is `1ee2c59bf243ca80dcf98b71c200db3f209ceeedf137dc61c3b5f936073f076e`. Morphe Desktop applied the nine patches to the original APKM. The APK passed the same-certificate and 16 KiB alignment checks. Its only payload changes from the previous build were the new zero-cost instructions and the restoration of the original energy regeneration instructions. A local backup preceded the in-place update and the saved file retained its exact bytes during installation.

On the x86-64 AVD, OCR resumed Report to Angelica, completed the House Points tutorial and advanced to Collect Slugs. In Escape the Devil’s Snare, all nine energy-priced actions advanced with 24/24 before and after each action. The total nominal cost was 40, with zero calls to debit or refill. The game awarded five stars, completed the project and applied the reward through `COLLECT`. The run used the visible built-in `Skip` for repeated Lumos gestures. The previous build failed the same balance assertion on all twelve recorded paid actions.

Instruction tests on the APK reran 192 timer cases across both ABIs. The targeted whole-quest timer did not receive a positive countdown on the tested route. The eight-hour activity time limit continued counting down. The Devil’s Snare reward used the project completion view. A cold launch after the escape loaded the saved progress and unlocked the Postbox. The welcome gift reached the targeted `CollectRewardsVC` path and measured a 125 ms delay. The final `COLLECT` closed the reveal and raised the real balance from 24 to 34. Native execution verified all three delay inputs and normal continuation. The live offer manager ran without an eligible `0x21` call, and the separate manual `SPECIAL` tile remained visible. The game was left at the second Report to Angelica objective in Year 1, Chapter 3, part 3 of 6.

### Starter offer regression

A same-key control with the timer and offer patches disabled displayed **Premium Starter Offer!** automatically at the Chapter 3 checkpoint. The previous all-patch build also displayed it and then **New Player Offer!**. The native probe matched both campaigns to `GreetingManager::tryToDisplay` kind `41`. The subsequent **Niffler in Hogwarts!** reward tutorial shared that path.

Both exact starter IDs passed through the original display function in the native red test. In the rebuilt APK, the 120 instruction cases covered both IDs, every single-byte substitution, different lengths and ordinary messages across both ABIs. The exact IDs returned false and all other inputs forwarded the original arguments. Each edited range was checked against the original ELF mapping, symbols and references. The x86-64 AVD then loaded the same guest with the revised APK. The saved file matched a private backup byte for byte through installation. OCR showed the manual `SPECIAL` tile. No starter campaign reached the filter on that later startup, so the live retest did not establish the suppression result for a newly eligible campaign.

OCR completed the second Report to Angelica, selected an owned outfit and reached Summon Broom. The x86-64 probe counted 18 actions with a nominal total of 33 energy and no debits. The lesson timer continued counting down. The polish gesture passed, the summoning gesture received a failing grade, and the two-star lesson completed with the original reward and a higher energy limit. Gobstones and the Chapter 3 reward completed on the same save. The revised APK also displayed the automatic Chocolate Frogs reward greeting, and the earned cards were collected normally. The offer patch built by itself. Its addition changed only the nine audited starter-offer instruction and data ranges relative to the previous nine-patch APK.

### Chapter 4 story wait control

The same guest reached Chapter 4, finished Search for the Book and played through the vision. This run used the revised offer filter with `Skip local quest waits` disabled. The two APK selections were compared entry by entry to verify the control used the original timer instructions. The Chapter 4 part 3 card displayed `GO` for Meet with Rowan. The game entered the Great Hall and started the conversation. The native trace recorded quest availability and no positive quest or objective wait at that point. The historical 90-minute wait described by the walkthrough did not reproduce on this save. A private, verified checkpoint was kept before the book reward and again at the Great Hall. [Chapter 4 walkthrough](https://www.hogwarts.cafe/hogwarts-mystery-year-1-chapter-4-dueling-motives/)

The native game keeps objective-start timers separate from the whole-goal countdown. A whole-goal wait can gate the story card and scenario selection. This run exercised both a normal three-hour lesson limit and an eight-hour book-search limit, which are distinct from an unlock wait. On both ABIs, the save loader restores serialized objective-start timers and repeat cooldowns into the same map. A blanket edit of that map's countdown would also affect restored repeat cooldowns, so the patch keeps its whole-goal scope.

### Chapter 5 positive timer A/B

The same x86-64 guest continued from Meet with Rowan using OCR. The active chapter 4 chain was `C4_v2`, whose six goals all have zero configured wait. The older `Y1_C4_P3` definition still has a 5400-second wait. After the chapter 5 practice duel, the active `Y1_C5_P2_v2` definition started at 3600 seconds and the native tick decremented it to 3599. OCR read 59m 41s on Stop Merula. The control still showed a locked card with 56m 43s remaining after a cold launch.

The APK pair differed only at the two timer instructions, one per supported ABI, apart from signatures. A same-key in-place update with the patch enabled preserved the saved file byte for byte before launch. About two minutes after starting the update, OCR verified `GO` on the Stop Merula card. The normal route entered the Courtyard scenario and started the opening dialogue with Rowan. This verifies the whole-goal timer change in the published v1.40.0 code on the same save.

### Energy balance regression at zero

In the five-star Wingardium Leviosa lesson on the API 35 x86-64 AVD, the original energy logic spent 4 points (37 to 33), reached 0/25 through ordinary actions and displayed `Out of Energy` on the next tap. The signed revised APK independently processed `WATCH` at a displayed price of 4 and a balance of 5/25. The action completed and the HUD still read 5/25.

After a partial action was lost on an app restart, the same-process comparison loaded the exact guarded instruction bytes from the two signed APKs into the isolated test process. At 0/25, v1.40.0 accepted `Attempt to Cast` at a remaining price of 5 but clipped the action step to 0. The revised code on the same action and balance kept the step and displayed cost at 5. The debit returned success with a balance of 0 before and after. Completing the action credited a separate 3-energy reward, and regeneration later increased 3 to 4. The lesson awarded its fifth star, accepted the traced spell, showed `Success!` and granted the completion reward through `COLLECT`.

The signed revised APK repeated the final gesture and reward after an early restart resumed an older autosave. The test used the game's `Save Game` control and waited for a local write containing the 23/25 balance. An in-place update with the same signer preserved that file byte for byte. The standalone patch then launched with `primaryCpuAbi=arm64-v8a` through the emulator's native bridge and returned to the classroom after the lesson, with 23/25 on the HUD. [Jam City manual save instructions](https://jamcity.helpshift.com/hc/en/41-harry-potter-hogwarts-mystery/faq/4684-how-do-i-save-the-game/)

The full Gradle build and Morphe metadata generation passed. All other 25 definitions matched the published index. The energy-only and all-patches APKs passed signature and 16 KiB alignment checks. A matched control differed only in the three guarded energy instruction ranges per ABI. The two-ABI native matrix covered zero, below-price, funded and overflow balances, original progress amounts, corrupt balances and the existing unlimited-energy bonus branch.

### Manual interaction taps

`No energy consumption` defaults to `One point per tap`. Both touch handlers use the game's per-point path, and the action bubble shows progress out of the original price. The game's scripted action and long-press handlers retain their original behavior. `Faster action feedback` can be enabled separately for a shorter animation.

In the first Flourish and Blotts visit, all four book selections completed with zero progress points and no energy debit. The same result was observed with the new default and with `Game default`. The tutorial uses the game's zero-cost completion path as soon as the player selects a book. The per-point mode applies to actions with a positive progress requirement.

Both signed APK variants passed 96 native dispatch, HUD, hold and scripted-progress checks across x86-64 and ARM64. The manual variant passed 208 native wallet checks. The generated index changed only the energy patch definition. Comparing both APKs confirmed that the options differ only at the three guarded input and HUD branches per ABI.

```powershell
python -m unittest discover -s scripts -p test_hogwarts_smoke.py -v
```

## Hide automatic paid greeting

The first version of this patch blocked one kind of offer and two campaigns by their exact name (`bundle10fq_v3_RegularModal` and `bundle5ah_v69_RegularModal`). Every other offer still opened. An offer can open by itself in four ways, and the patch now covers all of them:

- `BundleModalManager` opens bundles when the game starts (`evaluateStartupModals`) and after some actions (`onUpdateProgress`), without going through `GreetingManager`. Both functions now return at once. They do nothing else.
- `GreetingManager::queuePurchasableGreetingModal` queues paid greetings. It returns at once, as before.
- `GreetingManager::queueTargetedOffer` queues targeted offers. It returns at once.
- "Featured modals" are announcements sent by the server, paid or not. Five functions pick one to open without a tap, and each asks `FeaturedModalConfig::canShowModal` first. The patch answers no for a paid one, so the game goes on to the next announcement.

A featured modal counts as paid when it has a custom bundle group, when its id, its layout file or the actions of its buttons contain `bundle`, `iap`, `offer`, `sale`, `purchas`, `subscri`, `discount` or `premium`, or when the actions of its buttons contain `store` or `shop`. The configuration is on the server, so I could not check this list against the current announcements. Announcements opened with a button or a link keep the original check. Event screens are not changed, including those of paid events.

The added code is `native/hide_offers.c`, written over `evaluateStartupModals`.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, before and after patching: 3,000 random configurations each, at the five redirected calls. Every configuration that matched the rules was hidden and every other one reached the original check. The configurations and the original check were stand-ins. This version has not been run in the game.

## Full health in duels

`CombatEncounterProgress` stores the player's health at `+0x158` and the opponent's at `+0x15c`. `clampHealthValues` and its inlined copies in the status-effect helper and `chooseCombatAbility` bound both after each change. The patch makes the player's bound always return the maximum and stops the health bar preview from dropping.

The three routines were emulated with Unicorn on ARM64 and x86-64: 1,600 random cases each, before and after patching. The original matched the expected clamp, the patched player health always equalled the maximum, and the opponent's health was unchanged by the patch. I play with this patch enabled on 7.4.2.

## Duel damage and healing multiplier

`CombatEncounterProgress` changes health in two places, and the patch multiplies your opponent's damage and your healing in both:

- your moves, in a helper of `chooseCombatAbility`. The multiplier applies after the bonus of your attribute level.
- effects that last several turns, in a helper of `procStatusEffects`. Any damage they do to the opponent and any healing they give you is multiplied.

One hit takes at most the health the opponent has left, and healing gives at most what you are missing. Neither is ever smaller than the original amount. The numbers and health bars on the screen come from the same values, so they show the multiplied amounts. The damage you take, the opponent's healing and what opponents do to themselves with their own moves are unchanged.

The `multiplier` option applies to both. It accepts a whole number from 1 (default 10) to 2147483647, which "No limit" stands for. It is written as a float at the end of the added code. The patch works with "Full health in duels", which already keeps your health at its maximum.

The added code is `native/duel_damage.S`. It replaces the start of `btGeneric6DofConstraint::setAxis`, which has no reference in either library.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, before patching and with the multipliers 1, 2, 10 and 2147483647: 1,500 random moves and 1,500 random sets of lasting effects each, through the game's two helpers. All matched. The random draws, the fight and its configuration were stand-ins. It has not been run in the game. Two things are unknown: how the server reacts, and whether a story duel can misbehave when it ends earlier than its script expects.

## Reward choice multiplier

The "Choose your reward" screen is `ActivityRewardVC`. Five places open it, found by searching both libraries for its constructor. Up to 1.0.0, only the first one was multiplied.

| Place | Opened by | Granted by |
| --- | --- | --- |
| Stars of an activity | `ScenarioHudView::showActivityCompleteRewards` | `InteractionActionState::afterCompleteScript` |
| Creatures, after a feeding | `CreatureInteractVC::showRewardPoolChoice` | `HPPlayer::applyReward` |
| Login (stamp) cards, mystery reward | `MailboxVC::collectStampCardMysteryReward` | `MailboxVC::onStampCardCollectRewards` |
| Season grand prize | `SeasonSetVC::showGrandPrizeChoice` | `SeasonSetState::applyPrizeOrPool` |
| Friendship and romance after the maximum level | `RewardChooseWithSpecialtyVC` | `CompanionState` + 0x120 and + 0x190 |

For stars, the chosen reward is appended to the granted `Reward`, and the patch scales that copy. Elsewhere the game builds a `Reward` that points to the shared definition. The patch builds one that holds its own copy instead, and scales the copy, so the definition is never modified and the reward keeps its identifier. Scaling uses the game's own `RewardInfo::multiplyRewardsUniform`, so the anti-tamper copies of each value stay consistent. All currencies are scaled, gems (`CURRENCY_PREMIUM`) included. Things without a number, such as an outfit, are given once.

`HPPlayer::applyReward` and `MailboxVC::onStampCardCollectRewards` also grant rewards that were not picked on this screen. For these two, the patch reads the return address of the game's function and scales only when it was called by the callback of the screen.

The three buttons, the icons that fly out for creatures and seasons, and the login card animation show the scaled amounts, computed on a temporary copy.

The `multiplier` option accepts a whole number from 1 (default 10) and is written as the last four bytes of the added code. The patch sets no upper limit; the option itself stops at 2147483647. Two of the game's reward fields are 32-bit integers. When amount x multiplier exceeds 2147483647 in them, ARM64 stops at that value, while x86-64 overflows and fails the game's own memory check. Amounts above about 16 million can also be rounded, because the game multiplies with single-precision floats.

The added code is `native/star_rewards.c`. It replaces the start of `duDebugDrawTileCacheContours`, which has no reference in either library. `native/compiler_star_rewards.py` recompiles it and updates the patch.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, before patching and with the multipliers 1, 10 and 1000: 1,120 checks each, covering every redirected call, the rewards of the two shared functions that must stay unchanged, and rewards that do not exist. All matched. The multiplication of stars works in the game; the other places have not been run in it. The server's long-term reaction to larger amounts is unknown.

## Friendship and romance experience multiplier

### Friendship

Every reward goes through `HPPlayer::applyRewardWithTracking`, which passes the friendship experience of each character to `CompanionState::addRelationshipXp`. The patch multiplies the amount just before the game's own charisma bonus. The screens that announce the gain read the same reward themselves, so they are changed the same way: `SocialEncounterCompleteVC`, `DateEncounterCompleteVC`, `CompanionXPRewardVC` and the progress bars of study sessions. Lists that show a reward before it is earned keep the original amount.

One gain is limited, for two reasons. The result screens build an animation for every level or threshold crossed, which would hang with a very large amount. And after the maximum level, `addOngoingFriendshipXp` gives one reward per gain however large it is. So a gain goes at most to the maximum level (each level crossed still gives its reward, in `CompanionState::levelUp`) or, after it, across one threshold, with the rest kept below the next one. A gain is never smaller than the original one.

The reward given after the maximum level is picked on the result screen before the experience is granted. When none was picked, the game applies an empty reward. In that case the multiplied gain stops just before the threshold.

### Romance

The same function passes romance experience to `CompanionState::addRomanceXp`. It is announced by the date result screen and by `RomanceXPRewardVC`, the popup of quests that give romance experience. That popup is made in two places and applies the charisma bonus itself, so its constructor calls are redirected.

Romance levels have conditions, which `canEarnRomXp` checks. `addRomanceXp` stops at a level that is still locked and drops the rest. The patch asks `canEarnRomXp` about each level in turn and stops the gain at the first locked one, so no quest is skipped. The other limits are those of friendship, with the reward picked for romance (`CompanionState` + 0x190).

A date can give a romance bonus, which the game grants separately after the rest. The bar shows the sum of the two multiplied gains. The bonus keeps its original label, and the romance label shows everything else. After the maximum level, a date with a bonus can cross two thresholds, one per grant.

### Common

The `friendship` and `romance` options accept a whole number from 1 (default 10) to 2147483647, which "No limit" stands for, and are written as the last eight bytes of the added code. "Reward choice multiplier" also multiplies any friendship experience in the reward picked; with both patches the two factors apply. The amounts sent to the game's analytics by these screens are the original ones.

The added code is `native/companion_xp.c`. It replaces the start of `btGjkEpaSolver2::SignedDistance` (sphere version), which has no reference in either library.

Up to v1.18.0, the x86-64 version multiplied the wrong label of the date result screen (romance instead of friendship). The experience granted was right.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, before patching and with the multipliers 1, 2, 10, 1000 and 2147483647: about 2,380 friendship checks and 1,490 romance checks each, with the game's own bonus arithmetic, `addRelationshipXp` and `addRomanceXp`. All matched, and each screen gave the same amount as the grant. The levels, thresholds, conditions, bonus and views were stand-ins. It has not been run in the game, and the server's reaction is unknown.

## Unlimited timer toffees

The three toffees share one inventory type, `HPPlayer::INV_TYPE_BOOSTER_TIMERTOFFEE`: `TimerSkipVC::BASIC_TIME_SKIP`, `TimerSkipVC::PREMIUM_TIME_SKIP` and `HPConstants::booster_timerAdd`, which extends a timed quest.

`HPPlayer::spend` takes items through `HPPlayer::removeInventory`. For that type, and only when the player owns enough, the patch asks `Player::removeInventory` for zero items: the game gets its normal success result and the stock does not move. Other items are removed as before.

`TimerSkipVC`, `CreatureExpeditionTimerSkipVC` and `TimerToffeeAddTimeVC` first top up each toffee to the `minimum` option, with the game's own `HPPlayer::addInventory`, marked as not bought. The option accepts a whole number from 0 (default 1; 0 adds none), with no upper limit other than 2147483647, and is written as the last four bytes of the added code. A larger stock is never reduced. The skip screen limits the number used at once to the number owned.

The added code is `native/timer_toffees.c`. It replaces the start of `duDebugDrawNavMeshPortals`, which has no reference in either library.

The four modified call sites were emulated with Unicorn inside the complete library, on ARM64 and x86-64: 240 cases each before patching and 400 for each of the minimums 0, 1, 2, 10, 99, 100, 1000 and 2147483647, covering repeated use, other item types, and every screen with empty and non-empty stocks. All matched. I have since tested it in the game. The server's reaction has not been studied.

## Maximum energy

`EnergyPool::calculateNewMax` is the only routine that writes the maximum (`EnergyPool+0x40`). It adds the permanent bonuses and the active boosters to the base maximum. The patch replaces its start with `native/max_energy.S`, which stores the `maximum` option in the same checked form (value, value ^ key, random key). The base maximum, the bonuses and the current energy are not modified, so removing the patch brings the original maximum back. Bonuses and boosters no longer change the maximum.

The option accepts a whole number from 1 (default 100). "No limit" is 2147483647. Energy above the maximum is kept but does not regenerate. Regeneration speed is unchanged. Level-ups and refills fill the energy to the maximum, so a very large maximum also gives that much energy at the next level-up.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, original and patched: 200 random cases each for the maximums 1, 50, 500, 1000000 and 2147483647, checking the full state, percentage, time until full, energy gains and refills. All matched. I have since tested it in the game. The server's reaction has not been studied.

## Change character

One patch with three settings. By default it changes nothing.

### Gender

The gender is not stored on its own: it comes from the character model saved in `HPAvatar`, `c_avatar_female_base` or `c_avatar_male_base`. Dialogue, outfits and cutscenes read it from there.

When the save has finished loading, `HPAvatar::onPlayerLoaded` runs `native/change_character.c`. If the saved gender differs from the `gender` option, it does what the game's own `AvatarGenderPickerVC` does for a new player: `HPAvatar::setActor`, then `HPAvatar::setCustomization` with a random starter look. The game then saves the new character as usual, so later launches change nothing. A new player who has not chosen yet is left alone.

The previous look is not kept, and switching back gives another random look. The lists of owned clothes and the name are not modified, but the game filters items by gender.

### House

The house is one field of `HPAvatar`, saved with the game. Robes, common room, dialogue variants, house points and Quidditch team read it when needed. The risk is in quests: some exist in four versions, each with a Lua condition on the house, and later quests can require the version of the player's own house.

`HPPlayer::onPlayerLoaded` runs `native/change_house.c` just before `HousePointsManager::onPlayerLoaded`. If the character is sorted and is not yet in the chosen house, the code:

1. does nothing for this launch if an activity (`ProjectStates`) is in progress, if a quest whose condition names the house is in progress, if the game was left in the old common room, or if a Quidditch quest is in progress against the chosen house. It tries again at the next launch, and a message in the game gives the reason;
2. looks for quests that only exist for the new house, in chain steps already done with the old house's version, and records them as completed. No reward is given. Without this, later quests requiring them would stay locked;
3. calls the game's own `HPAvatar::setHouse`;
4. calls `QuidditchManager::clearTeamCompositions`. The saved teams have the player in the old house's one, and the game makes new teams when a match needs them.

Once the character is in the chosen house, nothing more is done. The house is part of the save, so removing the patch does not bring the old one back. Choosing the old house does.

The game contains an unused `cheatHandleHouseChange` with similar bookkeeping. It is not called: it only covers finished chains, and it raises an error when a finished chain no longer exists in the configuration, which would happen at every launch.

Not known: quests come from the server and are not in the APK, so the real ones were not checked. A quest that depends on the house without naming it in its condition is not detected. Rewards specific to the new house's skipped quests are not given. House points already earned stay with the old house. Clothes already equipped are kept. Events that group players by house may show the old one until the next event.

### Animagus form

The form cannot be changed yet. The library has no Animagus code: the form is one of the dialogue choices the game records in `PredicateDataCache` (or a story counter in the second one), and scenes test it with the Lua condition `madeChoice`. The identifiers of the choices are in the quest's configuration, which the server sends only while that quest is running, so they are neither in the APK nor in memory later.

With `copyAnimagusChoices`, `native/change_character.c` copies the recorded identifiers that contain "nimag" to the clipboard at each launch, one per line, and shows a message. If there are none, it copies every recorded choice, up to 98,000 characters. They are needed to write the change itself.

### Checks

`native/change_house.c` takes the end of `duDebugDrawTileCachePolyMesh` (the star rewards code takes its start) and `native/change_character.c` the place of `FT_Bitmap_Embolden`. Neither function has a reference in either library.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64. House: random synthetic stories (common, house-specific and class quests), 250 cases per house and per architecture. In every case where the house changed, each chain could still be continued; when a waiting condition applied, or with the setting off, nothing was modified. Gender, messages and copied choices: 60 cases for each of five combinations of settings, and the original code, per architecture, with the game's own `HPGenericModalConfig`. The order of calls, arguments, registers and memory were as expected. The game's configuration, the random look, the model loading and the notification handlers were stand-ins. None of it has been run in the game, and the server's reaction is unknown.

## Allow any name

The name screens check a name with `NameFilter::allowName`, which has one version for a single name and one for a first and last name. It refuses the words of three lists of the game's configuration (`FilteredName`, `ExactFilteredName` and `FilteredNamePair`), words written in the library, and empty names. The patch replaces both versions with code that only refuses empty or blank names.

The other limits come from the text field and are unchanged: the characters allowed by the game's languages and present in its font, and the length. The same filter is used for pets and for the random name button. The character's name can be changed later from the character sheet.

The added code is `native/allow_name.c`, written over the two functions themselves.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, before and after patching: ordinary names, accented names, a word banned by the library, and empty or blank names. The patched filter accepted every name except the empty and blank ones. The lists sent by the server and the conversion to lower case were stand-ins. It has not been run in the game, and whether the server checks names is unknown.

## No page consumption

Pages are the inventory item `notebook_page`. Prices in pages go through `HPPlayer::canAfford`, then `HPPlayer::spend`. `native/keep_pages.c` makes the check accept any page balance and skips the debit, for this item only. The price shown and the "inventory spent" progress event are kept, so goals that count spent pages should still advance.

The exchange screen turns pages into notebooks with a separate removal, which is skipped too. Its slider still depends on the pages owned. Turning notebooks into pages still uses the notebooks. Removals requested by the game's remote corrections (`ManipManager`) are not changed.

The added code replaces the start of `duDebugDrawTileCacheLayerAreas`, which has no reference in either library. The three modified calls were emulated with Unicorn inside the complete library, on ARM64 and x86-64, original and patched: 1800 random cases each, with a real inventory structure, pages and other items, sufficient, insufficient and missing balances. All matched. I have since tested it in the game. The server's reaction has not been studied.

## Immediate spell skip

`GestureCheckVC` is the screen where a spell is traced. It counts down `timeUntilSkipButton` seconds, a value read from `GameParams`, then calls its own `showSkip(true)`. The button calls `onSkip`, which runs `onGesturePassed`: a skipped trace is a successful one.

Setting the countdown to zero would be unsafe: the button would appear during the introduction, before the tracing area (`GestureCheckVC+0x158`) exists, and `onGesturePassed` raises an error without it. The patch calls `showSkip(true)` from `onPreEventsFinished` instead, right after the area is created, for every gesture of a sequence. The countdown no longer shows the button, so it cannot come back after a skip. The added code, `native/spell_skip.c`, replaces the start of `duDebugDrawTileCacheLayerRegions`, which has no reference in either library.

`showSkip` keeps the button hidden for graded traces (gesture type 1). This patch does not change that; "Easier lesson minigames" does.

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, original and patched: 360 cases each, covering the three gesture types, a missing tracing area, the countdown, and a tap on the button through the game's own handler. All matched. The view and the button were stand-ins. I have since tested it in the game.

## Easier lesson minigames

Seven settings, all on by default: `skipSpells`, `easyCircle`, `wideGreenZone`, `easyCards`, `easySorting`, `easyTargets` and `showAnswers`. A part that is turned off changes nothing in the library.

**Graded traces.** `showSkip` combines its argument with "the gesture type is not 1". That condition is now always true. The layout of graded traces, `hp_qte_action.json`, already contains the button. This part also makes the edits of "Immediate spell skip", which show it at the right time. Both patches can be selected together.

The grade comes from `FingerLingerNode::getFinalGrade`, called by `onGesturePassed`: the distance from the path selects a grade in a `QTEGradeSet`. The handler of the button now marks the trace as skipped (a negative distance, which cannot occur otherwise), and its distance is then set to 0, that of a perfect trace. A trace drawn by hand keeps the grade it earned.

**Focus circle.** `FocusVC::startAnimation` moves the radius between 20 and 110 in 1.75 s each way. The patch uses 8 s. The moving line keeps its size. `FocusVC` looks the radius up in its `QTEGradeSet`, and the tap succeeds when the grade it gets is marked `inTheZone`. On screen that zone is the space between two dotted circles, at 43.75 and 56.5. The patch keeps the inner one, draws the outer one at 100, and gives every radius from the start of the zone to 105 the zone's grade: at 105 the line still touches the outer circle. Below and above, the game's own result applies. The start of the zone is sent by the server.

Both dotted circles are in one image, `hp_focus_ring`, which other screens use. So the patch hides that image, the two colored fills and the dark disc behind them, and draws the target itself, where the game creates the moving line: two dotted circles made with `DrawNode::drawSegment`, and the space between them as a green `CircleNode`, dim at rest and brighter while a tap would succeed. After a tap the space turns green or red. If the server sends no `inTheZone` grade, nothing is hidden, drawn or widened.

`FocusVC` has no time limit of its own. Dates and festivals use the same screen and are affected too. The code, `native/circle_target.c`, replaces the start of `btConeTwistConstraint::calcAngleInfo`, which has no reference in either library.

**Tapping bar.** In `FastTapVC` each tap pushes the cursor up and it falls back between taps. The round is won when the cursor stays between `regionBottom` and `regionTop` for `timeRequired` seconds in a row, before `timeAllotted` runs out. The server sends these values. `onViewLoaded` draws the green zone from the same two limits. The patch changes them at the start of `onViewLoaded`, through the first `setBarDirection` call: the bottom becomes 0.15 at most, and the top 1, which the cursor cannot pass. The cursor starts at 0, so a player who does not tap still loses. The times and the strength of a tap are unchanged. The added code is `native/wide_green_zone.c`, 0x260 bytes into `duDebugDrawTileCacheLayerRegions`.

Emulated on both architectures with the game's own `onTap` and `passTime`: 24 made-up settings, each played at 0, 4, 6 and 8 taps per second. The original wins 2 or 3 rounds of 24 with taps at a steady speed, the patched library 22 to 24, and none without tapping. It has not been run in the game.

**Card pairs.** In `MemoryMatchVC` each card has a back and a front view. `MemoryMatchCard::onViewLoaded` now gives the back the picture of the front (`frontImage`), so all pairs are visible. The frame of the back stays, which tells turned cards apart. The clock runs three times as long.

**Sorting.** `SwipeSortVC::checkVictory` looks up the area each object belongs to and the areas it is in. An object in a wrong area now takes the path of a right one, so any area is accepted; one left in the starting area still does not count. The clock runs three times as long.

**Quidditch targets.** `DragFocusVC` is used in matches, dates and festivals. Its rules change as follows:

- The grade depended on the size of the shrinking ring at the moment of the hit. Any hit now gets the best grade of those marked `inTheZone`, and the ring stays green.
- The finger reaches targets from twice as far (`isLinkOverlappingTarget`).
- Barriers around targets and Bludgers are ignored, and targets with an order can be hit in any order.
- As a keeper, being in front of the goal before the ball used to be a miss. The contact now waits for the ball.
- The round lasts twice as long. A target that is never touched is still missed.

The code of these three parts, `native/easy_games.c`, replaces the start of `dtObstacleAvoidanceDebugData::normalizeSamples`, which has no reference in either library. Emulated on both architectures, original and patched: about 1,850 checks each, with the game's own `checkVictory`, `isLinkOverlappingTarget` and `checkForTargetsCollision`. All matched. The positions, areas and grades were stand-ins. It has not been run in the game.

**Questions.** Lessons, dates, festivals and spell riddles use `QuizVC`. The right answer is the first one of the question, and `m_displayOrder` says where each answer is shown. Friendship activities use `SocialEncounterView`: the choice of the friend is made at the start of the round, before the answers are shown, so the points of each answer are known. They are the sum `SocialEncounterProgress::getChoiceResults` makes: the bonus of the two choices' tags, plus the player's attribute level against the recommended one. The unlocked answer with the most points is marked; equal answers are all marked.

Both screens use the same layout for an answer, `hp_social_option_cell_v2.json`. Its `bgResult` background is what the game uses to show a result. The patch loads `hp_button_choice_green.png` into it with the game's own `Sprite::loadImage` as soon as the answer is filled. The added code, `native/show_answers.c`, replaces the start of `dtNavMeshDataSwapEndian`, which has no reference in either library.

Not marked: story dialogue, including questions a teacher asks in it. Those answers only lead to another line of dialogue, and any reward is in scripts sent by the server. During a date, an answer without a minigame always counts as a success, so there is nothing to mark.

The code for graded traces, `native/easy_lessons.c`, sits 0x100 bytes into `duDebugDrawTileCacheLayerRegions`, after that of "Immediate spell skip".

Emulated with Unicorn inside the complete library, on ARM64 and x86-64, original and patched. Graded traces: 400 cases each, covering the three gesture types, a tap on the button through the game's own handler, and grades of traces drawn by hand. Focus circle: 612 cases each, covering the drawing and the grade at every place that asks for it, with lists that start with a failing grade and with equal points, as the game's may; the dashes were also made with the game's own `drawSegment`. Questions: 700 cases each, 300 of `QuizVC`, and 400 friendship rounds compared with the result of the game's own `getChoiceResults` for every answer. All matched. The grade ranges, the views, the button, the tag points and the attribute levels were stand-ins.

In the game, I confirmed the speed of the Focus circle. The first two versions of its target were wrong: 1.13 to 1.16.0 made the moving line thicker, and 1.16.1 widened the failing zone inside the inner circle, because it took the grade with the most points for the zone. The current target has not been run in the game.

## Save export and import

The saved game lives on the server. The game finds a guest account with the `identifier` value of its default preferences (`com.tinyco.potter_preferences`), first derived from `ANDROID_ID`, which depends on the signing key. `files/last_save` in external storage is only a cache, kept when the server answers `local_save_ok`.

The patch accepts any game version: it edits no game code and does not check `libpotter.so`. It only relies on the preferences and `last_save` names above, which are the same in 7.3.4 and 7.4.2.

The patch adds one exported content provider, `com.tinyco.potter.savetransfer`. It accepts only the package `io.github.asphali0n.hmsave` ([HM Save Tool](https://github.com/Asphali0n/hm-save-tool)) signed with the pinned certificate. `export` returns the default preferences. `import` replaces them, deletes `last_save` and stops the game.

Checks: the patch was applied to the original 7.4.2 APKM with Morphe CLI 2.8.0. Compared with the same build without it, the manifest gains only the provider and the libraries are identical. The provider logic was tested on a JVM with stand-in Android classes. Export and import were then confirmed in the real 7.4.2 game.
