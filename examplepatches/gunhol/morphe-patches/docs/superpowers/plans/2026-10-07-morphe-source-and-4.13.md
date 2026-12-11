# Morphe source and Bergfex 4.13.0 work

The user approved renaming the private repository to `gunhol/morphe-patches`
and publishing the tested old-version patch while the new version is developed.
No APKs, inputs, signing keys, or tokens may be uploaded.

## Work sequence

- [x] Rename the repository and retain private visibility.
- [x] Publish the 4.7.1-only source with the official template's reduced, manual
  release workflow, root manifest, and `.mpp` release asset. Verify the remote
  manifest and download independently before declaring the source ready.
- [x] Port 4.13.0/code 358 and retain 4.7.1/code 333. The 4.13.0 mapper is one case
  of a merged R8 Function1 dispatcher; alter only its Free/Lifetime field loads,
  not the whole method. Preserve all other callbacks, registers, and control flow.
- [x] Strengthen the runnable check to compare the complete original mapper body
  with only the intended field-reference substitutions, including unrelated cases.
- [x] Build, patch, sign, and validate both inputs, and reject unsupported exact
  version/code combinations even with forced CLI compatibility.
- [x] Create and validate a reusable `morphe-patching` Codex skill from the tested
  workflow, with application-specific findings separated from generic guidance.
- [x] Install the skill for Codex and document remaining device-validation work.

On October 8, 2026, the user explicitly approved publishing 4.13.0 and removing
4.7.1's experimental flag following a successful device test. 4.13.0 remains
experimental. No device installation, uninstallation, data wipe, or original APK
modification is allowed.
