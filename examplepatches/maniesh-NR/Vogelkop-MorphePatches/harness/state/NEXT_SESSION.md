# NEXT_SESSION.md — working memory / handoff

## 2026-12-28 v1.7.0 runtime handoff

Use Codespaces with at least four cores and 8 GB RAM. GitHub offered four cores with 16 GB but disabled creation and startup. Do not start more Modal runs. Recover the existing logs if available before rerunning patched GX and the five Stable cases. See [the independent checks](../../docs/v1.7.0-testing.md#independent-checks-on-28-december) for the local resource comparison and why the emulator boots add no Android passes. Keep v1.6.1 stable, Actions off and the signing identity unchanged pending verification.

## 2026-12-27 v1.7.0 release verification

PR #16 merged at `5f8fb753bb78eea534a1eba8496918c92054bb56`. [The candidate report](../../docs/v1.7.0-testing.md) records the earlier Codespaces revision and its separate launch comparisons. The merged revision passed the clean DEX build, 75 Python regressions, 13 positive Manager selections without warnings, forced selection DEX equality and stripping rejection. The initial and merged Stable 103 outputs matched all 7,300 non-META-INF payloads of the v1.6.1 patched output, including all ten DEX files. Stable 103 initially reproducibly crashed under ARM translation with the candidate, while stock survived the longer run. Stable 105 and GX reached onboarding; Mini lacked a matching ABI. Native phone navigation, storage persistence and real 1DM transfers remain outstanding. Do not treat earlier unsigned candidate bytes as the merged bundle. Keep Actions off and preserve the v1.6.1 identity. The stable release remains v1.6.1 until release verification succeeds.

The final merged patch and ZIP checks passed for all five browser fixtures. Stable 105 inheritance and the GX list comparison passed. Android 11 x86 with ARMv7 translation confirmed cold and warm local JavaScript callbacks, storage retention and stable PIDs for both Mini versions (stock and patched) and stock GX. All five crash buffers were empty. Patched GX reached WelcomeActivity. On 28 December Codespaces disabled startup at the billing limit. Recover the remaining GX and five Android 16 case results from the ignored `.gradle/vg170.eNXDlh/runtime11/` and `runtime36/` directories before rerunning cases. Native ARM and real 1DM remain unresolved.

## 2026-12-27 Beta Manager override

See [the Android and host comparison](../../docs/modal-beta-testing.md). Manager 2.12.0 can preselect the unsupported boot patch on v1.6.0 after Proceed anyway. The branch checks both startup targets at execution time. On Beta 105 the forced and unforced DEX digests match for seven and eleven effective patches. Keep library stripping off. Verify stock and patched builds separately on native ARMv7-capable Android 10+ with `tools/beta_browse.py` after onboarding. The first Android development run with thirteen selections failed in the analytics string search. The intermediate build found 33 of 88 endpoints on Android. The direct scan in dev3 found all 88 on both Android and the host. Manager signed 13/13 with both startup guards active in two fresh VMs. The second export passed v2 verification and the engine checks. All ten DEX hashes matched the 13-selection host output. See the test notes for Android results. The phone splash cause remains unknown. No release or signing changes.

## 2026-12-26 Modal Beta checks

See [Manager and device checks](../../docs/modal-beta-testing.md). Manager signed the four-option v1.5.0 output with stripping off. The v1.5.0 host default selections failed on Ignore browser boot failures. Use the matching release catalog for comparisons. Keep ARM startup, browsing and restart open until verified on compatible Android. No signing or release changes.

## 2026-12-26 backup recovery

Use [the harness guide](../README.md) for an existing Git login or [connector-only publication](../README.md#connector-only-sessions). The old sandbox was unavailable. Its 16 tracked mirror files were restored into a dedicated project root. The current manifest covers the filtered files only. Older inventories remain in history. Never use the full scratch workspace as a backup source.

## 2026-12-26 v1.6.1 stable release

- [v1.6.1](https://github.com/maniesh-NR/Vogelkop-MorphePatches/releases/tag/v1.6.1) is stable at `f3f175d57fe9d44e84dfcb90f4e3951274bbab23`. The Android bundle signature and four upload hashes passed verification. The companion archives have no embedded signatures.
- For future releases start with [the signing checklist](../../docs/release-signing.md) and the owner's private recovery README. Preserve the v1.6.1 key. If recovery fails, stop and retain the previous release. Never use an old handoff as authorization to rotate.
- [Beta 105 limitations](../../docs/v1.6.1-testing.md) remain. Disable Manager's native library stripping for the tested APKM. Real ARM-device startup remains unverified.

## 2026-12-24 v1.6.0 release

- PR #13 merged. Release metadata uses the rotated public key. See [Beta regression results](../../docs/v1.6.0-testing.md). Obtain redacted Manager and startup errors before changing the four optional hooks. Native checks remain open.

## 2026-12-23 v1.6.0 development

- v1.5.0 is published at ffb4e778. Keep the signed descriptor and checksums at the published release until a new signing run.
- See [v1.6.0 checks](../../docs/v1.6.0-testing.md) for the standalone APK audit, target boundaries and named offline OFA profiles.
- Native ARM64 Stable-to-1DM transfers, Beta restart, live Mini browsing and filter-engine behavior still require device evidence.

## 2026-12-23 compatibility audit

- v1.4.0 is published at 238fffc. The signed catalog stays at the release version until the next release.
- Ten experimental patches now target only measured Stable and Beta 105.1 inputs on this branch. The offline Gradle build and full generated catalog check passed. See [audit](../../docs/v1.4.0-audit.md).
- Native ARM64 Beta restart and direct Stable to 1DM still need device coverage. Check live Mini transport separately. Do not count simulated fixtures as device tests.

## 2026-12-19 official APK compatibility pilot (separate experimental branch)

- The owner-authorized private stock APK store holds three signed direct
  downloads: stable 105.1.5290.92006, Mini 99.8.2254.3041, GX 3.3.19.
  All three were read back and hash-checked. Current Beta direct APK remains
  unavailable; the official archive is historical. Do not use an old build
  as the latest Beta.
- See `docs/official-apk-compatibility.md` for static evidence, variant-specific
  experimental changes and acceptance gates; private release contains the
  original bytes, checksums and detailed provenance. No device PASS claimed.
- Continue on `compat/official-opera-snapshot`, based on PR #5. Run production
  Kotlin DOM tests, compile the Morphe bundle, single-patch apply and device
  matrix before promoting any target. PR #5 and #6 remain unmerged.

---

Updated: 2026-11-16 (v14 session: bo3 VerifyError root cause + fix, UTC)

## Current state

- **v14 SHIPPED**: `download/OperaBeta-104.0.5262.91143-custom-v14-universal.apk`
  sha256 `0bab9fa5…329a1`, same cert as v9-v13 (in-place upgrade).
  = v13's tree with PT.1/PT.3 rewritten verifier-safe (invoke-only deletion).
  Awaiting device verdict. **v13 is unbootable (same broken bo3 as v11/v12) —
  never install it; v10 remains the device-proven rollback.**
- v12 root cause (logcat-proven): PT.1/PT.3 pure-deletion killed the const
  definitions for bo3.invoke's fall-through row-add chain → v7 carried the
  prologue's Lng; reference into the 0x1D2 range-invoke → VerifyError at
  class load → Lazy.get crash at ~5 s. Round-1 MoE's AB-set theory was wrong
  (churn/OOM can't produce a load-time verifier rejection).
- **New pipeline gate**: `scripts/miniverify.py` (Dalvik register-type
  checker; validated against ART on the bo3 family) + bo3 exact-delta gate in
  `build_v14.sh` [4b]/[5]. Third structural guardrail after class-set
  equality (v8) and the patch ledger (v9).

## Next session should

1. Collect the v14 device verdict (expect: boots; menu rows absent; if any
   issue → `adb logcat -c && adb logcat > issue.log` — startup is now
   verifier-clean, so a new stack would point at a fresh, diagnosable defect).
2. If v14 boots: resume the v14+ roadmap — maintainer-direct blocklist
   updates redesigned around the content-hash invariant, news-banner ads,
   MiniPay strip, optional strips.
3. Keep miniverify in every future build; extend its framework table when new
   receiver types appear.
