# Releasing

How a Rambler Bangla release is built, verified, signed, and published.

## Release checklist (`v44.4.13` Morphe 2.6 Suite)

**Store distribution rule:** every published, non-prerelease GitHub Release is the single source of truth and must be verified and propagated by `.github/workflows/store-release.yml`. Release assets and `patches-bundle.json` are published automatically to the GitHub release feed, Morphe Manager, Obtainium, Komi Store, and Orion Store (after Orion's one-time catalog approval). Do not close a release while that workflow is failing.

1. **Bump version & sync metadata:**
   - Update `version` in `gradle.properties`.
   - Update `CURRENT_VERSION` in `extensions/rambler-enhancements/src/main/java/dev/abotmaker/ramblerenhancements/RamblerAutoUpdater.java` and its unit-test assertion in `RamblerBanglaRuntimeTest.java`.
   - Update `patches-bundle.json` (`version`, `description`, `download_url`) and `patches-list.json` (`version`).
   - Update `CHANGELOG.md`, `ATTRIBUTION.md`, `README.md`, `docs/index.html`, `docs/banner.svg`, `docs/orb-toolbar-showcase.svg`, `docs/bangla-modes-waveforms.svg`, `docs/feature-showcase.svg`, and re-render 2× retina PNGs in `docs/assets/`.
2. **Run local Python & selftest guards:**

   ```bash
   python3 -W default -m unittest discover -s tests/python -v
   bash .github/scripts/ci_gate_selftest.sh
   bash .github/scripts/url_allowlist_selftest.sh
   ```

   Ensure `0` `ResourceWarning`s and `0` privacy/hygiene hits.
3. **Open a PR against `main` & verify CI + Gradle build:**
   - Never push directly to `main`.
   - Run the full Gradle test, lint, extension sync, and `.mpp` build pipeline:

     ```bash
     ./gradlew --no-daemon \
       :extensions:extension:syncExtension \
       :extensions:calculator:testDebugUnitTest \
       :extensions:calculator:lintDebug \
       :extensions:calculator:syncExtension \
       :extensions:rambler-enhancements:testDebugUnitTest \
       :extensions:rambler-enhancements:lintDebug \
       :extensions:rambler-enhancements:syncExtension \
       :patches:verifyGboardCapabilityWiring \
       :patches:test \
       :patches:buildAndroid \
       generatePatchesList
     ./gradlew --no-daemon :extensions:extension:testDebugUnitTest \
       --tests "dev.jason.gboardpatches.extension.advancedvoice.*" \
       --tests "dev.jason.gboardpatches.extension.rambler.*" \
       --tests "dev.jason.gboardpatches.extension.settings.*" \
       --tests "dev.jason.gboardpatches.extension.swiftkey.*"
     ```

   - **Zero-Colab Local Patching:** Download the CI-built `morphe-patches-mpp-<run_id>` artifact (`patches-<version>.mpp` + `patches-list.json`) from `.github/workflows/ci.yml` and patch a verified Gboard `18.5.4.993608717-release-arm64-v8a` base APK locally with `morphe-cli` (`v2.6.3` on JDK 21, `70/70` patches applied cleanly in ~30 s — zero cloud GPU/Colab compute required).
   - Verify generated `patches-list.json` matches the repository byte-for-byte, check `classes*.dex` for zero duplicate class definitions, and confirm zero personal/private strings in both `.mpp` and DEX outputs.
   - Wait for `.github/workflows/ci.yml` and `.github/workflows/tests.yml` to turn green, then merge the PR.
4. **Sign & publish the GitHub Release:**
   - Create a **draft** GitHub Release tagged `v<version>` on `main` with clean public release notes.
   - Upload `patches-<version>.mpp` and the unsigned patched APK as `input.apk`.
   - Dispatch `.github/workflows/private-test-build.yml` against `main` with `draft_tag`, `input_asset=input.apk`, and `output_name=RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk`. That workflow verifies the maintainer certificate (`679cfdec6cef6ab17a9778cde4d3bbf3b8ccfe6ae2380d3da11679aae01e2e78`), aligns (16 KiB `.so` page alignment) and signs the APK, deletes `input.apk`, and generates `SHA256SUMS.txt`.
   - **Pre-publish Android 15 KVM emulator verification (free on GitHub Actions):** Dispatch `.github/workflows/android-smoke.yml` and `.github/workflows/orb-e2e.yml` against `main` with `release_tag=v<version>` (reads the signed draft APK + verifies `SHA256SUMS.txt` directly via `GITHUB_TOKEN`) to verify real ART `dex2oat` compilation, IME inflation, `<512 MB` PSS memory, and live AI Studio 2.0 / Orb & top-toolbar strip drag-to-remove E2E, alongside `.github/workflows/offline-voice-ai-e2e.yml` for Offline Voice v2 and On-Device Bangla AI verification before publishing.
   - Confirm all 3 assets (`RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk`, `patches-<version>.mpp`, `SHA256SUMS.txt`) are present on the draft, publish the release (`draft: false`), and verify HTTP 200 downloads + `SHA256SUMS.txt` digest resolution.
5. **Post-release store automation (required):**
   - Publishing the non-prerelease GitHub Release automatically runs `.github/workflows/store-release.yml`. It verifies `RamblerBangla-v<version>-gboard-18.5.4-arm64-v8a.apk`, `patches-<version>.mpp`, and `SHA256SUMS.txt` (including both SHA-256 digests), syncs `patches-bundle.json` (`version`, `download_url`, `created_at`), adds the install banner/options to the release notes when missing, and checks the Orion Store catalog listing. The workflow commits the manifest sync to `main`; no manual post-release manifest PR is needed.
   - Obtainium and Komi Store consume the published GitHub Release directly. Morphe Manager consumes `patches-bundle.json`. Orion Store consumes the repo through `apps.json` and automatically picks up each new GitHub Release after its one-time listing approval. A release is complete only when the workflow is green; if it warns that the Orion listing is missing, resubmit/follow up the app submission issue.

## Legacy fingerprint & toolchain maintenance

For legacy Gboard `18.3.1` (`legacy/standalone-patcher/dex_patch.py`), target builds are pinned by hash-only profiles in `legacy/fingerprints/`. Supporting a different build requires capturing new anchors/SHA-256 hashes with `dex_patch.py analyze`, updating the synthetic fixture (`legacy/fixtures/strings.json`), and verifying `bash tests/run_tests.sh` passes all `22` checks.

Signing keys never enter the repository (`.gitignore` excludes `*.keystore`, `*.jks`, `*.apk`, `*.dex`, `*.mpp`, `*.rve`). `.github/workflows/maintainer-key-check.yml` validates the configured CI signing certificate against `EXPECTED_CERT_SHA256` using the synthetic fixture only.
