# Engineering Checkpoint — 5-App Bytecode REA & Hidden Features Labs (2026-12-13)

## Scope
Genuine DEX / Hermes bytecode reverse-engineering (`dexdump`) across all 5 non-Zalo flagship stock APKs (**Spotify 9.2.8.2987**, **Google Photos 8.4.0**, **Locket 2.2.3**, **Netflix**, **Messenger 590.0.0.61.199**) to discover and wire every legitimate, non-DRM, non-root client feature flag and extra ad/upsell/KillSwitch suppressor with zero hardcoded R8 descriptors and zero patch-count bloat (`404` total patches unchanged).

## Bytecode-Verified Additions (68 Total Verified Switches / KillSwitches)

### 1. Spotify (`com.spotify.music` 9.2.8.2987) — +25 Verified RemoteConfig `()Z` Flags
- **Hidden Features Lab (18 flags, 4 opt-in live groups in `SpotifySettingsDialog` -> Quick Studio `Hidden Lab (18 Flags)`):**
  - *Karaoke Vocal Removal (2):* `enable_vocal_removal`, `enable_vocal_removal_mask_v2`
  - *Podcast Transcripts & Video PiP (6):* `enable_transcript_npv`, `enable_transcript_translation`, `enable_podcast_chapter_transcripts`, `enable_pip_setting`, `enable_video_quality_setting`, `enable_video_selection_sheet`
  - *Playback Speed v2, Sleep Fade, Queue Peek & EQ (7):* `enable_speed_control_page`, `enable_speed_control_popup_page`, `enable_speed_shortcuts_v2`, `enable_sleeptimer_fade_out`, `enable_queue_peek_on_add`, `enable_queued_badge`, `enable_equalizer`
  - *DJ Persona v2 & Car Lossless Signifiers (3):* `enable_dj_persona_v2`, `enable_dj_voice_commentary_setting`, `enable_lossless_signifiers_when_car_is_connected`
- **Enhanced Lyrics Pro (+3 flags in `keepAwakeEnhancedLyricsPatch`):** `enable_lyrics_fullscreen_from_anywhere`, `enable_lyrics_sticker_creation`, `enable_translated_lyrics_request_sharing`
- **Extra Player/Feed Upsell Suppressors (+4 flags in `suppressPlayerUpsellsPatch`):** `enable_jam_upsell_in_context_menu_item`, `enable_jam_survey`, `enable_video_promo_recsplanation_header_in_main_feed`, `enable_podcast_creator_sponsorship_npv`
- **Unit Tests:** `SpotifyHiddenLabTest` (defaults off, live toggle, master-pause override).

### 2. Google Photos (`com.google.android.apps.photos` 8.4.0) — +21 Verified `BooleanSupplier` Flags (`45 -> 64` Lab Flags + 2 Promo Suppressors)
- **Face Retouch & Smart Crop (`KEY_LAB_FACE_RETOUCH_CROP`, 6 flags):** `debug.photos.enable_face_retouch`, `debug.photos.enable_face_retouch_br`, `debug.photos.enable_face_detector_for_auto_crop`, `debug.photos.enable_auto_crop`, `debug.photos.enable_multi_asset_crop`, `debug.photos.enable_on_device_saliency_crop`
- **Pro Zoom, Video Boost & Skip 1080p Transcode (`KEY_LAB_VIDEO_PRO_BOOST`, 8 flags):** `debug.photos.enable_snapper_ui_for_pro_zoom`, `debug.photos.enable_snapper_video_boost`, `debug.photos.enable_skip_1080p_transcode_for_1080p_videos`, `debug.photos.enable_direct_local_video_uri_resolution`, `debug.photos.enable_eager_video_load`, `debug.photos.enable_precomputed_audio_waveforms`, `debug.photos.enable_editing_shared_album_videos`, `debug.photos.enable_separate_image_and_video_editing`
- **Adaptive Timeline Zoom & Face Grouping UI (`KEY_LAB_TIMELINE_FACE_UI`, 5 flags):** `debug.photos.enable_adaptive_initial_timeline_zoom`, `debug.photos.enable_double_tap_zoom_reconfiguration`, `debug.photos.enable_private_album_face_filtering`, `debug.photos.enable_shared_album_face_filtering`, `debug.photos.enable_new_face_grouping_ui`
- **Extra Promo/Nag Suppressors (+2 flags):** `debug.photos.disable_eligibility_precomputation_for_promos`, `debug.photos.disable_video_prompt_suggestions`

### 3. Locket (`com.locket.Locket` 2.2.3) — +8 Verified Hermes/Firebase Remote Config 1-Tap Presets
- Added `LocketRemoteConfigStore.VERIFIED_LAB_PRESETS` and a 1-tap horizontal preset bar in `LocketRemoteConfigDialog`:
  `enable_streak_record`, `hide_settings_regular_invite_banner`, `hide_mutual_counter`, `allow_skip_email_after_phone_sign_in`, `allow_skip_email_existing_user`, `allow_skip_username_sign_in`, `enable_auto_performance_tracking=false`, `enable_auto_session_tracking=false`.

### 4. Netflix (`com.netflix.mediaclient`) — +1 Verified `DeviceConfigData` Flag
- Wired `DeviceConfigData.shouldDisablePip` into `UnlockCodecsAndHdrPatch` (`runtimeByField`), `NetflixRuntime.shouldDisablePip` (unified with `ENABLE_PIP`), `NetflixSettings.KEY_UNLOCK_PIP`, and `NetflixSettingsDialog` (`Unlock PiP` 1-tap chip).

### 5. Messenger (`com.facebook.orca` 590.0.0.61.199) — +14 Verified Meta AI & Business Promo KillSwitch Plugins
- Expanded `RemoveMetaAiPatch` (`AI_SURFACE_KILLSWITCH_PLUGINS`) with 12 newly bytecode-verified `com.facebook.messaging.aibot.*`, `aiagent.*`, and `communitymessaging.ai.*` KillSwitch plugins.
- Expanded `HidePromotionsPatch` (`CHAT_PROMO_GATES`) with `BusinessPagereviewupsellKillSwitch` and `BusinessQuickpromotionKillSwitch`.

## Verification Evidence
- **Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`):** `PASS` (364 tasks, 0 failures, `AnimalSniffer` API 26 clean).
- **Strict Python CI Gates (7/7):** `PASS` (`portfolio_quality_gate --strict-warnings`, `verify_return_hooks_audit --strict`, `provenance_attribution_gate --strict`, `feature_gap_gate --strict`, `localization_quality_gate --strict`, `support_center_gate --strict`, `aurora_performance_gate` — 0 blockers, 0 errors, 0 warnings).
- **Morphe CLI `--validate` against ALL 5 Real Stock APKs:**
  - `Spotify 9.2.8.2987`: `PASS` (`rc=0`, 9.7s)
  - `Google Photos 8.4.0`: `PASS` (`rc=0`, 32.7s)
  - `Locket 2.2.3`: `PASS` (`rc=0`, 5.6s)
  - `Netflix`: `PASS` (`rc=0`, 15.8s)
  - `Messenger 590.0.0.61.199`: `PASS` (`rc=0`, 36.6s)
