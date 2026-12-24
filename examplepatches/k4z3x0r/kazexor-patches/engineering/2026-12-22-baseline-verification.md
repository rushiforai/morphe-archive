# Stable bundle verification, 22 December 2026 (UTC+7)

Tested [v1.160.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.160.0), commit `0673d02dc6a2e18019792b17da15c65ace540cc2`. The [200-entry audit](../docs/PROVENANCE_AUDIT.md) covers source lineage. Launch checks do not verify every feature.

## Inputs

* `patches-1.160.0.mpp` SHA-256 `e94a61b95a16dd3863663c0038f849e56b18b9f524ecb579e4ba3173d817de01`.
* [Morphe Desktop 2.8.0](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.8.0) CLI SHA-256 `75553a93e8fe8e12032a0e0ce1129191a8acd6e8198362e43dc2611214e5ead0`. Java 21, Android build tools 36.0.0.
* Four stock base APK signatures passed `apksigner verify`. Their SHA-256 values matched the [inventory](../docs/compatibility/app-baseline.json). Config splits belong to their base. Each local directory was packaged as a ZIP of its unmodified APKs. The Photos APKM and APKS archives had the same base hash and were also tested separately.
* `adb devices` showed one authorized physical 22081212G, Android 15 API 35, arm64-v8a. All four stock packages were present. No stock application was replaced. No root operation was used.

## CLI results

Ran `patch --validate --unsigned --save-original=OFF` with the stable bundle and the default selection. Full sets used the additional clone option for Zalo, Netflix and Photos. Locket used both defaults and the launcher-label patch with `clonePackageName=diagnostic`. Counts are applied patches per invocation, not feature tests. No compatibility override or continue-on-error option was used.

| Stock package version | Config splits | Full input | Base only, defaults | Runtime package | 8 s launch |
|---|---:|---|---|---|---|
| Zalo 26.12.02 (261202901) | 2 | PASS 61 | FAIL missing libnative_utils.so | `com.zing.zalo.clone` | PASS |
| Locket Widget 2.6.2 (688) | 3 | PASS 48, diagnostic 49 | PASS 48 | `com.locket.Locket.x0r` | PASS diagnostic UI only |
| Google Photos 8.4.0.1038368332 (52841733) | 4 | 33 applied, metadata FAIL | 32 applied, metadata FAIL | `com.google.android.apps.photos.x0r` | PASS |
| Netflix 9.96.1 build 16 (74920) | 3 | PASS 48 | FAIL missing libsqlcipher.so | `com.netflix.mediaclient.x0r` | FAIL |

All seven full-input invocations returned zero with no failed patches. Photos reported an explicit minimum SDK error on all three full inputs and the base-only run. `aapt2 dump badging` reports 32, while the stable bundle advertises 26. The dev change corrects only the specific 52841733 target. It leaves the experimental wildcard alone and does not change the published stable artifact. The two base-only failures require the arm64 split.

## Runtime checks

Aligned each isolated APK with `zipalign -p 4`, signed with the project local test keystore outside Git and verified with `apksigner verify` and `zipalign -c -p 4`. Checked the manifest ID before installation. Ran `scripts/apk_device_smoke.py` on each installed clone with `--expected-api 35 --locales vi-VN --launch-seconds 8`. The initial script accepted Netflix because no new Java fatal exception appeared. An independent launch again returned Android status `ok` and then exited. Android recorded `EXIT_SELF`, status 10. The updated script requires a resumed activity belonging to the exact package after waiting. All four signed builds were retested with this check. No cause is inferred from the exit code. Sign-in, playback, uploads and individual feature behavior were not exercised.

| Test build | Signed APK SHA-256 |
|---|---|
| com.zing.zalo.clone | `2dd5e1ffaeb259bf7510ae1508bc4100d8c027757ff942e5c13e98ba97db7484` |
| com.locket.Locket.x0r | `96ec0cadbea35ca4d8303515ae00fe23d04d014171e361a1e150d76c59680bcf` |
| com.google.android.apps.photos.x0r | `80e7f74705c9e31210a5446e9cf867724d4cb88b6aac84f46f027f8b890bc3ea` |
| com.netflix.mediaclient.x0r | `b14be9c5a35406fc8e7d4ab51ab01926ebaace9ba5349158ed66c534e20c77e7` |
