# REA Morphe Patches

Multi-app Morphe patch repository. Current targets are SSM 5.5.14.2648 and Store 1.26.0,
implemented with Plan A (single-click Morphe patch, no bytecode APIs).

## Layout

- `patches/src/main/kotlin/dev/rea/morphe/patches/common/`
  - `DbDatUnpacker.kt`: packer `db.dat` decryption and inner DEX ZIP unpacking
  - `DexInstructions.kt`: DEX instruction decoder and portable terminal-form validation
  - `DexPatcher.kt`: fail-closed DEX method lookup, raw byte patching, SHA-1/Adler32 fixup
  - `ElfPatcher.kt`: pinned and symbol-anchored ELF patching with `.comment` CRC32 preservation
  - `HostVerifiedApk.kt`: host-verified APK snapshot interface
  - `JsonSpec.kt`: shared Gson JSON spec parsing helpers
  - `LocatorSpec.kt`: strict v2 locator schema and decoder
  - `PinnedWorkflow.kt`: shared pinned Store workflow planning
  - `PatchDiagnostics.kt`: structured, sanitized patch diagnostics
  - `PatchTransaction.kt`: spec selection, admission, patch planning, and materialization
  - `SignerTrust.kt`: signer policy authorization
  - `SigningCertificate.kt`: shared current signing-certificate SHA-1 lookup
  - `SsmSpec.kt`: SSM 5.5.14.2648 spec model, loader, and registration constants
  - `SsmWorkflow.kt`: shared SSM validation, db.dat unpacking, job construction, and planning
  - `StoreSpec.kt`: shared Store spec model, loader, and workflow registration
  - `SpecSelection.kt`: spec registry and selection
- `patches/src/main/kotlin/dev/rea/morphe/patches/ssm/`
  - `SsmPatch.kt`: Morphe acquisition, admission, resource writes, deletes, and resourceXml manifest adapter
- `patches/src/main/kotlin/dev/rea/morphe/patches/store/`
  - `StorePatch.kt`: Store 1.26.0 Morphe acquisition/write shell
- `patches/src/main/resources/ssm/`
  - `v5_5_14_2648.json`: machine-generated 2648 patch data
  - `classes3.dex`: precompiled MediaStore addon DEX
- `patches/src/main/resources/store/`
  - `v1_26_0.json`: machine-generated Store 1.26.0 patch data
- `patches/src/desktop/kotlin/dev/rea/morphe/patches/desktop/` (build-time only, not bundled in the `.mpp`)
  - `ApkVerifierHost.kt`: desktop APK verifier backed by apksig (`desktop` source set)
  - `SnapshotZip.kt`, `BinaryManifest.kt`: bounded ZIP index and AXML package/version reader
  - `DesktopHost.kt`: M1 admission budget (64/256/64 MiB) and host capability profile
  - `PortableSpecs.kt`: bundled portable registration catalog for `--spec-id`
  - `ManifestEditor.kt`: shared synthetic and spec-driven SSM ARSCLib manifest editing/postconditions
  - `PatchPublication.kt`, `ApkRewriter.kt`, `ApkOutputSigner.kt`, `TrustedStagingLocation.kt`:
    verified publication, rewrite, v2+v3 signing, validation, and no-replace commit
  - `StorePinnedWorkflow.kt`, `SsmPinnedWorkflow.kt`: pinned desktop adapters; SSM reads
    `db.dat`/packer/native inputs from the authorized snapshot and bundles `classes3.dex`
  - `StageWriter.kt`: safe no-follow, no-overwrite staged-entry writes
  - `cli/Main.kt`: `rea-patch verify`, `rea-patch stage`, and `rea-patch patch` CLI commands
- `patches/src/desktopTest/kotlin/dev/rea/morphe/patches/desktop/`: verification, staging,
  publication, Store, and SSM workflow suites
- `desktop-host/`: thin JVM application module; `:desktop-host:installDist` installs
  `desktop-host/build/install/rea-patch/bin/rea-patch`
