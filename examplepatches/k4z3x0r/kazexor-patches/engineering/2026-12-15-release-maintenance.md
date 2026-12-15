# Release maintenance · 2026-12-15

## Published baseline

- Both remote branches pointed to `a018a42e` before maintenance. The [v1.149.0 tag](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.149.0) points to `cf9688d7`. The catalog has 892 patches for 19 apps. The generated local catalog matched all published JSON fields.
- GitHub CLI verified the published `patches-1.149.0.mpp` attestation from the main release workflow. The downloaded file matched GitHub's SHA-256 digest `671000ffac069c39625010a57d9a278c1022e279e4363ea70e0901d4c422bec0`.
- Only the release description was corrected. The tag, asset and download URL are unchanged. The About text now avoids fixed counts.
- The [main backmerge](https://github.com/k4z3x0r/kazexor-patches/actions/runs/49457302323) updated dev at 03:53 UTC. The [dev release](https://github.com/k4z3x0r/kazexor-patches/actions/runs/49457287598) then failed its push at 03:55 UTC. Queue both branches together and compare the tested SHA against the remote tip before publication. A local run of the guard against the live dev ref accepted the current commit and rejected its parent.
- The catalog generator updates seven outputs. Run the [offline checks](../docs/PATCHES.md#maintainers) after regeneration. Preserve the [previous verified release](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.149.0) and follow the [rollback procedure](../docs/CANARY_AND_ROLLBACK.md) if a future candidate fails.

## Issue review

The review covered 28 open reports. No new device testing or reporter outreach was performed.

| Reports | Evidence and next verification |
|---|---|
| [208](https://github.com/k4z3x0r/kazexor-patches/issues/208#issuecomment-7722989952) | The reporter confirmed normal Locket operation after the follow-up change. Closed as completed. |
| 169, 199, 204, 210, 217, 218, 219 | Included in [d35f0528](https://github.com/k4z3x0r/kazexor-patches/commit/d35f05288a8e0be1eeed649c737d40006f849450). Keep open pending confirmation of the specific behavior on the updated app. |
| 176, 179, 180, 198 | More detail is needed on the affected configuration or intended feature. A similar symptom alone cannot establish the same cause. |
| 78, 107, 118, 148, 153, 168, 170, 172, 173, 174, 178, 182, 206 | Earlier replies describe changes, version checks or follow-up steps. Verify on the current supported version before closure. |
| 125, 205, 209 | Review remaining feature scope with the reporter. Acknowledgement alone does not verify the requested behavior. |

## Maintenance checks

- Gradle test, Android bundle, API 26 and patch-list generation passed locally. The XML results contained 1,367 tests and no failures, errors or skips. Messenger search now normalizes a query once per refresh. Existing bilingual matching assertions and new empty-query checks passed.
- Keep the generated strings file under generator control. The translation memory contains 204 unique keys across 248 locales. Two pairs share translations (`share` and `support_share_report`, `language_picker` and `lang_title`). Keep separate keys for different UI contexts. The review gate still records 245 locales without human review.
- Seven transitive npm lock entries updated within the existing constraints. The existing npm check still reports two high and 24 moderate findings. Major release-tool upgrades require a separate compatibility test. The Gradle build still reports deprecated features. Keep the Morphe plugin and patcher versions paired until an upgrade is validated.
