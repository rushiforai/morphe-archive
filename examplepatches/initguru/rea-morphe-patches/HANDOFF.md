# Codex Handoff — SSM 5.5.14.2648 Update & Multi-App Morphe Patch Repository

Last Updated: 2026-12-22 (KST)
Prepared for: Codex CLI continuation session

---

## 1. Two Active Workspaces & Current Git State

### A. `/Users/jihyun.son/dev/rea/ssm` (Python SSOT Patcher & RE Evidence Repo)
- **Branch**: `review/ssm-android16-install-fix` (uncommitted working tree on top of `31a5c1a`)
- **Status**: **DONE & AUDITED (`APPROVE`, P0=0, P1=0, P2=2)** — ready for review/commit.
- **Modified / Added Files**:
  - `ssm/patcher/patch_ssm.py` (1,112 lines): single clean 5.5.14.2648 unpack-and-patch pipeline (pure-Python Blowfish + HMAC-SHA1 `db.dat` decryptor, 91 DEX sites / 68 methods including the `InstallApplicationService.onStartCommand` one-attempt guard, 32 native `.so` sites across 12 libs with 4-byte `.comment` CRC32 preservation, outer manifest sanitization + `LuncherApplication -> MainApplication` swap + 107 decoy `android:name` attr stripping, `classes3.dex` MediaStore addon injection, packer deletion of `lib/*/libalib.so` & `assets/7a8ca6b327174458aaca47be09ac62ab`).
  - `ssm/patcher/test_patch_ssm.py` (1,018 lines): 2648 contract tests + addon/MediaStore harness.
  - `ssm/patcher/addon/` (`classes3.dex` MediaStore addon).
  - `ssm/apk/SSM_5.5.14.2648.apk` (untracked unmodified copy of `artifacts/ssm-v5.5.14.2648.v4-hy-ss_signed_80611562676126189.apk`).
  - `ssm/analysis/ssm_patched_and_core_methods.json`, `ssm/analysis/ssm_callgraph_and_signatures.json`, `ssm/analysis/ssm_certificate_and_universal_audit.json` (regenerated from real 2648 DEX/native/manifest).
  - `ssm/rea/rea_ssm_evidence.json` + `ssm/rea/runtime_api34/*` (real API 34 emulator `dex2oat64` + install + cold-launch evidence).
  - `artifacts/SSM_5.5.14.2648_patched.apk` (28,422,683 B, SHA-256 `9e3ce32cbe47a914de4ca203352dd41eeca8f6b701ebdd4bfa1cb82dff3372cc`, signed with `signing/re_release.keystore`, `CN=Local APK Rebuild`, cert SHA-256 `8aac3faf7b0727fa49462b3811ce70650316338b6dbcc31f9192530eac98fa20`).
- **Verified Checks**:
  - `UV_CACHE_DIR=/private/tmp/uv-cache uv run pytest -q` -> `32 passed, 0 failed, 33 subtests passed` (52.33s).
  - Android 14 (API 34, `test_api34`) emulator: `dex2oat64 --compiler-filter=verify` exit 0 on `classes.dex`, `classes2.dex`, `classes3.dex`; `adb install -r` Success; `am start -W -n com.sktelecom.ssm/.MainActivity` -> `InitActivity` COLD launch 376ms, `pid=4823` alive >10s past 4s native kill-thread window, 0 crashes.
  - Real device (`SM_S948N`, Android 16 / API 36): `adb install -r artifacts/SSM_5.5.14.2648_patched.apk` -> `Performing Streamed Install / Success` (both User 0 and User 95 updated to `versionName=5.5.14.2648`, `versionCode=910`).
- **P2 Notes (non-blocking)**:
  - `assets/db.dat` (6.29 MB) is still retained unused in patched APK (0 runtime refs).
  - `lib/x86/libauthmanager.so` (`EM_ARM`) & `lib/x86_64/libauthmanager.so` (`EM_AARCH64`) are pre-existing upstream packaging mismatches identical to stock 2648 APK.

### B. `/Users/jihyun.son/dev/rea/morphe-patches` (New Multi-App Morphe Patch Repository)
- **Branch**: `main` (initialized via `git init`, **no commits yet**).
- **Namespace / Multi-App Design**: `dev.rea.morphe.patches.{common,ssm}` — intentionally app-agnostic so `store` (`Store_1.26.0.apk` from `/Users/jihyun.son/dev/rea/ssm/store/`) and future apps can be added under `dev.rea.morphe.patches.<app>`.
- **Architecture (Plan A — Single-Click Morphe Patch, Morphe Patcher 2.9.0 / Plugin 2.3.1 / Gradle 9.9.4)**:
  - Does NOT invoke Morphe bytecode context APIs (`bytecodeEnabled = false`), so `PatcherResult.applyTo()` preserves our staged unpacked/patched `classes.dex`, `classes2.dex`, `classes3.dex`.
  - Pure Kotlin common engines (`patches/src/main/kotlin/dev/rea/morphe/patches/common/`):
    - `DbDatUnpacker.kt`: Blowfish + parameterized HMAC (`HmacSHA1` for 2648) `db.dat` decryptor & inner ZIP DEX extractor.
    - `DexPatcher.kt`: fail-closed byte patching + DEX SHA-1 (`[12..31]`) & Adler32 (`[8..11]`) fixup.
    - `ElfPatcher.kt`: fail-closed byte patching + 4-byte `.comment` CRC32 preservation.
  - SSM patch (`patches/src/main/kotlin/dev/rea/morphe/patches/ssm/`):
    - `SsmPatch.kt`: unified `patch(name = "SSM Patch", ...)` with `Compatibility(packageName = "com.sktelecom.ssm", targets = [AppTarget("5.5.14.2648")])` and `booleanOption("bumpVersionCode", default = true)` (`910 -> 9102648`, keeping `versionName = "5.5.14.2648"` untouched — verified from smali that `versionCode` is only used locally by `com.sktelecom.ssmpush.SSMService` `BrokerVersion` SharedPreferences, never sent to server).
    - `SsmSpec.kt`: Gson loader for versioned JSON specs.
  - Resources (`patches/src/main/resources/ssm/`):
    - `v5_5_14_2648.json`: mechanically generated from `/Users/jihyun.son/dev/rea/ssm/ssm/patcher/patch_ssm.py` via `tools/generate_ssm_spec.py` (68 methods, 91 DEX sites, 32 native sites / 12 libs, manifest rules, 5 deleted entries).
    - `classes3.dex`: MediaStore addon DEX.
  - Tooling (`tools/`):
    - `generate_ssm_spec.py`: extracts JSON spec from `patch_ssm.py` (SSOT sync).
    - `SsmE2eHarness.java`: loads built `.mpp` via `PatchLoader.Jar` and executes real `app.morphe.patcher.Patcher`.
