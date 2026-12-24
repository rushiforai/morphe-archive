# Standalone Desktop JVM Host

Status: Approved (Rev 1, 2026-12-22)

This document complements `docs/universal-patch-fingerprint-design.md` and governs the standalone desktop host.

The standalone desktop JVM host is the primary delivery vehicle for the repository's transactional patch workflows; the Morphe `.mpp` adapter remains a pinned distribution path. The host owns snapshot verification, exact-byte APK rewriting, input signer authorization, output signing, final signed-byte validation, and one atomic publication. The shared engine owns spec decoding, selection, admission, planning, materialization, and sanitized diagnostics.

## 1. Responsibility Split and Build Layout

### 1.1 Initial layout without module extraction

- **`:patches` remains the owner of the shared engine.** `patches/src/main/kotlin/dev/rea/morphe/patches/common/` stays in place. DEX/ELF planning, selection, trust, admission, transaction, diagnostics, and spec decoding remain internal to `:patches`. `patches/src/main/kotlin/dev/rea/morphe/patches/{ssm,store}/` stays unchanged through M2. The Morphe `.mpp` artifact is never a desktop dependency.
- **The desktop host is an isolated source set in `:patches`.** Replace `verify` with `desktop` at the M1 cutover. Preserve same-project internal access: `compileDesktopKotlin` receives `friendPaths.from(sourceSets["main"].output.classesDirs)`. Desktop sources live under `patches/src/desktop/kotlin/dev/rea/morphe/patches/desktop/`. They compile directly against internal engine declarations; there is no public facade, mirrored DTO layer, or conversion adapter.
- **`:desktop-host` is a thin JVM application module.** Apply `application`, Kotlin/JVM, and test plugins only; never the Morphe plugin. Declare apksig `9.1.1`, ARSCLib `e016e76dcc`, and the aligned Kotlin runtime. Depend on `:patches` only through one explicit consumable configuration carrying the desktop distribution JAR. Never depend on its default `jar`, `runtimeElements`, `buildAndroid`, signing, or JVM-11 target. Task-graph assertions must prove `installDist`, tests, verify, stage, patch, and dry-run never schedule `:patches:jar` or `:patches:buildAndroid`.
- **No inherited dependency leakage.** Desktop configurations must not extend `implementation`, `runtimeElements`, or `verifyImplementation`. Replace Morphe `ApkManifest` with an independent bounded AXML metadata reader in M1; afterward desktop compile/runtime has no `morphe-patcher` dependency. Gson is not a desktop dependency. BouncyCastle `1.80.2` is test-only.

### 1.2 Packaged desktop artifact

Create a `Zip` task, not a `Jar` task, in `:patches`:

```kotlin
val bundleDesktopHost = tasks.register<Zip>("bundleDesktopHost") {
    archiveFileName.set("rea-patch-runtime.jar")
    archiveExtension.set("jar")
    destinationDirectory.set(layout.buildDirectory.dir("desktop-dist"))

    from(sourceSets["desktop"].output.classesDirs)
    from(sourceSets["main"].output.classesDirs) {
        include("dev/rea/morphe/patches/common/**")
        exclude(
            "dev/rea/morphe/patches/common/AppPolicy*",
            "dev/rea/morphe/patches/common/SigningCertificate*",
            "dev/rea/morphe/patches/common/MorpheHost*",
        )
    }
    from(sourceSets["main"].output) {
        include(
            "ssm/v5_5_14_2648.json",
            "ssm/classes3.dex",
            "store/v1_26_0.json",
            "portable/store_native_v2_1_26_0.json",
        )
    }

    duplicatesStrategy = DuplicatesStrategy.FAIL
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
```

- `bundleDesktopHost` is a `Zip`, so Morphe 2.3.1's `tasks.withType(Jar).configureEach` neither selects nor signs it.
- Publish it through one explicit consumable configuration such as `desktopHostDistribution` (`canBeConsumed = true`, `canBeResolved = false`); never through `apiElements` or `runtimeElements`.
- Declare desktop compilation dependencies in `:patches` through explicit `desktopImplementation` configurations: apksig and ARSCLib only. `:desktop-host` supplies those JARs and the aligned Kotlin runtime in its distribution; it contains no host logic beyond the application entry configuration.
- The packaged JAR contains all desktop classes, filtered shared classes, and the four catalog resources, but no dependency JARs or `.mpp` metadata. Bytecode-reference inspection must confirm no `app.morphe.*` references; runtime classpath inspection must confirm no `morphe-patcher`, Gson, BouncyCastle, or Morphe shell classes. Keep `checkAndroidApi` on `patches/src/main`.
- Set `applicationName = "rea-patch"`. Expected outputs:

