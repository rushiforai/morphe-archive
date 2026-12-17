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

## Blinkit 0.0.5 candidate

Build 23 (commit 0b0e880b7b7d086f7aeed8fe2dd65f64179fb9a8, run 49502075913) received positive device feedback for restored maps, live tracking and launch behavior. The next candidate preserves the core address-selection and native validation methods and all unrelated patch implementations. It reduces map polling outside visible screens, improves retry backoff and manual recovery, keeps route bounds visible during rider following, removes temporary map diagnostics, and integrates the current main README design. Candidate CI verifies exact compatibility, default selections, all 15 patch descriptions and bundle assets, as well as the protected source scope. Repeat Android device testing on the actual v0.0.5 candidate before publishing, especially save/reopen accuracy, tracking, expansion, slow or interrupted connections and launch time. The earlier device report does not verify these later changes. Public v0.0.4 remains unchanged.

## Candidate 2 checks for Blinkit 18.44.0

Use test accounts and synthetic addresses. Keep screenshots and logs free of personal information.

1. Load the style with all vector tiles unavailable. Expect a retry prompt and no ready map. Reconnect, retry, then interrupt one tile after a successful paint. The map should stay visible.
2. Double-tap away from the center of the saved-address editor. Verify the pin and native address agree after zoom, with one update. Repeat after dragging, canceling a gesture, changing address, and resizing the sheet. Browsing the read-only preview must never update the address.
3. Collapse and expand live tracking with a moving rider. Check a route change, a stationary route, paused recentering and a return from the background.
4. While a sync is running, switch accounts or sign out with the calendar, details or chart dialog open. Prior amounts, selections and dialogs must disappear immediately. An old response must never repopulate the new account.
5. Compare automatic refresh against **Sync now** on multi-page history. Check inserted orders, changed amounts, cancellations, partial scans, and a cache older than 24 hours. Profile scroll smoothness and idle CPU against the first candidate.

## Blinkit and Blinkit Lit 0.0.8 candidate (18.45.1)

Both targets are ARM64 build 280180451. The user reported that the initial migrated Lit candidate worked on-device, with the Manager's experimental warning and automatic selection remaining as issues. Run 49870348030 verified the subsequent stable-target candidate: 32 patch metadata entries (16 per package), all enabled by default, exact compatibility, and all 16 Lit patches applied without explicit selection flags or failures.

The audit follow-up checks the exact Lit APK's class definitions and critical runtime reflection contracts, independently executes the shared policy tests against the Lit runtime, corrects stale bundle and Settings version labels, and tests fallback selection for obsolete launcher aliases. Candidate artifacts are uploaded only after the exact Lit APK patching check succeeds. The regular Blinkit functional source remains unchanged; only its two displayed version markers change.

The audited candidate requires a final device smoke test, especially Manager selection, current and removed seasonal icon preferences, maps, cart value, and Insights. Regular Blinkit APK patching and cross-device behavior are not independently re-tested by this workflow. Saved Manager selections may override bundle defaults. Public release metadata stays unchanged until publication is approved.

### Stable 0.0.8 approval

The user reported that all device tests passed and explicitly approved stable publication. Publish the exact audited MPP from run 49877431204, commit `da007d0da477cd586bc8b1ca8106aadf0b26fece`, SHA-256 `f8ccccdb56fe780d25903dcc97594a01862171710ad5babae484efdd67ac0f18`. All 36 CI steps passed. The exact Lit APK was patched with all 16 defaults and zero failures. No runtime source changes after device approval; independent regular Blinkit APK re-patching is not part of this CI run.