- **Verified Build & E2E Results**:
  - Build: `./gradlew :patches:buildAndroid --no-daemon --offline` -> exit 0 (9s, `:patches:checkAndroidApi` PASS).
  - Bundle: `patches/build/libs/patches-1.0.0.mpp` (162,853 B, SHA-256 `a90b51f6a9f339294fa8c54a1c93f8921e8e903981a95d09c4f4e5aa9aaef48c`, `Patcher-Version: 2.9.0`).
  - E2E run on stock `ssm-v5.5.14.2648.v4-hy-ss_signed_80611562676126189.apk` -> `/private/tmp/ssm_2648_morphe_out.apk` (28,928,839 B, **789 ms**):
    - `classes.dex`: `8bcb6b12df9a444d5b91b004976b3916c3ec80d3d60ba918af3d2172e587e4e4` (bit-for-bit identical to Python patcher)
    - `classes2.dex`: `005c09e077117b97e3c7489abac820b425ac715d873d8ff0224151e9e2964a29` (bit-for-bit identical)
    - `classes3.dex`: `4e28085022182866776e92c124c7da12c61de1e4e0d5bfe6dcb8c961411c377b` (bit-for-bit identical)
    - Native: 32/32 sites + 12/12 `.so` CRCs preserved; `lib/*/libalib.so` (4) + `assets/7a8ca...` removed.
    - Manifest (`aapt2`): `com.sktelecom.ssm`, `versionName='5.5.14.2648'`, `versionCode='9102648'`, `MainApplication`, `decoy=0`, `accessibility=0`, `uses-permission=88`, `service=27`.

---

## 2. REA Reverse Engineering Findings (SSM `5.5.14.2624 -> 5.5.14.2648`)

### A. Packer / Wrapper (`libalib.so` + `assets/db.dat`)
- **Mechanism**: Outer `classes.dex` in stock 2648 APK contains only packer stubs (`com.app.luncher.LuncherApplication`, `NEJni` registering 42 native methods via `RegisterNatives`).
- **Decryption Chain**: `libalib.so` (`FUN_001a17b4`, AES-128-ECB key derivation -> Blowfish + HMAC-SHA1 chain) decrypts `assets/db.dat` (6.29 MB) into an inner ZIP containing the real SSM `classes.dex` (8,387,300 B, original SHA-256 `f782456d...`) and `classes2.dex` (3,648,184 B, SHA-256 `005c09e0...`).
- **Anti-Repackaging Decoys**: Outer `AndroidManifest.xml` injects 107 decoy `android:name` attributes (`namespace = 0xffffffff`, `resourceId = 0`, accessed in `ARSCLib` via `:android:name`) and shifts `compileSdkVersionCodename` to string pool idx 458 (`'9' -> 'R'`, whereas 2624 had idx 47).
- **Clean Unpack / Direct Boot**: Unpacked `classes.dex` & `classes2.dex` contain **0 references** to `com.app.luncher`, `LuncherApplication`, `NEJni`, `libalib.so`, `assets/7a8ca6b327174458aaca47be09ac62ab`, or `assets/db.dat`. Swapping Application back to `com.sktelecom.ssm.MainApplication` (extends `MultiDexApplication`), stripping the 107 decoys, and deleting `lib/*/libalib.so` (4 ABIs) + `assets/7a8ca...` boots directly without `libalib.so`.

### B. DEX Patch Parity (`2624 -> 2648`, 68 Methods / 91 Sites in `classes.dex`)
- **Static Parity**: 66/67 2624 Java objectives mapped 1:1 to 2648 (`classes2.dex` has 0 patch targets in 2648; `util/a` and `util/a$a` moved into `classes.dex`). 2648 removed Java `MeatGrinder.onNativeSecurityCritical` (moved to native) and added 1 extra APK-hash response method.
- **3 Dynamic DEX Sites**:
  1. `capture_gate`: `Lcom/sktelecom/ssm/settings/policy/b/z/w;->j(II)Ljava/lang/String;` (`insns_off=0x58cbec`, 150 B). Byte-equivalent to 2624 except `surveillance_report` resource ID shifted `0x7f0f02d0 -> 0x7f0f02d1` (`"Surveillance reporting"` / `"감시 보고"`).
  2. `download_dir_helper`: `Lcom/sktelecom/ssm/util/a;->g()Ljava/lang/String;` (`0x592614`, 80 B, branch target adjusted to `u=69` for ART verifier).
  3. `http_download`: `Lcom/sktelecom/ssm/util/a$a;->b(Lokhttp3/b0;Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;` (4 sites: `0x591cb0` 94 B, `0x591dbc` 8 B, `0x591dd0` 22 B, `0x59200c` 4 B) invoking `LSSMUtils;->open(Context, File)OutputStream` in `classes3.dex` (`SSMUtils` string idx `22519`).
- **Addon & VersionCode Findings**:
  - `classes3.dex` (`LSSMUtils;` MediaStore addon) required **zero code changes** for 2648.
  - `rootReason` additional consumers (`init/c1..g1`, `init/i1`) only read DB values populated by the patched root gate (no new root checks).
  - `PackageInfo.versionCode` is read by SSM itself in only 1 place (`com.sktelecom.ssmpush.i.h(Context)` -> `SSMService.x` -> local `SharedPreferences("com.sktelecom.ssmpush")` `"BrokerVersion"`). All server-facing version reports use `PackageInfo.versionName` (`"5.5.14.2648"`).