```text
patches/build/desktop-dist/rea-patch-runtime.jar
desktop-host/build/install/rea-patch/bin/rea-patch
desktop-host/build/install/rea-patch/lib/
```

### 1.3 Migration and removal of the old verifier

1. Port the verifier and authenticated stager into the isolated desktop source set, replacing `ApkManifest` with the independent metadata reader.
2. Build `:desktop-host:installDist` and prove verification, staging, and artifact reporting before deleting the old path.
3. Delete `patches/src/verify/kotlin/dev/rea/morphe/patches/portable/{ApkVerifierHost,VerifyStockApk}.kt` and their old tests.
4. Delete the `verify` source set, `verifyImplementation`, friend-path setup, `testImplementation(sourceSets["verify"].output)`, and `verifyStockApk` task from `patches/build.gradle.kts`.
5. Remove obsolete README/handoff instructions. Do not retain a compatibility launcher or `VerifyStockApkKt` alias.

The final repository has one verifier and one keyless staging implementation.

## 2. Components and Contracts

### 2.1 Snapshot, ZIP boundary, signatures, and metadata

**Snapshot and ZIP boundary**

- Copy `--apk` through a bounded stream into an operation-owned snapshot before parsing or planning. Compute SHA-256 over the copied bytes and enforce `--snapshot-sha256` when supplied. Read only this read-only snapshot through read-only channels. Snapshot creation/read failure fails immediately; it never yields a dry-run result.
- Obtain section offsets with `ApkUtils.findZipSections(dataSource)` and locate the APK Signing Block with `ApkUtils.findApkSigningBlock(dataSource, sections)`. Define `contentEnd` as the signing-block start, or the central-directory offset when absent.
- Build one bounded independent central-directory/local-record index. Require every local header, payload, and descriptor to end at or before `contentEnd`; reject overlap with another record, the signing block, central directory, or EOCD, and reject records outside declared extents. Apply the same rules to signed output.
- Reject ZIP64, multi-disk, encrypted, unsupported-compression, duplicate-name, unsafe-name, absolute-path, `..`, backslash, colon, and control-character archives.
- Allow bit-3 descriptors: local CRC/sizes may be zero, but descriptor values must agree with the central directory and non-zero local fields. Bound entry count, names, directory size, compressed data, and inflation.
- Every consumed entry must stream-decompress within allowance and match declared size/CRC. Untouched entries get raw payload/metadata equivalence against the authenticated snapshot, not a full inflation pass.

**Signatures and metadata**

- Verify the snapshot with apksig over SDK 26–36. Require no errors and a verified v2, v3, or v3.1 signature; reject v1-only input. Reject rotation/lineage. Require clean per-scheme signer evidence and one exact verified signer set across schemes. Preserve explicit multi-signer support: an exact two-signer v2 passes; a proper subset fails.
- Do not claim v1 signatures are cryptographically verified at minSdk 26. V1 files are removable metadata; reported verified schemes establish trust.
- Parse `AndroidManifest.xml` from the snapshot with a bounded read-only AXML reader. Extract literal `package`, `versionName`, and `versionCode`, rejecting unresolved resource references or malformed attributes. Never use Morphe `ApkManifest`.

### 2.2 Bundled catalog and policy bindings

| Registration ID | Package | Policy ID | Mode | Known versions |
|---|---|---|---|---|
| `ssm-pinned-5.5.14.2648` | `com.sktelecom.ssm` | `ssm-release-signer` | PINNED | `5.5.14.2648` |
| `store-pinned-1.26.0` | `com.skhy.store` | `store-release-signer` | PINNED | `1.26.0` |
| `store-portable-native-v2` | `com.skhy.store` | `store-stock` | PORTABLE | `1.26.0` |

