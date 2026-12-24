# Multi-Runtime Patching

Most Android apps are not only Java/Kotlin. Identify the runtime layer first,
then patch the layer that decides the behavior. See
`.ai/steering/03-common-bypass-patterns.md` for PairIP.

## Evidence levels

Never say “verified” alone. Use these labels:

| Label | Means |
|---|---|
| **static** | Source compiles, fingerprints resolve, expected bytes/literals exist |
| **packaging** | The real patcher applied it and the entry reads back changed in the output APK |
| **runtime** | Observed on a device: A/B markers, screenshots or prefs state |

A patch that applies is not a patch that works. If the symptom did not change,
prove the patch applied (read the output binary back), then re-aim.

## Binary edit rules

1. **Assert before writing.** Every byte edit checks the expected bytes at the
   offset and throws with the observed bytes on mismatch.
2. **Exactly once.** Count matches and require one. A short signature can match
   hundreds of places.
3. **Length-preserving only.** No re-layout pass exists for native code.
4. **Retarget, do not NOP.** A conditional's fall-through often rejoins the path
   you meant to skip. Branch to the block you want.
5. **Reuse the app's own early return.** Keeps frame teardown and conventions
   correct.
6. **Patch the callee, not the callers.** Enumerate callers repo-wide first.
7. **Patch the single writer, not the many consumers.**
8. **Minimal edit surface.** One replacement beats a logic rewrite.
9. **Idempotent.** Recognise your own output and report “already patched”.
10. **Fail with context.** Include app version, snapshot hash, offset, expected
    bytes, observed bytes and the recovery step.

## Flutter / Dart AOT (`libapp.so`, arm64)

Detect:

- `lib/arm64-v8a/libapp.so`
- `lib/arm64-v8a/libflutter.so`
- `assets/flutter_assets/`
- the Dart AOT magic in `libapp.so`

Workflow:

1. Pull every split and apktool the base.
2. Stage natives with `python tools/blutter_stage.py --package <pkg>`.
3. Run `blutter` yourself, then re-run with `--check`.
4. Read function bodies in `asm/<pkg>/<file>.dart`. Each function starts with a
   `// ** addr:` header. `pp.txt` holds strings; `objs.txt` does not hold Dart
   function names.
5. Confirm a function `addr` is the `libapp.so` file offset by checking the
   AArch64 prologue (`stp x29, x30, [sp, #-16]!`, `mov x29, sp`,
   `sub sp, sp, #N`) once per snapshot.
6. Enumerate callers repo-wide before patching a caller. Prefer a shared callee.
7. Patch with `rawResourcePatch` (or `hexPatch` if your patcher version
   documents it) using `get("lib/arm64-v8a/libapp.so", false)`, a byte array and
   an assert helper.

ARM64 branch rewrites (recompute the offset for the new target):

| Intent | Example |
|---|---|
| Force a `tbz` skip | `tbz w0, #4, target` -> `b target` |
| Force a `b.ge` path | `b.ge target` -> `b target` |
| Keep the app's early return | branch to the existing `return false` block |

Example assertion helper shape:

```kt
private fun applyPatch(
    bytes: ByteArray,
    offset: Int,
    expected: ByteArray,
    replacement: ByteArray,
    label: String,
) {
    require(expected.size == replacement.size) { "$label must be length-preserving" }
    val actual = bytes.copyOfRange(offset, offset + expected.size)
    if (!actual.contentEquals(expected)) {
        error("$label at 0x${offset.toString(16)}: expected ${expected.toHex()}, got ${actual.toHex()}")
    }
    replacement.copyInto(bytes, offset)
}
```

Dart object-pool boolean swaps:

- AOT materialises `true`/`false` from object-pool slots, often as
  `add xN, <pool base>, #offset`.
- Locate both slots from the blutter dump, byte-assert the instruction, then
  swap the offset only when the target slot is the opposite boolean.
- Offsets change per snapshot. Re-derive them; never carry them across versions.

Equal-length host string rewrites:

- Find the exact host string in the snapshot and count matches; require one.
- Replace with the same number of ASCII bytes. A different length changes
  offsets and is not safe without a re-layout.
- Verify the patched string reads back from the output APK.

Pin every native offset to the app version, Dart version and snapshot hash. On a
mismatch, fail loudly and tell the next person to re-run blutter.

## React Native / Hermes

Detect:

- `assets/index.android.bundle`
- `libhermes.so`, `libreactnativejni.so`
- Hermes magic `0x1F1903C103BC1FC6` (little-endian)

Workflow:

1. Disassemble with `hermes-dec`.
2. Find the function by opcode shape, string constants or event names.
3. Make length-preserving opcode edits. Fill a removed tail with `Unreachable`
   (`0x00`) when needed.
4. Recompute the bundle SHA-1 before writing; Hermes validates it.
5. Assert the exact bytes at each site and keep the edit count minimal.
6. Verify the bundle reads back changed and the app runs.

Hermes has no re-layout pass. A different-length edit invalidates every later
offset and the hash.

## Unity / IronSource / LevelPlay

Detect:

- `libunity.so`, `libil2cpp.so`, `libmono.so`
- `assets/bin/Data/`
- `UnityPlayerActivity`
- IronSource / LevelPlay adapter classes

Workflow:

- Prefer the Java/mediation layer for ad gating: find the show/load callback and
  gate it. That survives Unity scene changes better than an IL2CPP offset.
- Fingerprint stable SDK class names and callback shapes, not obfuscated names.
- For IL2CPP, dump with Il2CppDumper and treat every offset as build-pinned.
  Byte-assert the instruction before rewriting it.
- Do not remove call sites; stub the show path so state and callbacks stay sane.
- Test the rewarded flow separately: it may share the interstitial gate.

## Native `.so` and GLSL shaders

Detect:

- ELF files under `lib/<abi>/`
- embedded shader text such as `#version 300 es`, `uniform`, `gl_FragColor`
- `strings lib/<abi>/<name>.so | rg '#version|gl_FragColor|main'`

Workflow:

- Confirm whether the shader is compiled into the `.so` or loaded from
  `assets/`. The asset can be a stale leftover.
- For embedded GLSL, replace equal-length source text and assert the old text
  occurs exactly once.
- For native code, find the function in Ghidra/radare2, byte-assert the
  prologue, then retarget the branch.
- Patch every ABI you claim to support, or declare only the tested ABI.
- Rendering changes need a visual check; logcat may show nothing.

## Detection table for recon

| Signal | Runtime | Next |
|---|---|---|
| `libapp.so` + `libflutter.so` + `flutter_assets` | Flutter / Dart AOT | blutter, byte-asserted `libapp.so` edits |
| `assets/index.android.bundle` + `libhermes.so` | React Native / Hermes | hermes-dec, length-preserving bundle edits |
| `libunity.so` / `libil2cpp.so` / `assets/bin/Data` | Unity | mediation-layer gate first, IL2CPP offsets second |
| `libmono.so` | Unity Mono | smali/assembly plus managed DLL inspection |
| `lib*.so` with `#version 300 es` strings | Native / GLSL | equal-length shader or branch edit |
| `classes*.dex` only | Java/Kotlin | smali fingerprints |

## Checklist

- [ ] Runtime layer identified and recorded in recon.
- [ ] Native file and ABI recorded.
- [ ] Snapshot/build pinned in the patch.
- [ ] Every offset byte-asserted and exactly-once.
- [ ] Edit is length-preserving.
- [ ] Patch is idempotent.
- [ ] Output APK read back and byte diff counted.
- [ ] Device A/B exists, or the doc says why not.
- [ ] Static, packaging and runtime results are labelled separately.
