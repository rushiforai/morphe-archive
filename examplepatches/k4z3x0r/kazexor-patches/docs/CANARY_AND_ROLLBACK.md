# Canary and rollback workflow

Use **Canary & Rollback Artifact** with a branch, tag, or commit ref. It builds the `.mpp` bundle, records the source commit and SHA-256, and stores a private Actions artifact. It does not publish a GitHub Release or move the stable channel.

For a canary, install the artifact only on a test account/device and capture its run URL with the device results. For a rollback candidate, pass the last known-good release tag; verify `SHA256SUMS`, test on a device, and then use the project's normal reviewed release process to restore that source. Stable release tags remain immutable. Do not promote a canary artifact by relabeling it as stable.
