# Zalo 26.12.01 capability review

The installed-input inventory dated 2026-12-23 was obtained from a previously modified 261201901 APK (SHA-256 `f85fc471f818ef58fbb402776eb9472cfe65db1f21d5b5b86d40e388bc0ee04a`). This review combines that historical inventory with the current extension source. A literal, a UI path, a configuration override, an available service and a successful user action are separate evidence levels. No fresh stock or device test was performed for this matrix.

| Area | Evidence and dependency | Acceptance still required |
|---|---|---|
| AI avatar | Prior conditional creation screen. Remote eligibility and model availability unknown. | Verify availability with an eligible account and user-selected input. Do not override entitlements. |
| AI stickers | Prior display and creation conditions differ. | Exercise display separately from generation. Never infer generation from the visible tab. |
| Captions | Historical CallASR provider requests, model metadata, consent and device-tier checks. | Test supported languages, model loading and refusal of consent. No recording for this review. |
| OCR | `ArchiveTools.search` checks the baked engine and reads at most 20 recent local images. Additional scripts require a compatible recognizer. | Test installed and missing models, offline mode, locked chat and an empty result. |
| Voice and hands-free | `ZaloRemoteConfig` can request voice-board mode 1 and the recorder UI. A persisted dictation choice can take precedence. | Exercise TalkBack focus and gestures on the actual recorder. Input signal processing is a separate unresolved path. |
| Double-tap camera | Prior conditional camera switch path. Camera hardware and active mode matter. | Check front/rear switching and single-camera fallback. |
| Pin board | `ENABLE_EDIT_AFTER_PIN` supplies the client preference. Existing minimum item count remains. | Compare one and two pinned items. |
| Partial quote | `chat@message@partial_quote@enable` requests the host UI. Valid selection and message type still required. | Select part of Unicode text and check the preview before any send. |
| Files | File-count, audio player and storage menu settings exist. No evidence of a complete smart-file service. | Test local files, provider URIs, unknown sizes and permission denial. |
| Contacts and birthdays | Contact menu, speed dial and birthday layout switches are client settings. Annual drafts use a separate local queue. | Check account changes, contact access denied, date boundaries and master pause. |
| Search | Media search and GIF search have client flags. Hidden-result filtering lacks a verified result-list hook. | Verify no protected result, snippet or suggestion leaks before enabling a shield. |
| CameraX | Camera engine preference is requested by the combined network/camera control. | Confirm actual capture path and fallback on unsupported hardware. |
| HTTP/3 | Client flag only. Transport negotiation also depends on the network and endpoint. | Observe negotiated transport without inspecting private payloads. |
| Gestures | Prior resource scan did not establish a handler for shake-to-find or pull-to-secret-chat. | Require a reachable handler and device reproduction before adding controls. |

## Device test boundary

Morphe catalog and DEX checks are build evidence. Permission to observe an older installation does not make it a test of a new release. Do not publish message content, phone identifiers, file paths from user storage, contacts, Maps keys or account IDs in issue reports. Startup, PSS, frame and battery comparisons require repeatable conditions and the same installed version. The in-app frame sample measures process frame intervals over at most 30 samples and PSS at one point in time. It cannot establish a battery or startup improvement.
