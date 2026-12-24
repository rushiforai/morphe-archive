# Offline Games 3.17.1 (3483), Google Play ARM64

This profile adds all four existing Offline Games patches without changing the
3.15.3 ARM64 / 3.14.1 ARMv7 tables. Supply the **complete base plus ARM64 split**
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

## Independent mapping, not offset translation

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
| Store-click handler | `0x192b03c` | `0x192f03c` | `fe 0f 1e f8` → `c0 03 5f d6` (`ret`) |
| Firebase wait | `0x1608c9c` | `0x160cc9c` | `0a 01 00 54` → `08 00 00 14` (`b 0x160ccbc`) |
| Country lookup wait | `0x16095d8` | `0x160d5d8` | `60 26 00 36` → `33 01 00 14` (`b 0x160daa4`) |
| Parallel ad initialization | `0x1609db8` | `0x160ddb8` | `75 09 00 36` → `1f 20 03 d5` (`nop`) |

The rewarded control-flow layout has changed: copying the old ready/not-ready
branch's relative displacement would be wrong. The new early branch is **after**
closure allocation and stores of the original callback. Its new destination
loads that same closure into `x0`, sets `x1=0`, and calls the existing
`showHouseAd` at `0x1c0706c`, not `ShowRV` or the reward-completion callback.

The popup retains `secondsTextWrapper +0x70`, `closeButton +0x80`, `counter +0x98`,
and reward delegate `+0xa0`. Its unchanged `ClosePressed` still updates its timestamp,
invokes the delegate, then calls normal popup Close. Banner/interstitial adapters,
completion closures, and all other native bytes are unchanged. Fast startup
changes only its three instructions: requests, completion/failure callbacks,
consent handling and the existing coroutine initialization machinery remain.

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

## Executed checks and reproducibility

This port compiled all seven Offline Games Kotlin files against official Morphe
Desktop 1.19.1 with JDK 21 / Kotlin 2.3.21. `OfflineGamesNativeTableTest.java`
invoked the **compiled production validator** against original 3.17.1, 3.15.3,
and 3.14.1 libraries. Each passed all/subset output checks, idempotent repatching,
incremental composition, rejection of out-of-table mutation, wrong instruction,
wrong size, and original-input preservation. No source-regex-only runtime claim
is being made.

The independent 3.17.1 verifier then executed the production-generated native
output with Unicorn: 64 logged PASS checks for all four patches, 28 for the three
ad patches, and 37 for startup alone. Coverage includes five input counter values,
the real counter store and completed coroutine branch, no-op handler returns,
both rewarded decision values entering the existing house-ad closure with its
original argument, the entire unchanged ClosePressed invoking its reward delegate
exactly once then normal Close, all 16 Firebase NZCV combinations, both country
states, the real Firebase timeout/log/completion path, parallel coroutine arguments,
and stock-control-flow contrasts. Engine/JNI boundary calls are stubbed.

| Selected patches | Final `libil2cpp.so` SHA-256 |
|---|---|
| All four / nine edits | `6ad6a9539d330128c69e6fd64472e656616b3e31bd089923249e0e9edf2097a1` |
| Three ad patches / six edits | `ebdf1763d8f1330288dcbec03bf089fe481e7c38ecef769fa9a19797f40f06f2` |
| Fast startup only / three edits | `15050bb5ee08f033169239ed67d1a251455c0cd52c22648646991f6dfdfdce06` |

The existing rebuilt 3.15.3 all-four APK passed its complete verifier again (53
logged PASS lines). Its native output remains `8712fcd81e74bf32e35eaa147fddda4961a6cceb4f0ff86dc7ad4aa0996f469e`.
3.14.1 native emulation and strict Thumb loader tests also passed; its all-edit hash
remains `4f8b531d0240f7dcb6bd95708670610a629fb6eeae0537083ce71a3ed3a826e2`.
The mapper separately resolved all 31,396 old ARM64 Assembly-CSharp RIDs and
re-established the old ClosePressed/OpenStorePage addresses through ordinary RELA.

```sh
# Extract original metadata and native library into an isolated directory first.
python scripts/offlinegames_il2cpp.py --metadata global-metadata.dat \
  --library libil2cpp.so --output mapping.json

# Source/table and APS2 regressions; real-image rejection tests are opt-in.
OFFLINEGAMES_3171_LIBRARY=/absolute/path/to/original/libil2cpp.so \
  python -m unittest discover -s scripts -p 'test_offlinegames_profiles.py'

# Extracted-native verification, explicitly NOT a rebuilt-APK verification.
python scripts/verify_offlinegames_3171.py original.so patched.so \
  --metadata global-metadata.dat --fast-startup
# --startup-only --fast-startup checks the isolated three-edit output.

# Required after the parent combined-bundle build and APK signing:
python scripts/verify_offlinegames.py INPUT.apks PATCHED.apk --fast-startup
```

Python verification dependencies remain `androguard==4.1.4` and `unicorn==2.1.4`;
the metadata/ELF mapper itself uses only the standard library. The four unittest
cases cover compatibility/table identity, grouped/non-grouped APS2 with negative
addend deltas and malformed streams, stock-output rejection, missing edits,
unrelated mutations, unexpected startup edits and truncated originals.

The subtask evidence is in
`/home/fadaee/.hermes/cache/scratch/patchlab-20261223-offline/`: `mapping.log`,
`mapped-new.json`, `disassembly.txt`, `kotlin-compile.log`, `production-3171.log`,
`production-3153.log`, `production-3141.log`, `production-3171-final.log`,
`strict-native-3171.log`, `native-production-all.log`,
`native-ads.log`, `native-startup.log`, `profiles-final.log`,
`regression-3153.log`, `regression-native.log`, and `stock-unity-dex.txt`.
Scratch evidence is not a distributable input dependency.

**Boundary:** These subtask results establish mapping, compiled native edits and
isolated execution, plus regression verification of an existing old APK. They do
not by themselves establish the new combined bundle's rebuilt/signed APK, Android
linker behavior, ad network availability, save-data behavior or real device UI.
The parent must verify the actual new rebuilt APK with the full entry point above;
a device run must still establish runtime behavior and the strict process mappings.