- `patches/src/test/resources/portable/demo.v2.json`: synthetic v2 portable workflow fixture
- `tools/generate_ssm_spec.py`: regenerates the JSON spec from the verified `patch_ssm.py`
- `tools/generate_store_spec.py`: regenerates the JSON spec from the verified `patch_store.py`
- `tools/SsmE2eHarness.java`: loads the built `.mpp` through `PatchLoader.Jar` and runs the real `Patcher`

Adding a new app or version only requires a new package under
`dev.rea.morphe.patches.<app>`, a versioned JSON spec, and its bundled resources.

## Build

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew :patches:buildAndroid --no-daemon --offline
```

The bundle is written to `patches/build/libs/patches-*.mpp`. `buildAndroid` also runs
`checkAndroidApi`.

`:patches:test` triggers `:patches:jar`; rerun `:patches:buildAndroid` after tests when you need the signed bundle.

## Tests

```bash
./gradlew :patches:test --no-daemon
```

Covers 17 suites and 197 tests using synthetic in-code fixtures and `portable/demo.v2.json`
(no binary test fixtures committed). Suites include `ElfPatcherTest`, `DexPatcherTest`,
`LocatorSpecTest`, `PatchTransactionTest`, `PortableDexPatchTest`, `PortableWorkflowTest`,
`NativePortableSpecTest`, `SsmWorkflowTest`, `SignerTrustTest`, `SpecSelectionTest`, and
`AppPolicyTest`.

On macOS, the desktop tests exercise verification, keyless staging, and synthetic signed
publication, including the synthetic end-to-end SSM `db.dat`/addon/DEX/ELF/manifest publish.
`:desktop-host:test` also checks the installed launcher and desktop bundle:

```bash
./gradlew :patches:desktopTest :desktop-host:installDist :desktop-host:test --no-daemon
```

## Verify a Stock APK / Portable Spec

Build the standalone desktop launcher once:

```bash
./gradlew :desktop-host:installDist --no-daemon
```

Verify a stock APK snapshot without selecting a spec:

```bash
./desktop-host/build/install/rea-patch/bin/rea-patch verify \
  --apk /path/to/stock.apk \
  [--snapshot-sha256 '<64-hex apk sha256>'] \
  [--expected-cert-sha256 '<64-hex leaf cert sha256>']...
```

Run the keyless portable staging workflow:

```bash
./desktop-host/build/install/rea-patch/bin/rea-patch stage \
  --apk /path/to/stock.apk \
  --spec-id store-portable-native-v2 \
  --expected-cert-sha256 '<64-hex leaf cert sha256>'... \
  [--snapshot-sha256 '<64-hex apk sha256>'] \
  [--stage-dir '/path/to/stage-dir'] \
  [--allow-unverified-version]
```

`stage` is portable-only and `--spec-id` is mandatory: only bundled portable
registrations resolve (`store-portable-native-v2` -> `portable/store_native_v2_1_26_0.json`,
policy `store-stock`, package `com.skhy.store`, known version `1.26.0`). Pinned IDs such as
`store-pinned-1.26.0` are rejected with a usage error directing to `patch`; unknown IDs are
rejected. At least one explicit `--expected-cert-sha256` is mandatory. Without `--stage-dir`,
staged entries are materialized in a private temporary directory, reported, and discarded. With
`--stage-dir`, supply a fresh path under an existing, trusted parent. An existing directory, file,
or symlink is rejected with exit `2` before APK verification. The tool creates the private
`0700` directory and writes individual files without following symlinks or overwriting entries.
On a staging failure it removes the files and directories it created. `stage` never signs an APK,
rewrites an APK, creates a destination APK, or publishes.

Initial desktop staging supports selected local POSIX filesystems on macOS and Linux. Linux
requires the kernel `statx` operation (Linux 4.11 or later). Remote, overlay, unknown, and
non-POSIX locations (including Windows) fail closed with exit `7` and
`ERROR secure staging unavailable`; there is no path-based fallback.

The desktop verifier uses apksig and requires a verified v2, v3, or v3.1 signature over SDK
26–36. It rejects v1-only APKs, inconsistent leaf certificates across schemes, signer rotation
or lineage, and duplicate or unsafe ZIP entry names. `stage` checks the decoded spec package
against the verified APK package before signer-policy authorization. Both commands report
`VERIFIED` and `SCHEME`; authorized runs report `AUTHORIZED policy=<id> cert=<digest>`, and
`stage` also reports `STAGED entries=<sorted list>` plus `ARTIFACT entry=<name> input=<digest>
output=<digest>` for each entry.

Exit codes: `0` success, `2` usage/spec-id error, `3` verification or signer-authorization
failure, `4` spec selection or package mismatch, `7` unexpected failure. All failures print
fixed sanitized messages without raw exception text.

`:desktop-host:installDist`, `:desktop-host:test`, and `:patches:desktopTest` do not schedule
`:patches:jar` or `:patches:buildAndroid`. No installed command rebuilds the signed `.mpp`.

### Signed publication (`patch`)

```text
rea-patch patch --apk <path> --output <path> --snapshot-sha256 <hex>
  --expected-cert-sha256 <hex>... --keystore <path> --key-alias <alias>
  [--store-password-file <path>] [--spec-id <id>]
  [--allow-unverified-version] [--no-bump-version-code] [--dry-run]
