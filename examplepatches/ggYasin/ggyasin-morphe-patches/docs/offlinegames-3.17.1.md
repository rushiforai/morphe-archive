# Offline Games 3.17.1 (3483), Google Play ARM64

Google Play returned the same base and ARM64 split on December 24, 2026.
This profile supports all five patches. Unlimited Save me is specific to this build. Supply the **complete base plus ARM64 split**
as APKS/XAPK, not the base APK alone. Compatibility is exactly package
`com.JindoBlu.OfflineGames`, version `3.17.1`, ARM64 version code `3483`.

## Original identity

The December 23, 2026 Google Play input consists of:

| File | SHA-256 |
|---|---|
| `com.JindoBlu.OfflineGames.apk` | `2ff2067d0818ab73c2969a26e495250e1fc2f3f48589a24bf08c2ae96dd34b47` |
| `com.JindoBlu.OfflineGames.config.arm64_v8a.apk` | `7eb0051da51329d53ea5dac0e6c8980146811c498420d75665f1ae06358e4ebb` |

Both publisher signer certificates were verified by the input-collection step:
`429793cebf8fefe62117d49847bd3d714ae403d8435ce9d5c54939daf2f72d09`.
The publisher identity is not the eventual patched APK signing identity.

Independently extracted and inspected native/metadata identities:

| Entry | Bytes | SHA-256 |
|---|---:|---|
| `lib/arm64-v8a/libil2cpp.so` | 67,416,280 | `73e7217167fc1c192d47c8d358f25bc673dedfc2b8295fa7f1af8c7b17dfe836` |
| `lib/arm64-v8a/libmain.so` | 6,728 | `e6ee684092c38dd1f604c572506ada33238dd94fb0ac0220b06d4d82ead2cf31` |
| `lib/arm64-v8a/libunity.so` | 19,319,528 | `8314309e83b5fbe1deb3c5baea12c6c42099e8eed77ceb22006a9de30590a7b2` |
| `assets/bin/Data/Managed/Metadata/global-metadata.dat` | 13,852,068 | `8b5c345f41a7b5be20bb332a463e9d00f0068dbef8a44b17fd28903491628ed1` |

## Mapping from IL2CPP metadata

The ELF is little-endian AArch64 and the metadata is IL2CPP v31.
`Assembly-CSharp.dll` has 40,581 method-token RIDs. This build uses **Android
APS2 packed RELA**: 476,117 packed relocations, including 474,140
`R_AARCH64_RELATIVE` relocations. Including ordinary PLT relocations, the parser
examines 476,720 entries. The old ARM64 build uses ordinary RELA instead.

