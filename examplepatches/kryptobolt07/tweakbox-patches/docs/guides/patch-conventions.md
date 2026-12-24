# Patch Conventions

Rules for patches, fingerprints, smali hooks and extension code in Tweakbox Patches. They follow the upstream [Morphe Patches CONTRIBUTING guide](https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md) and the [patcher conventions](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/3_structure_and_conventions.md); read those for the full reasoning. `npm run check` enforces the rules marked **(checked)**.

## Layout

```text
patches/src/main/kotlin/app/tweakbox/patches/
├ shared/Constants.kt          Compatibility declarations, one per app
├ shared/HookFailures.kt       executeNamed and body: failures that name the hook
├ shared/BundleConflicts.kt    warning for hooks shared with another patch source
└ <app>/<category>/            one folder per feature, e.g. reddit/ads/
  ├ Fingerprints.kt
  └ <Name>Patch.kt
extensions/<app>/src/main/java/app/tweakbox/extension/<app>/...   Java that runs inside the app
```

- One extension module per app (`extensions/<app>/`), registered with `extendWith("extensions/<app>.mpe")`. Shared helpers go in a shared module only once two apps need them.
- Add every new patch, extension and spec to the app's dossier (`docs/apps/<app>/README.md`) in the same commit **(checked)**. Quick summaries of these rules also live in `patches/AGENTS.md` and `extensions/AGENTS.md`.

## Extension responsibilities

Start with who owns the state and what would make the code change. A screen owns input and rendering. A query engine can be tested on ordinary data. A repository owns data access. A worker that outlives a screen needs a clear owner for cancellation and cleanup.

Before adding a responsibility, ask whether it can be tested, replaced or released independently. If it can, move that behaviour and its state together behind a small API. For example, changing pagination should not require editing the button layout. A private row holder used only by its adapter can stay there. Avoid creating generic helper files or splitting a class solely to reduce line count.

Review [`code-focus` evidence](../README.md#review-prompts) in context. For example, a screen that creates its own background worker must own cancellation and cleanup or delegate the worker to a separate component.

## Naming & metadata

- Name a patch after what it does, in title case: `Remove ads`, `Hide shorts button`.
- Descriptions are third person, present tense, end with a period: `Hides the Shorts button in the navigation bar.` **(checked)**
- Name fingerprints after a best guess of what the method does, ending in `Fingerprint`. A variant for older app versions gets a `Legacy` suffix and is chosen by a version check.
- If a patch cannot work on older versions, gate it with a version check, log a warning and return, and state the minimum version in the description.

## Compatibility

- Each app gets one `Compatibility` in `shared/Constants.kt`, with `apkFileType` matching what APKMirror or Uptodown actually serve (APK, APKM, XAPK). If it doesn't match, Morphe Manager can't send users to download it.
- Pin at least one exact `AppTarget(version = "...")` that you patched and ran yourself **(checked)**. `version = null` is allowed only as an additional `isExperimental = true` target.
- Add `versionCodes` only when one version name ships several builds and only one is known to work.

## Fingerprints

- Never use obfuscated class, method or field names, in fingerprints or in patch code. Match obfuscated types as `"L"`.
- Anchor on what survives app updates: `string(...)` first, then `literal(...)` and resource ids (`resourceLiteral`), framework or library calls with full types, and distinctive opcodes. Avoid relying on access flags and call opcodes, which change between versions.
- A fingerprint matches exactly one method (except `matchAll()`), proven with `--validate` on the latest stable and latest experimental targets.
- Assume fingerprints match: no `matchOrNull()` or other fail-silent lookups **(checked)**. Gate code that truly does not exist in some versions with a version check.
- No hand searching (`classDefForEach`, scanning instructions for indexes). Use `Fingerprint`, `InstructionFilter`, `classFingerprint` for sibling methods, and filter locations (`MatchAfterImmediately`, `MatchAfterWithin(n)`) instead of index arithmetic. Give `Within(n)` ranges 1–5 slack.
- Avoid `custom = { }` blocks. If one is unavoidable, use constant checks only, never instruction iteration (advisory in `npm run check`).
- Large shape changes between versions get a separate `Legacy` fingerprint, not one merged with `anyInstruction`.
- Call `clearMatch()` before reusing a shared fingerprint another patch may have modified.

## Smali hooks

- Keep patches minimal: put logic in the extension and call one static method from smali.
- Use `instructionMatches[i].getMethodCalled()` / `getFieldAccessed()` to reach called code, not `mutableClassDefBy(...)` lookups.
- Write `executeNamed("<patch name>") { }` instead of `execute { }`, and `method.body` instead of `implementation!!`. A failed lookup then reports the patch, app version, file and line, and any other patch source in the run.
- Use patcher helpers for registers (`p0Register`, `registersUsed[n]`, temporary `t0` registers, `findFreeRegister`, `cloneParameters()`), never hand-computed register numbers.
- Prefer an inline label on a trailing `nop` over `ExternalLabel` to an existing instruction.
- A branch to an instruction still lands on it after `addInstructions` at its index, skipping the new code. Before inserting, check whether the instruction is a branch target (a `:cond_`/`:goto_` label in smali). If it is, `replaceInstruction` it with the hook and add the original after it, and confirm with `dexdump` that every path reaches the hook.
- Comment every non-obvious hook: what the original code does and why the hook goes there.

## Extension code

- **Disabled does nothing:** when a patch's settings are off, the app behaves as if the patch were not applied. That means no UI changes, no threads, no database, network or storage work, and no extra work in hooks that run often. Read the setting first and return.
- Wrap injection-point bodies in try/catch and log failures; never swallow exceptions. Trivial getters need no try/catch.
- Code runs on the app's minimum Android SDK (API 26 floor). `checkAndroidApi` fails the build on JDK APIs missing on Android.
- Use `@Nullable` where null is possible, `final` for primitive locals and fields, named constants instead of magic numbers, ASCII comments.
- Prefer adding a `patch_`-prefixed interface method to an app class over reflection.
- Put user-visible strings only in English `values/` resources; use `%s` placeholders (indexed `%1$s` only with several arguments).

## Reuse

- Reuse shared code before writing a parallel version, but do not force sharing that needs workarounds. Name code that serves one app after that app.
