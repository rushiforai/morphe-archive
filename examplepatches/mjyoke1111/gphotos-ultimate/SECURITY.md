# Security Policy

## Supported Versions

Only the current stable `v1.x` line receives security fixes and verified patch-bundle releases.

| Version | Supported | Notes |
|---|---|---|
| `v1.x` (`main` / `dev`) | Yes | Active security fixes, CI regression gates, `SHA256SUMS`, and SLSA provenance |
| `< 1.0.0` | No | Pre-1.0 preview builds; upgrade to the latest `v1.x` release |

---

## Reporting a Vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.

Report vulnerabilities privately using **[GitHub Security Advisories](https://github.com/mjyoke1111/gphotos-ultimate/security/advisories/new)**.

Include as much of the following as you can:

- Affected GPhotos Ultimate bundle version (`patches-X.Y.Z.mpp`) and target Google Photos APK version
- Android version / API level and whether MicroG-RE or root is used
- Clear reproduction steps or proof-of-concept
- Potential impact (data exposure, privilege boundary, IPC abuse, supply-chain integrity)

We aim to acknowledge private reports within **72 hours**, confirm severity and remediation timelines promptly, and coordinate public disclosure after a fix is shipped.

---

## Trust & Privacy Boundaries

GPhotos Ultimate is designed around minimal privilege, zero telemetry, and strict component isolation inside the patched APK.

### 1. Non-Exported Android Components

All Android components injected by [`SharedExtensionPatch.kt`](patches/src/main/kotlin/app/morphe/patches/googlephotos/misc/extension/SharedExtensionPatch.kt) are declared `android:exported="false"`:

- **`DiagnosticProvider`** (`android:exported="false"`, `android:grantUriPermissions="true"`): strictly read-only (`mode == "r"` only; `insert`, `update`, and `delete` throw `UnsupportedOperationException`). Resolves only canonical paths inside `<cacheDir>/morphe_share` whose filename matches `report_[A-Za-z0-9_-]+\.(log|md)`.
- **`FullSpeedNetworkService`** (`android:exported="false"`, `android:foregroundServiceType="dataSync"`, `START_NOT_STICKY`, `onBind` returns `null`): cannot be started or bound by other apps. Dynamic connectivity and power receivers register with `Context.RECEIVER_NOT_EXPORTED` on Android 13+ (API 33+).
- **`FullSpeedScheduleReceiver`** (`android:exported="false"`): internal `AlarmManager` window-boundary receiver inaccessible to third-party apps.
- **Permissions**: Manifest patching adds only standard non-dangerous permissions (`WAKE_LOCK`, `ACCESS_WIFI_STATE`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_DATA_SYNC`). No new runtime storage or network spyware permissions are introduced.

### 2. Zero Telemetry & Fail-Closed Network Policy

- GPhotos Ultimate contains **zero** analytics, crash-reporting SDKs, remote config beacons, or third-party telemetry endpoints.
- All runtime status values (`TrafficStats` UID byte counters, read-only `gphotos*.db` SQLite counts, `PowerManager`, `PackageManager`, and `ThermalGovernor` temperature sensors) remain strictly local on-device.
- Authenticated direct media downloads enforce strict HTTPS allow-listing for Google Photos/media hosts and validate every redirect hop before connecting. Unknown hosts and HTTPS downgrades fail closed, enforced by 193 automated offline assertions in [`tests/security/run.sh`](tests/security/run.sh).

### 3. Diagnostic Redaction (`DiagnosticRedactor`)

Before diagnostic text is exported or shared, [`DiagnosticRedactor`](extensions/shared/library/src/main/java/app/morphe/extension/shared/diagnostics/DiagnosticRedactor.java) performs automated best-effort redaction and caps output at 32 KiB:

- Strips `http://`, `https://`, `content://`, and `file://` URLs (`[REDACTED_URL]`)
- Strips email addresses (`[REDACTED_EMAIL]`)
- Strips `Authorization`, `Proxy-Authorization`, `Cookie`, and `Set-Cookie` headers (`[REDACTED_AUTH_HEADER]`)
- Strips `Bearer` / `Basic` credentials (`[REDACTED_CREDENTIAL]`), JWTs, and auth tokens/cookies (`auth_token`, `access_token`, `refresh_token`, `id_token`, `api_key`, `password`, `rapt`, `SAPISID`, `SID`, `HSID`, `SSID`)
- Strips local device filesystem paths (`/storage/`, `/sdcard/`, `/data/`, `/mnt/` -> `[REDACTED_PATH]`)

Automated redaction is defense-in-depth; always inspect any exported log before sharing it publicly.

### 4. Supply-Chain & Input Integrity

- **Verified stock inputs**: Stock Google Photos APKs used in binding and emulator verification are checked against the official Google signing certificate prior to patching. Patched APKs are `zipalign`ed and checked with `apksigner verify` (APK Signature Scheme v2 + v3).
- **Release checksums & SLSA provenance**: Every stable GitHub Release is CI-gated (`ci.yml` -> `release.yml`) and publishes `SHA256SUMS` alongside GitHub **SLSA Build Provenance** attestations (`actions/attest-build-provenance`).

Verify a downloaded patch bundle before use:

```bash
# 1. Verify SHA-256 digest
sha256sum -c SHA256SUMS

# 2. Verify GitHub SLSA build provenance (requires GitHub CLI)
gh attestation verify patches-1.0.0.mpp --repo mjyoke1111/gphotos-ultimate
```

---

## Scope

- **In scope**: Bytecode patches (`patches/`), injected runtime extension code (`extensions/shared/`), manifest injection, `DiagnosticProvider` / `DiagnosticRedactor`, network allow-list and redirect validation, and CI/release workflows (`.github/workflows/`).
- **Out of scope**: Vulnerabilities in unmodified stock Google Photos binaries, upstream Morphe Manager or MicroG-RE (report to their respective projects), and security issues caused by user-supplied untrusted APKs.
