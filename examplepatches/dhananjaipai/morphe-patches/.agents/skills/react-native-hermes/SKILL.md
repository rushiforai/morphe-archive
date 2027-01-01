---
name: react-native-hermes
description: Use when patching a React Native Android app whose logic or feature gates live in a Hermes bytecode bundle such as assets/index.android.bundle (HBC magic 0x1f1903c103bc1fc6, version field at header offset 8), especially when smali/dex contains little or no app logic. Covers identifying the bundle, getting a matching hermesc, parsing HBC file/function/string tables, locating a gate function, byte-patching it from a Morphe RawResourcePatch, updating the footer SHA-1, and verifying the patched bundle.
---

# React Native + Hermes patching

Use this when app logic is compiled into `assets/index.android.bundle` (Hermes bytecode, HBC) instead of Java/Kotlin dex code.

## 1. Confirm the bundle is Hermes

```bash
unzip -l app.apk | grep -E 'index\.android\.bundle|libhermes|libjscexecutor'
unzip -p app.apk assets/index.android.bundle > tmp/bundle.hbc
python3 - <<'PY'
import struct
b = open('tmp/bundle.hbc','rb').read(32)
print('magic  =', hex(struct.unpack_from('<Q', b, 0)[0]))
print('hbc_version =', struct.unpack_from('<I', b, 8)[0])
PY
```

Expected magic: `0x1f1903c103bc1fc6`. Note the HBC version for later.

If there is no `assets/index.android.bundle`, or the file starts with plain JavaScript text, this skill may not apply.

## 2. Find the real gate in source or disassembly

1. Search the upstream source if available for the feature gate/flag (e.g. `isPremium`, `isPro`, `unlock`, `gate`, `purchaseStore`, feature checks).
2. Identify one small exported gate function that all callers use, instead of patching every screen.
3. If source is unavailable, use function names in the Hermes dump (below). Hermes often retains function names even in release builds.
4. If the gate is server-verified and the server omits data until purchase, local patching cannot unlock it. Stop and report that.

## 3. Get a matching Hermes compiler/disassembler

The HBC version must match the `hermesc` version. Install/extract the compiler used by the app's React Native version (for example from `node_modules/hermes-compiler`, or `npm pack hermes-compiler@<matching-version>`). The binary is usually at `package/hermesc/linux64-bin/hermesc` (or the OS equivalent).

Disassemble:

```bash
hermesc -b -dump-bytecode tmp/bundle.hbc > tmp/bundle-dump.txt
grep -n -A6 -B2 'NCFunction<TARGET_NAME>' tmp/bundle-dump.txt
```

Use the dump to confirm the target function body is what you expect (for example, `LoadConstFalse r0; Ret r0`).

## 4. HBC v98 format reference

Values are little-endian. Verify layouts against the Hermes source for other HBC versions.

File header is 128 bytes:

- `0`: magic `uint64` (`0x1f1903c103bc1fc6`)
- `8`: version `uint32` (98 in this format)
- `12`: sourceHash `[20]byte` (not runtime-validated in normal execution)
- `32`: fileLength `uint32` (includes the 20-byte footer)
- `36`: globalCodeIndex `uint32`
- `40`: functionCount `uint32`
- `44`: stringKindCount `uint32`
- `48`: identifierCount `uint32`
- `52`: stringCount `uint32`
- `56`: overflowStringCount `uint32`
- `60`: stringStorageSize `uint32`
- `64..111`: other uint32 tables/offsets (bigInt, regExp, literal buffer, object keys, shapes, switch imms, segment, cjs modules, function sources, debugInfoOffset)
- `112`: options `uint8`, padding to 128

Function headers start at `128`. Each small header is 12 bytes:

```
word1 = u32[0]
  offset       = word1 & 0x1ffffff      (25 bits)
  paramCount   = (word1 >> 25) & 0x1f
  loopDepth    = (word1 >> 30) & 0x3
word2 = u32[4]
  bytecodeSize = word2 & 0x3fff         (14 bits)
  functionName = (word2 >> 14) & 0xff   (string id, 8 bits)
  numRegs      = (word2 >> 22) & 0x1f
  nonPtrRegs   = (word2 >> 27) & 0x1f
bytes[8..11]:
  frameSize, readCacheSize, writeCacheSize, flags
flags bit 0x20 = Overflowed, bits 6-7 = function kind
```

If `Overflowed` is set, the real header is a 40-byte large `FunctionHeader` at:

```text
largeHeaderOffset = (functionName << 24) | (word1 & 0x1ffffff)
```

Large header fields (each `uint32` except tail bytes):

```
+0   Offset
+4   ParamCount
+8   LoopDepth
+12  BytecodeSizeInBytes
+16  FunctionName (full string id)
+20  NumberRegCount
+24  NonPtrRegCount
+28  FrameSize
+32  ReadCacheSize (u8)
+33  WriteCacheSize (u8)
+34  NumCacheNewObject (u8)
+35  PrivateNameCacheSize (u8)
+36  flags (u8)
```

