# AGENTS.md

Instructions for coding agents working in this repository.

## Project snapshot

- Public repository: `VoidPanther0/Morphe-Patches`.
- Base: [Morphe Patches template](https://github.com/MorpheApp/morphe-patches-template).
- Morphe Patcher: **2.9.0** (`gradle/libs.versions.toml`).
- Patches Gradle plugin: **`software.morphe.patches` 2.3.1** (`settings.gradle.kts`).
- Project group: read it from `patches/build.gradle.kts`; never assume
  `app.template`.
- Patch package root: detect the existing package path under
  `patches/src/main/kotlin/`; do not assume a fixed prefix.
- Extension package: detect it from the directories under
  `extensions/extension/src/main/java/`.
- Minimum Android API: **26**.
- JDK: **21 or newer**.
- Languages: Kotlin for patches, Java for extension code.

Do not change the patcher version, Gradle plugin version or group without a
clear reason and an explicit request.

## AI workspace and multi-agent pipeline

This repository is also a self-contained APK patching workspace.

| Path | Purpose |
|---|---|
| `.ai/agents/` | Canonical, tool-agnostic agent definitions |
| `.ai/steering/` | Long-form engineering guides |
| `.opencode/agents/` | OpenCode adapters for the canonical agents |
| `.opencode/skills/` | Project skills loaded with the `skill` tool |
| `tools/` | Stdlib-only Python pipeline helpers (intake, fingerprints, patch, device A/B, verify) |
| `analysis/<app>/` | Per-app workspace. Gitignored. |
| `workspace/` | Scratch space. Gitignored. |
| `_reference/` | Read-only reference clones. Gitignored. |
| `bin/` | Local Morphe CLI JAR. Gitignored. |
| `scripts/` | Setup and remote decompilation helpers |
| `Patch-List/` | Per-app patch lists, one markdown file per app (`eSewa.md`, `Hamro Patro.md`) |

Pipeline:

```text
recon -> decompile -> hunt targets -> write patch -> build + deploy
```

| Stage | Agent | Output |
|---|---|---|
| Route | `MorphePatcher` | Next-stage handoff |
| Recon | `apk-recon` | `analysis/<app>/notes/recon.md` |
| Decompile | `apk-decompiler` | `analysis/<app>/decompiled/`, `analysis/<app>/smali/` |
| Hunt | `target-hunter` | `analysis/<app>/notes/targets.md` |
| Write | `patch-writer` | Kotlin patch files |
| Deploy | `patch-deployer` | MPP, patched APK, `analysis/<app>/notes/deploy.md` |

Rules:

- Read `.ai/agents/<id>.md` before acting as that agent.
- OpenCode uses the adapters in `.opencode/agents/`.
- Claude Code and Gemini CLI enter through `CLAUDE.md` and `GEMINI.md`.
- Check `analysis/<app>/` state before routing. Never guess the stage.
- Never write secrets, APKs, decompiled code or build output into git.
- MorphePatcher routes. Specialists do the work.
- `MorphePatcher` is `mode: primary` (the main selector). The five workers are
  `mode: subagent` and can be invoked with `@<agent>`.

### Auto-Pipeline

A request that starts with `Auto-pipeline:` (or asks for the full pipeline) runs
every stage in order without manual handoffs. It accepts one app or a batch:

```text
Auto-pipeline: analysis/<app>/<app>.apk
Auto-pipeline: workspace/
Auto-pipeline: app1.apk, app2.apk, app3.apk
```

Inputs can be APK, APKM, XAPK or split sets. Process apps sequentially, one at a
time, with a separate `analysis/<app>/` per app:

```text
apk-recon -> apk-decompiler -> target-hunter -> patch-writer
          -> smoke-test and build -> cleanup
```

MorphePatcher continues when a stage gate passes and pauses only on a failed
gate or a critical ambiguity:

| Stage | Gate |
|---|---|
| `apk-recon` | `recon.md` has packageName, versionName, minSdkVersion, targetSdkVersion and the Play ID (or why it is unavailable) |
| `apk-decompiler` | `decompiled/` and `smali/` are both non-empty |
| `target-hunter` | `targets.md` has a feasibility verdict, full smali descriptor, instruction evidence and a candidate fingerprint |
| `patch-writer` | Docs gate satisfied, patch compiles, `test` and `buildAndroid` pass, `generatePatchesList` metadata is valid |
| `patch-deployer` | CLI test patch reports 0 failures; signing checks pass; cleanup done; device install verified when requested |

A per-app failure is recorded and the batch moves to the next app, unless the
failure is global (missing tool, dirty Git state, broken Gradle). On a pause,
report the exact stage, command, error and the one input needed. Deployment,
commit and push happen only when the request asks for them. Details are in
`.ai/agents/MorphePatcher.md` and `.ai/steering/13-batch-and-update-workflows.md`.

Metadata flows automatically: recon extracts packageName, versionName,
minSdkVersion and targetSdkVersion from `AndroidManifest.xml`; patch-writer puts
packageName, versionName and minSdk into `Constants.kt`; the build loop retries
at most 3 times.

### Update-app

```text
Update-app: <app-name> <new-apk-path>
```

1. Recon the new APK and compare versionName/minSdkVersion with the existing
   `Constants.kt`.
2. Run existing fingerprints and smoke tests against the new APK first.
3. If all resolve, append the new version (and minSdk if changed) to
   compatibility only. Do not rewrite working patches.
4. If a fingerprint breaks, decompile only the affected classes, re-anchor from
   stable evidence, byte-assert native offsets, then run `./gradlew test` and
   `./gradlew buildAndroid`.
5. Clean temporary files and report what changed and what did not.

## Mandatory skills

Load the matching project skill before starting the task:

| Task | Skill ID |
|---|---|
| Analyze an APK, decompile with apktool or jadx, trace code, find a target method | `apk-reverse-engineer` |
| Create or change `Fingerprints.kt`, a patch file, compatibility constants, extension hooks, or build patches | `morphe-patch-builder` |

Skills live in `.opencode/skills/`. Load them with the `skill` tool. They are
required instructions, not optional reading. If a skill conflicts with this
file, the safety, secrets and release rules in this file win. Otherwise the
skill's Morphe API guidance wins.

## Source of truth

1. `docs/` for Morphe Patcher APIs and conventions.
2. `_reference/morphe-patches` for real-world examples. It is gitignored and
   read-only.
3. Existing code in this repository for local style.

Never invent a Morphe API. Check `docs/4_apis.md`, `docs/2_2_1_fingerprinting.md`
or `docs/5_patcher_changes.md` first. APIs from older patcher versions may not
exist in 2.9.0.

Before writing patch code, read the exact docs for the task:

- Core Morphe architecture: `docs/1_patcher_intro.md`,
  `docs/2_patches_intro.md`.
- Gradle setup, naming and layout: `docs/2_1_setup.md`,
  `docs/3_structure_and_conventions.md`.
- Patch structure and naming: `docs/2_2_patch_anatomy.md`,
  `docs/3_structure_and_conventions.md`.
- Fingerprints: `docs/2_2_1_fingerprinting.md`.
- APIs, `resourceXml`, manifest and ARSCLib edits: `docs/4_apis.md`.
- Deprecated APIs: `docs/5_patcher_changes.md`.

For the official MorpheApp tooling, also read
`.ai/steering/06-morphe-ecosystem-tools.md` (patches library, ARSCLib,
find-smali-usages-plugin, morphe-desktop). For non-Java apps read
`.ai/steering/07-multi-runtime-patching.md`; for options, SDK hooks and manifest
surgery read `.ai/steering/08-advanced-patch-patterns.md`.

`bytecodePatch`, `resourcePatch` and `rawResourcePatch` are legacy names; new
code uses `patch { }`. `hexPatch` is not in the 2.9.0 unified API index. Verify
it in `docs/4_apis.md` and `docs/5_patcher_changes.md` before use, and never
invent it.

### Documentation index

| File | Open when you need |
|---|---|
| `docs/README.md` | Documentation index and reading order |
| `docs/1_patcher_intro.md` | How Morphe Patcher works |
| `docs/2_patches_intro.md` | Patch fundamentals |
| `docs/2_1_setup.md` | Toolchain and development setup |
| `docs/2_2_patch_anatomy.md` | Patch structure, options, extensions, compatibility |
| `docs/2_2_1_fingerprinting.md` | Fingerprints, filters, opcodes, strings, method matching |
| `docs/3_structure_and_conventions.md` | File layout, naming and conventions |
| `docs/4_apis.md` | Bytecode/resource APIs, registers, `resourceXml`, ARSCLib-backed edits |
| `docs/5_patcher_changes.md` | Version changes and deprecated APIs |
| `docs/morphe-development/README.md` | Morphe development docs index |
| `docs/morphe-development/0_prerequisites.md` | Development requirements |
| `docs/morphe-development/1_setup.md` | Desktop/CLI setup and terminal patching |
| `docs/morphe-development/2_signing.md` | Signing patches and keys |
| `docs/morphe-resources/questions.md` | Moved FAQ pointer |
| `docs/morphe-resources/troubleshooting.md` | Moved troubleshooting pointer |
| `docs/morphe-resources/troubleshooting_questions.md` | Troubleshooting and FAQ |

## Repository layout

```text
patches/src/main/kotlin/<group-path>/patches/
  <app>/<category>/
    Fingerprints.kt          # Fingerprints for this feature.
    <Behavior>Patch.kt       # One patch, named after its behavior.
  shared/Constants.kt        # Compatibility declarations.
extensions/extension/src/main/java/<group-path>/extension/
  <Feature>Patch.java        # Complex runtime logic.
docs/                        # Morphe documentation. Read before coding.
Patch-List/                  # Per-app patch lists, one markdown file per app.
.ai/agents/                  # Canonical multi-agent definitions.
.ai/steering/                # Engineering guides.
.opencode/agents/            # OpenCode adapters.
.opencode/skills/            # Project skills.
tools/                       # Stdlib-only Python pipeline helpers.
scripts/                     # Setup and remote decompilation.
analysis/                    # Per-app APK workspace. Gitignored.
_reference/                  # Shallow reference clones. Gitignored.
workspace/                   # Scratch space. Gitignored.
bin/                         # Local Morphe CLI JAR. Gitignored.
```

- Do not commit `_reference/`, `workspace/`, APKs, decompiled output, build
  output or local editor files.
- Keep each patch feature together: its fingerprints in `Fingerprints.kt` and
  its patch in a behavior-named file.

## Clean-code rules

- YAGNI first: does the change need to exist? If not, do not add it.
- Use an existing helper, pattern or API before writing new code.
- Use the standard library or Morphe Patcher before adding a dependency.
  Never add a dependency for a few lines.
- Prefer the smallest complete change. No abstractions, wrappers, options,
  configuration or boilerplate nobody asked for.
- One purpose per file. No god patches that mix unrelated behavior.
- No dead code, commented-out code or speculative "for later" code.
- Do not reformat unrelated code. Keep the diff focused.
- Follow the surrounding Kotlin style: 4-space indent, trailing commas,
  official Kotlin code style (`gradle.properties`).
- Keep error handling and validation intact when moving or merging code.
- Document the why, not the what. Use KDoc for non-obvious hooks, register
  constraints or compatibility decisions.
- Mark a deliberate shortcut with a comment:
  `shortcut: <known limit>, <when to upgrade>`.
- For non-trivial pure logic, add a small test or an assert-based self-check when
  the project supports it.

## Patch conventions

- Every app keeps its patch list in `Patch-List/<App>.md`. Update it when a
  patch is added, renamed or removed.
- Compatibility declarations live in `shared/Constants.kt` and always include
  the exact app version used during development.
- `apkFileType` must match how the app is distributed on APKMirror or UpToDown.
- Every app-specific patch must declare compatibility explicitly with
  `compatibleWith(COMPATIBILITY_<APP>)`. Never omit it and never ship a
  universal (package-less) patch for one app. The generated
  `patches-list.json` entry must have a non-empty `compatiblePackages` list with
  the exact package name and target version strings, or indexers such as
  `morphe-patches.software` will not create an app card.
- Record both the APK manifest package and the Google Play listing ID in recon.
  They can differ (for example `com.hamropatro` in the APK versus
  `com.hamropatro.android` on Play). Declare compatibility with the package the
  APK actually uses, and document the Play ID used for indexer metadata.
- Patch names describe the behavior: `Hide ads`, not `AdsPatch1`.
- Descriptions use third person, present tense, and end with a period.
- Fingerprint names end with `Fingerprint`. Older-version variants end with
  `LegacyFingerprint` and are chosen by a version check.
- Never use obfuscated class or method names as fingerprint traits.
- Prefer match indexes from fingerprint filters over searching instructions with
  custom code.
- Avoid `custom` filters and conditions unless the built-in API cannot express
  the target.
- Keep patches minimal. Move complex runtime logic into the extension module.
- Prefer `returnEarly()` or `returnLate()` over hand-written smali for constant
  return values.
- When modifying several indexes of one method, change them from last to first.
  Call `clearMatch()` if a shared fingerprint may have been modified.
- Prefer `originalClassDef` / `originalMethod` for read-only access.

## Build and verify

Run before declaring work done:

```bash
./gradlew buildAndroid
./gradlew test
./gradlew check
```

- `buildAndroid` runs `checkAndroidApi`, which rejects JDK APIs missing on
  Android API 26.
- Patches output: `patches/build/libs/patches-*.mpp`.
- Test the MPP with Morphe Desktop against the target APK.
- Use `--validate` with the Morphe Desktop CLI for extra checks.
- If `checkAndroidApi` fails, fix the API usage or move the code to the
  extension. Do not disable AnimalSniffer.
- Never commit `patches/build/`.
- After all gates pass, clean generated decompiled artifacts and temporary APKs
  under `analysis/<app>/` while keeping the notes. See
  `.ai/steering/14-workspace-cleanup.md`.

### Pre-commit patch metadata checklist

Run this before every commit that adds or changes a patch. Package ID
verification is detailed in
`.ai/steering/05-app-indexing-and-compatibility.md`.

- [ ] `./gradlew buildAndroid` passes.
- [ ] `./gradlew test` passes, or a skipped smoke test is explained.
- [ ] `./gradlew check` passes.
- [ ] `./gradlew generatePatchesList` (or the release build) regenerated
      `patches-list.json` from the current MPP.
- [ ] Every `patches-list.json` entry has a non-empty `name`, `description`
      and `compatiblePackages` list.
- [ ] Every `compatiblePackages` entry has the exact package name and at least
      one exact target version string. No empty strings, `null`, `"latest"` or
      range syntax.
- [ ] No duplicate patch names and no malformed version strings (compare each
      version with the APK's `versionName`).
- [ ] The package in `compatiblePackages` matches the APK manifest package, and
      the Google Play ID is recorded in the recon notes.
- [ ] No generated file, APK, secret or ignored directory is staged.

## Git and semantic-release rules

These come from `README.md` and `.releaserc`:

- **All work happens on the `main` branch.** Never create or switch to a `dev`
  branch. A solo patch repository releases from `main`; a `dev` branch only adds
  merge overhead and stale generated files. In GitHub Actions, messages such as
  `Back merge main to dev (Skipped)` and `Open a PR to main` are normal and
  harmless when you already work on `main`.
- Always use semantic commit messages:
  - `feat: ...` - added a new feature.
  - `fix: ...` - some problem now fixed.
  - `chore: ...` - random change you do not want in the user-facing changelog.
- Patch commits add an app scope: `feat(<app>): ...` or `fix(<app>): ...`.
- Before pushing, run the safety gate: no `analysis/`, `workspace/`, `bin/`,
  `.env` or `*.apk` staged or tracked, no generated file staged, and the commit
  message is valid. Push only to `main`, and only when the task asked for it.
- `feat:` and `fix:` create a new release automatically; `chore:` does not.
- `perf:` creates a patch release. `bump:` creates a patch release.
  `build(Needs bump):` creates a patch release.
- `feat` and `fix` on `main` create releases automatically.
- Pre-releases do not exist. `main` is the only branch.
- **Never create or upload a release by hand.** `release.yml` and `.releaserc`
  handle versioning, changelog, bundle metadata and assets.
- **Never force-push semantic-release commits.** If a release breaks, make a
  new release instead of rewriting the old one.
- Do not modify release scripts to do something the existing `release.yml` or
  `.releaserc` already does. Extend them instead of replacing them.
- Do not edit generated files:
  - `patches-list.json`
  - `patches-bundle.json`
  - `PATCHES.md`
  - `CHANGELOG.md`
  - the README block between `PATCHES_START` and `PATCHES_END`
  - the `version` in `gradle.properties`
- Generated files (`CHANGELOG.md`, `patches-list.json`, `patches-bundle.json`,
  `PATCHES.md`, the README block) must never keep merge conflict markers. On a
  conflict, take one side with `git checkout --ours/--theirs <file>` and let the
  next release regenerate them. Never hand-merge generated files.
- Review `git status` before committing. Commit only intended files.
- Do not commit on behalf of the user unless the task asks for a commit.

## Secrets and signing

- Never commit `morphe-signing.key`. It is gitignored.
- Commit only the public key `morphe-signing.pub`.
- Never commit GitHub tokens, `gradle.properties` with `gpr.key`, or local SDK
  paths.
- Do not print secrets in logs or patch descriptions.

## Definition of done

- [ ] Required skill loaded.
- [ ] Relevant `docs/` pages read.
- [ ] Target method confirmed with evidence.
- [ ] Fingerprint matches the intended method.
- [ ] Patch is minimal and compatibility is declared.
- [ ] `patches-list.json` metadata is valid: non-empty `name`, `description`
      and `compatiblePackages`, no duplicate names, no malformed versions.
- [ ] `./gradlew buildAndroid` passes.
- [ ] `./gradlew test` passes, or a skipped smoke test is explained.
- [ ] `./gradlew check` passes.
- [ ] No generated file, APK, secret or ignored directory was committed.
- [ ] Commit message is semantic and the change is on `main` when committing.

## References

- [README.md](README.md)
- [Patcher documentation](docs/README.md)
- [Morphe development setup](docs/morphe-development/README.md)
- [Troubleshooting and FAQ](docs/morphe-resources/troubleshooting_questions.md)
