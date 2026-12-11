# Bergfex Morphe patch: phase-one design

Date: 2026-10-07. Status: implemented, built, and statically validated; device verification pending.

## Scope

Build a local Morphe patch bundle for bergfex/Ski, package
`com.bergfex.mobile.android`, version `4.7.1`, version code `333`.
The first patch changes the app's local Pro status to Subscription. It does
not create a genuine purchase, subscription, purchase token, or server entitlement.
Version `4.13.0` support and the reusable skill follow a verified phase-one patch.

## Verified inputs and environment

| Input | SHA-256 |
| --- | --- |
| Original 4.7.1 XAPK | `1fdd3cce3289ecd4881530d5c7e43e4411b2cb2979e8a914cdeeb16fff8d1a58` |
| Original 4.7.1 base APK extracted from that XAPK | `8f622da706d26a2b24b9eedc235e5786bbe2cb2b2bc1102c1b0ababa584e8398` |
| Modified 4.7.1 reference APK | `939a524b93a8bcd3101ef7ca87362497d3920b2f00c615ab863cf8d74ba255ef` |
| Original 4.13.0 XAPK | `baf2e61c7060116a70e98d50e02cba24bf561f94c423719d7cc088d19247807d` |

Both originals are split-APK archives. The reference is a standalone APK.
The supplied 4.13.0 input has version code 358 and minimum SDK 32; it is not
being asserted to be the latest publicly released version.

JADX 1.5.6, apktool 3.0.3, APKEditor 1.4.9, and authenticated `gh` are available.
Android Studio supplies JDK 25.0.3. The ordinary `java` launcher has no configured
runtime. No additional tools have been installed.

## Static-analysis findings

Disassembling both 4.7.1 APKs without debug information found 29,601 original
classes and 29,607 reference classes. Of their shared classes, 15,255 differ.
The reference includes widespread Smob obfuscation, six `bin/ghost` classes,
and an application startup hook that loads `libyrf.so` and calls a native method.
These additions have not been executed or audited for safety and will not be reused.

The original app has one structurally matching license-to-Pro-status mapper:
`Lln/u;->invoke(Ljava/lang/Object;)Ljava/lang/Object;`. It maps a null license
to `Lpn/a;->Free`, a lifetime license to `Lifetime`, and a subscription license
to `Subscription`. This method is unchanged in the modified reference.
Consequently, a simple source diff does not explain the reference's reported unlock.

`LicenseRepositoryImpl` (`Lln/v;`) installs that mapper in its mapped StateFlow.
Its Pro-status accessor returns that mapped flow. Its Boolean Pro accessor derives
another mapped flow from the status, checking whether the status differs from Free.
The mapping helper serves both current-value reads and collected emissions.
This gives a shared application-level patch point instead of separate UI patches.

## Proposed implementation

Use the official Morphe patches template and its Gradle wrapper as the build
foundation. The inspected template uses patches plugin 1.3.4, patcher 1.15.1,
and Gradle 9.8.0. Verify their actual Java and dependency requirements during setup.
Keep the supplied binaries untouched and out of published source/artifacts.

Implement one Kotlin bytecode patch. Resolve the mapper structurally using its
Object-to-Object signature and accesses to Free, Lifetime, and Subscription fields
of the same enum, rather than assuming obfuscated names are stable.
Require exactly one match and verify the enum references before making changes.
Replace only that mapper's implementation so it returns the existing Subscription
enum value. Preserve the repository, billing code, resources, and native libraries.
No extension DEX, settings UI, native hooks, or additional application dependencies
are required by this proposed change.

Declare compatibility with the exact phase-one package/version and also reject
unexpected version codes during execution. Fail clearly on missing or ambiguous
fingerprints. Do not silently claim compatibility with 4.13.0.

Build an `.mpp` bundle suitable for Morphe Desktop/CLI and Manager. Prepare a
standalone APK from the clean XAPK using APKEditor as needed, then patch and sign
it with Morphe's supported tooling. Do not install either APK or replace an existing
installation without explicit approval; re-signing can prevent in-place updates.

## Acceptance checks

1. The patch bundle builds and loads with the matched Morphe tooling.
2. The mapper fingerprint matches exactly once in the clean 4.7.1 input.
3. Applying the patch succeeds, and disassembly verifies the mapper now returns
   Subscription while the intended enum and method signatures remain intact.
4. The unsupported 4.13.0 input is rejected by phase-one compatibility checks.
5. The output does not include the reference's `bin/ghost` classes or `libyrf.so`.
6. On an approved device/emulator, test app startup, a representative local premium
   feature, process restart, and a subscription-only gate where available. Report
   remote-service limitations separately; a successful patch build is not proof
   that every premium feature works.

Leave one small runnable regression check for the structural/output invariants.
No new testing framework is needed. Device validation remains a separate gate
before describing the patch as functionally verified.

## Follow-on work

After phase one, trace the corresponding 4.13.0 flow and validate its fingerprints
and behavior independently before widening compatibility. Derive a discoverable
Morphe-patching skill from the tested workflow, keeping Bergfex-specific findings
in a reference rather than making them universal rules.

## References

- https://github.com/MorpheApp/morphe-patcher/tree/main/docs
- https://github.com/MorpheApp/morphe-documentation/tree/main/docs/morphe-development
- https://github.com/hoo-dles/morphe-patches/discussions/609
- https://github.com/MorpheApp/morphe-patches-template
- https://github.com/REAndroid/APKEditor