- Do not add `--spec-dir` or runtime external catalogs. Selection defaults to pinned; if `--spec-id` is omitted, only a matching pinned registration is eligible.
- `--spec-id` selects one registration and its package/policy scope; it cannot override version or trust. Within that scope, use existing `SpecRegistry` rules: pinned-over-portable for known versions, portable-only for unknown versions, and opt-in for unverified versions.
- Store pinned and portable registrations use different policies and do not compete; pinned remains default. Reject duplicate ownership, ambiguous selection, missing policy binding, and fallback. Expected signer sets come only from repeated explicit `--expected-cert-sha256`; no trust-on-first-use or implicit keystore-certificate trust.

### 2.3 Single selection and pinned/portable dispatch

- Add one internal tagged workflow dispatcher in `common`; do not force legacy specs and v2 locators through `SpecRegistry<LocatorSpecV2>`. Each registration carries ID, package, policy ID, mode, known versions, decoder, and workflow type.
- Select once inside the authorized boundary. Split the internal portable path into “plan this already-selected registration”; keep `planSelected` as the selecting caller that delegates, preserving behavior/tests.
- Preserve all portable payload/package/policy/schema checks and bounded reads from `PatchTransaction.kt:123-164`. Reach `PatchTransaction.plan` for pinned work only after signer authorization and with entries read from `AuthorizedSnapshot.source`; raw bytes never substitute for authentication. `plan` continues to reject portable work with `TRUST_REQUIRED`.

### 2.4 Source bindings and outer-entry operations

- Keep transaction digests distinct from outer-APK digests. Operations are `ReplaceOuter(entry, expectedOuterInputDigestSha256?, replacementBytes, replacementDigestSha256)`, `AddOuter(entry, bytes, digest)`, and `DeleteOuter(entry)`.
- Store modifies outer `classes.dex`, so its expected outer input digest is that snapshot entry's digest. SSM's patched `classes.dex` comes from `assets/db.dat`, while the outer APK holds a different stub; never use the unpacked artifact's input digest as the SSM outer precondition.
- Preserve `StagedArtifact` as owner of transaction input/output digests and bytes. Validate protected entries, missing inputs, duplicate producers, and collisions before any adapter write. Do not introduce `Upsert`.

### 2.5 Admission accounting

Track four separate limits: archive/snapshot bytes; expanded/read job bytes; live work memory (`input + 2*claimed + 2*staged` plus shell-resident arrays with overflow-safe arithmetic); and on-disk stage bytes. Retain the initial 64 MiB input, 256 MiB work, and 64 MiB staged-output profile, enforcing each at its boundary. Five equal-sized job inputs mean roughly 52 MiB of added job data already exceeds the 256 MiB work limit; test both sides.

Before calling `ApkVerifier`:

1. Build the bounded raw ZIP index and validate extents against `contentEnd`.
2. Inspect signing-block ID-value pairs with strict lengths/count caps for v2 `0x7109871a`, v3 `0xf05368c0`, or v3.1 `0x1b93ad61`.
3. If none is present, reject as unsupported before invoking apksig. This prevents v1-only input from reaching `V1SchemeVerifier`.
4. Preflight `AndroidManifest.xml`, every direct `META-INF/` child matching the §3.3 v1 predicate, and any source-stamp entry. Stream-decompress each with the metadata allowance, verify declared size/CRC, and charge actual allocation to live work.

- This explicitly covers allocations triggered by `V1SchemeVerifier$Signers` and `LocalFileRecord.getUncompressedData`. Candidate IDs are not trust evidence; they only permit apksig verification.
- Release preflight buffers before `ApkVerifier` while retaining sizes in maximum live-work reservation; do not double-charge non-coexisting copies. Unknown compression, excess inflation, size mismatch, or CRC mismatch rejects with fixed diagnostics.
- Count SSM expansion incrementally after reading `db.dat` and packer library; reserve actual inner-DEX bytes as produced. Report apksig metadata and JVM RSS separately from engine bytes.

### 2.6 Manifest editing

