# Batch and Update Workflows

Two workflows that reuse the single-app pipeline: a batch run over several APKs,
and an update run that re-checks an existing patch against a new app version.
Both obey the same stage gates as `Auto-pipeline:` in
`.ai/agents/MorphePatcher.md`.

## 1. Multi-APK batch auto-pipeline

### Trigger forms

```text
Auto-pipeline: workspace/
Auto-pipeline: app1.apk, app2.apk, app3.apk
```

- A directory expands to every installable package it contains, one entry per
  app.
- A comma list is processed in the order written.
- A single APK keeps the plain single-app `Auto-pipeline:` behavior.

### Accepted inputs

- `.apk` - a single base APK.
- `.apkm` - a bundle of split APKs.
- `.xapk` - a bundle, possibly carrying OBB expansion files. Patches can read
  OBBs through `packageMetadata.obbFiles`; OBBs never become part of the patched
  APK (see `docs/4_apis.md`).
- Split sets - a base APK plus its config splits.

Declare `apkFileType` on the patch to match how the app is distributed, so
Morphe offers it only for the bundle it supports. `ApkFileType.XAPK` suggests a
bundle that may carry an OBB; `XAPK_REQUIRED` refuses other bundle formats.
Confirm the exact `ApkFileType` names and the merger entry points for `.apkm`
and split sets in `docs/4_apis.md` before relying on them.

### Sequential, one app at a time

Never run two apps through the pipeline at once. Each app runs its own full
chain before the next starts:

```text
recon -> decompile -> hunt -> write -> smoke-test/build -> cleanup
```

Running them serially keeps `analysis/<app>/` state, build output and the
working tree from two apps from overlapping.

### Per-app key, state and isolation

1. Resolve the app key from the APK file name first, then confirm it with the
   `packageName` and `versionName` read from `AndroidManifest.xml` in recon.
   Use the same slug for the folder, the `Patch-List/<App>.md` file and the
   commit scope.
2. Keep one workspace per app: `analysis/<app>/notes/recon.md`,
   `decompiled/`, `smali/`, `notes/targets.md`, `notes/deploy.md`.
3. Never copy a target, fingerprint or compatibility entry from one app's
   folder into another's. Each app gets its own `Fingerprints.kt`,
   `<Behavior>Patch.kt` and `COMPATIBILITY_<APP>` constant.
4. Record both the APK manifest package and the Google Play listing ID in
   recon; they can differ. Declare compatibility with the manifest package.

### Gates: stop vs skip

Apply the stage gates exactly as the single-app pipeline does. The difference
is what a failure does to the batch:

| Situation | Action |
|---|---|
| APK unreadable, or package/version missing in recon | **Skip** this app, write the reason in the batch report, continue with the next |
| Decompile produced zero sources or zero smali | **Skip** with the tool error, continue |
| No target, or two equally likely targets with no safer pick | **Skip** with the blocker, continue |
| Server-side or native-only verdict | **Skip** with the verdict, continue |
| Patch compiles but `buildAndroid` still fails after 3 self-heal attempts | **Skip** with the exact error and file, continue |
| Empty `compatiblePackages` or a malformed version string | **Skip**, fix metadata before re-running |
| CLI test patch reports patch failures, or signing/install fails | **Skip** with the failure, continue |

**Stop the whole batch** only when:

- the repository itself is broken (build fails for every app, not one),
- the input list is empty or every entry is unreadable,
- a requested commit or push fails its safety gate.

A per-app pause is a skip. Report it and move on; do not stop the batch for one
app's failed gate.

### Cleanup after each app

Before moving to the next app:

- Remove scratch builds and extracted bundles under `workspace/`.
- Keep only the notes and decompiled evidence the next stage still needs under
  `analysis/<app>/`; delete stale intermediates.
- Leave `patches/build/` unstaged.
- Confirm `git status --short` shows no APK, decompiled output or `analysis/`
  content.

### Final batch report

End the run with one table:

