# Car Scanner 2.2.64

The latest reviewed target is **2.2.64 / arm64-v8a only**. `com.ovz.carscanner`,
versionName `2.2.64`, versionCode `42002064`, minSdk 23, targetSdk 36, compileSdk 36.
Original APK `../OriginalApps/Car_Scanner-2.2.64.apk`, SHA-256
`01ab6b199fe764151549737314e1c60330be2daa03ff063fb8272f7f129a1840`. Evidence and
provenance: `E:/Morphe/Skills/inspection-evidence/.inspect-carscanner-2.2.64`.

`CarScanner264` adds the reviewed arm64 implementation. The dispatcher recognizes
its assembly-store hash after the retained 2.2.52 implementation and before the
preserved 2.2.42 and 2.2.21 implementations; the 2.1.50 legacy blob store is handled
separately. Both premium alternatives use this implementation for 2.2.64. Unknown or
already modified 2.2.64 arm64 stores fail with an explicit error unless the
experimental alternative's generic fallback can locate the targets structurally
(below). Choose only one premium alternative.

The **guard** (`libusbtransport.so`) and **decoder** (`libvndctx.so`) are
byte-identical to 2.2.52, so the failure-only exit scheduler (`0x2abf0`) and the
settings/profile decoder seed selectors (`0x25d68`, `0x23fcc`) retain the same proven
instruction contracts and transformations. Only the assembly store, the decoded
`CarScannerMaui.dll` and the AOT image changed.

## Reviewed contracts

| Image | SHA-256 |
| --- | --- |
| `libassembly-store.so` | `f18eb1c6d0b0ee01771f482508b1484f8f4f55c05485395e75a77baa49b83eb6` |
| decoded `CarScannerMaui.dll` | `53dbb6ed76e467b5e84da4dab1b1dcde7db4f9a6fffafb08ce880ee49841ac7d` |
| `libaot-CarScannerMaui.dll.so` | `00f335abbdaeca1e013ca07f745a3ae5e788994f3711a42dbe1a576e2d7e9c47` |
| `libusbtransport.so` | `b44e030155fabfc3ce2617a8ad776706a2b43f872bf6644392bd2b811a756ed4` |
| `libvndctx.so` | `2c68f2179bc348ea18bd7e40ba18fb2c21a1b6d77cb98959387994336f2765c5` |

The store is XABA `0x80010003` at ELF payload 16384, with **226** descriptors and
**5876** index bytes. Descriptor **197**, XALZ index **127**, identifies the shared
assembly at file offset **10135639** (3 mod 4, so one leading pad byte is inserted),
compressed length 24831299, decoded length 40342528.

Independent metadata inspection confirms:

- `SharedSettings::get_AdsProductPurchased`, token `0x06001593`, instance bool(),
  signature `20 00 02`, RVA `0x6b614`, body file offset `0x69814`, header
  `0x00043013`, 124 IL bytes.
- `OBDDataReader/<>c::k`, token `0x06002dd2`, instance bool(string), signature
  `20 01 02 0e`, RVA `0x14fadc`, body file offset `0x14dcdc`, header `0x00053013`,
  223 IL bytes. This build obfuscates the compiler-generated lambda name that was
  `<Initialize>b__181_0` in 2.2.52; the method is the ECU certificate predicate
  identified by signature and IL shape (`call get_AppMarket; ldc.i4.0; bne.un.s`).
  Its fat header has InitLocals and a non-zero local signature token `0x1100004f`.
  Both IL bodies become `ldc.i4.1; ret` with unreachable NOP padding.

Mono AOT format **187**: `mono_aot_file_info` at VA `0x16ebae8` (file `0x16dfae8`),
method-address table VA `0x16c6718`. Getter slot file `0x16c3d60` (`BL 0x97aa57e8`)
targets the compiled body at file `0x15dd00`; predicate slot file `0x16c9e5c`
(`BL 0x97b9a035`) targets file `0x535f30`. Both prologues
(`0x910003fda9ba7bfd`, `0x910003fda9bd7bfd`) are accepted by the structural
prologue check and become `mov w0,#1; ret` before any stack changes.

The repackaging failure scheduler at guard `0x2abf0` (`a9bd7bfd`) becomes `ret`;
JNI, hash validation and transport methods are unchanged. The decoder's variant-1
and variant-2 seed selectors at `0x23fcc` and `0x25d68` (`1a881128`) become
`mov w8,w9` so the settings and profile transforms keep their normal seeds.

## Mapped-PE alignment

The 2.2.64 block starts at `10135639` (3 mod 4). The shared repacker's generic
`(-start) & 3` leading padding therefore inserts one byte, mapping the plain PE at
aligned file offset `10135640`; trailing padding is `(24831299 - 1 - 40342528) & 7`
= 2 bytes, delta = 15511232. The verifier proves the alignment invariant: the
511-byte settings reader (token `0x0600157f`, RVA `0x6afd0`, PE `0x691d0`, fat
finally section at `0x693dc` with header `0x1c41`, flags `2`) is read correctly at
the aligned mapped address, and a deliberately two-byte-misaligned mapping
misreads it.