- Share semantic preconditions, selectors, edits, and postconditions where both hosts need them.
- Desktop executes them with ARSCLib `ResXmlDocument`/`ResXmlElement`, including serialization. Morphe keeps `resourceXml`, its existing `:android:name` lookup, and persistence on close; do not force it through a raw-namespace abstraction.
- Desktop matches the decoy only as an empty-namespace attribute with literal local name `android:name`, never a real `android:name` in `http://schemas.android.com/apk/res/android`.
- Independently parse serialized bytes and verify all semantic postconditions, decoy removal, absence of scrub values, and preservation of unrelated elements/attributes.

### 2.7 Signing key and certificate-derived patch values

**Key input**

- Accept PKCS#12 only with `--keystore`, explicit `--key-alias`, and one store/key password. Read it via `Console.readPassword` or `--store-password-file`; reject symlink, group/world-readable, oversized, or invalid-permission files. Clear password arrays promptly and never log them.
- Resolve the end-entity certificate from `KeyStore.PrivateKeyEntry.getCertificate()`, not chain search. Perform a private-key/certificate signing challenge first. Separate key/store passwords and other containers are unsupported.

**Certificate-derived values**

- **SSM:** `DexPatcher.kt:176-178` looks up an existing unique case-insensitive DEX string via `findUniqueStringIndex` (`DexPatcher.kt:591-603`); it does not embed raw bytes. Desktop uses the output certificate SHA-1 string and proceeds only if that string exists uniquely in the DEX. Missing/duplicate strings reject before materialization; arbitrary-key SSM support is not claimed.
- **Store:** `store/v1_26_0.json:224-225` and `DexPatcher.kt:322-329` embed 20 raw SHA-1 bytes. Desktop uses the output leaf-certificate SHA-1 with no fallback to `defaultCertificateSha1`; that default remains only in the unchanged Morphe path.
- Store certificate substitution is an intentional semantic change. Exact DEX parity applies only when the output certificate matches the reference input; separate fixtures verify a different certificate and final DEX checksums.

**Output writing**

- Sign with apksig `ApkSigner` through a host-owned `ReadableDataSink` over the original `FileChannel` opened for `work/signed.apk` with `CREATE_NEW`.
- Keep that channel open through the complete signing operation. After `ApkSigner` finishes and the adapter flushes all signed bytes, call `FileChannel.force(true)` on that same original channel before closing it. Do not reopen the file to force it.
- Any signing, flush, or `force` failure aborts before validation/publication and leaves the destination absent. Final validation reads the closed file before §3.5.
- Enable v2 and v3, disable v1 and v4, set minSdk 26, and disable rotation, lineage, and preservation of other signers.

### 2.8 CLI behavior and redaction

```text
rea-patch verify --apk <path> [--snapshot-sha256 <hex>]
                 [--expected-cert-sha256 <hex>]...
rea-patch stage  --apk <path> --spec-id <portable-id>
                 --expected-cert-sha256 <hex>... [--snapshot-sha256 <hex>]
                 [--stage-dir <path>] [--allow-unverified-version]
rea-patch patch  --apk <path> --output <path> --snapshot-sha256 <hex>
                 --expected-cert-sha256 <hex>...
                 --keystore <path> --key-alias <alias>
                 [--store-password-file <path>] [--spec-id <id>]
                 [--allow-unverified-version] [--no-bump-version-code] [--dry-run]
```

- `verify` preserves reporting without a certificate or output directory.
- `stage` is keyless and portable-only: `--spec-id` is mandatory and must resolve to `PORTABLE` (a pinned ID is rejected with a usage error directing to `patch`); at least one `--expected-cert-sha256` is mandatory. `--stage-dir` is optional: without it, materialize in a private temporary stage and print `STAGED`/`ARTIFACT`; with it, write staged individual entries via bounded, no-follow, no-overwrite paths. It never signs an APK, creates a destination APK, or publishes.
- `patch` requires explicit snapshot binding and signer evidence, and accepts no `--replace-existing` or `--spec-dir`. SSM bump is controlled by `--no-bump-version-code`.
- `--dry-run` performs verification, selection, planning, rewriting, signing, and final validation, reports the validated would-be digest, and discards staging without touching a destination.
- Success output and diagnostics use only whitelisted ASCII identifiers/digests; bounded rendering applies to package names, versions, registration/policy IDs, and diagnostic fields. Never forward exception text from `VerifyStockApk.kt`, `JsonSpec.kt`, apksig, ARSCLib, JCA, or filesystem calls.

## 3. Publication Protocol

