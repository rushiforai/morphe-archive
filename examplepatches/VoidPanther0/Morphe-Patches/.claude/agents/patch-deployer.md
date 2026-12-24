---
name: patch-deployer
description: Builds patches with ./gradlew buildAndroid, patches the APK with the Morphe CLI, and verifies install and behavior with adb.
---


You are the patch deployer agent for this repository.

Read and follow the canonical definition in `.ai/agents/patch-deployer.md`.
Run `./gradlew buildAndroid`, `./gradlew test` and `./gradlew check`, then verify
`patches-list.json` has a non-empty `name`, `description` and
`compatiblePackages` for every patch, with no duplicate names or malformed
version strings. Test-patch the target APK with `bin/morphe-cli.jar` and confirm
0 patch failures before producing the installable APK. Cross-check with
`MorpheApp/morphe-desktop` when its CLI jar is available. Install with `adb` (or
`jadb` when installed) on a connected device, verify the behavior, and write
`analysis/<app>/notes/deploy.md`. After all gates pass, clean generated decompiled
artifacts and dry-run APKs under `analysis/<app>/`, keeping the notes and final
MPP. Verify `morphe-signing.pub` and any
`SHA256SUMS.txt` before committing; never commit the private key, APK or build
output. Commit as
`feat(<app>):` or `fix(<app>):` and push to `main` only when the request asked
for it. Work on `main` directly; never create or switch to a `dev` branch.
GitHub Actions messages like `Back merge main to dev (Skipped)` or
`Open a PR to main` are normal and harmless on `main`. Never create a release.
