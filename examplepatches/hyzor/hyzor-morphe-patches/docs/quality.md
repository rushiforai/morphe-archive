# Quality gates

CI runs on pull requests into `dev` (`.github/workflows/ci.yml`). The automated
`dev` → `main` PR repeats nothing: every commit was already checked on its PR to `dev`,
and Release runs the Gradle gates on the `dev`/`main` push before publishing. On pushes
to `dev`/`main`, CI only submits the Gradle dependency graph when Gradle configuration
changes. CodeQL runs on pushes to `main` and weekly (`.github/workflows/codeql.yml`),
not on PRs. Release itself triggers only on `dev`/`main` pushes, and only
patch-relevant pushes run its jobs.

## What runs where

| Gate | Where | What it catches |
|---|---|---|
| `:patches:buildAndroid :patches:check` | `ci.yml` → `gradle` (PR to dev), `release.yml` (push) | Compile errors, Kotlin warnings-as-errors, `checkAndroidApi`, unit tests, ktlint, bundle smoke test |
| `:extensions:<app>:check` | `ci.yml` → `gradle` (PR to dev), `release.yml` (push) | Extension unit tests and Android Lint (`NewApi` at minSdk 23, errors fail the build) |
| Python unit tests | `ci.yml` → `python` (PR to dev) | DEX/archive helpers, mirror parsers, `Constants.kt` ↔ handbook ↔ `verify_fingerprints.py` drift, extension descriptor drift, `mutableClassDefBy` inside `classDefForEach` |
| `generate_patches_readme.py --check` | `ci.yml` → `python` (PR to dev) | Hand edits to the generated README/PATCHES.md sections |
| ruff, typos | `ci.yml` → `python` (PR to dev) | Python lint/bugs and spelling in source/docs |
| shellcheck, actionlint | `ci.yml` → `python` (PR to dev) | Shell script bugs and GitHub Actions workflow syntax/expressions |
| zizmor | `ci.yml` → `python` (PR to dev) | Unpinned actions, credential persistence, over-broad workflow permissions |
| gitleaks | `ci.yml` → `python` (PR to dev) | Committed secrets and tokens |
| dependency-review | `ci.yml` → `dependency-review` (PR to dev) | New high/critical vulnerable or disallowed dependencies on PRs |
| dependency-submission | `ci.yml` → `dependency-submission` (push, Gradle paths only) | Keeps the GitHub dependency graph/Dependabot alerts current on `dev`/`main` |
| semantic-release dry run | `ci.yml` → `release-dry-run` (PR to dev) | Broken `.releaserc` / npm / release config before merge |
| CodeQL | `codeql.yml` | Java/Kotlin static analysis on pushes to main and a weekly schedule |

## Local checks

Run the same fast gates locally:

```bash
./tools/check.sh
```

It runs the Gradle checks, Python tests, generated-doc check, and runs ruff, typos,
shellcheck, actionlint and zizmor when they are installed. It picks JDK 27 when
`JAVA_HOME` is unset and `/usr/lib/jvm/java-27-openjdk` or `java-27-temurin` exists.

The checks that need a stock APK cannot run in CI (stock APKs are not committed). Use
`tools/apply_check.sh`:

```bash
./gradlew :patches:buildAndroid
source ~/Projects/hyzor/.signing/env
./tools/apply_check.sh .tmp/<app>/<version>/in/<stock-file>
```

It runs `tools/verify_fingerprints.py`, applies the newest bundle with `--validate`,
fails on `ERROR` lines in the log, and fails when the apply log's
`Changed N of M classes to mutable` exceeds the memory gate (`MAX_MUTABLE_CLASSES`,
default 250, or `MAX_MUTABLE_PERCENT`, default 2%).

## Baselines and thresholds

- `config/ktlint/baseline.xml` holds the existing ktlint formatting debt. New code is
  checked from scratch; fix new violations rather than regenerating the baseline.
  Regenerate only when intentionally accepting existing debt:
  `./gradlew :patches:ktlintGenerateBaseline`.
- The bundle smoke test (`verifyBundle`) asserts the manifest `Version` matches
  `gradle.properties`, `Patcher-Version` matches the `morphe-patcher` pin in
  `gradle/libs.versions.toml`, `classes.dex` and `META-INF/morphe/patch-classes` exist,
  and every `EXTENSION_FILE` in `Constants.kt` is present in the `.mpp` and no other
  `.mpe` is.
- `PatchConventionsTest` checks user-facing patches (those with a name): unique names
  per app, description starts uppercase and ends with a period, and `compatibleWith`
  is declared. Unnamed patches are internal dependencies and are skipped.

## Keeping the gates green

- New public patches must have a name, a description ending in a period, and
  `compatibleWith(...)`.
- Renaming an extension class or method requires updating every `Ldev/hyzor/extension/...;`
  descriptor and `->method(...)` reference; the descriptor test fails when one is left behind.
- A version bump must update `Constants.kt`, the app page in `docs/apps/`, and
  `TARGETS` in `tools/verify_fingerprints.py` together; the consistency test fails on
  drift.
- Do not add `mutableClassDefBy` inside a `classDefForEach` lambda; collect the class
  first and make only that class mutable.
