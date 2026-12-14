---
name: morphe-patching
description: Create, modify, and port Morphe Kotlin patches for Android applications, compare original and modified APKs, build MPP bundles, and prepare Morphe Manager patch sources. Use when the user requests a Morphe patch or patch-source setup, not for ordinary Android app development or runtime instrumentation.
---

# Morphe patching

Turn the user's requested application changes into a small, reproducible `.mpp`
bundle applied to clean application inputs. Morphe rebuilds an APK before
installation; its patches are not hooks into an already-running application.

## Understand the actual application

Inspect the APK's binary manifest for package, version name/code, SDK floor,
and architecture. XAPK/APKM/APKS inputs may contain a base APK and configuration
splits. Preserve inputs and record hashes. Do not infer identity from filenames
or use apktool YAML as the authoritative manifest.

Use JADX for readability and smali for exact instructions, signatures, registers,
and callers. Original/modified same-version pairs are useful references, but
modified APKs can add native hooks, extra classes, or broad obfuscation. Do not
copy those additions wholesale or execute them as part of static investigation.
Trace the requested feature through its shared implementation and all relevant
callers before selecting the smallest patch point.

## Implement the patch

Match current Morphe API versions to the build tooling and intended Manager.
Use the official patches template as the build foundation. See
[toolchain.md](references/toolchain.md) for verified setup and API details.

Prefer structural fingerprints using signatures, strings, field/method accesses,
and instructions over obfuscated class names. Require the expected match count,
and constrain exact package/version/code combinations until other builds are
independently validated.

R8 can merge many lambdas into one `invoke(Object)` dispatcher. A unique
fingerprint does not establish that the entire method belongs to one feature.
Inspect its discriminator and callers; modify only the relevant instructions or
case, preserving other branches and destination registers. Whole-method early
returns are appropriate only when the method is genuinely dedicated.

Avoid an extension DEX, settings UI, or resource patch when existing app
instructions suffice. Distinguish local feature gates from server entitlements;
an altered local status is not a genuine purchase or a promise of remote access.

## Build and verify

Use `buildAndroid`, not merely `jar`: an Android-compatible `.mpp` needs DEX in
addition to its JVM patch classes. Apply it to a clean original with the matching
Desktop/CLI version, explicit output/report/temp paths, and no install flag.

Leave a small runnable regression check for the actual mutation and neighboring
behavior. Inspect the rebuilt smali, verify metadata and retained classes, check
unintended resource/native changes, test a rejected input, and verify signing.
Class redistribution between DEX files is not automatically a behavior change.

Keep build success, static output validation, Manager import, and on-device feature
verification as separate claims. Installing, uninstalling, wiping data, or
replacing an existing app requires explicit approval. Re-signing commonly prevents
updating an original installation in place; preserve the test signing key locally.

## Distribution and credentials

For a Manager source, a Git push alone is insufficient. Read
[distribution.md](references/distribution.md) for the manifest/release contract,
private-source authentication, and the official release publisher.
When any supported app target is experimental, publish the bundle as a prerelease
and not Latest; use the `dev` channel so stable sources do not receive it by default.

Keep APKs, extracted app code, downloaded tools, credentials, and signing keys out
of source control and release assets. Preserve requested repository visibility.
Use a packages-only build credential separately from a repository-readable Manager
credential; do not echo either token or put it in source. Scope publishing
credentials to the target repository. Publication still requires user approval.

For concrete porting evidence, see [bergfex.md](references/bergfex.md). Its enum
names and class descriptors describe that application, not a universal premium
unlock strategy.
