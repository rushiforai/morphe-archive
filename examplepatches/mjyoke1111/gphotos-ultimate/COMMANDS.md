# GPhotos Ultimate — Commands Runbook

Quick-reference commands for testing, building, verifying bindings, running Android emulator E2E, and releasing `mjyoke1111/gphotos-ultimate`.

> This repository publishes **source + Morphe patch bundles (`.mpp`) only** — it never hosts or distributes patched Google Photos APKs (see [NOTICE.md](NOTICE.md)).

---

## 1. Offline Regression Gates (499 shell + 17 Gradle JUnit)

```bash
sh tests/security/run.sh   # 193 security & redaction checks (zero network)
sh tests/fixes/run.sh      # 122 regression checks + 5 real SQLite timeline queries
sh tests/ultimate/run.sh   # 179 Full-Speed v2, Storage Rescue, Library Power, snapshot & contract checks
# + ./gradlew :patches:check :extensions:shared:library:testDebugUnitTest (17 Gradle JUnit tests)
```

Run all three in one command:

```bash
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh
```

---

## 2. Build the Patch Bundle (`.mpp`)

```bash
# Build Android-compatible .mpp bundle + AnimalSniffer API check + patches-list.json
./gradlew :patches:buildAndroid generatePatchesList

# Inspect generated bundle metadata
unzip -p patches/build/libs/patches-*.mpp META-INF/MANIFEST.MF
```

---

## 3. Verify Patch-Time Symbol Bindings (Real Stock APKs)

Requires a stock Google Photos APK (e.g. `8.0.0.1011730683` or `8.3.0.1032258758`) and `morphe-cli`:

```bash
MORPHE_CLI=/path/to/morphe-cli \
  bash scripts/verify-bindings.sh patches/build/libs/patches-1.2.1.mpp stock_apks/*.apk
```

Asserts 100% required bindings resolved (`Bound ...`), zero `null` bindings, `Applied: GmsCore support`, and zero `WARNING:` / `ERROR:` / `Exception` lines.

---

## 4. End-to-End Android Emulator Verification (Colab)

Run the live published `.mpp` against any stock Google Photos target on a headless Android 10 (API 29) emulator:

```bash
colab new -s gphotos-e2e --high-mem
colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e.py \
  --env "GITHUB_TOKEN=$TOKEN" --env "BRANCH=main" --env "TARGET_VERSION=8.0.0.1011730683" --timeout 0
# Always stop the Colab VM when finished:
colab stop -s gphotos-e2e
```

Full test matrix and reproduction guide: [docs/TESTING.md](docs/TESTING.md).

---

## 5. Releasing & Supply-Chain Verification

Releases are automated via `semantic-release` (`.github/workflows/release.yml`) on every push to `main` (stable `vX.Y.Z`) or `dev` (prerelease `vX.Y.Z-dev.N`), strictly gated behind a green `CI` (`ci.yml`) run on the exact commit SHA. See [docs/RELEASING.md](docs/RELEASING.md).

### Manual workflow triggers (GitHub CLI)

```bash
# Ad-hoc manual .mpp build (no release)
gh workflow run build.yml --repo mjyoke1111/gphotos-ultimate -f ref=main -f upload_artifact=true

# Preview next semantic version (dry run)
gh workflow run release.yml --repo mjyoke1111/gphotos-ultimate --ref main -f bump=auto -f dry_run=true

# Force a specific bump on main
gh workflow run release.yml --repo mjyoke1111/gphotos-ultimate --ref main -f bump=patch -f dry_run=false
```

### Verify a downloaded release bundle

```bash
curl -fsSLO https://github.com/mjyoke1111/gphotos-ultimate/releases/download/v1.2.1/patches-1.2.1.mpp
curl -fsSLO https://github.com/mjyoke1111/gphotos-ultimate/releases/download/v1.2.1/SHA256SUMS
sha256sum -c SHA256SUMS
gh attestation verify patches-1.2.1.mpp --repo mjyoke1111/gphotos-ultimate
```

### Force jsDelivr CDN cache refresh (Morphe Manager)

```bash
for f in patches-bundle.json patches-bundle.png patches-list.json README.md PATCHES.md; do
  curl -fsS "https://purge.jsdelivr.net/gh/mjyoke1111/gphotos-ultimate@main/${f}"
done
```
