# Official APK compatibility pilot — 2026-12-19

## Baseline and scope

Based on PR #5 head `4945374a2ea59679614113d69a53517d9e069157`, with its
parent-correct manifest removal fix. No existing PR is merged. No bundle or
modified APK is released. Original APKs and full evidence are stored in the
owner's **private** test-input repository, not in this public source repository.

Stable, Mini and GX were downloaded via the direct APK links on [opera.com/download](https://www.opera.com/download).
Package/version metadata was read using Android SDK aapt; APK signatures were
verified by apksigner; uploaded bytes were independently retrieved and checked
against the original SHA-256 sums. These versions are the current official direct
downloads at retrieval, not a claim that all regional or Play Store variants
have identical versions.

| Variant | APK version / code | ABI | Min API | SHA-256 |
|---|---|---|---:|---|
| Stable | 105.1.5290.92006 / 1910508408 | arm64-v8a | 31 | `38188323e0988d9a683eb1d88e5b67353513dfeaf98f3285c1021d70d7d89369` |
| Mini | 99.8.2254.3041 / 1000360929 | armeabi-v7a | 23 | `e901f7da2cc293a00e001124e616755ddab4d0ada45eb82d99c5701448b869e0` |
| GX | 3.3.19 / 200 | arm64-v8a, armeabi-v7a, x86, x86_64 | 30 | `5281ce9ce695e1ae35faaf71e6e5db7d4eb2590c45dc52aa04a39c61c7b8abff` |
| Beta (user-supplied APKMirror APKM) | 105.1.5290.91889 / 1910506306 | ARMv7 libraries, ARM64 placeholders | 29 per archive metadata | `139b3e522e76c5a78b7e125fa1206523bd2fbd8ad17100c799b08ed6dfb6bbb4` |

The [official Beta archive](https://get.opera.com/ftp/pub/opera/android/beta/)
contains historical files through 2021; Opera currently directs Android Beta
users to Google Play. Do not substitute an obsolete APK or unverified mirror.

## Static reconnaissance

| Probe | Stable | Mini | GX |
|---|---:|---:|---:|
| Standard DEX entries | 8 | 7 | 3 |
| Existing three SQL string-pool markers | 3/3 | 0/3 | 0/3 |
| Existing three reflective ad-module class-name markers | 3/3 | 0/3 | 0/3 |
| ABP assets / pure-allow candidates | 12 / 2 | 0 / 0 | 0 / 0 |
| GX top-sites JSON files / total entries / sponsored candidates | 0 / 0 / 0 | 0 / 0 / 0 | 24 / 115 / 77 |

All three have some tracker endpoint string-pool hits. These hits do **not**
prove a matching method, safe replacement, actual tracking, or patch application.
The scanner is read-only and does not export DEX bytes.

## Candidate changes and limits

- Stable: explicit experimental standalone version, existing fingerprints
  retained; no blanket promotion to supported or Play-bundle status.
- GX: explicit experimental standalone APK target for manifest privacy,
  sponsored tiles and analytics; no new signature or startup bypass scope.
- Mini: an exact experimental standalone APK target for a manifest-only privacy
  pilot. The five ad permissions were present on the signed input. Preserve
  phone state, Huawei store integration, and the distinct
  `android.permission.AD_SERVICES_CONFIG` declaration pending investigation.
  The existing `android.adservices.AD_SERVICES_CONFIG` property transform
  remains conditional and is distinct from that permission. No stable/GX
  bytecode/asset assumptions are applied to Mini.
- Beta: experimental split target. See the Beta checks below.
- Extracted the actual production DOM transform into `ManifestTrackingPolicy.kt`
  so its Kotlin logic can be tested against a JVM DOM independently of Morphe.
- The development driver now requires an explicit package and exact patch names
  (pipe-separated), isolates work directories and publishes a test output only
  after all requested patches report success. Use a fresh output path each run.

## Acceptance gates

1. Run `python3 tools/test_inspect_stock_apk.py` and the existing PR #5 suites.
2. Compile/run `tools/ManifestTrackingPolicyTest.kt` with the production
   `ManifestTrackingPolicy.kt` using a Kotlin JVM compiler. This tests DOM
   structure and Mini-specific preservation, not the Morphe decoder.
3. Build `:patches:build` using authorized GitHub Packages access; regenerate
   patch metadata (never hand-edit `patches-list.json`).
4. Apply individual manifest-only patches first to each verified stock APK;
   inspect resulting manifest and unchanged unrelated declarations. Then apply
   resource patches separately and inspect resulting resources. Only then test
   individual bytecode patches, instruction-level DEX checks and combinations.
5. Compare unmodified stock startup with each patched build on a compatible
   device or emulator; test normal navigation, settings, relaunch and privacy
   behavior. Stable requires an arm64 target, Mini requires 32-bit ARM support
   for this specific direct build; GX also supports x86_64. No runtime claim
   without logs. Preserve signing identity and data separation for test installs.
6. Do not publish, enable additional defaults, or promote experimental
   compatibility until the applicable gates pass. If a new APK is acquired,
   record its provenance and check its own signatures/hashes before use.

## Verified execution results

Candidate source tested: `e5fa3935c4dafafe30912634af13519eaf323ba8`. The private GitHub Actions job
`50396944718` completed successfully. Production Kotlin DOM transform tests
passed for all four package identities and rejected an unknown package without
mutation; prior Python/JVM model tests also passed. Full `:patches:build`,
`:patches:generatePatchesList`, and `git diff --check` passed. The earlier
package-authentication blocker did not recur with the runner's scoped token.

| Real APK test | Result |
|---|---|
| Stable manifest-only apply | PASS; 4 target permissions removed; all unrelated permissions preserved |
| Mini manifest-only apply | PASS; 5 ad-only permissions removed; all unrelated permissions preserved |
| GX manifest-only apply | PASS; 4 target permissions removed; all unrelated permissions preserved |
| GX sponsored-tile apply | PASS; 24 JSON files retained, 77 candidates removed, 38 entries retained, no resource parse errors |
| Beta | User-supplied split set verified separately. Morphe application pending. |

The sampler emitted an InterruptedException on normal termination, although
all Gradle tasks exited successfully; follow-up driver cleanup handles this
expected interrupt and joins the sampler. The artifact inputs and the test
outputs were independently inspected. None of these apply tests constitutes
Android device/runtime verification or changes the release-level status.

## Extended apply verification

Candidate `497df698eb87f06f5ba6544a369229236fdd4705`, private Actions run `50397912856`: full build and patch-list generation PASS; all six actual isolated/combination apply tests PASS. Normal sampler shutdown was clean.

| Test | Result |
|---|---|
| Stable ad modules | APPLY_PASS |
| Stable sponsored Speed Dial | APPLY_PASS; patch reports 3 SQL queries neutralized |
| Stable Acceptable Ads lists | APPLY_PASS; two pure allow-list candidates removed |
| Stable analytics | APPLY_PASS; patch reports 50 endpoint constants and one field neutralized |
| GX analytics | APPLY_PASS; patch reports 12 endpoint constants neutralized |
| GX permissions + sponsored tiles | APPLY_PASS; 4 manifest entries removed, 77 sponsored tile entries removed, 38 retained |
| GX stock/combined startup/relaunch | BLOCKED: runner lacks accessible hardware acceleration (`/dev/kvm`) |

Bytecode apply results and patch-reported modification counts are not proof of runtime behavior or exhaustive instruction-level safety. The output APK string pools can retain unused original constants; do not treat a marker's presence/absence as verification of its call site. All runtime and feature acceptance gates remain pending. The evidence and compiled candidate are preserved as private Actions artifact `opera-experimental-validation-50397912856` (14-day retention). No public release or merge.

## Beta checks for build 1910506306

The user supplied a mirror archive. All 47 inner APKs verified at API 29+
with Google apksig 8.6.0 and matched the certificate in evidence/ANALYSIS.md.
The base has seven DEX files, one string-pool hit per SQL and module target,
and two candidate allow lists among 12 ad-block assets. The Pangle feature
adds another DEX. Running the shared production policy on a projection of each
binary manifest removed four permissions on the base and AD_ID on Pangle.
These are in-memory tests. Applying the resource patch to the base alone
cannot demonstrate that the entire output is free of AD_ID.

Run from the repository root with Kotlin 2.1.21 and APKSIG set to the absolute
path of Google's com.android.tools.build:apksig:8.6.0 jar. STOCK and OUTPUT
are separate directories with the corresponding 47 signed files, named as
in the original APKM. The check is specific to this layout.

```sh
root=patches/src/main/kotlin/app/template/patches/opera
kotlinc -cp "$APKSIG" "$root/manifest/ManifestTrackingPolicy.kt" "$root/ads/MatchCounts.kt" tools/BetaSplitCheck.kt tools/ManifestTrackingPolicyTest.kt tools/MatchCountsTest.kt -d checks.jar
kotlin -cp checks.jar app.template.patches.opera.ads.MatchCountsTestKt
kotlin -cp checks.jar app.template.patches.opera.manifest.ManifestTrackingPolicyTestKt
kotlin -cp "checks.jar:$APKSIG" app.template.patches.opera.manifest.BetaSplitCheckKt "$STOCK"
kotlin -cp "checks.jar:$APKSIG" app.template.patches.opera.manifest.BetaSplitCheckKt "$OUTPUT" --patched
```

The patched check requires consistent signing across splits and no residual
policy targets. Separately compare unrelated permissions against stock.
Only a negative control has run for patched mode, rejecting unmodified stock.
No patched output, runtime, or support claim follows from an input scan.

For an already installed test build on an unlocked, disposable emulator run
`python3 tools/emulator_startup.py emulator-5554 com.opera.browser.beta 105.1.5290.91889`.
Use a compatible image with ARMv7 support for this input. The smoke test
force-stops only the selected app twice and checks process continuity and
foreground activity. Repeat on separate stock and patched snapshots. Inspect
logcat, verify navigation, and compare visible features separately.

## Android emulator comparison, 19 December 2026

Source e6a8ee6e36076b44c60cb0b88fbd2ebb0a9ddb89, private run 50439390214.
Both jobs built the bundle and regenerated metadata. Twelve Morphe applications
and seven exact permission comparisons passed per job. The additional Beta
feature transform is a separate tool, not a Morphe standalone application.
The emulator matrix was **not** fully green. The API 30 job exited successfully
but its Beta screenshots invalidate the process-only smoke test.

| Input | Stock and test build comparison | Remaining evidence needed |
|---|---|---|
| Stable 105.1.5290.92006 | Both crashed on API 31 and 35 x86_64. API 35 showed SIGSEGV on OperaAsync #1 at the same relative PC 0x6155d34, followed by libndk_translation.so. | Native ARM64 stock baseline, then repeat the same five-patch build. This does not diagnose issue 4. |
| Beta 105.1.5290.91889 | Both reached the ARM vs x86 blocker on API 30. Two foreground checks passed despite the modal. | ARMv7-capable Android with native execution. Verify navigation and settings after startup. |
| Mini 99.8.2254.3041 | Stock and permission-only builds reached the consent screen twice on API 30. | Data savings, page loads, downloads and consent choices. |
| GX 3.3.19 | Stock and combined privacy, tiles and analytics builds reached welcome twice on API 30 and 35. | After onboarding, check visible tiles, browsing, relaunch and preference retention. |

No terms accepted or optional data sharing enabled during the tests. Launch checks
used two 35-second observation periods. The later host-tested English CPU-dialog
guard needs a live rerun. Continue visual review for other languages and dialogs.

### Split processing

Use `python3 tools/beta_feature.py split_pangle_ads.apk feature-test.apk` on the
exact original split. Morphe reports a missing application package when that
feature is passed alone. The helper pins the input digest, removes the single
AD_ID declaration and verifies every other member. It outputs an unsigned
intermediate. Align and sign all selected splits with the same disposable test
key. This trial installed the base, English and xxhdpi splits, Pangle and its
English split. It did not rebuild the entire 47-member distribution. Never
publish the original files or test keys with patch sources.

### Candidate follow-ups

- Stable: check whether list refresh restores allow rules, then isolate promo
  cards without disabling the news feed.
- Beta: inspect Pangle-specific analytics separately and test opt-in defaults
  for trending searches, Rewards and eSIM notifications. Preference names in
  the DEX do not establish their behavior.
- Mini: distinguish optional ad measurement from data-saving requests before
  considering a network patch. Preserve carrier and store features.
- GX: verify whether remote tile refresh restores sponsored tiles. Test list
  selection persistence independently of the preloaded tile files.
