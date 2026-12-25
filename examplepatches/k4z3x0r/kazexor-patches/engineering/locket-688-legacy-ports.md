# Locket 688 legacy ports

The baseline is the archived original Locket Widget 2.6.2 build 688 split set selected by the owner. The previous public release, `v1.163.0-dev.40`, contains 49 Locket patches with 47 Recommended. The candidate contains 51 with 49 Recommended.

- Legacy #3 had a two-photo, inset and four-photo Studio layout in dev.40. The added Film Strip Poster makes a separate vertical design from two to four selected photos. Loading is bounded to one input bitmap at a time. Four sequential camera captures are out of scope for this port.
- Legacy #78 was a historical cross-share listing. Studio Share Sheet creates a JPEG through the Android document picker, finishes writing it, then offers the output URI with read permission to the system chooser. The user chooses the recipient and confirms in the target app. This feature does not modify the stock Locket share or posting flow.

Both controls are hidden unless the corresponding patch was selected and enabled. Both live switches default to off. The archive and source images are untouched by the poster renderer. The old timer work remains in the research worktree.

Reviewed Locket issues #374, #348, #329, #321, #278, #269, #297, #291 and #382. In particular, #321 and #278 concern stock uploading. This batch only edits and shares local copies and does not claim to fix either issue.

The [113-entry ledger](locket-688-legacy-113.csv) tracks the legacy mapping and the scope still missing per item. The local test suite adds feature selection, film-strip layout and URI-grant cases. CI, Morphe validation and device verification must be recorded for the exact candidate. At source preparation, all three remain NOT_RUN.

Release run `51499835812` failed in `PatchNameOriginalityTest.kt` on the portfolio's fixed Locket count. The earlier name collision assertions did not fail. The next revision updates that expected count to 51 and retains the collision checks.

## Monthly media archive

Legacy #71 had a working loop over fixed shared directories, but the month was only in the output filename. The new Locket Monthly Media ZIP patch independently selects a month and one explicit source directory. It prefers a valid date in the filename and otherwise uses the last-modified date in the device timezone. It shows the count before export, scans direct children only and never reads Locket's private database. It aborts if there are more than 5,000 rows, more than 120 matching items, an unreadable file or more than 1 GiB of payload. ZIP entries use numbered names and retain unchanged file bytes. A provider without document creation and rename support cannot finish the export. The candidate has 52 public Locket patches and 50 Recommended. Exact bundle and phone validation remain pending.

## Profile contact masking

Legacy #93 now has a dedicated patch for the archived Locket 2.6.2 ARM64 build 688. The two native profile rows share a display renderer but use separate account edit callbacks. The resolver checks the named enum initializers, the identical renderer prototype, the two distinct string field sources and incoming control-flow edges. At those two call sites, a private bridge edits its local copy of the display argument. No account data, user input, diagnostic output, or login flows are changed. The fixed mask does not disclose the original length and leaves null or blank values alone. With the patch absent or the live switch off, the original display is preserved. A reopened profile will render with the new preference. The candidate has 53 public Locket patches and 51 Recommended. Real-device and Morphe application validation remain pending.

## Still-camera JPEG size limit

Legacy #99 is covered in part by the new Camera JPEG Size Limit. Both successful capture routes call one file-writer interface. Its two JPEG encoders are uniquely identified on archived 688 by their shared writer contract, exact encoder prototype and JPEG failure marker. Scale at compression, after the stock crop and orientation transforms, retaining the existing JPEG quality policy. The CameraX writer copies its stock EXIF tags afterward. Its exclusion set includes `ImageWidth`, `ImageLength`, `PixelXDimension`, `PixelYDimension` and thumbnail dimensions, so original dimensions are not copied over the scaled output. The patch does not touch the separate preview, video, gallery or thumbnail methods. The selected fixed bound is 1600 pixels on the longest side. Sub-limit captures keep their dimensions and aspect ratios are preserved within integer rounding. The candidate has 54 public Locket patches and 52 Recommended. Stock APK application and device results remain NOT_RUN.

## Offline caption phrases

Legacy #16 registered an experimental patch. Its engine used a 12-entry phrase table and substring matching, returning the original text with a decoration when no entry matched. Locket Offline Caption Phrases restores the supported phrase behavior with 24 bidirectional pairs. It normalizes Unicode and whitespace, requires complete matches, preserves terminal punctuation and offers an explicit preview and copy or apply action. The published description is limited to common English and Vietnamese captions. It does not translate arbitrary sentences. Tests cover both directions, decomposed Vietnamese and unmatched sentences. The candidate catalog has 55 selections and 53 Recommended. No APK or device results at source preparation.

## Published caption phrases

