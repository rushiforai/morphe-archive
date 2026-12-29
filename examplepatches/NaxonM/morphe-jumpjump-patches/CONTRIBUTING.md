# Build and verify

Use JDK 21, the Android SDK with platform 34 and the Gradle wrapper. Run these commands from the repository root.

```powershell
.\gradlew.bat generatePatchesList :patches:checkAndroidApi
python .github/scripts/generate_patches_readme.py NaxonM/morphe-jumpjump-patches main patches-list.json README.md
```

The MPP is in `patches/build/libs/`. The Android API check covers the desugared patch bundle at API 26. The extension runs inside JumpJump and has a separate minimum of API 24. Test its UI on Android as well.

## Patch matrix

Use Morphe Desktop CLI and an unmodified merged **3.6.6** (`arm64-v8a` or `armeabi-v7a`) or **3.6.5** (`arm64-v8a`) APK. To retain the merged APK from an APKM, pass `--disable-purge` to a Morphe Desktop 2.8.0 patch run and use the **merge** output shown in the log as input. Never use a previously patched APK as the baseline.

```powershell
python .github/scripts/verify_patches.py C:\Tools\morphe-cli\morphe-desktop-2.8.0-all.jar build/review/base.apk build/review/runs
```

Choose a fresh output directory. The script writes one unsigned APK and log per selection, plus the default selection. Allow about 7–10 GB and delete `build/review/` after verifying. Add `--recheck` to inspect the same outputs again. To run a subset, append feature IDs such as `info servers defaults`.

Each patch runs in exclusive mode. The server filter also pulls in its declared session dependency. The checks cover selection markers, changed host DEX references, resources, native file changes and localized notes. Verify actual connection behavior separately. For UI changes, check first launch, a second cold launch, manual opening, opt-out, offline retry, the Home transition, large text and Persian RTL.

## Compact Telegram APKs

To repack a patched Morphe APK with deflated `.so` libraries (`android:extractNativeLibs="true"`), run [scripts/repack_deflated.py](scripts/repack_deflated.py) with an existing release keystore and expected certificate SHA-256 fingerprint (passwords via `JJ_KS_PASS` / `JJ_KEY_PASS` env vars). It runs `zipalign -f -P 16 4`, never generates a debug keystore, and verifies the signer fingerprint after signing.

## Writing release notes

1. Keep Manager patch names stable. Edit the Kotlin descriptions, then regenerate the catalog and Markdown above. When adding a patch, record its stable ID after applying it and add the six display names in `ModCopy.java`.
2. Add a version key in [releases.json](patches/src/main/resources/releases.json) and write short notes for English, Persian, Arabic, Russian, Turkish and Chinese. The APK reads the exact bundle version. Unknown versions link to the full history without repeating older notes.
3. Add a reviewed English preview to [CHANGELOG.md](CHANGELOG.md) between `<!-- preview:1.6.0 -->` and `<!-- /preview -->`, substituting the target version. Put the heading on the first line after the opening marker. Update [CHANGELOG.fa.md](CHANGELOG.fa.md) alongside it.
4. Semantic release uses a matching preview for GitHub and Manager, removes the preview before inserting the published entry and falls back to conventional commits for an unmatched version. Leave `patches-bundle.json` pointing at the last published download until CI publishes.

[Technical release history](docs/release-history.md) preserves the original build notes, measurements and commit links through 1.4.0.
