# Validation

## Blinkit 0.0.1

Target: Blinkit 18.44.0, build 280180440, ARM64-v8a APKM. Morphe Manager 2.10.2; Patcher 2.8.2.

| Check | Result |
| --- | --- |
| Final device checklist | 15/15 reported passed |
| GitHub compilation | Passed |
| Search hint policy | 8 automated cases passed |
| Icon resources | 8 WebP hashes verified |
| MPP integrity | Archive and manifest verified |

Device checks covered patch selection, installation, original app name, toolbar alignment, settings labels, independent branding, support links, order history and search, animations and stability.

Approved source commit: `91101e145c68bc9edbae8be8d467dafa8af6cda1`.

Tested MPP SHA-256: `216efe46e2a0d2ff0f605e9858a3c5941332b7d09051543948e66db19831fdcb`.

Cross-device coverage, instrumented network/privacy testing, full security review, memory profiling and real payment transactions have not been independently established.

## Blinkit 0.0.2 development candidate

The exact tested Blinkit 18.44.0 ARM64 build 280180440 is marked supported instead of experimental in all seven compatibility declarations covering eleven selectable patches. No target expansion, hook changes, resource changes, preference changes or behavior changes. Gradle version and Settings subtitle updated to 0.0.2. CI generates patch metadata and checks every target, ABI, build number, experimental flag and opt-in default. Test local MPP import in Morphe Manager, exact APKM selection without experimental warning, all eleven patches, patching and installation, Settings subtitle and core app regression. Verify unsupported builds still warn. Public 0.0.1 stays unchanged pending approval. Release metadata generated in CI only, not manually edited.

### 0.0.2 packaging correction

The first CI artifact was a JVM-only MPP: generating the patch list after buildAndroid reran the jar task and overwrote the Android-ready file, removing classes.dex. Stage the Android-ready MPP before generating metadata, validate both DEX files and their checksums, and upload only the staged Android bundle. No patch implementation changes. Retest Manager loading and compatibility before publication.

### 0.0.2 release approval

Corrected candidate from run 48157941900 passed device detection, all eleven patches, compatibility warning removal, patching, installation, existing features and crash checks. User subsequently confirmed the experimental label was no longer visible and approved release. Final release changes only patch descriptions; source comparison and CI checks gate publication. The text-only final bundle has not been separately device-tested. The exact device-tested candidate SHA-256 was `5b87cf789d91a2eb74d63a44ba24366e33eeb6fce57e4d076de45bc0bb7d44c5`.

## Blinkit 0.0.3

User approved a naming-only follow-up release. Two patch titles and the bundle and Settings version strings change. Exact source comparison against published 0.0.2, metadata and Android DEX checks gate publication. Separate device testing has not been performed. Renamed patches may require reselection in Manager.


## Blinkit 0.0.4

Device-approved candidate: Alpha 37, commit `b09593a5459ed544947ad533bc9e2e3cc1f89a88`, workflow run 48633678195. Device tester confirmed the final glow and Order Again cart fixes. Candidate MPP SHA-256: `48dd6b78579fa3eec6ac2cd5eabd628b1ae81f894ff2e56a11a5794d6660fa03`. Candidate verified byte-for-byte against the downloaded artifact, including both DEX checksums and signatures. Stable preparation changes only patch descriptions, release tests, release configuration and documentation; runtime implementation remains frozen. The rebuilt release candidate may have a different hash and is not separately device-tested. Missing years are inferred from order sequence; available history may be incomplete. Independent cross-device, battery, performance and payment testing has not been performed. See candidate notes for technical details.