### C. Native Library Analysis (3 Patched Libs × 4 ABIs = 32 Sites + Other `.so` Audit)
- **`libnative-lib.so`** (`MeatGrinder.b0/c0(Context;Z)I` + shared detector + kill thread, 4 sites/ABI -> return `0` / immediate `ret`):
  - `arm64-v8a`: `0x2ce44`, `0x2ce58`, `0x2d1bc` (`00008052c0035fd6`), kill `0x2fa74` (`c0035fd6`)
  - `armeabi-v7a` (Thumb): `0x18c34`, `0x18c44`, `0x18eb0` (`00207047`), kill `0x1abd0` (`7047`)
  - `x86`: `0x27db0`, `0x27df0`, `0x28280` (`31c0c3`), kill `0x2d0b0` (`c3`)
  - `x86_64`: `0x2bd00`, `0x2bd20`, `0x2c100` (`31c0c3`), kill `0x311f0` (`c3`)
  - Sibling JNI methods (`a0`, `d0..o0`) untouched.
- **`libgps-lib.so`** (NEW in 2648 — `GpsTracker.a0(Context)Z` `/proc/self/maps` tamper detector + `sleep(4); kill(getpid(), 9); _exit(0)` thread, 2 sites/ABI -> return `false` / immediate `ret`):
  - `arm64-v8a`: `a0 0x19b30`, kill `0x1a2a8`
  - `armeabi-v7a`: `a0 0xc560`, kill `0xcbb0`
  - `x86`: `a0 0x16270`, kill `0x16b80`
  - `x86_64`: `a0 0x18e90`, kill `0x196b0`
  - Original always returned `false` and triggered kill thread as side effect; Java caller `PolicyService.e1()` ignores return value -> zero GPS regression.
- **`libnet-lib.so`** (NEW in 2648 — `NetworkCheck.a0(Context;I)Z` `ro.boot.warranty_bit == "1"` detector + 4s delayed kill thread, 2 sites/ABI -> return `false` / immediate `ret`):
  - `arm64-v8a`: `a0 0x19920`, kill `0x19d98`
  - `armeabi-v7a`: `a0 0xc3f0`, kill `0xc81c`
  - `x86`: `a0 0x161c0`, kill `0x16640`
  - `x86_64`: `a0 0x18cd0`, kill `0x190f0`
  - Java caller `MainApplication.onCreate()` ignores return value; sibling `b0(String)String` (`0x19dbc` on arm64) only maps localized warning string and is left untouched.
- **CRC32 Preservation**: All 12 patched `.so` files retain their exact original ZIP CRC-32 via a 4-byte correction slot in `.comment` (no `.text`/`.rodata`/dynamic table corruption).
- **Other 20 `.so` Audit**: `libsqlcipher.so`, `libMCore.so`, `libauthmanager.so`, `libres-loader.so`, `libsimple-svt.so` (× 4 ABIs) are byte-identical to stock 2648 APK with zero unpatched root/integrity/kill checks.

### D. Reusable Intermediate RE Artifacts on Disk (`/private/tmp`, ephemeral across reboot)
- `/private/tmp/decrypt_db.py` — standalone `db.dat` decryptor
- `/private/tmp/proto2648.py` — 83 static DEX target mapping prototype
- `/private/tmp/dyn_dex_2648.json` — verified 3 dynamic DEX sites + manifest swap spec
- `/private/tmp/native_2648.json` — verified 32 4-ABI native `.so` patch specs
- `/private/tmp/ssm2648_unpacked/` & `/private/tmp/ssm2648_smali.UIYAYT/` — unpacked real 2648 DEX & smali
- `/private/tmp/ssm_so_all/` — extracted 4-ABI `.so` binaries
- `/private/tmp/ssm_2648_morphe_out.apk` — Morphe Patcher 2.9.0 E2E unsigned output APK

---

## 3. Environment & Tooling Gotchas (Critical)

1. **JDK / Android SDK**:
   - System `java` is OpenJDK 27, which breaks Gradle 9.9.4 / Morphe's <= Java 17 classfile loader.
   - Always export:
     ```zsh
     export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
     export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
     export PATH="$JAVA_HOME/bin:$PATH"
     ```
2. **Python Rule (macOS)**:
   - NEVER use `/usr/bin/python3`. Always use `UV_CACHE_DIR=/private/tmp/uv-cache uv run --no-project python` (or `~/.local/share/uv/python/`).
3. **Tools on Host**:
   - `aapt2`: `/private/tmp/ssm-verify-tools/aapt2` (extracted from Gradle cache)
   - `apksig` jar: `~/.gradle/caches/modules-2/files-2.1/com.android.tools.build/apksig/8.9.1/.../apksig-8.9.1.jar`
   - Emulator AVD: `test_api34` (`/opt/homebrew/share/android-commandlinetools/emulator/emulator -avd test_api34 -no-window -no-audio -no-boot-anim -no-snapshot-save`)
   - Signing keystore (for local testing): `/Users/jihyun.son/dev/rea/ssm/signing/re_release.keystore`
4. **Future SSM Version Update Workflow**:
   - Analyze new APK diff (unpack `db.dat`, map DEX sites, check 4-ABI native `.so` libs, check manifest decoys/permissions).
   - Update `/Users/jihyun.son/dev/rea/ssm/ssm/patcher/patch_ssm.py` & verify.
   - Run `tools/generate_ssm_spec.py` to emit `patches/src/main/resources/ssm/v<ver>.json` and add the target version in `SsmPatch.kt`.
   - Run `./gradlew :patches:buildAndroid --no-daemon`, verify via `SsmE2eHarness.java`, and release `.mpp` + `patches-bundle.json`.

---

## 4. Recommended Next Steps for Codex

1. **Unit / Contract Tests in `morphe-patches`**:
   - Add JUnit tests for `DbDatUnpacker`, `DexPatcher`, `ElfPatcher`, `SsmSpec`, and `bumpVersionCode=true` vs `false` (currently only E2E harness ran, no unit tests or mutation check yet).
2. **Real Morphe Manager E2E Install Test**:
   - Sign `/private/tmp/ssm_2648_morphe_out.apk` (or load `patches-1.0.0.mpp` directly into Morphe Manager on device/emulator) and verify cold-launch + in-place upgrade from `versionCode=910` -> `9102648`.
3. **GitHub Release / Morphe Manager Patch Source Setup**:
   - Configure `patches/build.gradle.kts` (`website`, `source`, `author`), `patches-bundle.json`, `.github/workflows/release.yml`, and make the initial commit in `/Users/jihyun.son/dev/rea/morphe-patches`.
   - Also commit the verified 5.5.14.2648 update in `/Users/jihyun.son/dev/rea/ssm` (`review/ssm-android16-install-fix`).