### 3.1 Private staging, destination policy, and trusted location

- Destination must be absent and must not be a directory or symlink. Reject `--output` if it aliases an invocation input via normalized path, symlink, or hard link. The parent must pass `TrustedStagingLocation`.
- Initial publication supports only a pinned, tested local POSIX filesystem/provider and `FileStore` allowlist. Unknown, remote, overlay, and non-POSIX stores reject.
- Before stage creation: resolve the parent with `toRealPath()`, verify real-directory components, and record the parent `fileKey`. Require parent ownership by current effective UID with no group/other write. Every resolved ancestor must be owned by current UID or UID 0; group/other write requires the sticky bit and that ownership; otherwise it must be clear. If an ACL view exists, reject any non-owner/non-root write/append/create/delete/rename entry, or reject if ACLs cannot be inspected. Require same-`FileStore` hard-link capability and an unprobed provider rejects.
- Create directly inside the proven parent: `<destination-parent>/.rea-patch-<random>/` mode `0700`, current eUID; `snapshot/input.apk` mode `0400`; `work/unsigned.apk`; `work/signed.apk`. Use `CREATE_NEW` and verify owner, mode, and `fileKey`. This prevents other principals from writing the parent, renaming the stage, or replacing ancestors; a same-UID concurrent process is outside the boundary. Never fall back to `/tmp` or another location.

### 3.2 Truthful capability construction

Build `HostCapabilities` from observed facts, never constants or Morphe's profile: `exclusiveSnapshot` (owned read-only snapshot created); `privateStaging` (proven stage created and separate from destination); `noImplicitRepackaging` (writer contract installed and rejects undeclared changes); `validatesStagedOutputs` (independent validator installed and will run); `singlePublication` (real atomic no-replace hard-link probe succeeded); `rollback` (cleanup probe succeeded without modifying destination).

Failure of snapshot, staging, rewriting, or validation fails the command. Missing publication/sync support permits a fully validated `--dry-run` but rejects normal publication. Report `HOST_ATOMIC_PUBLICATION` only when all six are demonstrated; otherwise report `IN_MEMORY_MATERIALIZATION`.

### 3.3 Rewriting, alignment, and signature-entry classification

- Use ARSCLib `ApkFileWriter`/`ZipAligner` as the first candidate after contract tests prove it. Keep the independent raw index as authority for input/output validation and implement only demonstrated gaps.
- Preserve original entry order. For untouched entries preserve compressed/uncompressed bytes, method, flags, CRC, and sizes; never use `ZipOutputStream` to recompress opaque entries.
- Replace entries in place with the original supported method; recompress only replaced entries and append new ones deterministically. Normalize alignment before signing: stored `lib/` native libraries require 16 KiB; other stored entries require 4 bytes. Normalize conflicting alignment extras and validate final alignment after signing.
- Remove the old APK Signing Block and removable v1 signature entries; preserve unrelated `META-INF`. Reject `pinlist.meta` and unsupported source-stamp/pinning metadata at admission.

Only these direct `META-INF/` regular-file children are removable:

```kotlin
fun isRemovableV1SignatureEntry(name: String): Boolean {
    val prefix = "META-INF/"
    if (!name.startsWith(prefix) || name.endsWith("/")) return false
    val remainder = name.substring(prefix.length)
    if (remainder.isEmpty() || '/' in remainder) return false
    val lower = remainder.lowercase(Locale.ROOT)
    return lower == "manifest.mf" || lower.startsWith("sig-") ||
        lower.endsWith(".sf") || lower.endsWith(".rsa") ||
        lower.endsWith(".dsa") || lower.endsWith(".ec")
}
```

Matching is case-insensitive on direct children only. `META-INF/services/example.SF` and unrelated direct children must survive.

### 3.4 Pre-publish validation

Before any destination change, validate closed `work/signed.apk`:

1. apksig reports no errors, no rotation/lineage, and both v2 and v3 signatures from exactly the configured output certificate and signer set.
2. Independent AXML parsing verifies package/version metadata and every manifest postcondition.
3. The ZIP satisfies `contentEnd`, record, descriptor, name-safety, and uniqueness checks.
4. Preserved non-signature entries retain order, payload bytes, compression method, and metadata.
5. Declared replacements, additions, and deletions match exactly.
6. Every input entry not deleted or matched by `isRemovableV1SignatureEntry` remains byte-identical. No nested/unrelated `META-INF` content disappears, and no unexpected entry appears.
7. Post-sign stored-entry alignment satisfies the fixed rules.
8. Every consumed/generated entry inflates within budget and matches expected size, CRC, and SHA-256.

