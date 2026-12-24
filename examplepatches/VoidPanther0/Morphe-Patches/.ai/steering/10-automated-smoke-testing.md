# Automated Smoke Testing

How to test patches under a target patch project's `patches/src/test/`
(Kotlin, JUnit 5). This repo is `main`-only; tests are committed, APK fixtures
are not.

The patcher has no dedicated test API. A test loads the built patch bundle
(MPP), applies the real patches to a real APK with the project's patch test
helper, then inspects the emitted dex with `dexlib2`. Do not invent Morphe test
APIs. If a helper does not exist, use the patcher's public entry points the
same way the CLI does.

Reference patterns live in `heval99/Heval-Morphe-Patches`:
`patches/src/test/kotlin/AdGuardSmokeTest.kt` (APK + dex assertions) and
`patches/src/test/kotlin/ChangePackageNameTest.kt` (pure manifest test).

## Smoke test vs pure unit test

| Use | When | Needs APK |
|---|---|---|
| **Pure unit test** | The logic is self-contained: manifest/XML surgery, string or authority renames, a pure helper, resource name mapping. | No |
| **Smoke test** | The result only exists after a patch runs: fingerprint resolution, emitted methods, hook placement, extension class presence, register counts, read-back manifest/resource changes. | Yes |

Rule: test the smallest thing that proves the behavior. If a function can be
called directly on an XML string or a data structure, write a pure unit test.
Only spin up the full patch pipeline when the behavior depends on the APK, the
patched dex or the merged extension.

## Fixture layout and skip behavior

```text
<project>/
  apks/<slug>/base.apk          # never committed (add to .gitignore)
  patches/src/test/kotlin/
    <App>SmokeTest.kt          # one smoke test per app
    ChangePackageNameTest.kt   # pure unit tests, no APK
```

- One APK per app under `apks/<slug>/base.apk`. Keep the slug equal to the app
  name used by the test.
- Never commit an APK. They are large, licensed and version-specific.
- Every APK test starts with a skip, so CI without the fixture passes:

```kt
val apk = File(repoRoot(), "apks/adguard/base.apk")
assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
```

- `assumeTrue` marks the test *skipped*, not failed. A red build then always
  means a real assertion failure.
- Resolve the repo root from the working directory, not a hard-coded absolute
  path.
- Pin the app version in a constant next to the test
  (`const val ADGUARD_VERSION = "4.16.3"`) and keep it equal to the tested
  fixture and to `Constants.kt`.

## Asserting fingerprint resolution

The goal is exactly one match. In a test that runs the real patch, a
fingerprint that matches zero methods fails the patch and the test with it. A
fingerprint that matches several methods is the silent bug, so assert
uniqueness explicitly:

- When the patch uses `matchSingle()` (or runs under `--validate`), a
  multi-match throws. Prefer that in the patch when the target must be unique.
- Otherwise count the emitted evidence: the hooked instruction, or the emitted
  method, appears exactly once across all classes.
- Do not assert on obfuscated class or method names. Find the target by the
  same shape and strings the patch relies on (opcode sequence, string literal,
  reference to the extension class).

## Asserting patch application

Apply the real bundle through the project's patch test helper, then assert on
the emitted dex. A stock-vs-patched comparison is the strongest check: capture
the original method's instruction signature, run the patch, compare.

```kt
val classes = applyPatches(
    apk = apk,
    workDir = workDir,
    pkg = APP_PKG,
    version = APP_VERSION,
    patchNames = setOf("Log filter update errors"),
    allPatches = loadAllPatches(newestPatchBundle(root)),
)
val byType = classes.associateBy { it.type }
```

Check, as applicable:

- **Emitted method exists**: the method the patch adds or hooks is present.
- **Hook instruction at the expected position**: for example the first
  instruction is the inserted `invoke-static/range` to the extension, or the
  logging call sits immediately before a `return-object`.
- **Stock body preserved**: drop the hooked instruction(s) and compare the rest
  to the stock signature list, instruction for instruction.
- **Register count unchanged** unless the patch intends to add registers
  (temporary registers may grow the method). Compare
  `method.implementation!!.registerCount` against the stock method.
- **Registers passed are correct**: for a hook, assert the exact registers
  (`RegisterRangeInstruction.startRegister` / `registerCount`, or the
  five-register fields) so a wrong argument order fails.
- **Extension class presence**: the merged extension type exists in the
  patched APK and declares the hooked methods.

Write a small signature helper so diffs are readable:

```kt
private fun sig(insn: Instruction): String = buildString {
    append(insn.opcode)
    if (insn is OneRegisterInstruction) append(" a=").append(insn.registerA)
    if (insn is ReferenceInstruction) append(" r=").append(ReferenceUtil.getReferenceString(insn.reference))
}
```

A shared assertion function can be called from more than one app's test
(phone and TV builds) when the patch is the same.

## Asserting manifest and resource surgery

