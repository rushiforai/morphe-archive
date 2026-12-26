# Native `.so` Patching

Build-time and runtime patching of plain native libraries.

## Detection
- Recon finds a native `.so` target, a `System.loadLibrary(...)` site, or
  Go/Rust networking/attestation code in the app.
- Look for `PackageManager` signature queries, package-name comparisons,
  integrity/attestation checks, and tamper branches.

## Build-time patching (Morphe 2.9.0+)
1. Extract the target `.so` (for example with `ar`/zip tools or the apktool
   output) and write it under `workspace/<app>/`.
2. Disassemble with an ARM64-capable objdump or a suitable binary analysis
   tool; locate the function containing `JNI_OnLoad`, `RegisterNatives`, or the
   target logic.
3. Record the exact file offset, original bytes and replacement bytes.
4. Apply the build-time patch with Morphe 2.9.0+ APIs verified in
   `docs/4_apis.md` (`hexPatch` or the unified native patch API available in
   your Morphe version).
5. Byte-assert the patched offset; verify the surrounding instructions still
   make sense and the ELF remains loadable.

## Runtime patching (app-private storage)
Use only when a build-time patch is impractical:
1. Write the patched `.so` into the app's private storage and arrange for it
   to be loaded (library path substitution or `LD_PRELOAD` in a controlled
   wrapper).
2. Preserve TLS pinning and attestation behavior you do not intend to change;
   patching one guard can activate another.
3. Verify the loaded library on device with `adb shell` against the installed
   package when available.

## JNI guard and clone-check evidence
- If guards bind package name or signature, prefer patching the original
  package rather than a side-by-side clone.
- Record `JNI_OnLoad`, `RegisterNatives`, and signature/package/hash strings as
  evidence before recommending cloning.
- If native guard evidence is incomplete, stop and mark the target
  `INCONCLUSIVE`.

## Anti-patterns
- Do not run raw `jadx`/`apktool` when `tools/auto_extract.py` or `tools/pipeline.py` exists; use helpers first.
- Do not recommend a side-by-side clone when native guards bind package
  signature or installer.
- Do not dump entire `.so` disassembly into context; focus on the target
  function and nearby data.
- Do not patch bytes without recording and asserting both original and
  replacement values.