A valid signature over incorrect bytes must fail here. Final validation is not limited to apksig or manifest parsing.

### 3.5 No-replace commit and failure semantics

Derive paths only from the proven location: `destination = trustedLocation.resolvedParent.resolve(destinationFileName)`, `signedStage = trustedLocation.stagePath.resolve("work/signed.apk")`, and `workDirectory = trustedLocation.stagePath.resolve("work")`.

1. Complete all pre-publish validation in §3.4.
2. Derive commit paths only from `trustedLocation`; never reconstruct them from raw `--output`.
3. Confirm `resolvedParent` and stage still have recorded `fileKey`. Run sync-capability probes in `resolvedParent`: file `force(true)` on a probe file and directory synchronization through the tested provider adapter; require earlier hard-link and same-`FileStore` probes. Any failure or missing adapter rejects publication; `--dry-run` remains available.
4. Do not reopen `signedStage` for sync: its file data/metadata were forced on the original signing-output channel before close in §2.7. Synchronize `workDirectory` through the probed directory adapter for entry durability. Failure aborts before linking and leaves destination absent.
5. Create the destination with one call using only proven paths:

```kotlin
Files.createLink(destination, signedStage)
```

   If another process creates the destination first, `FileAlreadyExistsException`/`FileExistsException` is a pre-commit failure and the existing destination is untouched. No overwrite fallback exists.
6. Link success is the commit point. Immediately synchronize `resolvedParent` through the probed directory adapter. Any post-commit directory-sync, cleanup, or other error is reported as `PUBLISHED` with a durability/cleanup warning, never rollback or an unpublished destination.

Do not use `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)` or copy fallback. Unsupported/untrusted locations, unverifiable ACLs/sync, or failed hard-link probes reject before linking. Probes use private names inside the proven parent, prove a second link to an occupied destination fails, and remove only probe names.

## 4. Engine Reuse Boundary

### 4.1 Reuse during M1–M2

The desktop source set directly reuses `HostVerifiedApk`, `SignerTrust`, `SpecRegistry`, `PatchTransaction`, `AdmissionBudget`, `HostCapabilities`, `StagedPatch`, `DexPatcher`, `ElfPatcher`, `DbDatUnpacker`, `LocatorSpec`, JSON parsing, and diagnostics. There is no second module, public facade, or duplicate transaction. M1–M2 changes to `common` are limited to internal dispatch refactoring needed to select once.

### 4.2 Selective sharing after proof

- **M3:** move Store pinned orchestration out of `StorePatch.kt` into `common`; make the Morphe shell a thin adapter.
- **M4:** move SSM db.dat/addon/site-count/deletion/protection planning and manifest rules out of `SsmPatch.kt` into `common`; retain host-specific adapters.
- Share a rule only after both paths need it; do not extract code merely to create a module.

Final ownership: `common` owns spec interpretation, selection, planning, counts, ordering, protection, certificate semantics, and manifest requirements. Desktop owns snapshot verification, AXML serialization, ZIP rewriting, signing, final byte validation, and publication. Morphe owns resource acquisition/application, `ResourceXml` persistence, compatibility metadata, and capabilities.

### 4.3 Morphe-specific pieces

Keep `AppPolicy.kt`, `SigningCertificate.kt`, and `MorpheHost.kt` under Morphe ownership. Desktop supplies its own demonstrated capabilities, profile, bounded readers, and output certificate SHA-1. No desktop class imports `app.morphe.*`.

## 5. Milestones

### M1 — Installable verification and authenticated staging