`scripts/offlinegames_il2cpp.py` resolves metadata image/type/method records,
finds the image name's relocated codegen module, verifies its method count, and
indexes the relocated method-pointer array by token RID. Nested declaring types
are reconstructed from the metadata nested-type table. It supports both ordinary
RELA and APS2, including group-shared addends (updated **once per group**, as in
Android bionic's `linker_reloc_iterators.h`). Metadata layouts were checked against
Il2CppDumper's `MetadataClass.cs` and `Il2CppClass.cs` definitions.

The executable segment's VA is file offset plus `0x4000`; other segments have
different deltas. Neither the mapper nor emulator assumes a universal delta.
The following names/tokens were resolved independently and then disassembled:

| Method | Token | Entry VA |
|---|---|---|
| `HouseAdPopupView.Open()` | `0x06000abd` | `0x192e788` |
| `HouseAdPopupView.ClosePressed` | `0x06000ac3` | `0x192eff4` |
| `HouseAdPopupView.OpenStorePage` | `0x06000ac4` | `0x192f03c` |
| `HouseAdPopupView/<>c__DisplayClass14_0.<Open>b__0` | `0x06000ac9` | `0x192f114` |
| `HouseAdPopupView/<CountDownCo>d__19.MoveNext` | `0x06000acc` | `0x192f15c` |
| `GameViewExt.ShowRewardedAd` | `0x0600115b` | `0x1b391d8` |
| `GameViewExt/<>c__DisplayClass198_0.<ShowRewardedAd>g__showHouseAd\|3` | `0x06001180` | `0x1c0706c` |
| `LoaderView/<InitializeFirebaseCo>d__48.MoveNext` | `0x06002507` | `0x160ca04` |
| `LoaderView/<LoadCo>d__45.MoveNext` | `0x0600250d` | `0x160cdc8` |
| `ApplovinRewardedAd.LoadMaxSdkAd` | `0x06002700` | `0x1626610` |

## Exact native edits

The table is little-endian instruction bytes. Original instructions, file size,
and normalized **whole-library** SHA-256 are required before any write. Only
known original/patched instruction variants are accepted; repatching is additive
and byte-identical for the same selected patches.

| Purpose | File offset | VA | Original → replacement |
|---|---|---|---|
| Rewarded decision | `0x1b353a8` | `0x1b393a8` | `00 01 00 36` → `40 00 00 14` (`b 0x1b394a8`) |
| Rewarded download adapter | `0x1622610` | `0x1626610` | `fe 57 be a9` → `c0 03 5f d6` (`ret`) |
| Hide seconds wrapper | `0x192a90c` | `0x192e90c` | `e1 d7 9f 1a` → `e1 03 1f 2a` (`mov w1,wzr`) |
| Show close button | `0x192a928` | `0x192e928` | `e1 17 9f 1a` → `21 00 80 52` (`mov w1,1`) |
| Initialize counter | `0x192b128` | `0x192f128` | `08 10 40 b9` → `e8 03 1f 2a` (`mov w8,wzr`) |
| Tap to close | `0x192b03c` | `0x192f03c` | `fe 0f 1e f8` → `ee ff ff 17` (`b 0x192eff4`) |
| Firebase wait | `0x1608c9c` | `0x160cc9c` | `0a 01 00 54` → `08 00 00 14` (`b 0x160ccbc`) |
| Country lookup wait | `0x16095d8` | `0x160d5d8` | `60 26 00 36` → `33 01 00 14` (`b 0x160daa4`) |
| Parallel ad initialization | `0x1609db8` | `0x160ddb8` | `75 09 00 36` → `1f 20 03 d5` (`nop`) |
| Consent update timeout | `0x1625d14` | `0x1629d14` | `fe 0f 1f f8 e0 03 1f aa 96 e9 0f 94` → `20 00 80 d2 00 f0 e7 f2 c0 03 5f d6` |
| Jump repeat offer | `0x18ea660` | `0x18ee660` | `a8 01 00 34` → `0d 00 00 14` |
| Matching Numbers eligibility | `0x1a91730` | `0x1a95730` | `60 6a 41 f9` → `16 00 00 14` |
| Matching Numbers counters | `0x1a91a14` | `0x1a95a14` | `00 68 41 f9` → `0f 00 00 14` |

The rewarded control-flow layout has changed: copying the old ready/not-ready
branch's relative displacement would be wrong. The new early branch is **after**
closure allocation and stores of the original callback. Its new destination
loads that same closure into `x0`, sets `x1=0`, and calls the existing
`showHouseAd` at `0x1c0706c`, not `ShowRV` or the reward-completion callback.

The popup retains `secondsTextWrapper +0x70`, `closeButton +0x80`, `counter +0x98`,
and reward delegate `+0xa0`. Its unchanged `ClosePressed` still updates its timestamp,
invokes the delegate, then calls normal popup Close. The ad tap branches to this same method with
the original receiver. Selecting the patch on an older output upgrades the
previous return instruction. The loader also updates the two old toast strings
when Morphe retains the extension from a prior installation.

## Why the loader can pause at 40%

`LoaderView.LoadCo` reports Firebase wait completion at 40% (VA `0x160d288`).
On the consent management path it yields `ShowCMPIfRequiredCo` before reporting
50%. This in turn yields `UMPManager.ShowOnStartCo`, which requests a consent
information update at `0x162a96c`. Its timeout setting permits 8–40 seconds
or a null value. Null selects a callback-only wait at `0x162acd0`. If that
callback never arrives, the loader cannot advance.

Fast startup returns a present one-second `Nullable<float>` from the timeout
getter (token `0x0600273e`). The existing predicate checks callback completion
first, then elapsed real time. An unanswered request follows the existing error
path. Age policy, consent results and the separate wait for an interactive form
are unchanged. This explains a possible stall at that progress marker. Device
logs and timing would be needed to confirm which wait affected a particular launch.

## Unlimited Save me

Jump inlines its decision in `SubmitGameOver` (token `0x0600540f`). The edit
takes the offer path for every loss in OncePerRun mode. Off, EveryDeath, screen
readiness, existing popup checks and the decline handler keep their original code.

Matching Numbers checks the stage count and a three-per-session limit in
`CanShowSaveMePopup` (token `0x06006b05`). The new branch lands at the ordinary
board checks. A valid shuffle or bonus add must still be possible. The branch in
`CompleteSaveMeRescue` (token `0x06006b0a`) skips both counter increments and
lands at the common cleanup. Saved counters have only two and four bits.
Existing values stay intact even after many rescues. No reward is auto-granted.

## Strict loader

`libmain.so` is byte-identical to the already-audited 3.15.3 ARM64 helper.
The existing strict-v2 edit remains independently verified at file `0xd54`,
`21 00 80 52` → `1e 00 00 14`: explicit-path load failure returns through the
normal epilogue with a null handle instead of retrying basename `dlopen`.
No new loader offset/hash is needed.

The original new Unity DEX was inspected: `getUnityNativeLibraryPath(Context)`
still contains the four-instruction `nativeLibraryDir` resolver; `loadNative(String)`
still has three registers, two try/catch ranges, and the same native-load success
branch shape. Existing strict-v2 helper injection therefore applies. The output
verifier requires the strict-v2 marker (no diagnostic-only downgrade), all three
final manifest hashes, stock Unity engine hash, the strict resolver and all three
load hooks, preserved catches, and the actual success branch target before readiness.
Runtime canonical-path/process-mapping checks are unchanged; see
`offlinegames-strict-loader.md` for diagnostics and limits.

## Verification

| Selection | Final `libil2cpp.so` SHA-256 |
|---|---|
| All five | `beacdf921f593d125eef8e655f367ce9c0a334e7b1bf3efc26fb81ea9d9a6138` |
| Three ad patches | `5fbfdac4de8b124d5eb5d6bbaf0c2ad27489a57a2a7bc63d19b2baf6b06102e9` |
| Fast startup | `99208d98dce49f326946eab92f8e4d9b9a28d18f748f959fdadae947b104134d` |
| Unlimited Save me | `2987cd90787dd7f7cd9790509b815ea7e19427f044728d77507cab5b00ad358a` |

`OfflineGamesNativeTableTest.java` exercises the compiled production validator,
including subset composition, upgrades from the previous tap handler, repeated
application and rejection of other native changes. The APK verifier checks the
manifest, DEX hooks, mapped tokens and whole-library output. Unicorn executes
the modified ARM64 paths with engine, configuration and board calls stubbed.

```sh
# Use androguard 4.1.4 and unicorn 2.1.4.
OFFLINEGAMES_3171_LIBRARY=/absolute/path/to/original/libil2cpp.so \
  python -m unittest discover -s scripts -p 'test_offlinegames_profiles.py'
python scripts/verify_offlinegames.py INPUT.apks PATCHED.apk --fast-startup --unlimited-save-me
```

For device checks, compare warm starts offline, online and with traffic dropped.
Confirm the toast appears after loading and each ad tap closes once. Repeat
rescues, then decline one and check that Play again still works. Native emulation
does not measure Android launch times or exercise touch input.
