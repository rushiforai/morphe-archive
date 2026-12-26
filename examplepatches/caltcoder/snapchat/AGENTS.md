# Notes for agents working on Snapchat Morphe Patches

Read this before changing code, writing a release, a changelog entry, or a pull request.

**Facts live in the code, not here.** The supported Snapchat versions are `14.37.0.56` and `14.33.1.0` (target package `com.snapchat.android`). Patches are built using Kotlin Morphe patch APIs and compiled into `.mpp` format.

## Never reply on GitHub

**Never post a reply, comment, or review on a pull request or an issue**, and never close, label, or react to one, unless the user asks you to in that conversation. Read comments and issues to learn what to fix, then fix it in commits. Only the user answers people on GitHub. Writing or updating a pull request's own title and description is fine.

## Architecture

- **Extensions (`extensions/snapchat/`):** Android Java runtime components including `Amoled.java`, `CleanLinks.java`, `MediaDownloader.java`, `SettingsActivity.java`, `SignatureSpoof.java`, `StealthMode.java`, and `UpsellBlocker.java`.
- **Patches (`patches/`):** Kotlin bytecode and resource transformation descriptors targeting `com.snapchat.android`.
- **Manifests:** `patches-bundle.json` describes the bundle release metadata, download URLs, and bundle icon URL. `patches-list.json` lists all 16 patches with descriptions, targets, and options.

## Testing and Building

Always verify the build and tests before committing:
```bash
python3 scripts/build.py
./tests/run_tests.sh
```