4. **Port Store App (`store/patcher/patch_store.py`) into `dev.rea.morphe.patches.store`**:
   - Reuse `dev.rea.morphe.patches.common.{DexPatcher,ElfPatcher}` to add `Store_1.26.0.apk` support to the same `.mpp` bundle.

---

## 5. Continuation Progress (2026-12-19)

- **Step 1 DONE**: 24 JUnit 5 contract tests (Elf 5 / Dex 8 / DbDat 6 / SsmSpec 5), all pass (`./gradlew :patches:test --no-daemon`); mutation checks done for Elf/Dex/DbDat (each broke a production rule, failed its suite, then restored byte-for-byte with sha256 verified).
- **Step 2 DONE**:
  - `bumpVersionCode=false` E2E via `SsmE2eHarness`: aapt2 `versionCode=910` vs default `9102648`, `versionName=5.5.14.2648` constant; `classes.dex` and resources identical; manifest differs only in the 4-byte `versionCode` value.
  - Real-device SM-S948N upgrade `910 -> 9102648` for users 0 and 95; cold launch 174 ms, pid alive >12s, 0 crash markers. Signed APK: `/private/tmp/ssm_2648_morphe_signed.apk`.
- **Remaining**: release/GitHub repo setup (needs real repo URL and signing pubkey); Store app port.

---

## 6. Store 1.26.0 Port & GitHub Release Setup (2026-12-20)

- **Store port DONE**: `dev.rea.morphe.patches.store` patches Store 1.26.0 via `store/v1_26_0.json`
  (16 DEX sites / 14 targets, 24 native sites / 5 libs); `classes.dex` + all 5 patched `.so`
  are bit-exact vs `Store_1.26.0_patched.apk`; manifest unchanged.
- **Tests**: 30 JUnit tests pass (`./gradlew :patches:test --no-daemon`); Store E2E and SSM
  regression pass through `tools/SsmE2eHarness.java` (harness selects compatible patches).
- **Repo/release**: created at `https://github.com/initguru/rea-morphe-patches`;
  signing public key `morphe-signing.pub`, CI secret `MORPHE_SIGNING_KEY`; release `v1.0.0`
  published by CI.
- **Remaining**: runtime device verification for Store (only bit-exact reference parity is
  checked); non-default signing-certificate E2E (stock cert equals `defaultCertificateSha1`).

---

## 7. SSM 5.5.14.2648 One-Attempt Auto-Update Fix (2026-12-20)

- **Patch**: added DEX target `install_retry_once` at
  `Lcom/sktelecom/ssm/InstallApplicationService;->onStartCommand(Landroid/content/Intent;II)I`
  (relative offset `0x24` / 60 bytes; absolute `0x4b6378` in `classes.dex`). When the
  pending-install map `b` is non-empty, the service returns `START_NOT_STICKY` (2) without
  re-adding or re-dispatching the install intent; the first start with an empty map still
  enters the original body, and a successful `PACKAGE_ADDED` clears `b`.
- **Counts**: 91 DEX sites / 68 methods (was 90 / 67); native sites and manifest rules unchanged.
- **Hashes**: Python-patched APK `acba767e4aa7a0980e16f31b8298f071745fd0edfa7eacede0d2b42db9ff3bc7`
  (28,422,695 B); patched `classes.dex`
  `379a025cb8dd26006a737be06dc3092cc8a21ffaf0764dfe840ed45e57fac63f`.
- **Verification**: `./gradlew :patches:test --no-daemon` (30 JUnit tests) and
  `:patches:buildAndroid --no-daemon` pass; Morphe E2E output
  `/private/tmp/ssm_2648_morphe_update_once.apk` has bit-exact `classes.dex` parity with the
  Python patcher, unchanged manifest xmltree hash
  `826232a7d24816551e7f157c74b68e4f7c4e5ba4edf4c15ad2f8a4492d60a5f4`, and Store 1.26.0
  `classes.dex` remains `f9e7d78aa612d95d117e7876b65dc0385dd2bae17433768fefbd77ee9d8fe4eb`.
- **Runtime**: API 34 AVD re-verification passed (`dex2oat64 --compiler-filter=verify` exit 0 on
  all three DEX files, install Success, cold launch `TotalTime: 453`, pid `4563` alive >10s).

## 8. Universal Patch Locator — Slices 2–6 Complete (2026-12-20)

- **Design**: `docs/universal-patch-fingerprint-design.md` (Rev 2); commits `8a58b9c`, `f67a549`, `b18e20a`.
- **Implemented**: `LocatorSpec` v2 strict decoder + sanitized diagnostics, `DexInstructions` decoder + portable `returnLiteral`/`returnString` terminal forms, `SignerTrust`, `SpecRegistry`, `PatchTransaction` plan/materialize + admission (5x) + host guarantee, `MorpheHost` bounded reads + combined shell budget, `AppPolicy` compatibility targets, SSM/Store shells routed through registry + transaction with `allowUnverifiedVersion` option.
- **Verification**: 153 JUnit tests, `checkAndroidApi`, real-artifact golden parity for SSM and Store.
- **Boundaries**: real apps remain PINNED; portable requires verified signer evidence from the host (not yet supplied) and only the synthetic held-out workflow is verified; structural/native relocation deferred.

## 9. Universal Patch Locator — Slices 7–9 (2026-12-21)

- **Slice 7 (DEX trailing payload contract)**: `DexInstructions.decode()` requires the
  matched const and return to be physically adjacent and the last two reachable
  executable instructions in decoded order. A trailing unreachable suffix may contain
  only validated payload pseudo-instructions and the single odd-code-unit zero `nop`
  immediately before a payload for alignment. Other unreachable executable instructions
  and stray nops fail closed. Added `patches/src/test/resources/portable/demo.v2.json`.
- **Slice 8 (host-verified snapshot binding)**: Production `common/HostVerifiedApk.kt`
  owns `evidence`, `entrySizes`, and bounded `readEntry(entry, maxBytes)`.
  `SignerTrust.authorize(verified, policy)` binds authorization to the verified snapshot;
  snapshot IDs are canonical lowercase 64-hex. `PatchTransaction.planSelected(source,
  registry, allowUnverifiedVersion, budget, host)` selects the spec, checks package,
  policy, mode, and schema, converts jobs, admits them against budget, reads entries with
  bounds, then uses shared planning and materialization. Workspace `PatchTransaction.plan`
  is pinned-only and rejects portable DEX or native work with `TRUST_REQUIRED`.