## Experimental generic fallback (future builds)

The **Car Scanner - Premium status (Experimental)** alternative has no version
restriction. For known builds (2.1.50, 2.2.21, 2.2.42, 2.2.52, 2.2.64) it uses the
reviewed exact implementation selected by store hash. For an **unknown** arm64
build whose store, assembly and AOT image match none of the reviewed hashes, it uses
`CarScannerGeneric`, a best-effort structural transformation:

- The main application assembly is located in the XABA store by content (largest
  XALZ block containing `CarScannerMaui.dll`), not by hash.
- The premium getter is located by its stable metadata identity — method name plus
  signature (`get_AdsProductPurchased` / `20 00 02`) — and its IL body is rewritten
  to return true.
- The ECU certificate predicate is located first by the stable name/signature
  (`<Initialize>b__181_0` / `20 01 02 0e`) for older builds. If the compiler-generated
  lambda is renamed or obfuscated, the fallback finds the unique bool(string) method
  whose IL starts with `call get_AppMarket; ldc.i4.0; bne.un.s`, resolving
  `get_AppMarket` by name (its enum return type signature changes between builds).
  Its IL body is then rewritten to return true.
- The compiled AOT bodies are resolved through the `mono_aot_file_info`
  method-address table (format 187) for the discovered MethodDef rows, verified to
  begin with a standard AArch64 frame prologue, and rewritten to `mov w0,#1; ret`.
  A method with no compiled body (sentinel slot) is left to the IL rewrite.
- The store is rebuilt with the same generic plain-PE placement and ELF relocation
  the exact implementations use.
- The repackaging guard and the settings/profile decoder are verified at their
  known instruction words and disabled; these libraries have been byte-identical
  across every reviewed version.

Anything that cannot be located with confidence throws, so a corrupt store is never
written. This is **not** an automatic port: a genuinely changed future binary may
still fail here and need review. The structural predicate fallback now tolerates
renamed compiler-generated lambdas and changed enum type tokens.

## Verification

Use Java 21 and the workspace Android SDK:

```powershell
.\build-local.ps1 :patches:buildAndroid :patches:generatePatchesList `
  :patches:verifyCarScanner264 :patches:verifyCarScanner264Bundle `
  :patches:verifyCarScannerGeneric :patches:verifyAndroidBundle
```

- `verifyCarScanner264` checks managed mutation scope, all 225 other assemblies,
  ELF relocation/bounds, the exact native mutation scope, the settings byte round
  trips, the alignment invariant and rejection of changed/already-patched resources.
- `verifyCarScanner264Bundle` discovers and applies each alternative independently
  to the original and reloads the rewritten store.
- `verifyCarScannerGeneric` proves the experimental structural fallback reproduces
  the exact 2.2.52 and 2.2.64 store/AOT/guard/decoder byte-for-byte, passes all exact
  structural checks, and fails safe on malformed input.

### Completed checks

`buildAndroid`, `generatePatchesList`, `verifyAndroidBundle`, `verifyCarScanner264`,
`verifyCarScanner264Bundle` and `verifyCarScannerGeneric` passed (both 2.2.52 and
2.2.64 generic proofs). See the provenance JSON in `.inspect-carscanner-2.2.64` for
every hash, token, RVA and AOT slot.

Device UI, restart/settings persistence and real ECU connectivity on 2.2.64 require
separate validation. No APK was signed or installed. No release version was changed.

## Porting the next build

1. Extract the four `lib/<abi>/` libraries above from the new original into
   `E:/Morphe/Skills/inspection-evidence/.inspect-carscanner-<version>` and decode
   `CarScannerMaui.dll` from the XABA store.
2. Compare hashes with `.inspect-carscanner-2.2.64/provenance.json`. Guard and decoder
   have been byte-identical so far; if either changed, re-review it before reusing
   the known instruction words.
3. Resolve the getter and predicate by metadata identity; newer builds may obfuscate
   compiler-generated names, so confirm the predicate by signature and IL shape
   (`call get_AppMarket; ldc.i4.0; bne.un.s`). Resolve their AOT slots through the
   `mono_aot_file_info` method-address table and check the store block start mod 4.
4. Copy `CarScanner264.java` to a new versioned class with the new constants, select
   it by store hash in `CarScannerManagedPatch`, add the version to
   `CarScannerCompatibility`, and add versioned verifiers and Gradle tasks.
5. Point `VerifyCarScannerGeneric` at the new build (keep older builds in its loop):
   the generic fallback must still reproduce the exact output byte for byte.
6. Write the provenance JSON, a versioned doc, and update `AI_Guide.md`,
   `.github/readme-apps/com.ovz.carscanner.md`, the README table row, and the
   `morphe-*` skills; then run `generatePatchesList` and
   `.github/scripts/generate_patches_readme.py Santodan/santodan-patches main`
   (on Windows set `PYTHONIOENCODING=utf-8`, or its final emoji print fails after
   the README is written).