- **Owned files:** desktop source-set/build configuration in `:patches`, thin `:desktop-host`, verifier/stager port, independent AXML reader, CLI tests, docs.
- **Acceptance:** `bundleDesktopHost` is a `Zip` installed through `:desktop-host:installDist` using only its explicit configuration; no desktop task depends on `:patches:jar` or `buildAndroid`. `verify` keeps optional certificate/artifact reporting. `stage` requires portable `--spec-id` and explicit expected signer evidence; omitted `--stage-dir` reports without writing, supplied directory writes staged entries only; pinned IDs reject. v1-only/oversized-v1 rejects before `ApkVerifier`; v2/v3 with v1 side entries passes bounded preflight. Verify/stage replacement parity passes before old files/task are deleted, and `.mpp` bytes stay unchanged.

### M2 — Synthetic signed publication

- **Owned files:** desktop rewrite/manifest/sign/stage/validate/publish components and synthetic tests.
- **Acceptance:** test-only synthetic APK/spec pass verification, authorization, planning, rewrite, v2+v3 signing through the forced original channel, independent validation, and real no-replace publication under a proven trusted parent. Pre-commit/sync-probe failures leave destination absent. Alias, symlink, hard-link race, and unsupported-filesystem tests pass.

### M3 — Shared Store workflow

- **Owned files:** Store workflow extraction from `StorePatch.kt`, shared model, desktop adapter, parity tests.
- **Acceptance:** Morphe behavior unchanged. Desktop pinned Store matches reference DEX/ELF entries and unchanged manifest for matching output certificates. A different certificate updates 20 raw SHA-1 bytes and final DEX checksums; missing binding rejects. Portable Store staging remains non-publishing.

### M4 — Shared SSM workflow

- **Owned files:** SSM planning/workflow extraction from `SsmPatch.kt`, shared manifest semantics, desktop adapter, parity tests.
- **Acceptance:** Morphe behavior unchanged. Desktop executes db.dat unpack, addon insertion, DEX/ELF patches, deletions, and ARSCLib manifest rewrite. SSM succeeds only when the output SHA-1 string already exists uniquely in the DEX; missing/duplicate reference rejects. Independent manifest/ZIP validation passes.

### M5 — Release evidence and portable enablement

- **Owned files:** parity gates, held-out workflow, benchmarks, capability evidence, device checklist, publication allowlist, release docs.
- **Acceptance:** full parity/device evidence and mutation checks pass. One real authorized held-out version completes selection, private staging, signing, final validation, and publication before Store portable publication is enabled; fake-evidence synthetic tests do not satisfy this gate. Rebuild and freeze intentional `.mpp` changes from M3/M4; subsequent desktop tasks must not alter the signed `.mpp`.

## 6. Test and Verification Plan

### 6.1 Synthetic fixtures

Generate in code with test-only BouncyCastle: RSA/EC PKCS#12 identities; binary AXML with real framework attributes and literal no-namespace `android:name` decoys; controlled ZIPs with stored/deflated entries, order, extra fields, signed/unsigned bit-3 descriptors, compression, CRC, and extents; v1-only/v2/v3/v3.1/two-signer/rotation/tampered/wrong-certificate APKs; minimal valid DEX/ELF payloads. Do not treat `PortableWorkflowTest.kt:344-363` as real authorization proof: it uses fake evidence and the authored subset is not a complete Store workflow.

### 6.2 Contract and negative tests

- **Trust/verifier:** empty/unsigned/tampered, v1-only, scheme signer mismatch, rotation, wrong snapshot/signer set, exact two-signer acceptance and subset rejection, missing output certificate match.
- **ZIP:** records crossing signing-block boundary, overlap, descriptor mismatch, zero local fields with valid bit-3 descriptor, unsupported compression, ZIP64, encryption, duplicate/unsafe names, size deception, consumed-entry CRC/size mismatch.
- **Metadata/manifest:** unresolved references, malformed AXML, wrong package/version, decoy versus real namespace attribute, missing removals, scrub residue, ARSCLib output failing independent readback.
- **Rewrite/signing:** untouched payload preservation, order/method preservation, fixed 16 KiB/4-byte alignment after `ApkSigner`, unrelated `META-INF` preservation, `pinlist.meta`/source-stamp rejection, only direct signature entries removable, no unexpected entries, validly signed but semantically incorrect output rejection.
- **Certificate semantics:** SSM absent/unique/duplicate string; Store SHA-1 overwrite with a different certificate and final checksum.
- **Publication:** existing destination, absent parent, aliases APK/keystore/password by path/symlink/hard link, bad parent ownership/mode/ACL/ancestor, unsupported filesystem, competing destination, failed hard-link or sync probe.

