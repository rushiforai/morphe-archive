# Repository Guidelines

## App version bumps

For requests like “bump Flame to 1.16.0” or “add support for StepsApp X.Y.Z”, start with [Updating app support](docs/updating-app-support.md). Follow its archive check, app-specific instructions and validation steps. Inspect the supplied archive first, especially its manifest and actual native ABI. Use the existing profile and test as the starting point. If an input is missing or incompatible, report exactly which build or split is needed. Keep exact input checks and advertise only analyzed builds.

## Repository layout

This repository builds Wunder’s personal-use Morphe patches for StepsApp, Flame, eduVULCAN, Fruit Ninja Classic, Niagara Launcher and MobiOffice.

- Kotlin patches live under `patches/src/main/kotlin/io/github/wunderwungiel/patches/`. Keep app-specific compatibility, signatures and edits inside `stepsapp/`, `flame/`, `eduvulcan/`, `fruitninja/`, `niagara/` or `mobioffice/`. App packages must not import one another.
- Shared native validation and edit primitives live in `shared/native/`. Catalog generation lives in `util/`. Tests mirror the main Kotlin packages under `patches/src/test/kotlin/`.
- The injected Java helpers live in `patches/src/stepsappRuntime/java/`, `patches/src/eduvulcanRuntime/java/` and `patches/src/niagaraRuntime/java/`. Keep their package names in sync with the patch-side DEX descriptors.

## Build and test

Use JDK 27, Bash, curl, and sha256sum with the checked-in Gradle wrapper. Building requires no Android SDK or original app archive.

- `./gradlew build` — compile, run tests, and package the Desktop/Manager bundle in `patches/build/libs/` as an `.mpp` file.
- `./gradlew test` — run the automated test suite.
- `./gradlew generatePatchesList` — build the bundle and generate `patches-list.json`.
- `./scripts/setup-tools.sh` — fetch and verify the pinned Morphe Desktop dependency.

Use Kotlin Test with JUnit 5. Name test classes `*Test` and use descriptive backtick function names. Use synthetic fixtures for valid edits, rejected inputs, exact hashes, non-overlap and preservation of unrelated bytes. External archive tests skip when their environment variables are unset. See the [app test commands](docs/updating-app-support.md#validate-the-bump) when changing compatibility.

## Coding style

Follow Kotlin official style and `.editorconfig`. Use four spaces, UTF-8, LF endings and a final newline. Use two spaces for JSON and YAML. Use PascalCase for classes and files and camelCase for functions and properties.

## Commits and releases

Use Conventional Commits. `feat:` produces a minor release and appears under Features in release notes. `fix:` and `bump:` produce a patch release and appear under Bug Fixes and 🚀 Updated App Support respectively. Name app bumps `bump(<app>): support <version>`, for example `bump(flame): support 1.16.2`. Documentation, `chore:`, `refactor:`, `test:`, `build:` and `ci:` changes do not trigger releases and stay out of release notes. In PRs, describe the behavior change, supported builds, validation and any relevant issue. CI must pass `./gradlew build --no-daemon`.

Include all patches in the normal [release workflow](docs/releases.md) and generated catalog. Use the existing inclusion rules without app-specific build gates or separate inclusion approval. Keep StepsApp non-experimental, with Premium selected by default and restoration as a dependency. Keep releases and patched apps for the owner’s personal use. The owner is assumed to hold the required permissions.

Keep original archives outside the repository and private signing keys in ignored `.local/signing/`. Never commit app binaries, tokens or signing material. Generate release catalogs through the existing tooling.
