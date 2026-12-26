---
name: morphe-patching
description: Write Morphe 2.9.0+ Kotlin fingerprints, patches, extensions and smoke tests. Load after apk-analysis identifies targets.
---

# Morphe Patching

## When to Use
- `workspace/<app>/targets.md` exists with viable targets and evidence.
- Need compatibility constants, fingerprints, patches or extensions for a
  target behavior.
- Smoke-test failure requires re-anchoring or new patch logic.

## Workflow
1. **Tool-first:** use `python tools/*.py` helpers before raw `jadx`, `apktool` or verbose `./gradlew` commands when one exists. Read `workspace/<app>/targets.md`; confirm tier/quota and feasibility tags are present. If evidence is missing, run `python tools/pipeline.py auto-extract <apk> --app <app>` or `python tools/dexcheck.py --apk <apk> --app <key>` rather than bulk dumps. Never implement `[SERVER-SIDE ONLY]` targets as client patches.
2. Read the required docs before coding:
   `docs/2_2_1_fingerprinting.md`, `docs/3_structure_and_conventions.md`,
   `docs/4_apis.md`, `docs/5_patcher_changes.md`.
3. Add the compatibility declaration in `shared/Constants.kt` with the exact
   tested version and `minSdk` from recon manifest values.
4. Write `Fingerprints.kt`: one object per target named
   `<Behavior>Fingerprint`, using only stable traits (strings, method calls,
   field types, interfaces, return type, parameters). No obfuscated names.
5. Write `<Behavior>Patch.kt` with the exact metadata shape:
   `patch(name = ..., description = ..., default = ...)`, mandatory
   `compatibleWith(...)`, and the smallest `execute { ... }` hook. Use
   `finalize { ... }` only for reverse-order cleanup.
6. Hook bytecode using `instructionMatches[index].index`; apply index changes
   last-to-first; prefer `returnEarly`/`returnLate` for constant returns; use
   temporary registers `t0`, `t1`, ... in `addInstructions`.
7. Prefer an extension under `extensions/` when behavior needs only a few lines
   of Kotlin or a lifecycle hook instead of copying an app method.
8. Add a deterministic smoke test at
   `patches/src/test/kotlin/<App>SmokeTest.kt`; no network or device access,
   use `@TempDir`.
9. Self-check metadata: unique non-empty `name`, non-empty `description`
   ending with a period, non-empty `compatiblePackages` with exact package and
   version pairs, no duplicate names or malformed versions.
10. Build, test and self-heal (max 3 attempts):
    ```bash
    python tools/verify.py --app <key>
    ./gradlew test
    ```
    Validate the generated metadata and report compact pass/fail results.

## Morphe 2.9.0+ API Cheat Sheet
Verify exact signatures in `docs/` before shipping; this is the short shape.
```kotlin
// Imports (patch globals live in app.morphe.patcher.patch; Fingerprint needs no import)
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.option

// Unified patch (2.3.0+): bytecode, resources and raw files in one patch
val examplePatch = patch(
    name = "Example",
    description = "Example behavior change.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EXAMPLE)
    dependsOn(otherPatch)
    extendWith("extension.mpe")

    // Options: stringOption/booleanOption/intOption are built in;
    // option<T>() adds a custom-typed option.
    val mode by stringOption(name = "Mode", default = "safe")
    val custom by option<String>(name = "Custom")

    execute {
        ExampleFingerprint.method.returnEarly(true)
        resourceXml("res/values/strings.xml").use { strings ->
            strings.resource("app_name").text = "Example"
        }
        resourceFile("res/raw/config.json").writeText("{}")
        deleteResource("res/drawable/old.png")
        val entries = listApkEntries("lib/")
        classDefBy("Lcom/example/app/Gate;")
        mutableClassDefBy("Lcom/example/app/Flag;").methods.forEach { it.returnEarly(false) }
        document("res/values/strings.xml").use { /* DOM edits when needed */ }
    }
    finalize { /* reverse-order cleanup; close shared resources */ }
}

// Fingerprint (no import): anchors on stable traits, never obfuscated names
object ExampleFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("example_cfg_key"),
    filters = listOf(
        methodCall("Lcom/example/app/Sdk;->isEnabled(Landroid/content/Context;)Z"),
    ),
)
```
- `bytecodePatch`, `resourcePatch`, `rawResourcePatch` are deprecated legacy
  builders (removed from new code in 2.3.0); port them to `patch { ... }` with
  global functions (`resourceFile`, `deleteResource`, `document`, `resourceXml`).
- Byte editing: `Fingerprint.method` (a `MutableMethod`) with
  `addInstructions(index, smali, ExternalLabel(...))`, `replaceInstructions`,
  `returnEarly(value)`, `returnLate(value)`, `instructionMatches[index].index`,
  temporary registers `t0`, `t1`, ... and `addMethod(...)`.
- `BytecodeEditor` is not a documented Morphe 2.9.0 API in `docs/`; edit bytecode
  through `MutableMethod`/fingerprint methods above. Do not invent imports.
- `app.morphe.patcher.patch` also exports `replaceStrings(...)`,
  `matchAllMethodIndicesForEach(...)`, `addPatchInterface(...)`,
  `resourceId(...)`, `decode(...)`, `listDecodableFiles(...)`; check
  `docs/4_apis.md` and `docs/5_patcher_changes.md` for details.

## Hard Anti-Patterns
- Never dump raw bulk stdout/files (full decompiled trees or build logs) when a
  `tools/` script can filter, summarize, or verify the result. Use targeted
  ranges or compact script summaries.
- Never skip `tools/` helpers in favor of raw `jadx`, `apktool`, or verbose
  `./gradlew` commands when a helper exists.
- Never ship an app-specific patch without `compatibleWith(...)`.
- Never patch `[SERVER-SIDE ONLY]` targets; only `[CLIENT-SIDE]` and evidenced `[FAKE-REQUEST / MOCK-RESPONSE]` hooks are patchable.
- Never set `minSdk = null` or omit it on an `AppTarget`; take it from recon
  manifest values.
- Never edit `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`,
  `gradle.properties` version, or the generated README block.
- Never add a dependency for a few lines of code.
- Never copy an entire app method into a patch when an extension is the right
  place.
- Never weaken a fingerprint by adding obfuscated names.
- Never leave a TODO or stub; a named hole is a `FILL` comment with one line.
- Never rely on memory for a Morphe API; verify it in `docs/` first.
- Never copy real third-party app package names; use `com.example.app` only.

## References (load on demand)
- `references/fingerprints-and-hooks.md` - fingerprint DSL and stable traits.
- `references/extensions-and-options.md` - extension patterns and R8/ProGuard
  keep rules.
- `references/universal-patterns.md` - reusable Morphe 2.9.0+ mechanism shapes
  for generic targets.
- `references/troubleshooting.md` - common build failures and re-anchoring.
