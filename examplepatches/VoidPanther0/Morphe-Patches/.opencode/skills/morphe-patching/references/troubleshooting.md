# Troubleshooting

## Build fails with `Jack no longer supported`
- Morphe 2.9.0+ uses Kotlin JVM target 17. Set source/target compatibility to
  Java 17 and `jvmTarget = '17'` in `build.gradle`.
- Confirm the JDK used by Gradle is JDK 17-21 (see `node cli.js --doctor` and
  `python tools/pipeline.py doctor`).

## `Error: Cannot find method` fingerprint
- The method signature changed in a new app version. Re-run `apk-analysis` to
  re-hunt the target and update `Fingerprints.kt`, or add a secondary
  fingerprint with stable traits only.

## `Gradle sync failed` after patch
- Check `minSdk` in `AppTarget` matches recon manifest values.
- Verify `compatiblePackages` has exact package/version pairs; one bad entry
  breaks metadata generation.

## `test` task fails after patch
- The smoke test may exercise code paths affected by the patch. Review the
  `@TempDir` test logic.
- Ensure the smoke test has no network calls or device interactions; it must
  be deterministic.

## `generatePatchesList` fails
- Validate metadata: `name` unique/non-empty, `description` non-empty ending
  with a period, `compatiblePackages` non-empty with exact package/version,
  no duplicate names or malformed versions.
- Check every `Fingerprints.kt` entry has a corresponding patch file.

## `X-Android-Cert` mismatch after re-signing
- Re-signing changes the cert used to compute the header. Find the computation
  or header-setting site and patch it (`returnEarly` or constant override) only
  after confirming the check is client-side.

## MicroG + Firebase cert mismatch
- Keep MicroG cert and Firebase cert options in sync; without it Firebase
  Installations can return `403`.
- SHA-1 (header) and SHA-256 (Compatibility `signatures`) are different
  fields; record both, never mix them.

## Side-by-side clone not working
- If native guards bind package/signature, side-by-side cloning is
  unavailable. Prefer original-package patching or an explicit guard-bypass
  plan. Record `JNI_OnLoad`, `RegisterNatives`, signature/package/hash strings
  as evidence.

## Patches stop working after app update
- Re-run `apk-analysis` on the new APK and re-anchor using update-surviving
  anchors (unique strings, stable library calls, field types, interface loads,
  opcode neighbors).
- Update `Constants.kt` compatibility version and re-run
  `./gradlew generatePatchesList`.

## Placeholder policy
Use `com.example.app` only. Never hardcode third-party app package names.