```markdown
| App | Package | Version | Stage reached | Result | Cleanup |
|---|---|---|---|---|---|
| eSewa | com.f1soft.esewa | 5.x.x | deploy | patched, 0 failures | done |
| Hamro Patro | com.hamropatro | 10.x.x | hunt | skipped: server-side entitlement | done |
```

- **Stage reached** is the last stage whose gate passed.
- **Result** is `patched`, `skipped: <reason>` or `failed: <error>`.
- **Cleanup** is `done` or the leftover path that must be removed by hand.

## 2. Update-app mode

### Trigger

```text
Update-app: <app-name> <new-apk-path>
```

Use it when a patch already exists and a new release of the app must be
supported. It is not a re-hunt; it starts from the current patch.

### Compare versions first

Read the new APK's manifest and compare with the existing patch source:

- `versionName` against the versions in `shared/Constants.kt` and
  `Patch-List/<App>.md`.
- `minSdkVersion` against the `minSdk` on each `AppTarget`.
- `packageName` against `COMPATIBILITY_<APP>`; if the package changed, stop and
  treat it as a new app.

```bash
rg -n 'COMPATIBILITY_<APP>|AppTarget\(' patches/src/main/kotlin
rg -n '<package>|<version>' "analysis/<app>/notes/recon.md"
```

### Resolve existing fingerprints first

Before touching any patch code, run the existing patch and smoke tests against
the new APK:

```bash
./gradlew test
./gradlew buildAndroid
```

Use `--validate` with the Morphe Desktop CLI to require every fingerprint to
match a single method (`docs/4_apis.md`, `validate`).

- **All fingerprints resolve** - the patch still works. Only append the new
  version to the compatibility declaration:

  ```kt
  targets = listOf(
      AppTarget(version = "10.4.0", minSdk = 26),
      AppTarget(version = "10.5.1", minSdk = 26), // new
  )
  ```

  Do not rewrite working patches, rename fingerprints or change hook indexes.

- **A fingerprint breaks** - go to the next step for that patch only.

### Re-anchoring a broken fingerprint

1. Decompile only the affected classes, not the whole app:
   `jadx`/`apktool` the new APK, then open just the class the old fingerprint
   matched.
2. Find the same behavior again from stable evidence: unique string
   constants, library calls, field types, interfaces, return type and
   parameters. Follow the guidance in
   `.ai/agents/target-hunter.md` and `docs/2_2_1_fingerprinting.md`.
3. Rebuild the filters in the same order as the instructions, using
   `MatchAfterWithin(n)` only where the distance is known, and
   `anyInstruction(...)` when one instruction differs between versions.
4. Update hook offsets from `instructionMatches[index].index`. If native code
   is involved, assert the new offset with a byte check before using it.
5. For a legacy variant, keep the old fingerprint as `LegacyFingerprint` and
   choose it by a version check instead of deleting history.
6. Re-run:

   ```bash
   ./gradlew test
   ./gradlew buildAndroid
   ./gradlew generatePatchesList
   ```

### Rules

- Never pin an obfuscated class or method name. Use `"L"` for obfuscated types.
- Never weaken a fingerprint to make it pass: no full-opcode patterns, no
  `custom` block as a shortcut, no removing filters until something matches.
- If the behavior moved to the server or native code, record the verdict and
  skip the app instead of faking a match.
- Keep the patch minimal; move new runtime logic to the extension only when
  needed.
- Use semantic commits with the app scope: `fix(<app>): support <version>`.

### Cleanup

- Delete the extracted bundle, temporary decompile output and any scratch APK
  from `workspace/`.
- Keep `analysis/<app>/` notes for the new version.
- Verify `git status --short` shows only the intended patch, test and
  compatibility files.

### Git stays main-only

- Work and commit on `main`. Never create a `dev` branch for an update.
- Do not edit generated files (`patches-list.json`, `patches-bundle.json`,
  `PATCHES.md`, `CHANGELOG.md`, the README patch block, the `gradle.properties`
  version); let the release regenerate them.
- Commit or push only when the task asks for it.