String table offsets after function headers (4-byte aligned):

```text
stringKindsOffset         = align4(128 + functionCount * 12)
identifierHashesOffset    = align4(stringKindsOffset + stringKindCount * 4)
smallStringTableOffset    = align4(identifierHashesOffset + identifierCount * 4)
overflowStringTableOffset = align4(smallStringTableOffset + stringCount * 4)
stringStorageOffset       = align4(overflowStringTableOffset + overflowStringCount * 8)
```

Small string table entry (`uint32`):

```
isUTF16 = entry & 1
offset  = (entry >> 1) & 0x7fffff
length  = entry >> 24
```

If `length == 0xff`, `offset` is an index into the overflow table at `overflowStringTableOffset + index*8` containing `(realOffset: u32, realLength: u32)`.

String bytes start at `stringStorageOffset + offset`; ASCII is `length` bytes, UTF-16 is `length*2` bytes little-endian.

Use function name string IDs to match `TARGET_NAME`. Include a cache for `id -> String`; many functions share names/IDs.

## 5. Patch the target function

For a function with at least 4 bytecode bytes, overwrite its first 4 bytes and leave any remaining bytes unreachable.

For HBC v98 with register `r0`:

```text
LoadConstTrue  r0; Ret r0  = 95 00 76 00
LoadConstFalse r0; Ret r0  = 96 00 76 00
```

Confirm opcodes for other versions by compiling a 3-line JS function with the matching `hermesc` and inspecting the dump. If the target body is smaller than 4 bytes, fail clearly rather than corrupting the bundle.

After changing bytecode, update the footer SHA-1:

- `footerOffset = fileLength - 20`
- `SHA1(bytes[0 until footerOffset])`
- write the 20-byte digest at `footerOffset`

The `fileLength` field is at header offset 32. Do not rely on the file's `size()` if it has trailing data.

## 6. Implement as a Morphe RawResourcePatch

Use a resource patch, not a smali patch. Read/write the extracted bundle through `resourceFile`, and fail if the format or target is not found.

Skeleton:

```kotlin
package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourceFile
import java.io.File
import java.security.MessageDigest

private const val HBC_MAGIC = 0x1f1903c103bc1fc6L
private const val HBC_VERSION = 98L
private const val HEADER_SIZE = 128
private const val TARGET_NAME = "REPLACE_WITH_GATE_FUNCTION"
private val UNLOCKED_BODY = byteArrayOf(0x95.toByte(), 0x00, 0x76, 0x00)

@Suppress("unused")
val patchName = rawResourcePatch(
    name = "Unlock <Feature>",
    description = "Unlocks <feature> without a purchase.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TARGET)

    execute {
        patchHermesBundle(resourceFile("assets/index.android.bundle"))
    }
}
```

Inside `patchHermesBundle(file)`:

1. Read bytes and validate magic/version/minimum size.
2. Read header field counts and compute string table offsets; validate all ranges are within `fileLength`.
3. Implement `readString(id)` using the small/overflow string table rules above.
4. Loop every function header:
   - Decode small or large header.
   - Resolve `functionNameId` via cache.
   - If name equals `TARGET_NAME`, validate body offset/size and overwrite the first bytes with `UNLOCKED_BODY`; count matches.
5. If zero matches, throw `PatchException`.
6. Recompute and write the footer SHA-1, then `file.writeBytes(bytes)`.

Use `Long` for offsets and range checks to avoid signed overflow. Keep all user-facing failures as `PatchException` with the missing function name/version.

## 7. Verify

1. Rebuild:

```bash
GRADLE_USER_HOME=$PWD/tmp/gradle-home ./gradlew buildAndroid
```

2. Apply with Morphe Desktop CLI:

```bash
java -jar morphe-desktop.jar patch \
  -p patches/build/libs/patches-1.0.0.mpp \
  -o tmp/patched.apk --unsigned -f app.apk
```

3. Extract the patched bundle and confirm:
   - body bytes at the target offset are `95 00 76 00` (or chosen return body),
   - footer SHA-1 matches `SHA1(bytes[0:fileLength-20])`,
   - `hermesc -b -dump-bytecode` succeeds and shows the patched function returning true.

## Common mistakes

- Reading the 8-bit `functionName` from a small header for large-name functions: those require the overflowed large header.
- Patching a random string/function name without checking source or dump.
- Forgetting the 20-byte footer SHA-1 update.
- Changing code length without relocating all offsets; prefer fixed-size 4-byte overwrite.
- Treating server-side entitlement checks as local gates.
- Assuming "premium" means something other than the app's own feature gate; verify the actual feature checks in source first.