Two levels:

- **Pure (preferred when possible)**: parse an XML string and assert the
  rename/surgery directly, without an APK. `ChangePackageNameTest` does this:
  build a `Document` with `DocumentBuilderFactory`, call the rename function,
  then assert on package, permissions, groups, trees, authorities and every
  attribute that names them. Also assert what must *not* change (foreign
  permissions, intent actions, `<queries>` entries).
- **Read-back from the patched APK**: when the change depends on the APK's
  real manifest or resource table, read the patched output. Open the emitted
  `AndroidManifest.xml` (decoded by the patcher) or the resource file and
  assert the final values. For binary `resources.arsc`, rely on the patcher's
  decoded XML rather than editing the table by hand.

Keep an authority/rename map assertion when the patch also rewrites bytecode
strings: the manifest and the bytecode must agree.

## Keeping tests fast and deterministic

- Use `@TempDir lateinit var workDir: File` (JUnit 5) for all output, and give
  each test its own subdirectory (`File(workDir, "flm")`). Never write into the
  repo.
- No network, no device, no `adb`. Everything runs against the local APK and
  the built MPP.
- Reuse the loaded patch bundle across tests where the helper allows it; reload
  only the APK work.
- Assert on structure, not on log text or timing.
- Prefer one meaningful assertion per behavior; a smoke test that checks ten
  unrelated things is slow to debug.
- Large APKs need more heap: add
  `-Pkotlin.daemon.jvmargs=-Xmx4g -Dorg.gradle.jvmargs=-Xmx3g`.

Run one test while iterating:

```bash
./gradlew :patches:cleanTest :patches:test --tests <App>SmokeTest --no-build-cache
```

`cleanTest` forces a re-run; `--no-build-cache` avoids stale results.

## Gate order

Run in this order before declaring work done:

```bash
./gradlew buildAndroid        # compiles the patches and the extension
./gradlew test                # unit + smoke tests (APK tests skip without a fixture)
./gradlew generatePatchesList # regenerates patches-list.json metadata
```

- `buildAndroid` first: a test cannot pass against a bundle that does not
  compile.
- `test` second: it exercises the compiled patch.
- `generatePatchesList` last: metadata is generated from the current MPP, so
  it must run after a successful build.
- Never edit generated files (`patches-list.json`, `PATCHES.md`,
  `CHANGELOG.md`) by hand.

## Naming and one smoke test per app

- Class: `<App>SmokeTest` (for example `AdGuardSmokeTest`).
- File: `patches/src/test/kotlin/<App>SmokeTest.kt`.
- One smoke test class per app. Share the fixture loading and assertion
  helpers between variants (phone/TV) instead of duplicating them.
- Test method names describe the behavior: `` `AdGuard premium state is forced to a lifetime license` ``.
- Pure tests are named for what they test: `ChangePackageNameTest`.
- Helpers that are reused are `internal fun` at file scope, with KDoc
  explaining the invariants they check.

## Common failure diagnosis

| Symptom | Likely cause | Fix |
|---|---|---|
| Test fails with `assumeTrue` message | APK fixture missing | Put the APK at `apks/<slug>/base.apk`, or expect a skip in CI |
| Patch throws `PatchException`: fingerprint did not match | Wrong fixture version, or the fingerprint broke | Check the pinned version equals the APK and `Constants.kt` |
| Patch throws: more than one method matched | Fingerprint too loose | Tighten filters; use `matchSingle()` in the patch |
| Hook instruction not at the expected index | Another patch modified the method first, or an index shifted | Modify from last index to first; `clearMatch()` before reuse |
| Register count changed | Temporary registers grew the method | Compare against stock and update the assertion only if intended |
| Stock body mismatch | The hook replaced more instructions than expected | Compare signatures after removing the hooked instructions |
| Extension class missing | `extendWith` not applied, or wrong patch selected | Check the `.mpe` is registered and the patch name is exact |
| Manifest assertion fails | Read the wrong file, or the patch did not run | Read back the patched output, not the input |
| Test passes with no APK, but you expected it to run | Silent skip | Run with the fixture present; check `apk.exists()` |
| OutOfMemory on a large APK | Default heap too small | Add `-Xmx4g` / `-Xmx3g` JVM args |
| Stale result after an edit | Gradle test cache | `:patches:cleanTest ... --no-build-cache` |

## Verification checklist

- [ ] APK fixture is gitignored and never committed.
- [ ] APK tests `assumeTrue` on the fixture and skip cleanly.
- [ ] Fingerprint uniqueness is asserted (single match or single emitted hook).
- [ ] Hook position, stock body and register count are checked.
- [ ] Extension class presence is checked where the patch adds one.
- [ ] Manifest/resource changes are read back or tested purely.
- [ ] No network, device or absolute path.
- [ ] `./gradlew buildAndroid`, then `test`, then `generatePatchesList` pass.