```

**Pinned Store and SSM workflows are wired for publication.** `store-pinned-1.26.0` and
`ssm-pinned-5.5.14.2648` resolve explicitly and by default for their verified packages. The
portable registration still supports keyless `stage` only; portable publication remains
disabled.

The desktop SSM adapter reads `assets/db.dat` and the packer library bounded from the
authorized snapshot, unpacks the inner `classes.dex`/`classes2.dex`, reads the bundled
`ssm/classes3.dex` addon and native libraries, applies the DEX and ELF sites, adds the inner
outputs to the outer APK, deletes `deletedEntries`, and rewrites the manifest through
ARSCLib with independent AXML readback. SSM DEX certificate replacement uses the output leaf
certificate SHA-1; publication proceeds only when that exact string already exists uniquely in
the inner target DEX (missing or duplicate references fail with exit `4` before publication;
there is no Morphe default fallback in the desktop path).

`--output` must be absent, must not alias an input, and must have an existing trusted local
POSIX parent. Existing files, directories, symlinks, and aliases fail with exit `2` before
verification or writes. Publication requires a supported filesystem, ownership and ACL
checks on the parent and ancestors, same-store hard links, and file and directory sync.
There is no overwrite, move, copy, or temporary-directory fallback.

For a wired publication workflow, source-stamp blocks and certificate entries,
`pinlist.meta`, and `assets/com.android.hints.pins.txt` are rejected before signing
with exit `6` (`ERROR unsupported APK publication metadata`). The hints file would
otherwise make apksig generate a pinlist, even when the file is empty. This policy
does not apply to `verify` or `stage`; both still require valid APK signatures.
Both report `ERROR APK verification failed` (exit `3`) for a missing manifest.
For publication, explicit STORED and DEFLATED directory records must decode to an empty
payload with a valid CRC. Malformed input directories fail with exit `3`
(`ERROR APK verification failed`); `verify` and `stage` keep their existing admission rules.
A manifest edit with a mismapped framework attribute fails with exit `6`
(`ERROR signed APK validation failed`).

Keys are PKCS#12 with an explicit private-key alias. The same password opens the store and
the key. A password file must be an owner-only regular file, not a symlink, with up to 4,096
bytes of UTF-8 text and an optional final line ending. Without the file an interactive
console is required. Password and key configuration errors exit `2`.

A wired workflow reports `VERIFIED`, `SCHEME`, `AUTHORIZED`, then
`VALIDATED sha256=<digest> size=<bytes> engine=IN_MEMORY_MATERIALIZATION`.
Dry-run discards the validated artifact and reports
`DRY-RUN sha256=<digest> size=<bytes> scope=IN_MEMORY_MATERIALIZATION`; unavailable publication
probes do not prevent that validated result. A successful no-replace link reports
`PUBLISHED sha256=<digest> size=<bytes> scope=HOST_ATOMIC_PUBLICATION`. A directory-sync or
cleanup failure after the link adds a fixed warning; the destination is not removed.
The signing channel closes before the stage becomes owner-read-only (`0400`). Immediately
before linking, the host rechecks its identity, length, and SHA-256 against validation.
A mismatch exits `6` (`ERROR APK publication unavailable`) without reporting a digest.
This assumes a trusted effective UID and privileged processes: either can modify the
inode, including through an existing writable descriptor, between the final check and
the path-based link or after publication. The hard link provides atomic no-replace
visibility, not immutable contents against those actors.

`patch` exits `0` for a completed publication or dry-run, `2` for usage/config/existing output,
`3` for snapshot/signature/trust rejection, `4` for workflow/planning/rewrite rejection, `5`
for key/signing/force failure, `6` for secure staging/validation/publication failure, or `7`
for unexpected failures. Diagnostics never print exception text or input paths.

## Regenerating the SSM Spec

```bash
SSM_REF=${SSM_REF:-../ssm}
PYTHONDONTWRITEBYTECODE=1 UV_CACHE_DIR=/private/tmp/uv-cache \
  uv run --no-project python -B tools/generate_ssm_spec.py \
  --patch-script "$SSM_REF/ssm/patcher/patch_ssm.py" \
  --source-apk "$SSM_REF/artifacts/ssm-v5.5.14.2648.v4-hy-ss_signed_80611562676126189.apk" \
  --in-place-version-code 9102648 \
  --output patches/src/main/resources/ssm/v5_5_14_2648.json