- **Build-time desktop verifier (superseded by §10)**: Slice 9 kept the verifier and
  `VerifyStockApk.kt` in the `verify` source set with Gson and apksig 9.1.1 via
  `verifyImplementation`. That source set, its task, and its portable tests were removed at
  the M1 desktop cutover (§10); the single verifier now lives in `patches/src/desktop/`
  and runs through `:desktop-host:installDist` + `rea-patch verify/stage`. The verifier
  requires a verified v2, v3, or v3.1 signature (SDK range 26–36), rejects v1-only
  signatures, inconsistent leaf certs across schemes, signer rotation or lineage, and
  duplicate or unsafe ZIP names, and bounds entry reads. The stage path checks the decoded
  spec package against the verified APK package before `SignerTrust.authorize`.
- **Build task isolation (superseded by §10)**: `:desktop-host:installDist`,
  `:desktop-host:test`, and the installed `rea-patch verify/stage` commands do not schedule
  `:patches:jar` or `:patches:buildAndroid`. Kotlin test compilation still associates with
  `main`, so `:patches:test` runs `:patches:jar`; rerun `:patches:buildAndroid` after tests
  when the signed bundle is needed.
- **Slice 9 (native symbol resolution and v2 schema)**: `ElfPatcher` adds
  `ElfSymbolSiteSpec` alongside pinned `ElfSiteSpec`, with structural `.dynsym`/`.dynstr`
  validation, unique executable function resolution, file and virtual mapping checks,
  alignment and size checks, alias and overlap rejection, exact original-byte matching,
  and a closed form allowlist. Pinned and symbol sites share canonical ordering and
  the `PatchWrite` and `.comment` CRC slot path. Diagnostic codes include
  `SYMBOL_NOT_FOUND`, `SYMBOL_AMBIGUOUS`, `SYMBOL_UNSUPPORTED`, and `SYMBOL_NOT_EXECUTABLE`;
  unsupported forms fail as `RESOLUTION/UNSUPPORTED_FORM`. v2 `native` entries map
  through `toPatchJobs()` to `ElfPatchJob` with `ElfSymbolSiteSpec` sites. IDs are unique
  across DEX and native, `dex: []` requires non-empty native work, and `PINNED` rejects
  portable native work. `PatchTransaction.hasPortableWork()` covers both DEX and native.
  The Store shell still registers only pinned v1.
- **Recorded verification after Slice 9 (historical; `verifyStockApk` removed in §10)**:
  the former build-time verify task dry-run listed no `:patches:jar`; `:patches:test` ran
  18 suites / 193 tests / 0 failed;
  `:patches:checkAndroidApi` and `:patches:buildAndroid` exited 0. The signed
  `patches-1.1.2.mpp` was 504,182 B with 0 apksig classes and SHA-256
  `5f3c30cf37a5ea8a9219eb0bba81672958280c0ff7fbce7277910a4e9230571f`.
  The Store portable run exited 0 with the same 4 artifact digests; the SSM APK
  paired with the Store spec exited 1 (`--spec packageName does not match verified APK package`)
  with no `AUTHORIZED`. The `.mpp` SHA-256 and mtime were unchanged across both runs.
  Earlier mutation checks for the main guards were performed and reverted.
- **Pinned golden parity (unchanged)**: SSM `classes.dex`
  `379a025cb8dd26006a737be06dc3092cc8a21ffaf0764dfe840ed45e57fac63f`,
  manifest xmltree `826232a7d24816551e7f157c74b68e4f7c4e5ba4edf4c15ad2f8a4492d60a5f4`,
  1111/1111 ZIP entries. Store `classes.dex`
  `f9e7d78aa612d95d117e7876b65dc0385dd2bae17433768fefbd77ee9d8fe4eb`,
  manifest xmltree `3e663de74e4e564fc120be3ec571ab2fd606f164b4135e05b1e4bb7ca15d2849`,
  3129/3129 ZIP entries.
- **Boundaries / deferred**: Morphe Manager does not yet expose verified signer evidence,
  so portable execution there fails closed with `TRUST_REQUIRED`. The desktop host
  (`:desktop-host`) is not bundled in the `.mpp` and M1 supports only `verify` and keyless
  `stage`; signing, APK rewrite, and publication are M2+. Full-app portable DEX specs are
  not authored: SSM terminal forms and Store trailing-payload DEX differ semantically from
  the full v1 patches. Structural DEX relocation and native targets outside the authored
  subset remain pinned or deferred.
- **Commit**: `735caac refactor(common): bind host-verified snapshots and add native
  symbol relocation`; CI Release run `50679609449` succeeded. No release was published
  for this change; `v1.1.2` was the latest release at handoff.

## 10. Desktop Host M1 — `stage` CLI, Portable Parity, Verify Cutover (2026-12-22)

- **Desktop `stage` command**: `patches/src/desktop/.../cli/Main.kt` adds `runCli` and
  `runStageCli`; `verify` reporting and behavior are unchanged. `stage` requires `--apk`,
  `--spec-id`, and at least one explicit `--expected-cert-sha256`; optional flags are
  `--snapshot-sha256`, `--stage-dir`, and `--allow-unverified-version`. The bundled catalog
  (`PortableSpecs.kt`) resolves only `store-portable-native-v2` from
  `portable/store_native_v2_1_26_0.json` (policy `store-stock`, package `com.skhy.store`,
  known version `1.26.0`, mode `PORTABLE`). Pinned IDs (`store-pinned-1.26.0`,
  `ssm-pinned-5.5.14.2648`) exit 2 with a message directing to `patch`; unknown IDs exit 2.
  No `--spec-dir` and no non-portable/full-app registration were added.
