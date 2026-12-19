# Patch & Fingerprint Rules (`patches/`)

Loaded when editing Kotlin patches, fingerprints, or `Constants.kt`. Full reference: `docs/guides/patch-conventions.md`.

## Layout & Naming

- `patches/src/main/kotlin/app/tweakbox/patches/shared/Constants.kt` — one `Compatibility` per app with exact `apkFileType` (APK/APKM/XAPK) and at least one pinned `AppTarget(version = "...")` you actually tested (`version = null` only with `isExperimental = true`).
- `patches/src/main/kotlin/app/tweakbox/patches/<app>/<feature>/` — `Fingerprints.kt` + `<Name>Patch.kt`.
- Patch names: Title Case (`Remove ads`). Descriptions: third-person present tense ending with a period (`Hides ads.`).
- List new patch files in the app's `docs/apps/<app>/README.md` status table before committing.

## Fingerprints

- **Never reference obfuscated class, method, or field names**; match obfuscated types as `"L"`.
- Anchor on what survives updates: `string(...)` first, then `literal(...)` / `resourceLiteral(...)`, framework/library `methodCall(...)` with full types, and distinctive opcodes. Avoid relying on access flags or register numbers.
- Every fingerprint must match **exactly one method** under `scripts/patch-apk.sh` (`--validate`).
- **No fail-silent lookups:** never use `matchOrNull` / `methodOrNull` (checked by `npm run check`). Gate version-specific code explicitly with a version check and log a warning.
- Avoid `custom = { }` blocks and hand-scanning (`classDefForEach`); use `InstructionFilter`, `classFingerprint`, and `MatchAfterImmediately` / `MatchAfterWithin(n)` (1–5 slack).
- Large cross-version shape changes get a separate `*LegacyFingerprint`, not loosened filters. Call `clearMatch()` before reusing a shared fingerprint.

## Smali Hooks

- Follow the [repository responsibility rule](../AGENTS.md#responsibilities-across-the-repository). Keep hooks thin and delegate runtime logic to one static method in `extensions/<app>/`. Keep fingerprint definitions separate from unrelated patch behaviour.
- Use `instructionMatches[i].getMethodCalled()` / `getFieldAccessed()`, never `mutableClassDefBy(...)`.
- Use patcher register helpers (`p0Register`, `registersUsed[n]`, `findFreeRegister`, `cloneParameters()`), never hand-computed register indices.
- Prefer an inline label on a trailing `nop` over `ExternalLabel`.
- Keep Kotlin as the single source of truth for spec Part B: run `npm run docs:index` before committing so `<!-- code-ref:start -->` stays synced.

## Fast Inner Loop

Run `scripts/patch-apk.sh --quiet <apk>` to build and validate together. Run `npm run verify` only before committing.
