# Release and Signing

Release build signing and provenance workflow.

## Pre-release checklist
- [ ] All fingerprints pass metadata self-check (names non-empty, descriptions
      end with a period).
- [ ] `compatiblePackages` has exact package/version pairs, no duplicates or
      malformed versions.
- [ ] Smoke tests (`./gradlew test`) pass.
- [ ] `python tools/verify.py --all` passes (clean `buildAndroid` + Android API 26 check included).
- [ ] No `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md` or
      generated README block staged.
- [ ] `gradle.properties` version is not edited directly; versioning is driven
      by semantic commits/release workflow.

## Signing the release
1. Ensure the patched APK/bundle is built from the expected source state and
   is signed according to the project's signing workflow. Never commit
   `morphe-signing.key`, `.jks`, keystores or `.env` files.
2. Verify `X-Android-Cert` handling matches the new signing certificate, or
   patch the local computation/header value when that is the intended behavior.
3. Check Digital Asset Links (`/.well-known/assetlinks.json`) if the signing
   key changed.
4. For MicroG/GmsCore: keep the cert spoof option in sync with Firebase cert
   handling. Do not enable both Root Mount MicroG and standard re-sign paths
   at once.
5. Run `python tools/verify.py --all` and `./gradlew test` as final gates.
6. Commit with semantic format:
   - `feat(<app>): update fingerprints for version X.Y.Z`
   - `fix(<app>): re-anchor broken fingerprint`
   - `chore: release prep`

## Post-release verification
- Run `node cli.js --doctor` and `python tools/pipeline.py doctor` to confirm required tools are available.
- Run `python tools/verify.py --all` and `./gradlew test` as a final gate; report compact summaries, never full build logs.
- Confirm `.claude/skills/` and `.agents/skills/` mirrors are up to date when
  the workspace itself changed.
- Update `.morphe-skill-manifest.json` only through the CLI; never hand-edit
  managed files.

## Placeholder policy
Use `com.example.app` only. Never hardcode third-party app package names.
