# CapCut 20.8.0 baseline capture

- Package `com.lemon.lvoverseas`
- Version `20.8.0`
- Version code `20800100`
- Device `22081212G`, Android SDK 35, ABI `arm64-v8a`
- Base APK SHA-256 `0d14ffb2247378382f48ab290de98dc88a79162a6edbd783b6d7415b0c9bb024`
- Base inventory `28 DEX`, `336,992 classes`, `1,364,511 methods`, `0 decode errors`
- Pulled artifact SHA-256 `4dae01408171fac9e91ce2c680908cfa66d0c37a30588c26e2088e3279b2e060`

Pulled files are stored under the ignored path `apks/capcut/20.8.0-20800100/`.

| File | SHA-256 |
|---|---|
| `base.apk` | `0d14ffb2247378382f48ab290de98dc88a79162a6edbd783b6d7415b0c9bb024` |
| `split_config.arm64_v8a.apk` | `4cf11ebb7b3fff770a6661d13a1ad89264d7e9d7815b5c06f3341bde29ee9058` |
| `split_config.vi.apk` | `fa61b89e5babd3f2ffc4ad83f7d14facdfee9d988ca3cf1551397658c36f0c80` |
| `split_config.xxhdpi.apk` | `fb6484fbf58bd39fe6b6423dcfd95f89348da95b3ee595e8662406bed8a57355` |
| `split_df_lyra_cli.apk` | `b6b95cdb4438567d1846bea5a8aab6c115e3a7e4c56202f54092121f65b6a676` |
| `split_df_lyra_cli.config.arm64_v8a.apk` | `7ecca47261c64f7b08086d2115bfc577639217398bc2bfb1857f23d2645ee88b` |

The previous APK files at `apks/capcut/` were removed at the user's request. Existing source code, discovery reports and provenance records were left untouched. The active development target is 20.8.0 only. No claim of device compatibility or public availability.

## Recheck and comparison

Play Store resumed on FPT Play. Observation cannot navigate to CapCut. The second package-manager pull at 01:18:26 matched all six hashes. Free storage is unavailable through device status. Stock remained running after three seconds with no fatal exception in the filtered tail. See capcut-208/stock.json for per-file identities, split relationships and stamp. Configuration splits inherit the base SDK and version name. The pipeline uses verified flat copies under apks/capcut.

The base, Lyra CLI and embedded audience_network.dex total 30 DEX, 339,598 classes and 1,382,878 methods with zero decode errors. The embedded DEX was indexed separately in a local analysis ZIP with a copy of the base manifest. The installed APKs remain unmodified. File-level SHA comparisons are in entries.tsv beside metadata.json, summarized in capcut-208/delta.json. Seven native binaries changed. KZX compare reports 1,163,840 unchanged methods, 10,538 changed, 130,215 removed and 135,218 added by descriptor. Renaming can explain some churn. All 14 owner-scoped queries in capcut-208/hooks.json returned one method each. The progress getters still return the result of BasePanel.d(int). The wave layouts still reference music_playhead. Method identity alone cannot verify screen behavior.

The extension now checks app storage off the UI thread and invalidates pending results on pause or disable. Test by switching options during a check, rotating and reopening each export screen. Confirm no duplicate warning or leaked keep-awake marker. Repeated view binding must detach the previous stripe listener. Verify both normal and isolated selections with Morphe before distribution. No production release or stock installation is authorized.

## Review and regression checks

AndroidX builds its non-exported receiver permission from the runtime package. The isolated manifest now maps both the declaration and use to `com.lemon.lvoverseas.x0r.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. A manifest regression test covers both references and the external query. The pipeline checks the actual package with `aapt2 dump badging` in both modes. Installation and launch evidence must still be collected independently of the optional Creator controls.

The progress label owns its restoration listener. The weak registry permits immediate rollback of patch-owned styling when disabled. Storage checks use one worker and at most four queued requests. Rejection clears the pending ticket. Screen rotation, host restyling, and repeated switches still require device testing.

Three Python regression tests passed for missing split, altered split and stale cached members. The updated bundler checked the six real inputs successfully. Standalone javac against SDK 36, 37.0 and 38.0-beta2 passed using the existing Aurora classpath. JUnit 4.13.2 ran all three ExportScopeTest methods successfully. These checks do not certify a new MPP.

## Differential follow-up

- `classes3.dex` includes `AudioArtifactShareExporter` in the AI Lab share path. Method `c` constructs MP4 paths and handles metadata and C2PA preparation. Preserve this entire path. Evidence from `kzx q body` includes the audio share metadata preparation failure message.
- `classes18.dex` includes `VideoPreviewFragmentNoDraft` with its own `onViewCreated`, `onPause`, `onResume` and `onDestroyView`. This preview is separate from both export activities. Keep the display policy scoped to the two tested class names.
- `classes27.dex` contains `CaptionImportAlertDialog.onCreate` with two callbacks and a 600 ms debounce. This dialog does not establish a local transcription engine or a safe caption editing interface.
- `classes4.dex` contains `DraftRepository$deleteProject$1.invokeSuspend`, which processes cloud-model DraftItem fields. No local-only undo boundary established. No files were deleted through this path.
- `classes2.dex` contains only two constructors in `com.lemon.lv.editor.FileCacheClean`. Neither supplies an actionable cache management callback.

The two AI Lab owners appear in the added descriptor set. This is evidence of method-level differences only. Feature rollout and user entitlement were not inferred.

## Local validation before publication

The standard, combined and isolated-only selections passed Morphe validation on the six installed inputs. Each output contained 20 application provider authorities, with no overlap between stock namespace and isolated namespace. The two Creator builds had ten injected calls each. The isolated-only build had no Creator references. Physical-device behavior remains unverified.
