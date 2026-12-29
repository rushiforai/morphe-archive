# Current private-bundle regression gate

Run from the source tree, against **the exact MPP emitted by the current build**:

    python3 -B porting/tests/current_runtime_regression.py --mpp "$rebuilt" --cache "$verified_input_cache"

The second path is the builder's public tool/dependency cache, not an MPP cache.
Framework/ECJ/Smali JARs are verified against the input manifest. The only new
test input is a commit- and SHA-256-pinned Google Enjarify source archive.
No APK, MPP, disassembly or helper DEX is written to that cache. Device-free
tests do not replace actual Morphe application or Android testing.

| Removed runtime lane (48b5ac2) | Current executable contract |
| --- | --- |
| Construct 2.4.6-dev.10 again; inspect a historic UI | No historical construction. Select owners from actual helper/material/stable splits and nested Cast SDK DEX. Verify method wiring on those owners. No dependency on DEX numbering. |
| Login/ad WebView policy fixtures and Java policy test | Actual packaged policy bytecode projected to JVM: SDK 14/15/16/20/21/25/26/37, all six settings, null inputs. Both real callers install it before JavaScript/navigation; API-21 call guard checked. Older patch-transformation/register-error fixtures remain historical diagnostics: the current stable reconstruction does not run that transformer. |
| Uploader order and menu/settings wiring | Actual packaged ordering methods, five saved menu arrangements. Current menu obtains normalized editor order **before** sorting. No stale requirement for an extra second sort. Verify settings grouping, translated labels and actions on compiled callers. |
| Old backup runtime source fixture | Current compiled SettingsBackupData, PlaylistBackup, LocalPlaylistData and related owners, not the obsolete Java source. 222 fixture checks include default and folder sorts 0–14, invalid types, missing fields, bulk metadata, duplicate backfill, exclusion of sensitive preferences, restore/rollback and SAF write/readback. Picker is routed through BackupExport262, not the older snapshot call. |
| platform246 / frames / livedraw / split / live | Reuse the independent 36 memory-pressure cases, 46,656 video paint cases, 5,832 live paint triples, 440 divider cases and scheduler model. Verify actual trim, SDK threshold, painting, frame wakeup/coalescing, comment queue and layout ownership/resize/cancel call paths alongside the models. These are not on-device frame measurements. |
| Seven additional former generic-lane suites | Run the existing translation, content/history, video-count precision, manual-cookie normalization (26 cases), gesture (24), posting-ID (4), and cache authentication/storage (15) fixtures against current projected bytecode. The original reference-source lane keeps its own expected contracts. In the actual bundle a malformed overlong watch URL is rejected, the account session is **not** attached to CDN requests, external authorities receive no API cookie, and the selected Traditional Chinese label is 儲存偵錯紀錄. |
| v2 pure-policy source rebuilds | Seventeen suites execute the actual current policies: exit timing, HLS playlist continuity/bounded retry, credential renewal, playlist gestures, restoration timing, six layout modes, popup resize/taps, comment lanes/velocity/density (1,501 entries) and playback choices/order. The source-clock rule superseded late comment retiming, and current scroll restore polls every 75ms for at most 4,000ms instead of 1,100ms. The old fixtures keep their reference mode. Nested types use the exact same JVM binary names without adding alternate production classes. |
| check.sh candidate archive integrity | Current builder and Android MPP verifier retain version, integrity and DEX checks; this regression gate consumes that same file and rejects omitted/ambiguous class definitions. |

Current DEX also runs the original 3 access-label + 4 thumbnail JUnit cases,
7 ListView restoration assertions, diagnostic FIFO/secret-redaction and normal,
truncated, oversize and stalled frame cases; see
[interaction mapping](../tests/current-interaction-coverage.md) for the
other screen/player/tap fixtures and explicit device limitations.

The gate uses host Android service doubles. It does not simulate a media
decoder, Cast receiver, real SAF provider, rendering driver, battery or user
login. Real playback/comment continuity, rotation, accessibility, frame times
and memory pressure under Android should be measured on a device. Historical
standalone patch-source fixtures and build scripts are not required to generate
the test input. Do not delete source fixtures that are still referenced by
separate published-release reproduction or historical recovery workflows.
