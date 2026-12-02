# v2.3.1-dev.1 emergency repair

Android 16 log: NicoidChormecastSenderService.e()V, [0x7C] copyRes1 v0 <- result0 type=Conflict. The old Cast API returned a PendingResult; the CAF adapter send(String,String) returns void. The retained move-result-object and legacy diagnostics consume a nonexistent result. The versioned stage repair removes precisely that pair from e(), preserving all three sends and the modern asynchronous result callback. It disassembles, assembles, then re-disassembles the actual entrypoints DEX; any unexpected pattern fails the build. SDK DEX parts are unchanged. v2.3.0 reconstruction and published tag remain unchanged.

This candidate does not yet solve alternate APK containers. The original APK whole-file hash also protects the certified legacy pruning path; a verified canonical per-entry manifest is required before safely allowing repackaging. Do not bypass the existing hash check. PR #190 was declined and the nested npm dependency guard remains on dev; no upgrade to the incompatible 26.0.1.

CI builds a test MPP only. ART verification and real-device playback remain mandatory; no formal publication.
