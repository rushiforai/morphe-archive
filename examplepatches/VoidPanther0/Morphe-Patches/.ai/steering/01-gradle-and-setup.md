# Gradle, JDK and Morphe Setup

This guide covers the toolchain for this repository: JDK 21, the Gradle wrapper,
GitHub Packages authentication, and the Morphe 2.9.0 model.

## Required versions

| Tool | Version |
|---|---|
| JDK | 21 or newer |
| Gradle | Use `./gradlew`, never a global Gradle |
| Morphe Patcher | 2.9.0 (`gradle/libs.versions.toml`) |
| Patches Gradle plugin | 2.3.1 (`settings.gradle.kts`) |
| Android target API | 26 minimum |

Check Java:

```bash
java -version
./gradlew --version
```

If the wrapper prints a Java version below 21, fix `JAVA_HOME` before building.

## Repository build

```bash
./gradlew buildAndroid
./gradlew check
```

`buildAndroid` produces `patches/build/libs/patches-*.mpp` and runs
`checkAndroidApi`, which rejects JDK APIs that do not exist on Android API 26.
`check` runs the same API check plus the project tests.

Useful tasks:

| Task | Purpose |
|---|---|
| `buildAndroid` | Build the patches MPP |
| `check` | Tests and Android API check |
| `generatePatchesList` | Regenerate `patches-list.json` from the built MPP |
| `generatePatchesBundle` | Regenerate `patches-bundle.json` from the built MPP |
| `generateSigningKey` | Create `morphe-signing.pub` and `morphe-signing.key` |

Never commit `patches/build/`, the private signing key, or a local MPP.

## GitHub Packages authentication

Some Morphe dependencies resolve from GitHub Packages, which requires authentication even for public artifacts.

Create a fine-grained or classic token with `read:packages`, then add it to your global Gradle properties, not this repository:

`~/.gradle/gradle.properties`

```properties
gpr.user = your-github-username
gpr.key = ghp_your_token
```

Alternative environment variables:

```bash
export GITHUB_ACTOR=your-github-username
export GITHUB_TOKEN=ghp_your_token
```

With GitHub CLI:

```bash
gh auth login --scopes read:packages
export GITHUB_ACTOR=$(gh api user --jq .login)
export GITHUB_TOKEN=$(gh auth token)
```

Rules:

- Never commit tokens or `gradle.properties` containing them.
- Never put a token in `.env` and commit `.env`. It is gitignored for a reason.
- Rotate a leaked token immediately.

## Environment file

```bash
cp .env.example .env
```

| Variable | Use |
|---|---|
| `MORPHE_PATCHES_DIR` | Patches root. `.` means this repository. |
| `KAGGLE_API_TOKEN` | Remote decompilation |
| `KAGGLE_KERNEL_ID` | Kaggle kernel in `owner/slug` form |
| `GITHUB_TOKEN` | Gradle dependency authentication |

`.env` is ignored. `.env.example` is committed and contains no secrets.

## Morphe 2.9.0 in one page

- A **patch** is Kotlin code that modifies an APK. Declare it with `patch { }`.
- A **fingerprint** is a partial description of a method used to find it reliably.
- An **extension** is precompiled DEX merged into the patched app before the patch runs.
- An **MPP** is the patch bundle produced by `buildAndroid`.
- A **compatibility** declares app package, version targets and file type.
- The patcher decodes only what a patch uses: DEX on first class access, resources on request.

2.9.0 highlights:

- Temporary registers `t0`, `t1`, ... in `addInstructions()` and
  `replaceInstructions()`.
- Any register can be used in any instruction; the patcher fits the encoding.
- `ExternalLabel` works with `addInstructions()`.
- `addMethod()` and `addPatchInterface()` replace manual method construction.
- `validate` adds development-only checks, including `minSdk` checks.

Read `docs/4_apis.md` and `docs/5_patcher_changes.md` before using an API from memory.

## Troubleshooting

| Symptom | Fix |
|---|---|
| Unsupported class file major version | Use JDK 21+ |
| Could not resolve Morphe dependency | Set `gpr.user` / `gpr.key` or `GITHUB_ACTOR` / `GITHUB_TOKEN` |
| `checkAndroidApi` fails | Replace the JDK API or move code to the extension |
| Wrapper permission denied | `chmod +x gradlew` |
| Build works locally, release fails | Check the `main` branch and semantic commit message |