- **Host profile and staging**: `DesktopHost.kt` defines named 64/256/64 MiB admission
  budgets and truthful M1 capabilities (`exclusiveSnapshot=true`, `privateStaging=true`,
  `noImplicitRepackaging=false`, `validatesStagedOutputs=false`, `singlePublication=false`,
  `rollback=false`); the engine reports `IN_MEMORY_MATERIALIZATION`. `StageWriter.kt` creates
  a private `0700` stage under an existing trusted parent. An existing `--stage-dir` (directory,
  file, or symlink) exits 2 before APK verification. A single macOS/Linux POSIX implementation
  uses no-follow directory handles, exclusive file creation, and handle-relative cleanup of
  invocation output. Without `--stage-dir`, the unique temporary stage is always discarded.
  An implicit stage write or native initialization failure leaves stdout empty, while
  package, signer, and spec selection rejections retain their existing diagnostics.
  Initial staging supports selected local POSIX filesystems on macOS and Linux. Remote, unknown,
  and non-POSIX locations (including Windows) fail closed with exit 7
  `ERROR secure staging unavailable`; no path-based fallback is available.
  Exit codes: 0 success, 2 usage/config, 3 verification/signer authorization,
  4 selection/package mismatch, 7 unexpected; fixed sanitized messages only.
- **Portable parity (installed launcher)**:
  - `rea-patch stage --apk .../Store_1.26.0.apk --spec-id store-portable-native-v2
    --expected-cert-sha256 b40315e5... --snapshot-sha256 ccf77f14...
    --stage-dir <fresh-path-under-existing-parent>` exited 0 with
    `AUTHORIZED policy=store-stock cert=b40315e5...` and
    `STAGED entries=lib/arm64-v8a/libsecurity-checker-lib.so,lib/armeabi-v7a/libsecurity-checker-lib.so,lib/x86/libsecurity-checker-lib.so,lib/x86_64/libsecurity-checker-lib.so`.
    ARTIFACT output digests: arm64 `43a8119fb7d1ed81813e2f826a17e92ff18a901c954f43b615ebfa6c20bfde1c`,
    armv7 `df2bec0d686e371d6891ae26a43cae8f5b3450ed4cfdff473c88fd17502c4996`,
    x86 `212c3a46cbcb0aaf9a1bf03eccddcaf760797c72e44d987f6401d7c786338d40`,
    x86_64 `169e8bfb5848ade4c59f797a9e9be41316b2cc6cff522c1f1b562cf4c1e14792`.
    All four files existed under the stage dir with matching SHA-256. The same command
    without `--stage-dir` exited 0 with byte-identical stdout and no leftover
    `rea-patch-stage-*` temp directory.
  - SSM stock APK with the Store portable spec exited 4 after `VERIFIED`/`SCHEME` with
    `ERROR spec package mismatch`, no `AUTHORIZED`/`STAGED`, and no stage dir created.
  - Wrong expected cert exited 3 with `ERROR signer authorization failed` and no
    `AUTHORIZED`/`STAGED`; wrong snapshot also exited 3. Missing
    `--expected-cert-sha256`/`--spec-id`, pinned/unknown spec IDs, and an existing
    `--stage-dir` exited 2 with no authorization or staging.
- **Desktop tests**: `DesktopStageTest.kt` covers catalog/host profile, required
  flags and spec-id rejection, snapshot/cert failures, package mismatch before
  authorization, `--allow-unverified-version`, safe no-overwrite/no-follow staging with
  digest parity, existing destination rejection, failure cleanup, temp-stage discard, unsafe
  entry names, and `IN_MEMORY_MATERIALIZATION`. Installed launcher tests exercise signed APK
  verification, four staged files with digest checks, sanitized JNA initialization failure
  with and without `--stage-dir`, and nonblocking FIFO rejection.
- **Cutover / removed path**: deleted `patches/src/verify/` (`ApkVerifierHost.kt`,
  `VerifyStockApk.kt`) and the old `patches/src/test/kotlin/.../portable/{ApkVerifierHostTest,VerifyStockApkTest}.kt`.
  From `patches/build.gradle.kts` removed the `verify` source set, `verifyImplementation`,
  `compileVerifyKotlin`, the `compileTestKotlin` verify friend path,
  `testImplementation(sourceSets["verify"].output)`, unused `testImplementation(libs.apksig)`,
  and the `verifyStockApk` task. One verifier and one keyless staging path remain.
- **Final verification**:
  - `./gradlew :patches:desktopTest :desktop-host:installDist :desktop-host:test --no-daemon`
    -> exit 0; 27 desktop tests passed, 1 Linux OverlayFS test skipped, and 6
    installed-launcher tests passed on macOS arm64. Dry-run task graph contains neither
    `:patches:jar` nor `:patches:buildAndroid`.
    Removing `O_DIRECTORY`, the native-init error guard, or the existing-destination preflight
    each failed the corresponding regression test; the mutations were reverted byte-for-byte.
    Disabling implicit stdout deferral also failed the new launcher regression, and
    restoring it reproduced the original `Main.kt` hash.
  - `./gradlew :patches:test --no-daemon` -> exit 0; 16 suites / 188 tests / 0 failures.
  - `./gradlew :patches:checkAndroidApi :patches:buildAndroid --no-daemon` -> exit 0;
    `patches-1.1.2.mpp` = 504,185 B, SHA-256
    `7d83a8ffa5e7acb6a1cefcda69f7cd4763e15d10df8419d8c796f20906dd15f6`, mtime 1797952778
    (2026-12-23 00:19:38 KST), zero desktop/apksig/JNA classes in the archive and both DEX files.
  - Re-running `:desktop-host:installDist :desktop-host:test` plus installed `rea-patch verify`
    (Store 1.26.0, `AUTHORIZED policy=verified-stock`) and `rea-patch stage` (Store 1.26.0,
    `AUTHORIZED policy=store-stock`, same four digests) exited 0 and left the `.mpp`
    SHA-256, size, and mtime unchanged.
- **M1 boundary / next**: signing, APK rewrite (`patch`), and atomic publication are M2+
  (see §11). M1 delivers verification and keyless portable staging through the
  installed desktop launcher without touching the `.mpp`.

## 11. Desktop Host M2: Synthetic Signed Publication

- `PatchPublication` owns authorization, pinned engine planning, and the publication sequence.
  `TrustedStagingLocation` owns the private local POSIX stage, filesystem probes, cleanup,
  and the single no-replace hard-link commit. Output failures before the link leave the
  destination untouched. A post-link sync/cleanup failure reports a published artifact.
- `ApkRewritePlan` uses the bounded raw ZIP index for opaque entries, regenerates only
  declared changes, and independently checks the final signed bytes against the input and
  operations. A local `ApkFileWriter` round-trip dropped the archive and entry comments
  and a custom extra field, so ARSCLib is used for AXML editing, not as the ZIP writer.