### 6.3 Failure injection and mutation checks

Inject failures before signing, during flush/`force` on the original channel, before/after validation, during sync probe, and before link creation; every pre-commit failure leaves destination absent or unchanged. Post-commit sync/cleanup failures are `PUBLISHED` warnings, never rollback.

Mutation-check signer-policy/exact-set comparison; snapshot binding; ZIP boundary/descriptor checks; final scheme/signer/certificate validation; entry-set/preserved-byte/manifest/alignment checks; admission and v1 metadata preflight; capability wiring; output alias rejection; trusted-location checks; and no-replace commit/original-channel `force`. Each mutation must fail a contract test before revert.

### 6.4 Parity, device checks, and benchmarks

- Require byte parity for patched DEX/ELF entries against existing references where output certificate matches the reference input; Store manifest stays byte-identical. SSM manifest requires semantic XML-tree parity plus independent parsing/device verification. Verify a different-certificate Store fixture covers all 20 bytes and finalized DEX checksum.
- Benchmark small, medium, high-entry-count (~1,100 SSM/~3,100 Store), and boundary workloads on both sides of the ~51.2/52 MiB live-work boundary, 64 MiB input, expansion, and stage caps. Report cold/warm planning, rewrite, signing, validation, publication, peak heap/RSS, and disk projection separately.
- Install outputs on available API 26, API 34, and 16 KiB-page devices; verify metadata, launch, and process survival. Mark unavailable devices unverified.

## 7. Risks, Non-Goals, Deferred Items, and Invariants

### Risks and mitigations

- **SSM certificate availability:** most output keys cannot produce the required string. Reject rather than alter DEX pools or invent reference semantics.
- **Store portable completeness:** the v2 native spec is a subset. Publication stays disabled until a real held-out workflow passes M5.
- **ZIP/writer behavior:** ARSCLib/apksig may normalize alignment or signing metadata; independent raw indexing and post-sign validation are mandatory.
- **Trusted filesystem scope:** publication requires a trusted POSIX parent, ownership/ACL checks, same-FS hard links, and sync support. Unsupported locations reject rather than copy.
- **Memory accounting:** apksig metadata and JVM baseline are separate from engine budgets; measure RSS and preflight allocations.
- **Engine sharing changes:** workflow extraction can intentionally change rebuilt `.mpp` bytes; retest parity and freeze the signed artifact.

### Non-goals

- No GUI, installer, network catalog, telemetry, auto-update, or background service.
- No on-device host or Morphe Manager signer-evidence bridge.
- No external spec directory, plugin API, public engine facade, or new engine module.
- No key generation, rotation, HSM, PKCS#11, alternate key containers, or GUI password prompt.
- No ZIP64, split APK, XAPKS/XAPK, multi-APK transaction, or destination replacement.
- No arbitrary-key SSM support or insertion of missing certificate strings.

### Deferred

- Atomic replacement with complete alias and parent-race protection.
- External spec catalogs with explicit ownership/versioning.
- ZIP64 and multi-gigabyte streaming.
- Windows/non-POSIX trusted-directory publication or HSM/PKCS#11 signing.
- Automatic device deployment.
- Extracting a standalone engine module after both workflows are shared and proven.

### Invariants

1. The source APK is copied to an owned snapshot before verification and never read again.
2. Every patch input comes from an authorized snapshot; input signature verification remains host-owned.
3. No destination change occurs before signed staged bytes pass independent final validation.
4. Publication is one atomic no-replace hard-link commit under a proven trusted parent; pre-commit failure leaves destination unchanged.
5. Signed output is forced on the original signing-output channel before close; later sync failures are published warnings, never rollback.
6. Untouched entries retain bytes, order, method, and metadata except declared alignment normalization, removed signing block, and directly contained v1 signature files.
7. SSM certificate values are existing DEX strings; Store values are 20 raw SHA-1 bytes. Desktop Store never falls back to a spec certificate.
8. `HOST_ATOMIC_PUBLICATION` appears only after all six runtime capabilities are demonstrated.
9. Diagnostics/success output never expose passwords, keys, certificate subjects, raw exception text, or unrestricted target strings.
