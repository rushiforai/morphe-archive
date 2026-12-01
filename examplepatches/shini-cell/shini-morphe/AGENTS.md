# shini-morphe Agent Rules

## Branching & Release Hygiene
- **`main` is stable only.** Stage new or unverified patches on `dev` (pre-release channel). Promote to `main` only after on-device verification.
- **Prerelease version must exceed stable.** Morphe Manager does not surface a pre-release whose base version matches stable (e.g. `1.4.0-dev.4` is hidden when `1.4.0` is published). After every `dev` → `main` release (`vX.Y.Z`), ensure `dev` has `main`'s latest release commit/tag in its history (handled automatically by `@cleyrop-org/semantic-release-backmerge` once on `main`) so future `dev` changes bump to `vX.Y.(Z+1)-dev.1` or `vX.(Y+1).0-dev.1`.
- **Merging `dev` → `main` locally:** Resolve conflicts on the 5 semantic-release generated files (`CHANGELOG.md`, `README.md`, `gradle.properties`, `patches-bundle.json`, `patches-list.json`) by keeping `main`'s versions (`git checkout --ours`) so CI regenerates them cleanly for the stable release.
- Never commit untracked local folders (`originalAPKs/`, `.claude/`, `out/`).

## Morphe Patch Authoring
- **Use `Fingerprint` subclasses** (`object FooFingerprint : Fingerprint(...)`), not the deprecated `fingerprint { ... }` builder DSL.
- **Assert uniqueness:** Use `matchAllOrNull()` and `require(matches.size == 1)` on every fingerprint so ambiguous matches fail loudly at patch time.
- **`accessFlags` is an exact bitmask** in Morphe Patcher (`AccessFlags.PUBLIC` will not match `public final`). Omit `accessFlags` unless required for uniqueness.
- **Avoid R8-merge-dependent instructions** like `checkCast(obfuscatedClass)` as fingerprint anchors; prefer `fieldAccess(...)`, `methodCall(...)`, and stable strings.
- **Extensions:** Compiled from `extensions/extension/` into `extensions/extension.mpe` and attached via `extendWith("extensions/extension.mpe")`. Write extension classes in plain Java to avoid Kotlin stdlib mismatches in target APKs.

## Local Build & Verification
- Build with JDK 21: `./gradlew :patches:build --no-daemon`.
- Resolve the built `.mpp` from `version` in `gradle.properties` (never a wildcard that can pick `-javadoc.mpp` or stale versions).
- Before pushing bytecode patches: verify `list-patches`, apply to the full target `.apk`/`.apkm` with `morphe-desktop-*.jar`, and verify the modified method in disassembled smali.
