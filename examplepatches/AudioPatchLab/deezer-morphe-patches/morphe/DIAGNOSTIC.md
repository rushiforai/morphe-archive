# Technical diagnostics

## Separate crossfade selection — December 16, 2026

`Fix crossfade` is now a named public patch, enabled by default and independently deselectable. It is no longer a dependency of Enable player navigation. The bundle exposes ten public selections. A crossfade-only build applies exactly Fix crossfade; a navigation-only build applies exactly Enable player navigation and contains no `morpheSaneCpuFrequency` helper. Both isolated builds and the combined ten-patch build pass DEX reference audits with zero newly unresolved app references. The nine-patch variant without the package suffix also builds successfully.

All six DEX files in the new combined APK are byte-identical to the preceding frequency-only APK whose audio overlap was verified below. This change only separates patch selection; it introduces no additional playback modification. Reports are under `.local/test/port-9.0.29.2/crossfade-separation/`, with the DEX comparison under `.android-tools/port29/crossfade-separation-dex-comparison.json`. Release metadata is generated from this bundle.

## Crossfade investigation — December 16, 2026

The ARM64 emulator reports maximum CPU frequency **2 kHz**, four cores and MemTotal 2,531,868 kB. Deezer's local classifier maps these to 2008, 2012 and 2014; their median 2012 fails the strict >2012 gate for its crossfade-capable engine. This emulated frequency does not describe the Mac's processor or the user's Pixel 7 Pro.

The current `CrossfadePatch.kt` changes only maximum CPU frequency normalization: values below 1 MHz use the native unknown (-1) path; valid readings remain unchanged. The resulting emulator score is 2013. It does not change engine selection rules, initialization, next-track allocation, queue order or permissions. With only this frequency correction, the clean nine-patch APK passed an uninterrupted Nightvision -> Superheroes transition: the next title appeared at 94.84 seconds for a 104.515-second track, and Android audio playback configurations recorded two simultaneously started audio tracks during the overlap. This establishes emulator overlap with the original engine selection and prefetch logic. Evidence: `crossfade-frequency-only-natural.json` and `crossfade-frequency-only-audio.json` under `.android-tools/port29/`. Device audio volume remained unchanged at zero.

Other hypotheses were investigated but removed from the bundle. Native engine creation depends on a positive initial duration; changing the slider after a zero-duration single-player engine is created does not replace that engine. Diagnostics also showed next index -1 in some previous-track selections. Experimental engine-selection and cleared-slot changes produced some positive diagnostic results, but final uninstrumented 0 -> 10 / previous-track tests still transitioned at ordinary track end, with only one active Android audio track. Those broader changes are retained only as local investigation material, not described as shipped fixes.

An earlier instrumented build dispatched a native 10,000 ms fade during uninterrupted Nightvision -> Superheroes. That observation alone did not establish reliable crossfade in the clean APK. Device volume was preserved at zero; there has been no audible listening test or physical Pixel 7 Pro test. No entitlement or server call was found in the inspected setting/update/engine-selection path, which does not establish entitlement rules elsewhere in Deezer. Evidence is retained under `.android-tools/port29/`.

## Player shuffle / repeat controls — December 16, 2026

The full music player still selected the native Free-account controls subclass `LlIlIIllIlIlIII`, which hides shuffle and repeat despite the working on-demand queue. `PlaybackModesPatch.kt`, a private dependency of Enable player navigation, changes the account-policy branch in the music controls factory to its existing standard-controls branch. It retains the native buttons, listeners, state updates and repeat-mode cycle. Other player-type branches, queue execution, repeat permissions and progress drawing are unchanged. The public navigation description now includes shuffle and repeat.

Runtime on Deezer 9.0.29.2 / Android 16 ARM64 with all nine patches:

- Both Repeat and Shuffle are visible next to previous/play/next.
- Repeat One restarted Digital Love at zero after its end. Native mode diagnostics confirmed the normal cycle Off (0), All (1), One (2), Off (0).
- With Repeat All explicitly active, the last track of Discovery (Too Long) reached its end, then One More Time started and continued playing (UI elapsed four seconds; media session PLAYING). This check used the original repeat permissions and queue execution.
- Shuffle changed the upcoming queue from album order to a different order while retaining the current title. Disabling it restored Aerodynamic, Digital Love, Harder Better Faster Stronger, etc. in album order.
- Temporary mode diagnostics were removed from the final source and output. Repeat and shuffle were returned to Off and playback paused after testing.

For the reported progress-line step, the original Android screenshot at 1080 × 2400 has both the played and remaining segments occupying exactly rows 1665–1669, with identical vertical alignment. The renderer uses common top/bottom coordinates for all bar segments. The reduced macOS screenshot has different antialiasing at some horizontal positions, consistent with emulator/display scaling. No application progress-rendering defect was reproduced, and no drawing patch was added. Evidence: `.android-tools/port29/player-progress-mid.png`, `repeat-native-policy-wrapped` UI capture, and `modes-shuffled-queue` / `modes-queue-restored` captures under `.android-tools/morphe/`.

## Uploaded MP3 now-playing indicator — December 16, 2026

The user's playable uploads reproduced a missing waveform and missing purple title in playlist rows, while catalogue tracks displayed both normally. Temporary local diagnostics showed the active queue entry using unique ID `1.<positive id>` and a negative origin ID; the playlist row's state helper instead registered `0.<negative origin id>`. Native equality therefore left the row Idle even during playback.

`UploadedTrackIndicatorPatch.kt` is a private dependency of collection selection. In the native playing-track helper's UNIQUE mode only, an uploaded queue ID with prefix `1.` and a negative origin ID may resolve to `0.<origin id>` **only if that exact key is already registered in the current helper's row list**. Otherwise it keeps the original native key. ORIGIN mode, playback requests, actual IDs, availability checks and nonplayable private uploads are unchanged. Existing native play/pause/reset flows update the indicator; no forced permanent highlight or polling was added. Temporary diagnostic logging was removed before the final build.

