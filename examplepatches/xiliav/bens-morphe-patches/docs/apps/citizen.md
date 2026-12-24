# Citizen

[Back to the collection](../../README.md)

Package: `sp0n.citizen`  
Patch: **Unlock Pro**

## Supported version

Citizen **0.1323.0**, version code **1157**. The supplied base APK is the reference for this release. All 34 required targets are checked during patching. Device verification is pending.

The supplied base APK requires Android 12L / API 32. Its manifest requires architecture and density splits, which were absent from the upload. Complete installation verification is pending.

Only the latest supported Citizen version is maintained. Compatibility declarations and code for older versions are removed when support is updated.

Use the original APKM bundle, including its splits, when patching in Morphe Manager. You do not need to extract DEX files.

## Behavior and limitations

The patch overrides local Plus/Protect checks and suppresses paywalls. It does not create a subscription on Citizen's servers or establish server-side eligibility for paid services. Successful patching does not guarantee that every server-backed feature is available.

The implementation uses 34 required targets and fails visibly if any cannot be matched. It preserves invitation, education, and challenge handlers, changes only the family collector's entitlement flag, and calls superclass initialization before dismissing the five paywall activities.

The purchase and Protect button helpers match their stable parameter types, access flags, return type and paywall-call anchor. Their obfuscated class and method names are ignored. Renamed reference parameters are accepted only in the existing positions. The family-plan collector matches an owning FamilyPlanBenefitActivity field and the specific entitlement read, allowing its continuation type and nested class name to change. These fingerprints have unique matches in the saved 0.1322.0 and 0.1323.0 builds. Regression fixtures also cover the archived class and parameter renames in 0.1318.0, 0.1319.0, 0.1320.0 and 0.1321.1. The saved 0.1318.0 method index confirms the helper call anchors and collector field checks. The intermediate versions were checked using signature fixtures because their original DEX uploads are no longer available locally. Future versions still require validation before compatibility is declared.

## Attribution

Adapted from the [Citizen patch in rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches/tree/main/patches/src/main/kotlin/app/template/patches/citizen), commit `92c0fca0ae103a419c7fc61f9c5b8b38b7d6b82a`, with compatibility updates for 0.1323.0.

See the repository's [license](../../LICENSE) and [notices](../../NOTICE).
