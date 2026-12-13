# Engineering Checkpoint — Zalo Final Wave: TikTok Studio Beauty, Bidirectional Swipe Fix & 94 Verified Flags

- **Date:** 2026-12-13
- **Application:** Zalo (`com.zing.zalo` `26.12.01`, non-root, API 26+)

## Delivered Improvements
1. **TikTok-Grade Video Call Beauty Shader (`VideoCallBeautyFilter.java`):**
   - Added `PRESET_TIKTOK_STUDIO` (`{ 94, 46, 30, 52, 52 }`).
   - Upgraded `GlRectDrawer` & `ZRGBConverter` 12-tap dual-ring bilateral shader with wider dual-ring radius (`s1 = 0.0024..0.0052`, `s2 = s1 * 2.35`), non-linear bilateral range (`0.014 + 0.026*sm + 0.058*sm^2`), dynamic center weight (`mix(1.45, 0.45, sm)`), under-eye/skin shadow lift, and enhanced eye/lip high-pass clarity (`0.85`).
   - Upgraded `YuvConverter` outgoing I420 software-encoder shader from 4-tap to 8-tap dual-ring so remote callers see matching silky TikTok-grade skin smoothing.
2. **Bidirectional Inbox Classifier Swipe Fix (`InboxFilter.java`):**
   - Fixed horizontal swipe getting hijacked by the outer `MainTab` bottom-dock `ViewPager` after 1–2 tabs or on reverse swipes.
   - Replaced single-pager `resolveViewPager` with `setAllAncestorPagersDisallow(rv, true/false)` locking every ancestor `ViewPager`/`ViewPager2`, kept `listView.setClickable(true)` so empty/short classifier tabs never drop `ACTION_DOWN`, and implemented true boundary handoff (`shouldAllowDockHandoff`) so both left & right swipes traverse all classifier tabs cleanly and only hand off to the bottom dock at the first/last tab boundary.
3. **+21 Bytecode-Verified Hidden Zalo Flags (94 Total: 66 Hidden Lab + 28 Ads/Promos/Trackers):**
   - Audited 29 candidates via `dexdump` across all 6 DEX files; wired all 21 bytecode-confirmed exact-match flags (`voip@asr@enable`, `voip@asr@beta_label`, `voip@setting_call_background@enable`, `features@voip@enable_item_base_on_system_ringtone_v2`, `chat_voice_record@new_ui_v2_3`, `features@chat_sticker@expand_panel@enable`, `features@pin_setting@enable_pin_stranger`, `features@comm4work@chat_label@*`, `ENABLE_SEARCH_MENTION_WITHOUT_PREFIX`, `mediastore@show_voice`, `ENABLE_GALLERY_SWIPE_TO_MULTI_SELECT`, `features@globalsearch@globalsearch_v3@enable`, `new_mini_profile@enable`, `friend_new_finding_ui@enable`, `story@text_story@enable_thumb_font`, `social@post_feed@new_typo`, `social@story@enable_camera_gallery_mini`, `sensitive_data_hub@enable`, `zalo_transfer@address_book@enable`) with zero new bytecode hooks.