With all nine patches on Deezer 9.0.29.2 / Android 16 ARM64: La_Partida.mp3 displayed the native white waveform and purple title while playing; selecting Dans La Toile moved the indicator to that uploaded track and cleared the previous row; Next returned to La_Partida.mp3, then to San, with only the active row marked Playing each time. The combined build applied, rebuilt, signed and installed, and its DEX audit reported zero new unresolved app references. Evidence: `.android-tools/port29/mp3-indicator-fixed.png` and the `mp3-fix-*.json` UI captures under `.android-tools/morphe/`.

## Deezer 9.0.29.2 compatibility — local bundle 1.3.1, December 16, 2026

This is a port of the nine existing public patches. The original bundle failed to apply against the new obfuscated classes; it was not installed. Class, method, field and resource references were remapped, with updated instruction checks for moved native callbacks. In particular, artist selection uses a relocated converter, profile recommendations use a different merged lambda, favorites have a shifted policy branch, and mix dispatch uses relocated queue/context methods. The lyrics GraphQL call used as an injection marker now accepts an additional argument; the existing native `lyrics.getData` adapter is retained. No new public patch was added. The uploaded-track indicator follow-up below adds a focused display correction.

Input: [APKPure original XAPK, Deezer 9.0.29.2](https://apkpure.net/deezer-people-android-music/deezer.android.app/download/9.0.29.2), version code **9002902**, manifest minSdk **28** (Android 9+). Input SHA-256: `a93b79d9f279a17fefbc18ee8c0a5ce1448b5847a62701b5ca718cb065dbdf74`. The original signing certificate SHA-256 is `51a891a6c5d17b4e36a6f46bab675c1cae786a5af06f51d0105dab7ec6a94516`. Compatibility metadata now requires XAPK and targets 9.0.29.2. The tested output retains ARM64 libraries.

Build validation:

- All nine public selections apply, rebuild and sign individually (with the package suffix for installation), and together. The eight-patch variant without the suffix also builds; it was not installed over official Deezer.
- DEX comparison reports **zero newly unresolved app-owned references** for every individual output and both combined variants.
- Metadata generated from the local MPP contains nine distinct public names, version 1.3.1, target 9.0.29.2, XAPK_REQUIRED and minSdk 28. Published metadata remains at the last public release until publication.

Runtime checks on the Android 16 ARM64 emulator:

| Area | Observed result |
| --- | --- |
| Track selection | Digital Love from its album, Basique from global search, Instant Crush from the compact artist list, Something About Us from the artist full list, and Alpine Echo from Library favorites started the requested full track. |
| Navigation | Seek and pause worked; previous returned from The Game of Love to Give Life Back to Music. Ten consecutive next actions produced ten different titles without logout. |
| Mix | Starting Digital Love's mix changed the native header and checked footer to Track mix launched while preserving the paused position at exactly 59,000 ms; upcoming tracks appeared. |
| Queue | Play Next confirmed Aerodynamic and the next action actually played Aerodynamic. Add to queue displayed its confirmation; that added row was not separately inspected. |
| Lyrics | Digital Love displayed real lyrics and the active line advanced during playback. With the lyrics patch alone, Harder, Better, Faster, Stronger displayed real text in the native screen. |
| Playlist tools | Searching Alpine within Simon filtered to Alpine Echo. Alphabetical track sorting changed the first rows to 1,2,3 Soleil, À l’inverse and Accepter la défaite. The original Recently added order was restored afterwards. |
| Offline | With Enable offline downloads alone, Random Access Memories changed from not downloaded to downloaded. WiFi and mobile data were disabled, connectivity reported no active default network, and the app was force-stopped and reopened. Selecting its second row played The Game of Love with the full 5:21 duration, progressing to seven seconds without network. |
| Offers and ads | Combined-build Home and Library showed no trial card or Premium tab; tested album/player paths showed no banner or pre-roll. The student offer and native banner did appear during isolated tests where their removal patches were deliberately absent. |
| Installation and restore | Official and suffixed packages coexist; replacing the patched APK preserves the signed-in account. Combined-build cold restoration retained the tested track and position. |

Individual build success is not nine isolated end-to-end runtime tests. The isolated lyrics-only native Free mix briefly displayed MS0004 before playback continued; this did not reproduce in the combined playback checks. The account's empty listening profile prevented testing profile top-track playback. Other devices, architectures, casting and all account/region/catalogue combinations remain unverified. These checks do not establish higher audio bitrate or worldwide lyrics availability.

The complete nine-patch build was restored after isolated tests, left paused and signed in on Home, with WiFi and mobile data enabled. The final crash buffer was empty. Local outputs: `morphe/build/deezer-local-1.3.1.mpp`, `.local/test/Deezer-9.0.29.2-morphe-1.3.1-arm64.apk`, and `.local/test/port-9.0.29.2/validation.json`; supporting reports and screenshots are under `.local/test/port-9.0.29.2/` and `.android-tools/port29/`. These checks preceded publication of version 1.3.1.

## Public release 1.3.0 — December 11, 2026

The public version follows 1.2.4. The 1.3.0, 1.3.1 and 1.3.2 labels in the historical checks below refer to unpublished local development builds; their final fixes are consolidated into public release 1.3.0. Only the release manifest number changed after the final 1.3.2 source validation. Fresh release checks rebuilt all nine public patches individually, the combined nine-patch build and the eight-patch variant without the suffix. Both combined DEX audits found zero newly unresolved app-owned references.

## Mix button state follow-up — bundle 1.3.2, December 11, 2026

The earlier continuity check verified the upcoming queue and playback position but missed the visible native mix state. The mix did start, while the footer still displayed **Launch track mix** and the header retained the previous album/playlist source.

The continuation helper only edited upcoming tracks. Updating the current track's context in memory was insufficient: the asynchronous queue edit reloaded the current entity from the audio queue database, restoring its old source. The fix copies the requested native mix context to the current entity, inserts it with the native context writer, and updates only that queue row's `AUDIO_CONTEXT_ID` through the native provider, selected by position and origin ID. This happens before the upcoming queue edit. The native context event and normal queue reload update the header and checked footer; the patch does not force the UI state or restart playback. Temporary diagnostic logging was removed.

Validation on the Android 16 ARM64 emulator with Deezer 9.0.28.3:

- **Combined patches:** starting Digital Love from Discovery displayed Launch track mix; launching its mix changed the visible footer to **Track mix launched ✓** and the header to TRACK MIX / Digital Love. Playback continued forward, and the native queue displayed **82 tracks**. A complete force-stop/reopen retained the checked state and paused position (0:29).
- **Final combined repeat:** selecting Digital Love from its album again restored the normal Launch track mix state, excluding a stale forced check. With the track paused at exactly **53,000 ms**, launching the mix displayed its native check and header while retaining exactly **53,000 ms**. The complete build was left installed and paused.
- **Isolated Choose tracks on demand + package suffix:** Something About Us from Discovery changed from the album header and launch button to its native mix header and checked footer. The player stayed paused at approximately **37 seconds** (media-session positions 37,013 → 37,018 ms). A native pre-roll occurred with the ads patch intentionally disabled; after that ad, selecting the requested album row again was necessary, consistent with the previously documented isolated ad interaction.
- The complete bundle rebuilt, signed, installed and launched. The DEX audit reported **0 newly unresolved app references**, and the crash buffer remained empty during these checks. This validates the tested local player path, not casting or every device/account combination.

Local output: `morphe/build/deezer-local-1.3.2.mpp` and `.local/test/Deezer-9.0.28.3-morphe-1.3.2-arm64.apk`.

## Follow-up corrections in bundle 1.3.1 — December 10, 2026

The user's follow-up exposed two gaps in 1.3.0: the Home **Try for free** marketing card was still displayed, and opening an empty lyrics activity had been an insufficient lyrics test. These are corrected in the sources and the installed ARM64 build.

- **Home / Library offers:** the offer registry now filters `CONVERSION_BANNER_HOME` and `CONVERSION_BANNER_MYMUSIC` as well as contextual advertising upgrades. The visible Try for free card actually came through Braze Content Cards; the Home/Library fragment now follows its native block-content-cards branch during initialization and cleanup. The expected two gates are required. The Hide Premium offers patch was installed alone (plus package suffix), and Home and Library showed no trial card. Editorial recommendations and the Deezer Year recap remain.
- **Lyrics:** the new GraphQL loader returned `NoValue` on Basique and Tout va bien. The same issue reproduced with only the lyrics patch and suffix, excluding an interaction with the ads/download/selection patches. The patch now uses the app's authenticated native `lyrics.getData` reader and adapts its model to the current native lyrics screen. A common-track-interface overload supports queue entities without an invalid cast to the full-track model. Copyright and writer metadata are retained. Valid synchronized lines retain their timings; missing/malformed synchronization falls back to plain text. Missing translations remain null so the screen does not offer a translation for empty strings. No external lyrics provider or replacement UI is used.
- **Runtime lyrics checks:** Basique displayed real text with the lyrics patch alone, after starting a native Free mix. The combined build displayed text for Basique and Tout va bien by Orelsan, and the visible lines changed with playback. The experimental queue-entity cast failure was corrected before the final build; its log is retained separately from final validation.
- **Emulator keyboard / popup:** the floating bar was Gboard's stylus input UI. Set secure `stylus_handwriting_enabled=0` and `show_ime_with_hard_keyboard=1`, then restarted Gboard. The French AZERTY keyboard is visible, tapping its keys produced a search, and search input still worked after APK replacement. This is an emulator configuration repair, not an APK patch. A later follow-up concerned the Mac physical keyboard specifically, which the on-screen-key test did not validate. Enabled per-AVD `set\\enforceKeycodeForwarding=true` and restarted with `-use-keycode-forwarding`. The emulator log confirms direct Linux keycode forwarding. A cold boot was required because loading the saved VM snapshot failed; application data and the signed-in Deezer session were preserved. Physical typing from the user’s Mac keyboard still needs user confirmation. The Library's separate “Customize your page here” hint is native onboarding.

All nine public patch selections were rebuilt and signed individually as 1.3.1. The combined nine-patch build and the eight-patch build without the optional suffix also rebuilt successfully. The latter was not installed over official Deezer. Individual runtime retests focused on the two changed patches; the previous unchanged-feature checks are recorded below. Reports, APKs and screenshots are local under `.local/test/` and `.android-tools/morphe/`.

Final combined-build checks passed after a cold launch: Home and Library showed no trial card, both package IDs remained installed, WiFi and mobile data were enabled, playback was left paused, and the final crash buffer was empty. DEX comparison for both combined outputs found zero new unresolved app references. The bundle metadata exposes nine unique public patches targeting 9.0.28.3 / minSdk 29. `followup-1.3.1-validation.json` records the visible-state assertions.

Lyrics availability still depends on Deezer's catalogue and responses. These tests cover the named songs and emulator, not every song, account, ad campaign, device or region.

## Deezer 9.0.28.3 and bundle 1.3.0 — December 10, 2026

The current sources target version **9.0.28.3** (9002803), Android 10+ (minSdk 29). Tests used the supplied ARM64 APKM and the Mac's Android 16 ARM64 emulator. Input archive SHA-256: `d822f32e31a7110e76af7488f1f5aa37c557dcaf1024b94f25d5a3679eeba065`. The original base APK passes signature verification with Deezer's certificate, SHA-256 `51a891a6c5d17b4e36a6f46bab675c1cae786a5af06f51d0105dab7ec6a94516`.

Each of the nine public patches was applied, rebuilt, signed and installed separately. Feature tests retained only the package suffix plus the selected public patch and its declared dependencies. The complete nine-patch build also passed, installed and launched. The eight-patch build without the suffix was rebuilt and signed without replacing the official installation. The DEX comparison audit found no newly unresolved app-owned types or member references in the tested outputs. The final bundle exposes exactly nine uniquely named public patches, all targeting 9.0.28.3 with minSdk 29.

The port updates obfuscated classes, methods, fields and changed resource IDs. Playlist sorting now targets the correct method in a merged menu class. The audio-quality offer filter now patches the static picker factory. The startup rule retains its native cases 0–7 and skips only the no-freemium default variant 8. Older app versions require their earlier bundles; the published JSON metadata remains tied to the last published release until 1.3.0 is released.

| Public patch | Runtime check and result |
| --- | --- |
| Install alongside official Deezer | Both package IDs remain installed. The patched app launches, and its suffixed media-notification action resolves to its LauncherActivity. |
| Choose tracks on demand | Album selection played Digital Love; search selection played Basique by Orelsan with its full 2:44 duration. Force-stop/reopen restored Basique paused at 18,379 ms. With all patches enabled, the artist page played Instant Crush, the expanded artist list rendered, and selecting One More Time from the library played that title. |
| Enable player navigation | Ten successive next commands selected ten different titles. A seek moved Givin' Up to 3:20. The account remained signed in and the crash buffer stayed empty. |
| Manage the playback queue | Add to queue and Play next appear in track menus and execute without an offer. In the isolated test, Play next for Aerodynamic was followed by Aerodynamic on Next. In the combined test, two insertions increased the displayed mix queue from 82 to 84; Aerodynamic followed Digital Love, and the current paused position remained around 50 seconds during insertion. |
| Search and sort playlists | In En mode 60, searching Jude filtered to Hey Jude. Alphabetical track sorting began with (I Can't Get No) Satisfaction, (Sittin' On) the Dock of the Bay and Amsterdam; Default restored the original order. |
| Block ads | The isolated build hid the tested native banner and started full-track playback without the pre-roll seen in builds with this patch disabled. The combined build showed no tested album banner or audio pre-roll. This does not cover every ad format. |
| Hide Premium offers | The student startup offer and Premium tab were absent. In the combined build, Downloaded music displayed the downloaded album without the Premium banner seen with the download patch alone. |
| Open lyrics from the player | The isolated build opened the lyrics view for Nuit bleue (Instrumental), including its report-problem control, without a Premium prompt. This verifies navigation, not lyrics availability for every title. |
| Enable offline downloads | Discovery appeared as fully downloaded in the native downloads UI. With only this feature and its dependencies selected, WiFi and mobile data were disabled; One More Time played with its full 5:20 duration and advanced from 0:04 to 0:15. Both network settings were restored afterward. |

Two additional runtime corrections were necessary after the initial builds succeeded:

- The track-menu queue-edit check had changed names. Matching only the entitlement check left Add to queue and Play next hidden. The port now identifies and bypasses the correct local editing check, and requires that check to be present in track menus.
- Downloads could complete while playback still followed a network-backed radio path. The offline feature now declares the shared collection-selection, collection-button and MOD-restoration components needed to play downloaded collections without networking. It does not select the public on-demand patch or its unrelated artist/search/profile components.

Mix continuity was also checked with all patches enabled: launching the current Digital Love mix preserved the paused track at **46,000 ms**, produced an **82-track** queue, and resumed beyond that position. The app's queue view reports the full queue; Android's media session publishes at most 31 entries in these tests and must not be used as the total count for a longer queue.

Isolated features retain behavior outside their scope: banners and native audio pre-rolls remain when Block ads is disabled, and the download-page upgrade banner remains without Hide Premium offers. During one isolated on-demand trial, a native pre-roll interrupted the initial album selection; selecting Digital Love again after the ad played the requested title. A later isolated repeat selected Digital Love directly, and the final combined build also selected it directly without that pre-roll; the intermittent ad interaction is not established as resolved when ads are retained. Native Free radio queues can show Just Heard rather than the full upcoming list; the combined on-demand queue displayed all 82/84 entries.

Local reports and screenshots are kept under `.local/test/` and the workspace's `.android-tools/morphe/`, outside Git. `tools/DexSymbols.java` supports symbol comparison; `tools/DexAudit.java` compares unresolved app-owned references against an original APK. `test-bundle.sh` now detects emulator ABIs, supports an explicit `--abi` and existing test key, retains the suffix during isolated tests, validates the requested patch selection, and handles empty argument arrays with macOS Bash 3.

Not validated: physical phones, x86/x86_64 inputs for this release, Android Auto or Cast hardware, Japanese/non-Free-region accounts, every advertising format, and every profile/recommendation or server-response scenario. These checks do not establish higher audio quality or server-side entitlement changes.

## Deezer 9.0.27.4 and bundle 1.2.4

This bundle targets the tested 9.0.27.4 APKMirror archive (Android 8.0+, arm64-v8a/x86/x86_64, version code 9002704). The base APK passed signature verification with Deezer's certificate, SHA-256 `51a891a6c5d17b4e36a6f46bab675c1cae786a5af06f51d0105dab7ec6a94516`. Archive SHA-256: `82a688f3a44fcc6c95855176c06fd058d4a343c57d9f46f2449e0ae43bf0d08f`.

Version 1.2.4 removes **Show audio quality choices**. The native account permissions determine the available qualities; the existing quality upgrade-prompt removal remains part of **Hide Premium offers**. The tested Free account displayed only Standard on Mobile data, WiFi and Google Cast.

The 9.0.27.4 application starts directly with `DZMidlet`, without the 9.0.27.3 PairIP startup wrapper. Obsolete string, lifecycle, callback and native-library restoration code was removed from this version's bundle. Patch targets, member references and resource IDs were adapted to the new build. Earlier app versions remain available through the corresponding earlier bundle releases.

All nine public patches applied, rebuilt, signed, installed and launched together on the Android 14 x86_64 emulator using the AMD RX 6600 host GPU. A second build disabled only **Install alongside official Deezer**, applying the other eight patches. Both outputs passed the DEX comparison audit with zero new unresolved types and zero new unresolved references. Generated metadata confirms the optional package suffix patch is enabled by default.

Actual media-notification card taps reopened the matching package with both installations present: `deezer.android.app.morphe` and `deezer.android.app`. The unsuffixed installation also completed a fresh test-account login and loaded Home. Album selection played Digital Love; seeking moved it to 2:30; starting its mix preserved the track and elapsed time and created an 82-track queue. Next selected Face to Face, and the lyrics view opened without the Premium prompt.

Discovery downloaded all 14 tracks as complete PERMANENT entries, totaling 58,726,171 bytes, all marked MP3_128. With guest WiFi and mobile data disabled, One More Time advanced from 0:06 to 0:15; network settings were restored afterward. Play next inserted the selected track directly after the current item. Adding Paradis to the queue increased its count from 15 to 16 and displayed Paradis in the user queue. Playlist search filtered results for Paradis; alphabetical track sorting showed 1,2,3 Soleil followed by À l'inverse, and Default restored the original order. Physical Android Auto and every possible ad, account, region and server-response scenario are not covered by these emulator checks.

## Historical audio quality request and response verification

Version 1.2.3 removes the Basic bit from the quality picker instead of forcing every quality bit. On the tested account, the menu contains Standard, HQ and HiFi. This changes presentation only; licence parsing and the server's format decision remain native.

With all ten patches enabled on the emulator, the unmodified account-quality model advertised mask 2 (Standard) for mobile, WiFi and Cast. A read-only Frida trace confirmed that choosing HQ saved preference 4 and choosing HiFi saved 8. The app subsequently wrote preference 2 again through native account revalidation. Keeping an unsupported preference selected would not establish higher-quality playback.

Fresh-track request/response checks on November 25, 2026:

| Selection | Track | Requested formats | Parsed media-service response |
| --- | --- | --- | --- |
| HQ | Blue Rondo à la Turk (Album Version), Dave Brubeck | MP3_320, MP3_128 | MP3_128 |
| HiFi | Unsquare Dance, Dave Brubeck | FLAC, MP3_320, MP3_128 | MP3_128 |

The encrypted cache held 6,459,976 bytes for the 404-second HQ test and 1,918,431 bytes for the 120-second HiFi test, approximately 127.9 kbit/s in each case. A separate HiFi request for Take Five produced 5,187,708 bytes over 324 seconds, approximately 128.1 kbit/s. These are average cached-media sizes divided by duration, corroborating the explicit server format; they are not instantaneous network-throughput readings or a decoded elementary-stream probe. FFprobe could not directly parse the encrypted cache.

These observations apply to this account and the tested patched APK. They do not establish what the supplied AndroForever APK receives. Android audio-output sample rates and codec default bitrate fields also must not be mistaken for a measurement of the downloaded source.

## Removal of the preventive user-save guard

Version 1.2.2 removes the empty-user persistence guard added in 1.2.1. The patched user-save method's disassembled instructions match the original APK exactly. All ten public patches applied, rebuilt, signed and installed together. After a force-stop/reopen, **Sounds Like a Melody (2019 Remaster)** remained paused at 50,000 ms with its 31-track queue. The separate queue restoration and startup offer fixes remain enabled.

## Playback continuity and audio preferences

Version 1.2.1 exposed ten public patches. Tests in this section used all ten together on the Android 14 x86_64 emulator, with hardware GPU rendering. The final bundle applied, rebuilt, signed, installed and launched successfully. The DEX audit found zero new unresolved types or references. A final search selected **Défaite de famille** by Orelsan; force-stop/reopen and a subsequent reinstall retained its paused position at 55,000 ms.

`MixContinuityPatch.kt` handles a mix whose seed ID matches the currently playing track. It removes upcoming items through the native queue operation and inserts recommendations after the current item, excluding the seed ID. It does not dispatch a replacement/play action or restart the decoder. The native shuffle replacement can choose another song; the native replacement/play action resets playback. Tests preserved a paused track at 50,000 ms, continued playback beyond that position, kept the seed after repeated mix requests, populated the upcoming queue, and advanced to the next recommendation. Other seed IDs retain native behavior.

`PlaybackRestorePatch.kt` keeps the effective MOD feature consistent with **Choose tracks on demand**. Row selection alone did not cover the native cold-restoration check: a persisted queue remained in the database while the player opened empty. With this feature enabled, force-stopping and reopening restored the same track, its 12,538 ms position, and the queue. Other feature verdicts retain their native behavior. The preventive empty-user persistence guard introduced in 1.2.1 was removed in 1.2.2; user persistence follows the original app code. This is separate from queue restoration and the existing listening-log fix.

**Show audio quality choices** changes the native preferences list builder. Streaming and download preferences use that builder; it does not change the licence parser, format identifiers, or server tokens. The emulator showed the four choices and accepted HQ selection. With WiFi High Fidelity selected, tested cache entries were still named `MP3_128`; these tests do not establish higher-quality delivery.

Static inspection of the supplied AndroForever 9.0.27.2 APK found a changed quality-mask parser: the `standard` branch returns all bits instead of only the Standard bit. That can advertise additional choices locally. Visible request code still uses Deezer's media service and licence/track tokens. The inspected path does not demonstrate a local audio transcoder or an alternate server authorization route. The protected wrapper and ARM-only runtime prevent a complete runtime attribution on this emulator. Earlier aggregate traffic counts are insufficient to prove authentic 320 kbit/s or lossless audio.

The [John NL patches](https://gitlab.com/johninnld/nl-morphe-patches) were reviewed for comparison. Their custom Android Auto host admission and templated car UI are separate from this bundle's native MediaBrowser support. Shell media play/pause/next controls work, but a physical phone/car host remains untested. Sideloaded media apps may need Android Auto's **Allow unknown sources**, as documented in [Google's testing instructions](https://developer.android.com/training/cars/testing).

## Exact track selection from search

The previous search route made rows selectable but still called `song.getSearchTrackMix`. Its result mapper did not carry the selected ID, and subsequent fallback filtering could change the returned queue. In an all-patch emulator test, selecting **C'est dur d'aimer** played **Coeur en or** instead.

`ExactSearchTrackPatch.kt` scopes an exact fetch to the three search listen contexts, including recent searches. It uses Deezer's native `song_getListData` request with the selected ID and its native list/model parsers. The response mapper accepts only the matching ID, preserves the native metadata conversion, and starts a one-track queue without mix fallback filtering. A missing ID fails the action instead of substituting a recommendation. Other listen contexts retain their original fetch behavior.

Search taps also bypass reuse of an equal in-flight dispatcher action. This lets the native dispatcher cancel the previous job when rapidly switching A → B → A. Without this adjustment, two rapid-click trials ended on the penultimate selection; with it, six repeated and four varied rapid-click sequences ended on the expected title.

Validation used all nine public patches together on the Android 14 x86_64 emulator. The bundle applied, rebuilt, signed, installed and launched successfully; the DEX reference audit found zero new unresolved types or references. Android's active media session confirmed the selected titles for **C'est dur d'aimer**, **Dur d'y croire**, **C'est Quoi Ton Délire**, and **Défaite de famille**. The latter continued to 46 seconds without changing title. Selecting **Basique** from Recent searches also started Basique by Orelsan. These runtime checks do not establish availability for every catalogue item or account region.

## Follow-up: search, startup offers and package selection

Recent searches use separate cached-track mappers (`LIlllIllIlllIllI;` and `LIllIlIllll;`). Their account-only on-demand denial is normalized as well. On the emulator, Basique, DFTF, Veridis Quo and One More Time are no longer grey in Recent searches; selecting Basique directly from that list starts Basique by Orelsan, with a full 2:44 duration. This check used the complete nine-patch bundle.

This earlier test stage exposed nine public patches, before audio quality preferences were added. `Install alongside official Deezer` is enabled by default and can be deselected to retain the original package ID. Shared startup restoration remains a dependency in both modes. The renamed manifest matches the media notification action generated from the installed package name.

Search rows retain catalogue availability checks but no longer map the on-demand account denial to a disabled row. Search-origin full-track requests retain the selected track instead of being replaced with a recommendation mix. The scope-policy wrapper preserves the original ID and scope on fallback (the original method has no spare registers).

Startup offer handling skips only variant 8 of the R8 merged no-freemium navigation rule, preserves consent/logout variants, and redirects NativePremiumActivity to Home. The waiting-for-payment UI flag no longer triggers a local subscription redirect. The regional navigation approach was reviewed against [John NL's RemovePaywallsPatch](https://gitlab.com/johninnld/nl-morphe-patches/-/blob/7622f42a0e4a2f843e3b0f7c4598332bac6ffaaa/patches/src/main/kotlin/patches/deezer/RemovePaywallsPatch.kt). These are local navigation changes, not an account-country change or evidence of server-side access in every region.

Checks on Android 14 x86_64 with all nine patches enabled: build/apply/sign succeeded; selecting Basique from search Tracks played Basique by Orelsan with a full 2:44 duration; the Android media card reopened the player; directly opening the native startup offer returned to Home. With only the package patch deselected, the other eight patches applied successfully, installed as deezer.android.app and the original notification action resolved to the app (unauthenticated cold start opened sign-in).

Not verified: a newly created account receiving the welcome offer from the server, a Japanese/non-Free-region account, physical ARM runtime and authenticated notification playback without the suffix. A temporary Frida tracing session crashed in the injected Frida agent; normal UI checks above were repeated without instrumentation. Audio preference testing is covered in the newer section above.

## Deezer 9.0.27.3 compatibility

The bundle port targets the original Android 8+ multi-architecture APKM from APKMirror (arm64-v8a, x86, and x86_64). The input archive SHA-256 is `ca4c9662e18f49d11b234c1c21437767d7afe1551aa28abf9dbabdaa1be7d83e`. Other archive variants have not been validated and may be rejected. Older app versions require their matching earlier bundle.

All eight public patches apply together, rebuild, and sign successfully. Comparing the patched DEX against the original finds no newly unresolved types, methods, or fields.

This version adds protected startup code. `StartupCompatibilityPatch.kt` restores Deezer's Application lifecycle, 1,560 static application strings, 20 extracted lifecycle methods, and 20 receiver/background callbacks. The callback implementations preserve media-button handling, Cast, shortcuts, and SDK dispatch; an obsolete SDK logging-only lambda is omitted. The encoded DEX data contains only the restored methods, not the complete application or account data.

Three native libraries also acquire protection: `libflacJNI.so`, `libquickjs.so`, and `libACRCloudUniversalEngine.so`. Their build IDs match the unprotected builds from the preceding app version for each supported ABI. `StartupNativeLibraries.kt` applies compressed byte-range deltas and checks both input and output SHA-256. Unsupported architectures or changed input files fail patching instead of producing an unchecked APK. The bundle does not contain complete native libraries.

The first authenticated Home screen can remain on its loading row. A delayed check runs after the Home fragment resumes. If that row is still the only item, the activity is recreated once per process to reset the stalled state. The check uses the loading-row type rather than the child position of its progress bar, and the process-wide guard prevents repeated recreation.

Runtime checks use an Android 14 x86_64 emulator with host GPU acceleration and all eight patches enabled together:

- Existing app-data upgrade and a fresh sign-in; automatic Home recovery confirmed.
- Album playback beyond 30 seconds, selection from library favorites, and opening lyrics.
- A profile recommendation played beyond 30 seconds with its full duration.
- Recently Played rows are selectable; the selected title played beyond 30 seconds.
- Player pause/resume through Android media controls, seeking, queue display, Play next insertion, and Add to queue (19 to 20 items).
- Playlist search filtered to one matching track; alphabetical sorting and restoration of default order.
- Ten consecutive next commands: each started a different track, the session remained authenticated, the playlist button settled on pause, and the crash buffer stayed empty.
- Downloading the test playlist, disabling networking, restarting the app, and playing a downloaded title.
- The downloads page does not show the Premium banner; zero profile counters display as zero.

Native restoration outputs for arm64-v8a and x86 are integrity-checked, but runtime validation does not cover physical ARM devices, Android Auto/Cast hardware, every region, or every advertising format. The server-side limitations documented in the README still apply.

## Disconnection after track changes

The test APK from November 17, 2026, before the fix already applied **Spoof playlog signature**. While playing successive tracks from *Discovery*, the trace recorded several HTTP 200 responses to `log.listen`, followed by an `EXPIRED_SESSION` in that same request. The app then received its invalid-credentials event and called its logout procedure. HTTP 200 alone is therefore insufficient to validate a sequence of playback requests.

The **Keep session during playback** fix only affects the class that builds listening-log requests (`LIIIlIllllIIllII;`). Methods containing the `log.listen` and `log.batch_listen` constants now return the null value already handled by the dispatcher. This covers both immediate track changes and resubmission of a batch cached by an earlier version. Sign-in, session renewal, and logout paths retain their original code. This fix replaces the previous signature patch.

To continue the investigation, see the [session patch](src/PlaybackSessionPatch.kt) and [verification script](verify-playback.py). On the development machine, `.local/test/logout-baseline.log` contains the sequence before the fix, `.local/test/logout-fixed.log` contains the new test trace, and `tools/trace-playback-session.js` provides the Frida script, which records only method names, error types, and the logout stack. Reproduction uses Android 14 with the original input APK and the existing test account.

## Audio ads before a track

Before the fix, a playlist test opened `AudioAdsActivity` despite the pre-roll interstitial patch. The audio controller `LIIIIlllIllllIlI;` retrieves ads through `mobile_getAudioBreak` or `mobile_getAudioBreakMultiple`. Depending on the response, it can insert an item into the queue. `src/AudioAdsPatch.kt` resumes playback through its continuation before the ad is scheduled. This path also handles the call without a continuation used to preload ads.

## Track display and selection

The original row model grays out tracks without on-demand playback rights (`NO_MOD`). The patches convert this state for display while preserving unavailable states. Albums use their native track number in the title text so that the artwork slot remains available. Artist rankings use the position in the list, including in “See all”. `src/NumberedTrackRows.kt` shares the “number. title” formatting. Tap handlers pass the track ID to the playback action.

On an artist page, the three visible tracks and the “See all” list use two separate calls to the same row converter. The fix applies the same display conversion to both calls. The presentation copy preserves other track states and leaves the model used by the player intact.

A Deezer recommendation such as *French Pop* opens in `SmartTrackListActivity`. The expanded list combines an account permission with track checks before selecting the display state. `src/SmartTrackListSelectionPatch.kt` changes the account-related decision in this constructor. It also uses the direct playback path that passes the selected track’s ID. An action from the shuffle button still follows its native path. `src/TrackCellDisplayRights.kt` shares the conversion for rows using the same data format, including on profiles.

In “Their music, meant for you”, the trace on the test profile confirms that “Comme Caroline”, “Ma sœur”, and “Mauvais Garçon” have the `NO_MOD` state in the grayed-out rows. The component then creates rows disabled for touch and accessibility. The profile path also produces intermediate `READABLE` rows for the same tracks. The final row state explains the visible graying. This observation concerns Deezer’s local decision and does not measure server-side stream availability.

`src/CollectionButtonsPatch.kt` handles playback started through an album or playlist button. The playlist model supplies the same mode to the button renderer and its action. `src/UnlimitedSkipsPatch.kt` changes the navigation mask and the targets following the start-of-queue and end-of-queue checks. ART can reject a method if an added instruction overwrites a parameter register used by the original path. After compilation, review registers around branches and open the affected flow in the emulator.

## Premium offer in the track menu

The three-dot menu uses the `CONTEXTUAL_MENU_ADS_FREE` key to display “Listen without ads”. `src/PremiumTabPatch.kt` filters this key while reading the local offer registry. Filtering by campaign key covers different languages as well as both the player menu and the list menu. Other actions continue along their original paths.

## Queue insertion from a track menu

The menu distinguishes between `ADD_TRACK_TO_QUEUE` and `ADD_TRACK_AFTER_CURRENT`. The two components of **Manage the playback queue** each restore their action in the main menu and add it to the full-screen player’s actions. Both actions share queue handling and filtering for the `try_to_edit_queue_list` and `TRY_TO_EDIT_QUEUE_LIST` offers. The first check can open a screen by itself, so the patch skips its call. Deezer still handles insertions, and unavailable tracks are checked through the native path.

On Android with the fourteen patches enabled, adding *Instant Crush* from Daft Punk’s list increased the queue from 14 to 15 tracks. Requesting “Play Next” for *Around the World* brought it to 16 tracks. The displayed order was *One More Time*, *Around the World*, *Instant Crush*, followed by the remaining tracks from *Discovery*. Both insertions from the full-screen player also increased a queue from 14 to 16 tracks without a Premium prompt.

## Modified APK supplied as a reference

The archive `.local/apks/reference/Deezer_9.0.25.4_9012504_bee119.apk` declares package `com.deezer.pro` and version **9.0.25.4**. Its manifest points to `com.sagittarius.v6.StubApplication`, and the archive contains `libbaiduprotect.so` and `assets/origin359.apk`. The latter declares package `deezer.android.app`, version **9.0.11.4** (`9001104`). Signature integrity verification fails for the embedded APK. The wrapper contains only ARM libraries, whereas the development emulator provides only `x86_64`, with no ARM bridge.

Comparison with the original **9.0.11.4** confirms that the twelve embedded DEX files and six libraries from the ARM64 split are byte-for-byte identical. The comparison APK’s certificate was verified and matches the certificate of the supplied 9.0.26.3 archive. Of the 4,105 files common to the base split and the embedded APK, only the manifest and resource table differ. The `music_on_demand` and `disable_lyrics_feature` checks visible in this APK are part of the original 9.0.11.4 code. Attributing functional changes to the repack requires observing the DEX files and libraries actually loaded by the wrapper on an ARM device. The comparison copy and analysis notes are in `.local/analysis/`. [9.0.11.4 archive used for comparison](https://apkpure.net/deezer-people-android-music/deezer.android.app/download/9.0.11.4)

`SORT_PLAYLIST` is in `classes6.dex` of the embedded APK, identical to the official 9.0.11.4 DEX. The DEX files visible at the wrapper’s root contain neither that label nor `sortPlaylistCallback`. The sixteen `baiduprotect*.i.dex` archives contain filler DEX files with no classes, and the `baiduprotect*.jar` files have a JAR extension but cannot be read as ZIP archives. The wrapper’s signature differs from those of both official versions compared.

For “Their music, meant for you”, comparison of the embedded APK with the original 9.0.11.4 found the same default values for all 117 shared profile and musical-compatibility resources. The label and subtitle exist in both APKs. The reported behavior still needs to be attributed at runtime. The wrapper’s ABI prevents verification on the x86_64 emulator used for the patches.

## Sorting tracks in a playlist

In `src/PlaylistSortPatch.kt`, the sorting component of **Search and sort playlists** restores the `SORT_PLAYLIST` menu entry. It targets only that entry’s on-demand playback check. The app retains its list of criteria and its sorting handler, which stores the display preference in `plst.sorter`.

## Premium prompt reported around a mix

In historical version 1.0.3, inspection of the visible window identified `WebViewDialogActivity`, the `/premiumtab` path, and the `origin=try_to_play_mod` parameter. Version 1.0.4 adds this case to **Hide offer pop-ups** and uses the native close path before WebView initialization. Instrumented replay confirmed closure before display, and the filter allows the other tested origins through. With all fifteen patches enabled, the *Aerodynamic* mix reached `PLAYING`. The *One More Time* mix remained loading during another test.

## Player seek bar

In historical version 1.0.4, the player could temporarily move the seek thumb even though the music-action mask lacked the `0x100` bit used by Deezer for seeking within a track. The media session retained its position, and the UI returned to the actual playback time. **Enable seeking in music tracks** restores this bit in the controller’s three music contexts. The playback engine then applies the position through the native path.

## Tools for quick iteration

- **APK Analyzer** and **apksigner** identify each layer’s package, version, and signature. Compare them before decompiling a large APK or attributing differences to a patch. [Android APK Analyzer](https://developer.android.com/tools/apkanalyzer) · [Android apksigner](https://developer.android.com/tools/apksigner)
- **JADX** helps find method usages and stable strings despite obfuscated names. For a poorly reconstructed coroutine, read the instructions directly with `tools/DexInspect.java`, which uses dexlib2 supplied by Morphe Desktop. [JADX](https://github.com/skylot/jadx)
- **ADB** checks playing tracks through `dumpsys media_session`, **scrcpy** provides emulator control, and **Frida** confirms which path runs and where an error occurs. These three tools cover the current playback test loop. [ADB](https://developer.android.com/tools/adb) · [scrcpy](https://github.com/Genymobile/scrcpy) · [Frida for Android](https://frida.re/docs/android/)
- **Maestro** can replay UI flows in YAML and locate elements by their labels. **Frida-DexDump** can help recover DEX files loaded into memory when the reference archive runs on a compatible architecture. Both tools were reviewed for future work. [Maestro Android](https://docs.maestro.dev/get-started/supported-platform/android) · [Frida-DexDump](https://github.com/hluwa/frida-dexdump)

## Lyrics availability by title (December 11, 2026)

Instrumenting the native `lyrics.getData` failure handler on 9.0.28.3 identified explicit server errors, rather than a synchronized-line parsing failure:

- *Mon monde* (Yamê, Phazz), lyrics ID `213829321`: `DATA_ERROR`, `lyrics 213829321 are not available in country US`.
- *Perdre la raison* (Lémofil), lyrics ID `74013257`: `DATA_ERROR`, `lyrics 74013257 are not available in country US`.

Both were reproduced using the native network-first cache policy; the native GraphQL path also failed to display *Mon monde*. The patch does not send an explicit country in the lyrics request, which contains `LYRICS_ID`, and no patch sets a country. The Mac's public connection was reported as FR, whereas the emulator's telephony operator country was `us`. These facts do not establish which server-side or session setting selected US. Do not equate the emulator operator country with proof of the server's geolocation source.

The user separately verified synchronized lyrics on *Sunlight Melody*, lyrics on *Basique*, and unsynchronized text on *Les Dieux et les Rois*. Availability and timestamps vary by title. The temporary error logging and cache-policy change were removed; a country availability error does not justify changing the synchronized-line adapter or forcing lyrics metadata.

After the user selected France in Deezer’s Country selector, a new process and network-first fetch at 15:32:20 still returned the US availability error for *Mon monde*. The Country selector is documented by Deezer as the recommendation country setting: https://en.deezercommunity.com/product-updates/country-selector-a-global-feature-66475 . The stable APK was restored after this diagnostic run.

## Physical-phone lyrics confirmation — December 11, 2026

After installing the patched app on a physical phone, the user confirmed that lyrics work correctly. The remaining country-availability failures observed during the investigation occurred in the emulator session, which Deezer treated as US-based. The public release notes and issue response have been updated to reflect this confirmation.