- `OutputSigningKey` loads one PKCS#12 key and uses its leaf certificate. apksig writes
  v2+v3 signatures with positional appends to the original `FileChannel`, which is
  forced before close. Digest reads use an independent read-only handle. Final
  verification checks both schemes, exact leaf identity, canonical framework manifest
  attribute IDs, raw ZIP contents (including explicit directories), and alignment.
  The signed stage is made `0400` after the signing channel closes. The link requires
  the validated inode, byte length, and SHA-256; see README for the same-UID trust boundary.
- Publication rejects source-stamp blocks and entries, pinlists, and apksig's
  `assets/com.android.hints.pins.txt` generation input before signing (exit `6`,
  `ERROR unsupported APK publication metadata`). The rewrite plan also forbids those
  entry names in operations. `verify` and `stage` retain M1 admission for valid signed
  metadata-bearing APKs and return exit `3` for missing manifests.
- `SnapshotZip` validates that explicit STORED and DEFLATED directories decode to
  zero bytes with a valid CRC in publication mode only. Malformed inputs fail at
  admission with exit `3`; malformed signed outputs fail validation with exit `6`.
- ARSCLib, apksig, and JNA are separate desktop runtime JARs. The host bundle contains
  no dependency classes or Morphe references. The `.mpp` remains a Morphe plugin and
  retains its existing Morphe API references; it has no desktop/ARSCLib/apksig/JNA classes
  or references. The engine and Morphe shell sources were not changed.
- The installed `patch` command accepts the syntax and preflights the request, but no
  production workflow is wired. The pinned DEX/ELF, manifest edit, and actual publication
  are proved with synthetic test fixtures only. M3/M4 wire pinned Store/SSM; M5 gates
  portable publication and real-device/release evidence. See README for CLI diagnostics.
- macOS verification: `:patches:desktopTest :desktop-host:installDist :desktop-host:test`
  passes 47 desktop and 10 installed-launcher tests; one Linux OverlayFS test is skipped.
  The desktop dry-run schedules neither `:patches:jar` nor `:patches:buildAndroid`.
  `:patches:test --rerun` passes all 188 tests; `:patches:checkAndroidApi :patches:buildAndroid`
  passes the Android API and `.mpp` isolation checks. All `.mpp` hashes were unchanged
  across desktop verification. For `patches-1.1.2.mpp`, that hash was
  `81bd285db3925a66ee6f50702a814d8a829a3b1e06794661cb614ac73045e9c1` before the explicit
  Android rebuild, and `2e4b38c14ded93e4443659fbddadc9de610f361ac018a968b4887c7758f087b1`
  afterward.
- Ten P1 regression mutations failed their targeted tests: digest-only removal,
  identity-only link, unsealed stage, manifest input and readback mappings, directory
  policy, missing manifest, M1 metadata scope, pin hints, and pinlist entry. All mutated
  sources were restored byte-for-byte before the final verification run.
- Seventeen single-guard mutations each failed the targeted contract test and were
  restored byte-for-byte: raw preservation, output leaf, both output schemes, AXML
  namespace and scrub, native alignment, destination preflight, hard-link commit,
  original-channel force, v1 classification, failed-sync fallback, snapshot binding,
  descriptor CRC, exact input signer trust, dry-run scope, Darwin ACL, and outer digest.
  Synthetic publication was verified on macOS APFS, not on a device.
- Delta verification: the macOS desktop suite passed 50 tests with one OverlayFS
  assumption skip; all 10 installed-launcher tests passed on both macOS and Linux
  with an OverlayFS `/tmp` and tmpfs `/dev/shm`. The installed metadata test uses
  a fresh explicit stage per fixture and aborts by assumption if neither scratch
  location is supported. Restoring the old signing cursor, skipping directory
  payload validation, and restoring implicit metadata staging each failed its
  targeted regression test.

## 12. Desktop Host M4: Shared SSM Workflow and Manifest Editing (2026-12-23)

- **Shared SSM engine (`common`)**:
  - Added `common/SsmSpec.kt` (moved from `ssm/SsmSpec.kt`, then deleted) with the
    SSM spec model/loader, `com.sktelecom.ssm` `5.5.14.2648`, policy
    `ssm-release-signer`, stable registration ID `ssm-pinned-5.5.14.2648`,
    `ssm/v5_5_14_2648.json`, DB/addon fields, and `ManifestSpec`.
  - Added `common/SsmWorkflow.kt`: registration/selection, site-count/addon/db/
    deleted/protected/native-collision validation, `DbDatUnpacker` inner-DEX
    unpack plus DEX checksum validation, addon validation, `certificateReference`
    job construction, and `PatchTransaction.plan` over an explicit transaction
    input set.
  - `ssm/SsmPatch.kt` is now only the Morphe acquisition, admission/budget,
    bounded read, inner/addon/native write, deletion, and `resourceXml` manifest
    adapter. Existing output semantics are unchanged; its registration ID now
    uses the stable `ssm-pinned-5.5.14.2648` constant.
- **Shared manifest semantics and desktop editing**:
  - `ManifestEditor` retains the M2 synthetic `ManifestEdit` path and adds
    spec-driven `SsmManifestEdit` over `ManifestSpec` using ARSCLib
    `ResXmlDocument`. It strips literal no-namespace `android:name` decoys from
    every element (distinct from framework-namespace `android:name`), swaps the
    application class, removes every spec permission/service including subtrees,
    applies compile/target/platform/versionCode rules, removes unused strings,
    and rejects scrub residue.
  - `BinaryManifest` now maps `compileSdkVersion`/`compileSdkVersionCodename` and
    independent readback checks metadata, exact node/attribute preservation,
    framework resource IDs, decoy absence, namespace distinction, unrelated
    element/attribute preservation, and absence of scrubbed strings. Existing M2
    synthetic tests still pass.