```

Do not hand-edit `v5_5_14_2648.json`; update the generator/reference and regenerate it.

## Regenerating the Store Spec

```bash
SSM_REF=${SSM_REF:-../ssm}
PYTHONDONTWRITEBYTECODE=1 UV_CACHE_DIR=/private/tmp/uv-cache \
  uv run --no-project python -B tools/generate_store_spec.py \
  --patch-script "$SSM_REF/store/patcher/patch_store.py" \
  --source-apk "$SSM_REF/artifacts/Store_1.26.0.apk" \
  --output patches/src/main/resources/store/v1_26_0.json
```

Do not hand-edit `v1_26_0.json`; update the generator/reference and regenerate it.

## Patch Behavior

- Unpacks `assets/db.dat`, applies 91 DEX sites to `classes.dex`, and stages `classes.dex`,
  `classes2.dex`, `classes3.dex` without enabling Morphe bytecode processing.
- Applies 32 native sites across 12 libraries while preserving each ZIP entry's CRC32.
- Deletes the four `libalib.so` stubs and the packer asset.
- Rewrites `AndroidManifest.xml` via `resourceXml`: application class, 107 decoy
  attributes, 19 permissions, 1 accessibility service, scrubbed strings, SDK attributes,
  and optional `versionCode` bump (`bumpVersionCode`, default `true` -> `9102648`).
- Store 1.26.0: applies 16 DEX sites to `classes.dex` (15 static sites plus 1 raw
  signing-certificate SHA-1 site that embeds the effective signing certificate digest).
- Store 1.26.0: applies 24 native sites across 5 libraries (`libsecurity-checker-lib.so`
  for all 4 ABIs and `libzwfeyyadt.so` for `arm64-v8a`) while preserving each ZIP entry's
  CRC32.
- Store 1.26.0: no manifest changes.

Morphe writes an unsigned APK; sign the result with the target installation key before
installing.

## Universal Patch Locator

Patch sites and spec selection follow `docs/universal-patch-fingerprint-design.md` (Rev 2).
Bundled specs are routed through `SpecRegistry` and applied via `PatchTransaction`; the
locator v2 schema supports optional `native` entries with shape
`{entry, sites:[{id,symbol,originalHex,replacementHex,form}]}`. The `returnImmediate`
form uses a closed allowlist. `dex: []` is allowed only when `native` is non-empty.

SSM and Store remain `PINNED` to exact versions in the Morphe adapter and are registered as
the desktop defaults for their verified packages; `--spec-id` can select either explicitly.
The native-only Store portable subset is exercised through
`rea-patch stage --spec-id store-portable-native-v2`. Portable execution requires
host-verified signer evidence; `allowUnverifiedVersion` does not bypass that requirement.
Portable publication remains disabled. The Morphe host does not yet provide the authorization
API, so portable work there fails closed with `TRUST_REQUIRED`.
