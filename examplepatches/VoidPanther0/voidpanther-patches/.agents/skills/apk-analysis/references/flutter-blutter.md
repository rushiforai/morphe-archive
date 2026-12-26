# Flutter / Blutter

Staging, Dart snapshot analysis and ARM64 byte evidence for Flutter targets.

## Detection
- Recon finds `libapp.so`, `libflutter.so` or `flutter_assets`.
- Expect `.dart` symbols, `Isolate_snapshot` and `Typed_data` boundaries.
- Confirm the Flutter engine and app AOT snapshot layout from `recon.json`
  before choosing a hook point.

## Snapshot map analysis
1. Locate the main isolate snapshot (`libapp.so`) and its `Typed_data` regions.
2. Trace `Typed_data` fields that reference string constants or function table
   entries from the Dart snapshot.
3. Identify `Isolate.Port` / isolate boundaries for inter-isolate messages.
4. Record candidates as evidence; do not dump full snapshots into context.

## Blutter staging workflow
1. Run the local staging helper to unpack native libraries and prepare a
   working directory:
   `python tools/blutter_stage.py --package <pkg>`
2. Run Blutter against the staged `libapp.so` and summarize its output; keep
   generated files under `workspace/<app>/`.
3. Verify the target function and its offsets in the disassembly; record
   address, original bytes, and expected patched bytes.
4. Choose a build-time byte patch (`hexPatch` in Morphe 2.9.0+) or a runtime
   hook where a byte patch is impractical.
5. Byte-assert the patched offset and re-check neighboring instructions.

## ARM64 byte evidence
- Record the target function address, surrounding instructions and data
  references.
- For native symbols, record `JNI_OnLoad` entries and any `RegisterNatives`
  table entries.
- Preserve TLS pinning and integrity checks when patching native sections; if
  a check covers the modified bytes, either patch the checking site too or
  choose another hook.

## Form-factor and variant signals
- Android TV `LEANBACK_LAUNCHER` -> TV-safe UI hooks.
- IME `InputMethodService` -> exclude password/URI/email/number fields.
- React Native `index.android.bundle` + OkHttp/MMKV -> hook JS bridge/storage
  boundaries, not obfuscated bundle internals.

## Anti-patterns
- Do not use raw `jadx`/`apktool` when `tools/auto_extract.py` or `tools/pipeline.py` can do the job.
- Do not dump the whole Dart snapshot or disassembly into context.
- Do not grep through obfuscated JS bundle internals.
- Do not guess snapshot offsets; verify bytes before and after patching.
