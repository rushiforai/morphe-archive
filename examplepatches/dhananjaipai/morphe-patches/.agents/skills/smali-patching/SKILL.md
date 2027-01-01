---
name: smali-patching
description: Use when investigating or patching an Android app's dex/smali bytecode or resources with a Morphe patch. Covers inspecting APKs, finding the smallest local gate, authoring fingerprints and bytecodePatch/resourcePatch code, patcher API pitfalls, and verifying by applying the built .mpp to a real APK.
---

# Smali and resource patching

Use this for Java/Kotlin apps where the gate lives in `classes*.dex`, resources, or manifest XML. For apps whose logic lives in `assets/index.android.bundle`, use `react-native-hermes` instead.

## 1. Inspect the APK

Keep all work under `tmp/`:

```bash
aapt dump badging app.apk | grep -E '^package:|^sdkVersion|^targetSdkVersion'
unzip -l app.apk | grep -E 'classes.*\.dex|resources\.arsc|AndroidManifest.xml|assets/|lib/'
mkdir -p tmp/com.example.app-1.2.3
apktool d -o tmp/com.example.app-1.2.3/apktool app.apk
jadx --no-res -d tmp/com.example.app-1.2.3/jadx app.apk
```

Record package name, version name, version code, and split/file type before writing anything. Search decompiled sources for the behavior and its gate (`isPremium`, `isPro`, `isUnlocked`, `purchase`, `entitlement`, `billing`, feature checks). Prefer upstream source when available, but verify candidates against the compiled DEX: R8 can inline small upstream helpers into callers, so a source method may not exist in the APK. If it was inlined, patch the shared compiled gate that actually controls the behavior.

## 2. Pick the gate

- Find the smallest shared method that answers the question or controls the surface. Patch that callee, not every caller.
- Check callers repo-wide before choosing a site; one shared method may serve several screens.
- Decide who enforces the rule. A check computed in the app process can usually be patched. A server decision, a response that omits data until purchase, or a check in another process (Play Services, a separate service) usually cannot. Stop and report instead of shipping a no-op patch.
- Prefer a single writer of a flag or a single return value over many consumers of it.
- Record what the original method does for every input before replacing its body; preserve null/empty/no-match fall-through behavior unless the change is deliberate.

## 3. Fingerprints

Use `fingerprint { ... }` and named objects so failures identify the selector. Declare compatibility from `Constants.kt`.

- Anchor on stable strings, resource names/IDs, framework calls, and observable behavior. Avoid obfuscated class/method names (`yi1.d`, `b`) unless nothing else survives; they drift between versions.
- Pin the minimum: every extra constraint (`definingClass`, `parameters`, `returnType`, access flags) is another thing that can drift.
- Filters such as `string`, `literal`, `fieldAccess`, `methodCall`, `opcode`, `checkCast`, `instanceOf`, `newInstance` match in program order. Two identical filters match two occurrences.
- `fieldAccess` matches reads and writes; pin constructor/parameter context when the same field is also assigned in `<clinit>`.
- Require exactly one match unless the patch is explicitly designed for multiple identical sites. Do not silently take the first match.
- Use string/resource lookups that exist in every supported version. Version-dependent features get their own compatibility target list and a guard (`methodOrNull`) while some supported versions lack the feature.
- Never pin absolute file offsets, dex indices, or magic values from one APK unless the format is snapshot-pinned and the patch fails loudly on mismatch.

## 4. Patch APIs and pitfalls

Use `bytecodePatch { ... execute { ... } }` for dex and `resourcePatch { ... execute { document(...) ... } }` for manifest/XML. Use `rawResourcePatch` for bundled raw assets such as Hermes/Flutter payloads. Use `extendWith("extensions/extension.mpe")` only when fixed-value smali overrides are not enough; injected smali calls the extension with `invoke-static`/`invoke-static/range`.

- Resolve a fingerprint's matched method in `execute` through `.method` and read match indices with `fingerprint.instructionMatches[i].index`. Use `instructionMatchesOrNull` when an optional site may be absent.
- Read operands by casting `instructionMatches[i].instruction` (for example `as TwoRegisterInstruction`) to get registers. Do not hardcode a register when the matched instruction gives you one.
- `invoke-*` and `iget`/`iput` use 4-bit register operands (`v0`-`v15`). Registers `v16+` can be dropped or mis-assembled, leaving a patch that applies and does nothing. Use a low free register or a `/range` form.
- To force a boolean return, replace the matched method body with `const/4 v0, 0x1` and `return v0` (or `0x0` for false), removing instructions from the highest index first when editing multiple sites.
- To neutralise a numeric gate, replace the compared literal rather than rewriting control flow, when the register and branch shape stay valid.
- Do not inject a backward-branching loop into an existing method. It can corrupt branch offsets into a runtime `VerifyError`. Add a new method to the class and inject an `invoke-static` + `move-result` at the call site.
- Never emit a raw label inside injected smali that will move. Use `addInstructionsWithLabels` with an `ExternalLabel` bound to a real instruction index so branch targets are rebased correctly.
- Inject at a fall-through point, never immediately before a pure branch target. Code inserted before a branch target is skipped by branches that still jump to the original instruction. Confirm reachability in the disassembly.
- When selecting a target in an obfuscated class, fingerprint a stable sibling method, then use `mutableClassDefBy(method.definingClass)` and select by return/parameter types.
- `removeInstructions(index, count)` shifts later indices; remove from the highest index down.
- Patch bodies must fail with a clear `PatchException` naming the missing method/fingerprint/version. Never silently return and produce a no-op.
- Keep one patch per source file. Give each patch its own `<App><Feature>Patch.kt` file and keep that patch's fingerprints private to that file; do not edit an existing patch file to add an unrelated patch. This keeps patches independently selectable, reviewable, and revertible.
- Kotlin block comments nest. Do not put `/*` inside a `/** ... */` KDoc; use `//` or reword.
- If a forced patch must tolerate a version without the feature, use `methodOrNull`; otherwise use `.method` so drift fails loudly.

## 5. Verify

Building is not verification. After every edit:

```bash
GRADLE_USER_HOME=$PWD/tmp/gradle-home ./gradlew buildAndroid
rm -rf patches/build/libs
GRADLE_USER_HOME=$PWD/tmp/gradle-home ./gradlew buildAndroid
java -jar tmp/morphe-desktop.jar patch \
  -p patches/build/libs/patches-*.mpp \
  -o tmp/patched.apk --unsigned -f app.apk
```

Add `--validate` to the patch command during local verification to fail if a fingerprint matches more than one method.

Then:

1. Inspect the output APK and confirm the intended method, resource, or asset actually changed. Re-extract the dex/asset or disassemble it; do not trust the build log alone.
2. Install with `adb install -r tmp/patched.apk` and test the surface when a device/emulator is available.
3. For behavior changes, compare stock vs patched (same actions, screenshots/logs/state). Record `static`, `packaging`, and `runtime` status separately in `docs/<app>/` per `patch-docs`.

If the patch applied cleanly but behavior did not change, the target is likely wrong or unreachable. Inspect callers/reachability and log unconditionally at candidate methods before adding more patch sites.