- **Desktop SSM adapter**:
  - `SsmPinnedWorkflow`/`prepareSsmPinnedWork` reads `assets/db.dat`, the packer
    library, and native libraries bounded from `AuthorizedSnapshot.source`;
    unpacks inner `classes.dex`/`classes2.dex` through the shared workflow; reads
    bundled `ssm/classes3.dex`; builds the DEX job (with the output leaf
    certificate SHA-1, no Morphe default fallback) and native ELF jobs; adds or
    replaces `classes2.dex`/`classes3.dex`; takes the outer `classes.dex` input
    digest from the outer packer stub; deletes declared packer entries; and
    applies the SSM manifest edit.
  - `BundledWorkflows`, `PortableSpecs`, and `PatchPublication` register
    `ssm-pinned-5.5.14.2648` as the explicit and default verified-`com.sktelecom.ssm`
    workflow while leaving portable publication disabled. One `PatchPublication`
    rewrite/validate/sign/no-replace-publish path serves Store and SSM.
- **Tests and verification**:
  - `:patches:test --no-daemon` -> exit 0; 17 suites, 197 tests, 0 failures.
    Includes `SsmWorkflowTest` (registration, validation/protected rules,
    bundled 91 DEX/32 native job counts, unique/missing/duplicate certificate
    reference, DEX/ELF planning) and `DbDatUnpackerTest` shared-unpack coverage.
  - `:patches:desktopTest :desktop-host:installDist :desktop-host:test --no-daemon`
    -> exit 0; 62 desktop tests (1 skipped Linux OverlayFS assumption on macOS)
    and 10 installed-launcher tests. Added `SsmPinnedWorkflowTest` covers bundled
    manifest rules and independent readback, framework ID/permission/app/scrub
    rejection, add/replace/delete/protected operation sets, outer-input digest
    binding, unique/missing/duplicate output certificate strings, wrong-trust
    sanitized rejection, dry-run, and a synthetic end-to-end signed publication.
  - Dry-run task graph for `:patches:desktopTest` and
    `:desktop-host:installDist :desktop-host:test` contains neither
    `:patches:jar` nor `:patches:buildAndroid`.
  - The `.mpp` hash was unchanged across desktop runs:
    `5179c80bebea149bd1fad5da69c4eac353822bc2c4f2e03817cd89272c4cc591`
    (392,194 B) before and after. After the explicit Android rebuild:
    `7c53806c8b0e38db8b962f246590d893965bc815bad9bc8a17c836392c8086ce`
    (522,634 B). Final runtime bundle:
    `b7b956e27fbeadbe02cb85bcceb1b9f76718ebbef130af3f8fc9923728b0a5e8`
    (586,495 B in both `patches/build/desktop-dist` and the installed lib).
    Runtime bundle has no apksig/ARSCLib/JNA/Gson/Morphe classes; the `.mpp`
    has no desktop/apksig/ARSCLib/JNA entries.
  - `:patches:checkAndroidApi :patches:buildAndroid --no-daemon` -> exit 0;
    `git diff --check` -> exit 0.
  - Mutation checks (8, each targeted test failed and file restored with
    byte-identical SHA-256): manifest decoy stripping, scrub-residue guard,
    permission-removal coverage, manifest postcondition node equality,
    certificate binding format, desktop output-certificate binding, protected
    deletion check, and SSM registration dispatch.
- **Real stock SSM 5.5.14.2648 verification**:
  - Stock path: `/Users/jihyun.son/dev/rea/ssm/artifacts/ssm-v5.5.14.2648.v4-hy-ss_signed_80611562676126189.apk`
    (snapshot `aee28c4d5cb7b9ce516c5dc5915fb2b1ce578a911f02e348d14c44f433e012f3`,
    input cert SHA-256 `270183e76f1b876d53a0757ee3fd7b55a1f1ee73cc52a4f0002c74125c666668`).
  - Installed `rea-patch verify --expected-cert-sha256 ...` -> exit 0; reported
    `VERIFIED`, `SCHEME V2`/`V3`, and `AUTHORIZED policy=verified-stock`.
  - Installed `rea-patch patch` with `--spec-id ssm-pinned-5.5.14.2648` and a
    default run without `--spec-id`, using the golden `re_release.keystore`
    (cert SHA-1 `35b62b9cd5d8885250f223e47252563b19b6c9fd`), each exited 4 with
    `ERROR patch planning or rewrite failed` and left the destination absent.
    A generated PKCS#12 key also exited 4 and left the destination absent.
  - A disposable non-committed probe using the input certificate SHA-1
    (`7477ca27bf39d4a8bde8e8c95ac706418b6e5b24`) confirmed the real stock
    decrypts and plans all 13 jobs (91 DEX sites including the certificate
    reference and 32 native sites), 7 outer operations (`classes2.dex`/
    `classes3.dex` additions plus five deletes), a 8,387,300 B patched inner
    `classes.dex`, and an 80,672 B manifest that passes independent postcondition
    validation. No real-key positive publication exists because no available
    output key has the required certificate SHA-1 string in the inner DEX.
- **Boundaries / M5 pending**: portable Store publication remains disabled;
  real output-key SSM publication, device/16 KiB-page checks, full held-out
  release evidence, and `.mpp` freeze belong to M5. The SSM real-stock run stops
  at the certificate-reference boundary by design; arbitrary-key insertion is
  not implemented.

## 10. Standalone Desktop Host — M5 Release Evidence (2026-12-23)

- Recorded `docs/m5-release-evidence.md`.
- **Gate state**: portable Store publication remains **CLOSED** (no real held-out Store version
  has completed the authorized publication gate); pinned Store publication is locally verified on
  macOS APFS; pinned SSM is implemented but available output keys fail the unique inner-DEX
  certificate-reference check; device/16 KiB-page checks are not run (installing a locally
  re-signed APK requires uninstalling the stock app).
- **Evidence**: 197 common/shell tests, 62 desktop tests (+1 Linux-only skip), 10 installed-launcher
  tests; real Store stock local publish changed only `classes.dex` + five native entries and removed
  only direct `META-INF` v1 signature files, with all 46 `.so` entries matching the pinned golden
  and manifest byte-identical; real SSM stock verify passed and patch rejected at the certificate
  reference boundary after planning 13 jobs/7 outer operations.
- **Benchmarks** (cold process wall/RSS): Store verify 0.19 s / 166 MB; SSM verify 0.18 s / 161 MB;
  Store dry-run patch 0.91 s / 353 MB; Store publish 0.85 s / 374 MB.
- **`.mpp` freeze check**: after the explicit Android rebuild, `.mpp` SHA-256
  `7c53806c8b0e38db8b962f246590d893965bc815bad9bc8a17c836392c8086ce` (522,634 B) was unchanged
  across desktop install/test/verify/stage runs.
