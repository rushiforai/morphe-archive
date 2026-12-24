# M5 Release Evidence — Standalone Desktop Host

Date: 2026-12-23 (KST)
Scope: Milestone M5 from `docs/standalone-desktop-host.md` (evidence, benchmarks, capability probes, release gate).
Baseline commit: `873e1a7` (M3 Store + M4 SSM shared workflows).

## 1. Release Gate Status

- **Portable Store publication: CLOSED.** The only bundled portable native subset
  (`store-portable-native-v2`, Store `Y_cs` only) remains stage-only and publication-disabled.
  No real held-out Store version has completed authorized selection, private staging, signing,
  final validation, and publication. Synthetic held-out tests do not satisfy this gate.
- **Pinned Store publication: OPEN (local macOS APFS).** Verified input signer, explicit policy,
  output leaf-certificate binding, transaction plan, raw rewrite, v2+v3 signing, independent
  validation, and no-replace atomic publication completed with synthetic fixtures and with the real
  stock Store 1.26.0 APK using a generated test output key.
- **Pinned SSM publication: implemented, certificate-reference gate closed for available keys.**
  The stock SSM 5.5.14.2648 inner DEX does not contain the output certificate SHA-1 string for any
  available local key, so the shared workflow rejects before publication. A disposable probe
  confirmed the real stock plans all 13 jobs / 91 DEX sites / 32 native sites, 7 outer operations,
  an 8,387,300 B patched inner `classes.dex`, and an 80,672 B manifest that passes independent
  postconditions. Arbitrary-key certificate-string insertion is intentionally not implemented.
- **Device / 16 KiB-page checks: NOT RUN.** Installing a locally re-signed output requires
  uninstalling the stock app (different signing identity); no destructive device action was taken.

## 2. Verification Commands and Results

Environment: JDK 21, macOS arm64 (APFS), `:desktop-host:installDist` launcher.

| Command | Exit | Result |
|---|---:|---|
| `./gradlew :patches:test --no-daemon` | 0 | 17 suites / 197 tests / 0 failed |
| `./gradlew :patches:desktopTest :desktop-host:installDist :desktop-host:test --no-daemon` | 0 | 62 desktop passed, 1 Linux-only OverlayFS skip (macOS); 10 installed-launcher passed |
| Desktop `--dry-run` task graph | 0 | Neither `:patches:jar` nor `:patches:buildAndroid` scheduled |
| `./gradlew :patches:checkAndroidApi :patches:buildAndroid --no-daemon` | 0 | API check and Android build pass; `.mpp` has no desktop/apksig/ARSCLib/JNA entries |
| `git diff --check` | 0 | Clean |

Mutation checks across M2–M4: 17 M2 publication guards + 10 M2 follow-up guards + 8 M3/M4
manifest/certificate/deletion/dispatch guards were each reverted and produced targeted test failure,
then restored byte-identically.

## 3. Parity and Publication Evidence

### Store 1.26.0 (real stock APK, generated test output key)

- Stock APK: `/Users/jihyun.son/dev/rea/ssm/artifacts/Store_1.26.0.apk`
- Snapshot: `ccf77f145134a70c3ec6aff704e10c8e17f6dc543751812b6067ca24b32665b8`
- Input signer cert SHA-256: `b40315e5cdadb1b62854d4c98eb60cfca135a2b2e655ff1db861613ab64ddb17`
- Output test key: `patches/build/desktop-fixtures/launcher-fixture.p12` (not a production key)
- Published output observed: 19,039,075 B, v2+v3 schemes, `scope=HOST_ATOMIC_PUBLICATION`.
- Content diff vs stock: exactly `classes.dex` plus the five `libsecurity-checker-lib.so` /
  `libzwfeyyadt.so` entries changed; only direct removable `META-INF/` v1 signature files
  (`META-INF/MANIFEST.MF`, `META-INF/SKLIME.SF`, `META-INF/SKLIME.RSA`) removed; no additions.
- All 46 `.so` entries match the pinned golden `/private/tmp/store_1260_morphe_nogson.apk`
  byte-for-byte; `AndroidManifest.xml` is byte-identical to stock.
- Output `classes.dex` differs from the pinned golden because desktop binds the output leaf cert
  SHA-1 into the 20-byte certificate site; synthetic tests prove exact DEX/ELF parity when the
  output certificate matches the reference input, and independent SHA-1/Adler32 validity otherwise.

### SSM 5.5.14.2648 (real stock APK)

- Stock APK: `/Users/jihyun.son/dev/rea/ssm/artifacts/ssm-v5.5.14.2648.v4-hy-ss_signed_80611562676126189.apk`
- Snapshot: `aee28c4d5cb7b9ce516c5dc5915fb2b1ce578a911f02e348d14c44f433e012f3`
- `rea-patch verify` with input cert `270183e7...666668` exited 0 (`VERIFIED`, V2/V3, `AUTHORIZED`).
- `rea-patch patch` (default and explicit `ssm-pinned-5.5.14.2648`) exited 4 with fixed
  `ERROR patch planning or rewrite failed`, leaving the destination absent because no available
  output key's certificate SHA-1 string is present uniquely in the stock inner DEX.

## 4. Benchmarks (cold process wall time / max RSS, macOS arm64)

Measured with `/usr/bin/time -l` against installed `rea-patch`:

| Workload | Wall | Max RSS |
|---|---:|---:|
| `verify` Store stock 19.25 MB | 0.19 s | 166 MB |
| `verify` SSM stock 28.93 MB | 0.18 s | 161 MB |
| `patch --dry-run` Store stock (full verify/plan/rewrite/sign/validate) | 0.91 s | 353 MB |
| `patch` Store stock (full pipeline + no-replace publish) | 0.85 s | 374 MB |

These are single-sample baseline measurements on this host, not latency thresholds. The admission
profile remains 64 MiB input / 256 MiB work / 64 MiB staged. Near-limit and rejected-boundary
measurements are covered by synthetic tests for the ~51.2/52 MiB live-work boundary and input/stage
caps.

## 5. Remaining Release Actions

1. Provide a signed held-out Store version (newer than 1.26.0) and run a complete authorized
   portable workflow through publication; if it passes, change the hard-coded portable publication
   gate and re-run parity/mutation/device checks.
2. Provide an SSM output signing key whose certificate SHA-1 exists uniquely in the SSM target
   DEX, then verify real pinned SSM publication and device launch.
3. Install Store/SSM locally re-signed outputs on API 26, API 34, and a 16 KiB-page device after
   explicit user approval for the stock-app uninstall, verify metadata/launch/process survival.
4. Freeze the final `.mpp` after any intentional Morphe-sharing changes and confirm desktop tasks
   leave its SHA-256 and mtime unchanged.