`v1.163.0-dev.45` contains 55 Locket patches, 53 Recommended. CI `51508793529` and Release `51508793379` succeeded. Its MPP contains the compiled phrase patch and matches SHA-256 `0d264e749ddf0163b9e34f0f8fef9bad5455ba5dbcfbf0c82f61c8fefcc169cd`. The development bundle manifest links to this asset. Morphe application and device checks remain NOT_RUN.

## Pocket shutter protection

Legacy #7 drew a badge. The replacement uses the proximity sensor while Locket is in the foreground and the applied control is on. The sensor resets when its listener is detached. Unknown, absent and invalid readings permit capture. The Morphe resolver reuses our photo countdown analysis to find the still-photo callback, where the stock event source is already cast and the pending-capture guard has passed. Only `SOFTWARE_TAP` can take the stock no-capture exit. Hardware shutter, long press, video, and the stock retake callback are unchanged. The hook does not keep a sensor history or use orientation. The live switch defaults off and is hidden when the patch is unselected. This candidate contains 56 Locket selections and 54 Recommended. Kotlin, JVM, Morphe application and physical device validation are tracked separately.

The first pocket-shutter release run `51510740814` compiled the Kotlin but failed the Locket extension test's fixed enum count. The correction at `e541fdcc` synchronizes that assertion with the 57 extension features, including non-public controls. The revised catalog remains 56 public Locket patches.

## Camera model for local JPEG copies

Legacy #26 receives an explicit Studio export for a user-entered model label up to 64 printable ASCII characters. It encodes a new JPEG to an app cache file, writes and reads back the EXIF Model tag, and copies the result to the document selected in Android's create-document picker. No source metadata is copied. The cache file is removed after export. The feature is absent from the Studio if the patch is unselected, the switch is off or EXIF scrubbing is active. It rechecks that state before writing the target. Normal saves, drafts, source images and Locket upload code are unchanged. Tests cover label validation and a JPEG encode/read-back with no GPS fields. The candidate has 57 public Locket patches, 55 Recommended. Physical validation remains NOT_RUN.

Release run `51511386374` passed the previous extension assertion but failed a separate fixed count in the Kotlin/Java feature ID synchronization test. The local JPEG model candidate fixes that count and checks the complete pair of ID sets against the source. This preserves the equality test and the distinction between public patches and extension features.

## Published pocket shutter and JPEG model

`v1.163.0-dev.46` contains 57 Locket patches, 55 Recommended. The approved CI and Release runs are `51512089134` and `51512089140`. The published MPP matches SHA-256 `47c8fe4ee2b094b292372d8482372c775fd48e193e1f9f424271a381a194d873`. No exact-bundle Morphe application or device smoke test was run. The device service reported no registered USB device visible.

## Video upload size notice

Legacy #73 previously configured an upload diagnostic on an older implementation. On archived 688, the native upload coroutine computes a file URI after the stock checks, builds MP4 metadata, and enqueues that URI. The resolver requires the unique video upload contract and verifies that the URI survives to the enqueue as its first argument. The wrapper forwards the same stock URI and reads only the local file length. A foreground notice shows the exact bytes without filenames, paths, IDs, or logs. Unknown and empty file sizes and an inactive or background app show no notice. The patch does not change quotas, guards, payloads or upload destinations. This port covers the MP4 diagnostic only. The source candidate contains 58 public Locket patches, 56 Recommended.

## Other legacy research

Legacy #9 still needs a manual Play action and a scope that excludes Journal and Group players. The History renderer's retry state cannot safely stand in for autoplay disabled. For #51, stock 688 has no declared microphone permission, and its CameraX recording model has audio disabled. A mute-only control has no behavior on this baseline. The LED portion needs its own viewfinder lifecycle design so it does not interfere with capture-managed flash.

## Published video upload size and photo companion

`v1.163.0-dev.47` contains 58 Locket patches, 56 Recommended. CI `51513358131` and Release `51513357984` passed. The MPP digest is `f1679e4b3b22e33a00a448510e4ac5d71cf73edeb6fdc6ebf11dab9de2f415ae`. The registered phone returned. Its installed clone predates these additions. No new APK was applied or installed.

The still-photo follow-up to legacy #73 locates the actual prepared photo sent by the stock moment uploader. The upload's storage path calls it a thumbnail. Its format is selected by the stock upload model and can default to WebP. The new live control therefore reports the exact local bytes of the prepared photo regardless of format. The resolver restricts its scope using the photo upload marker, photo destination contract, stock image MIME fallback, and the transport signature confirmed by the video route. Both diagnostics preserve the original file URI. The new candidate has 59 Locket patches, 57 Recommended. No APK-level or real-device validation yet.
