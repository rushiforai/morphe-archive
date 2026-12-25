# Zalo 26.12.01 outgoing video limits

The patched 261201901 research sample (SHA-256 `00d400e7303f1d7c8863a51babf5069386912883da9d622642ffff442dc491ac`) contains one `[VNCE] Start transcode` match. The config parses bitrate as an integer bounded at 600000 and 3000000. The outgoing native encoder reads the bitrate field and calls the existing extension immediately before `setBitrate`. Apply the manual ceiling there to avoid retaining a stale limit in reused config objects. This controls a requested rate only. It does not guarantee the encoded size, reduce device temperature, change passthrough files, or change camera or call capture.

Pro Camera & 1080p Video Capture gains an automatic default, ten optional manual Mbps limits and two independent opt-in 2 Mbps ceilings. The lower applicable limit wins after explicit boosts. Network state must be validated and metered. Android 10+ thermal state must be at least moderate. No additional permissions, network requests, persistent measurements or background workers. Preserve input when paused or context is unavailable. Backup stores Mbps rather than selection indexes.

Focused Java compilation and 107 JUnit tests PASS after correcting a test which implicitly relied on missing context forcing high quality. Robolectric PASS (84 cases including network and thermal transitions on API 32 and 35). Local Gradle T1 BLOCKED by available RAM. T2 NOT_RUN. T3 BLOCKED pending stock input. T4 and T5 NOT_RUN. Verify with synthetic videos, manual and automatic choices, both quality modes, pause, metered transitions, cooling, and absent patch controls. Previous verified bundle is dev.27. Revert the video limits commit to roll back.

Separate voice research found AudioRecord reads in video capture and WebRTC. The two observed voice recorder starts use MediaRecorder. No live voice-note PCM gain point established. Leave those capture paths intact.

CI 51360396351 and Release 51360396499 failed at PatchTest.ownerLookup. Register the six video helpers under FORCE_HIGHEST_VIDEO_QUALITY. Focused suite including PatchTest PASS (113 tests from the extension module working directory). No bundle was published by the failed run.

## Verified development release

Source `1fd2e6ce` and diagnostic fix `beaa71db`. CI 51361583818, CodeQL 51361583608 and Release 51361583617 PASS. Tag `v1.163.0-dev.28` at `5da03f2e`, feed `63722ded`. Downloaded `patches-1.163.0-dev.28.mpp` SHA-256 `8c8897f12ea55ea6c007323589dbf6919819bb94b658dcc63f651e372a72c622` matches GitHub asset digest and verified attestation. All three video preference keys and the bitrate row title are present in the Zalo extension. Verified 79 unique Morphe titles, 72 recommended, 7 optional, 40 source commit references and 10 issue scenarios in the local checklist. No phone install or live transmission. Rollback via the verified dev.27 bundle on a fresh authorized stock input.

Two additional findings from the patched sample have been saved to kzx. The native mic command updates state before resolving either a one-to-one or group peer, so a UI toggle cannot establish actual mute. The native message jump requires a MessageId that Calendar currently does not retain. Its click wrapper also updates UI and sends analytics. Neither research finding is exposed as a working option.
