// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java
// Java / Android API 26+ / Single-source-of-truth declarative registry for Locket Patches features

package io.github.ryuuseiakira.locket.extension;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Single declarative registry for every patchable Locket feature, unifying SharedPreferences keys,
 * {@code RNFBConfigModule} bridge keys, default toggle states, Settings UI grouping, and metadata.
 */
public enum LocketPatchFeature {

    // ── APPEARANCE (13) ──────────────────────────────────────────────────────────────────────────

    UNLOCK_GOLD(
            "unlock_gold",
            "locket_gold",
            "lp_unlock_gold",
            "android_gold_subscription_override",
            true,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_gold_heart",
            true,
            "Unlock Gold",
            "Client-side Gold features, custom icon/frame persistence & Year of the Horse icon"
    ),
    GOLD_RING(
            "gold_ring",
            "locket_gold",
            "lp_gold_ring",
            "withBorderInGold",
            true,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_sparkle",
            true,
            "Gold avatar ring",
            "Draws Locket's gold #FFB800 ring around avatars locally (preserves custom ring colors)"
    ),
    GOLD_BADGE(
            "gold_badge",
            "locket_gold",
            "lp_gold_badge",
            "gold_badge_enabled",
            false,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_heart",
            true,
            "Gold heart badge",
            "Shows the Gold heart badge on your own Lockets & profile only (friends stay stock)"
    ),
    GOLD_COLOR(
            "gold_color",
            "locket_gold",
            null,
            null,
            true,
            Section.APPEARANCE,
            ToggleMode.PATCH_TIME,
            "ic_gold_heart",
            true,
            "Gold accent colour",
            "Replaces Locket Gold's yellow theme, badge & profile accent with your chosen palette colour at patch time"
    ),
    AMOLED_BACKDROP_THEME(
            "amoled_backdrop_theme",
            "amoled_backdrop_theme",
            "lp_amoled_backdrop_theme",
            null,
            false,
            Section.APPEARANCE,
            ToggleMode.LIVE,
            "ic_moon_stars",
            true,
            "AMOLED black & custom backdrop theme",
            "Overrides feed & history dynamic backdrop colors live to pitch-black AMOLED or curated dark palettes"
    ),
    CUSTOM_FONT(
            "custom_font",
            "custom_font",
            "lp_custom_font",
            null,
            false,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_text",
            false,
            "Custom system font",
            "Replaces Locket's UI text with a chosen Android system font while preserving all vector icon fonts"
    ),
    BACKGROUND_BLUR(
            "background_blur",
            "display_and_feedback",
            "lp_background_blur",
            "android_background_blur_enabled",
            true,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_moon_stars",
            false,
            "Frosted background blur",
            "Enables frosted glass blur across navigation bars, reply bars, and sheets"
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate",
            "display_and_feedback",
            "lp_high_refresh_rate",
            null,
            true,
            Section.APPEARANCE,
            ToggleMode.LIVE,
            "ic_flash_small",
            true,
            "High refresh rate & fast gallery",
            "Locks Locket's window to the highest display refresh rate (120Hz/90Hz/60Hz) and enables FlashList fast gallery scrolling"
    ),
    DEFAULT_START_TAB(
            "default_start_tab",
            "default_start_tab",
            "lp_default_start_tab",
            "initialRoute",
            true,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_expand_content",
            false,
            "Default start tab",
            "Choose which tab Locket opens on a plain launcher cold start (Camera, History, or Chat)"
    ),
    DISABLE_HAPTICS(
            "disable_haptics",
            "display_and_feedback",
            "lp_disable_haptics",
            "android_haptics_enabled",
            false,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_flash_small",
            false,
            "Disable haptic feedback",
            "Turns off vibration feedback on camera, tabs, and UI buttons"
    ),
    HIDE_UPSELLS(
            "hide_upsells",
            "hide_ui_clutter",
            "lp_hide_upsells",
            "android_subscribe_gold_button_enabled",
            true,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_sparkle",
            false,
            "Hide upgrade & invite prompts",
            "Hides Gold subscribe buttons, discovery popups, upsells, and referral prompts"
    ),
    HIDE_ROLLCALL_BANNERS(
            "hide_rollcall_banners",
            "hide_ui_clutter",
            "lp_hide_rollcall_banners",
            "android_rollcall_banner_config",
            false,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_block",
            false,
            "Hide Rollcall banners",
            "Hides intrusive Rollcall promo banners on Home and Profile while keeping friends' Rollcall posts"
    ),
    HIDE_HISTORY_FRIEND_CARD(
            "hide_history_friend_card",
            "hide_ui_clutter",
            "lp_hide_history_friend_card",
            "android_history_friend_card_enabled",
            false,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_block",
            false,
            "Hide History friend suggestions",
            "Removes injected friend-suggestion cards in History and dismisses nagging QR & username tips"
    ),

    // ── CAPTIONS (7) ─────────────────────────────────────────────────────────────────────────────

    UNLOCK_OVERLAYS(
            "unlock_overlays",
            "caption_overlays_and_copy",
            "lp_unlock_overlays",
            "android_overlay_items_enabled",
            true,
            Section.CAPTIONS,
            ToggleMode.RESTART,
            "ic_music_note",
            true,
            "Unlock all caption overlays",
            "Enables Music, Weather, Location, Review, Streak & time-locked overlays 24/7, plus Custom caption presets"
    ),
    UNLIMITED_CAPTIONS(
            "unlimited_captions",
            "unlimited_captions",
            "lp_unlimited_captions",
            "MULTILINE_MAX_CHARS",
            true,
            Section.CAPTIONS,
            ToggleMode.RESTART,
            "ic_text",
            false,
            "Unlimited captions",
            "Raises text caption caps (12 lines / 1,000 chars) & shows full captions in History"
    ),
    KEEP_HOLIDAY_CAPTIONS(
            "keep_holiday_captions",
            "caption_overlays_and_copy",
            "lp_keep_holiday_captions",
            "isItemEnabled",
            true,
            Section.CAPTIONS,
            ToggleMode.RESTART,
            "ic_sparkle",
            false,
            "Keep holiday captions",
            "Keeps seasonal and dated Remote Config caption overlays available year-round outside their date window"
    ),
    MUSIC_CAPTION(
            "music_caption",
            "caption_overlays_and_copy",
            "lp_music_caption",
            "android_music_caption_send_enabled",
            true,
            Section.CAPTIONS,
            ToggleMode.RESTART,
            "ic_music_note",
            false,
            "Music caption (Now Playing)",
            "Brings back the iOS-gated Now Playing music caption card in the Android caption picker"
    ),
    FIX_WEATHER_LOCATION_OVERLAYS(
            "fix_weather_location_overlays",
            "fix_weather_location_overlays",
            "lp_fix_weather_location_overlays",
            "android_location_caption_recaptcha_enabled",
            true,
            Section.CAPTIONS,
            ToggleMode.LIVE,
            "ic_moon_stars",
            true,
            "Fix Weather & Location overlays",
            "Restores live Weather (MET Norway / wttr.in / Open-Meteo) & Location search (OSM) broken by App Check"
    ),
    WEATHER_LOCATION_SPOOFER(
            "weather_location_spoofer",
            "fix_weather_location_overlays",
            "lp_weather_location_spoofer",
            null,
            false,
            Section.CAPTIONS,
            ToggleMode.LIVE,
            "ic_search",
            true,
            "Weather & location overlay spoofer",
            "Inject custom temperature, weather condition, day/night & city names into Locket's live Weather & Location overlays"
    ),
    COPY_TEXT(
            "copy_text",
            "caption_overlays_and_copy",
            "lp_copy_text",
            "getBodyText",
            true,
            Section.CAPTIONS,
            ToggleMode.LIVE,
            "ic_copy_link",
            false,
            "Long-press copy captions",
            "Long-press any moment caption to copy it live, and copy group moment captions from the chat menu"
    ),

    // ── CAMERA & MEDIA (28) ──────────────────────────────────────────────────────────────────────

    HIGH_QUALITY_MEDIA(
            "high_quality_media",
            "high_quality_media",
            "lp_hq_media",
            "android_use_thumbnails_in_timeline",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_photo_library",
            true,
            "High-quality media",
            "High-res photo uploads (92%, 1440px+), 1080p video recording, and full-res History"
    ),
    VIDEO_UPLOAD(
            "video_upload",
            "video_toolkit",
            null,
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.PATCH_TIME,
            "ic_videocam",
            false,
            "Upload videos from camera roll",
            "Gallery video picker with original audio preserved — adjust max file size below"
    ),
    VIDEO_PASSTHROUGH(
            "video_passthrough",
            "video_toolkit",
            "lp_video_passthrough",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_videocam",
            false,
            "Lossless square video passthrough",
            "Uploads already-compatible square videos without re-compressing them, keeping original quality and faster sends"
    ),
    VIDEO_PLAYBACK_CONTROL(
            "video_playback_control",
            "video_playback_control",
            "lp_video_playback_control",
            "videoPlaybackEnabled",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_videocam",
            false,
            "Video autoplay & data saver",
            "Play full-screen videos with sound, bottom-right mute toggle, tap-to-play/pause, and autoplay / data-saver controls"
    ),
    NO_CROP_GALLERY_FIT(
            "no_crop_gallery_fit",
            "no_crop_gallery_fit",
            "lp_no_crop_gallery_fit",
            null,
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_photo_library",
            false,
            "No-Crop photos & videos",
            "Keeps full portrait/landscape gallery photos & uploaded videos uncropped inside a 1:1 blur, Polaroid, or letterbox frame"
    ),
    SAVE_MOMENTS(
            "save_moments",
            "moment_save_share",
            "lp_save_moments",
            "android_history_share_config",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_save",
            false,
            "Save & share any moment",
            "Unlocks Save & Share on friends' or celebrity moments even when sharing is restricted, exports video Moments as clean MP4 files instead of watermarked photos, and removes TikTok watermarks from Monthly Rewind exports"
    ),
    REMOVE_WATERMARKS(
            "remove_watermarks",
            "moment_save_share",
            "lp_remove_watermarks",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_locket_watermark",
            false,
            "Remove share watermarks",
            "Strips Locket overlays when sharing images — takes effect immediately"
    ),
    AUTO_SAVE_SENT_MOMENTS(
            "auto_save_sent_moments",
            "auto_save_sent_moments",
            "lp_auto_save_sent_moments",
            null,
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_save",
            true,
            "Auto-save sent moments",
            "Automatically saves a clean copy of every photo & video Moment you send directly to DCIM/Locket"
    ),
    BULK_SAVE_MOMENTS(
            "bulk_save_moments",
            "moment_save_share",
            "lp_bulk_save_moments",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_save",
            true,
            "Bulk save moments",
            "Batch-download loaded photos and videos in full quality to DCIM/Locket with optional VIP friends incoming auto-save"
    ),
    FAST_CAMERA(
            "fast_camera",
            "camera_capture_stability",
            "lp_fast_camera",
            "take_photo_api_levels",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_photo_camera",
            true,
            "Faster camera shutter",
            "Uses quick preview snapshot on Android 14+ (trades HDR/low-light quality for speed)"
    ),
    FASTER_PHOTO_FALLBACK(
            "faster_photo_fallback",
            "camera_capture_stability",
            "lp_faster_photo_fallback",
            "qualityPrioritization",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_flash_small",
            false,
            "Faster photo fallback & JPEG quality",
            "Switches VisionCamera fallback to speed-first ZSL capture and lets you tune live camera JPEG quality (60–100%)"
    ),
    CAP_CAMERA_PHOTO_RESOLUTION(
            "cap_camera_photo_resolution",
            "camera_capture_stability",
            "lp_cap_camera_photo_resolution",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.PATCH_TIME,
            "ic_photo_camera",
            false,
            "Cap camera photo resolution",
            "Caps VisionCamera's default fallback from 12MP UHD_4_3 down to 1440x1920 FHD_4_3 for ~4x faster photo capture"
    ),
    FORCE_JPEG_UPLOADS(
            "force_jpeg_uploads",
            "high_quality_media",
            "lp_force_jpeg_uploads",
            "android_upload_use_webp_thumbnail",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_photo_library",
            false,
            "Force crisp JPEG uploads",
            "Uploads sharper full-quality JPEG photos instead of down-converted WebP thumbnails, matching iOS"
    ),
    SMOOTH_CAMERA_RENDER(
            "smooth_camera_render",
            "camera_capture_stability",
            null,
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.PATCH_TIME,
            "ic_photo_camera",
            false,
            "Smooth camera UI render",
            "Reduces camera viewfinder stutter by moving capture config updates off the main UI render path"
    ),
    PREVENT_DOUBLE_SHUTTER(
            "prevent_double_shutter",
            "camera_capture_stability",
            "lp_prevent_double_shutter",
            "Camera is not ready for a snapshot",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_photo_camera",
            false,
            "Prevent double shutter firing",
            "Only triggers full-photo fallback when preview snapshot had no camera frame"
    ),
    DEFAULT_BACK_CAMERA(
            "default_back_camera",
            "camera_viewfinder_defaults",
            "lp_default_back_camera",
            "cameraPosition",
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_camera_flip",
            false,
            "Default back camera",
            "Starts main camera on the rear lens instead of the front selfie camera"
    ),
    UNMIRROR_SELFIE(
            "unmirror_selfie",
            "camera_viewfinder_defaults",
            "lp_unmirror_selfie",
            "is_mirrored",
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_flip_24",
            false,
            "Unmirror front camera",
            "Flips front-camera selfies horizontally on preview & upload"
    ),
    CAMERA_ORIENTATION_ROTATION(
            "camera_orientation_rotation",
            "camera_viewfinder_defaults",
            "lp_camera_orientation_rotation",
            "android_orientation_rotation_enabled",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_camera_flip",
            false,
            "Camera orientation rotation",
            "Unlocks automatic camera control rotation and landscape orientation handling when tilted"
    ),
    CAMERA_ROLL_HOME_PREVIEW(
            "camera_roll_home_preview",
            "camera_viewfinder_defaults",
            "lp_camera_roll_home_preview",
            "android_camera_roll_home_preview",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_photo_library",
            false,
            "Force camera roll home preview",
            "Forces the live Camera Roll thumbnail preview on the home camera even if Remote Config disables it"
    ),
    CAMERA_GRID_OVERLAY(
            "camera_grid_overlay",
            "camera_grid_overlay",
            "lp_camera_grid",
            null,
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_add_box",
            false,
            "Camera grid overlay",
            "Draws a composition grid & quick toggle button on the viewfinder — never appears in photos"
    ),
    ZOOM_TAP_STOPS(
            "zoom_tap_stops",
            "zoom_tap_stops",
            "lp_zoom_tap_stops",
            "neutralZoom",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_expand_content",
            false,
            "Extended zoom tap stops",
            "Customize the zoom pill stop cycle (e.g. 0.5× · 1× · 3× or 0.5× · 1× · 2× · 3×)"
    ),
    VOLUME_ZOOM_AND_TIMER(
            "volume_zoom_and_timer",
            "volume_zoom_and_timer",
            "lp_volume_zoom_timer",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_photo_camera",
            false,
            "Volume zoom & self-timer",
            "Customize camera volume keys (Stock shutter, zoom stops, smooth zoom, or system volume) and add a 1–60 s capture countdown"
    ),
    CAMERA_EXPOSURE_FOCUS(
            "camera_exposure_focus",
            "camera_exposure_focus",
            "lp_camera_exposure_focus",
            null,
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_photo_camera",
            true,
            "Pro exposure (EV) & focus ring",
            "Hardware EV exposure compensation (-2.0..+2.0 EV), viewfinder EV button & animated golden tap-to-focus reticle"
    ),
    SELFIE_SCREEN_FLASH(
            "selfie_screen_flash",
            "selfie_screen_flash",
            "lp_selfie_screen_flash",
            "HomeFauxFlash",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_flash_small",
            true,
            "Selfie screen-flash boost",
            "Boosts display brightness to 100% during front-camera flash and lets you customize the softbox color tone"
    ),
    ALWAYS_ON_TORCH(
            "always_on_torch",
            "always_on_torch",
            "lp_always_on_torch",
            "torchMode",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_flash_small",
            true,
            "Always-on flash (hold icon)",
            "Hold the flash icon on the back camera for continuous LED torch, or on the front camera for 100% screen brightness boost"
    ),
    FORCE_SILENT_SHUTTER(
            "force_silent_shutter",
            "force_silent_shutter",
            "lp_force_silent_shutter",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_mute",
            false,
            "Force-silent shutter",
            "Suppresses camera shutter sound even under shutterSound=\"on\" overrides or JP/KR regional defaults"
    ),
    MICROPHONE_AUDIO(
            "microphone_audio",
            "microphone_audio",
            "lp_microphone_audio",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "abc_ic_voice_search_api_material",
            true,
            "Microphone toggle",
            "Record videos with microphone audio & add a live mic button to the camera drawer"
    ),
    UNLOCK_QR_CODE(
            "unlock_qr_code",
            "unlock_qr_code",
            "lp_unlock_qr_code",
            "android_qr_code_config",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_qr_code",
            true,
            "Unlock QR code & scanner",
            "Enables the 3D gyroscope QR profile card and in-app camera QR friend scanner"
    ),
    REMEMBER_RECIPIENTS(
            "remember_recipients",
            "composer_safety_recipients",
            "lp_remember_recipients",
            "selectedUsers",
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_save",
            true,
            "Remember recipients & presets",
            "Auto-selects your last-used recipients or a saved friend preset after capture"
    ),
    CONFIRM_BEFORE_SEND(
            "confirm_before_send",
            "composer_safety_recipients",
            "lp_confirm_before_send",
            "confirmation",
            false,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_shield_verified",
            true,
            "Confirm before sending",
            "Requires a second tap within 3 seconds before sending a moment"
    ),
    SHARE_TO_LOCKET(
            "share_to_locket",
            "share_to_locket",
            "lp_share_to_locket",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_photo_library",
            true,
            "Share to Locket",
            "Receive photos & videos directly from Android's Share sheet into Locket's post-capture composer"
    ),

    // ── FEED & PRIVACY (22) ──────────────────────────────────────────────────────────────────────

    GHOST_MODE(
            "ghost_mode",
            "ghost_mode",
            "lp_ghost_mode",
            null,
            false,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_eye_slash",
            true,
            "Ghost mode",
            "Hide read/viewed receipts on Locket moments & Chat (with manual eye icons) and react without marking moments as viewed"
    ),
    UNSEND_DELETE(
            "unsend_delete",
            "unsend_delete",
            "lp_unsend_delete",
            "android_unsend_message_enabled",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_delete",
            true,
            "Unsend & delete",
            "Unlocks Group Chat unsend, removes the 24h DM unsend limit, and enables deleting any moment"
    ),
    ANTI_UNSEND(
            "anti_unsend",
            "anti_unsend",
            "lp_anti_unsend",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_eye_slash",
            true,
            "Anti-unsend & keep deleted Lockets",
            "Keeps retracted DM & Group Chat messages and deleted Locket moments (with a Deleted badge)"
    ),
    APP_CHAT_LOCK(
            "app_chat_lock",
            "app_chat_lock",
            "lp_app_chat_lock",
            null,
            false,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_shield_locked",
            true,
            "App & chat biometric lock",
            "Locks Locket and/or Chat behind fingerprint, face, or device PIN with a recents privacy shield"
    ),
    NOTIFICATION_PRIVACY_SHIELD(
            "notification_privacy_shield",
            "notification_privacy_shield",
            "lp_notification_privacy_shield",
            null,
            false,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_shield_locked",
            true,
            "Notification privacy shield",
            "Masks sender names, DM text, and preview photos on lockscreen or all push notifications live"
    ),
    RECENTS_PRIVACY_SHIELD(
            "recents_privacy_shield",
            "settings_menu",
            "lp_recents_privacy_shield",
            null,
            false,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_eye_slash",
            false,
            "Hide Locket in Recents",
            "Blanks Locket's preview card in the App Switcher without requiring biometric lock or breaking screenshots"
    ),
    SCREENSHOT_PRIVACY(
            "screenshot_privacy",
            "screenshot_privacy",
            "lp_screenshot_privacy",
            "captureScreenshot",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_no_photography",
            false,
            "Screenshot & recording privacy",
            "Stops Locket from detecting screenshots or blanking screen recordings and blocks automatic UI crash captures"
    ),
    LOCAL_FRIEND_MUTE(
            "local_friend_mute",
            "friend_mute",
            "lp_local_friend_mute",
            "toggleFriendHidden",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_eye_slash",
            false,
            "Local friend feed mute",
            "Hide chosen friends' moments from History and Catch Up locally without unadding or notifying them"
    ),
    FRIEND_NOTIF_MUTE(
            "friend_notif_mute",
            "friend_mute",
            "lp_friend_notif_mute",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_notifications",
            false,
            "Per-friend notification mute",
            "Silence push notifications from chosen friends live while optionally keeping their 1-on-1 DMs"
    ),
    CHAT_EXPORT(
            "chat_export",
            "chat_export",
            "lp_chat_export",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_message_bubble",
            false,
            "Chat conversation export",
            "Export 1-on-1 DMs (including kept unsent messages) and Group Chats to formatted .txt or .json"
    ),
    FULL_RES_AVATAR_SAVE(
            "full_res_avatar_save",
            "full_res_avatar_save",
            "lp_full_res_avatar_save",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_save",
            false,
            "Full-res avatar viewer & save",
            "Long-press any profile avatar to preview in full resolution and save to your gallery"
    ),
    UNLOCK_CATCH_UP(
            "unlock_catch_up",
            "history_feed_and_reactions",
            "lp_unlock_catch_up",
            "android_catch_up_enabled",
            false,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_expand_content",
            true,
            "Unlock Catch Up deck",
            "Enables Locket's swipeable Catch Up stack for missed moments & Settings preview"
    ),
    MONTHLY_REWIND_247(
            "monthly_rewind_247",
            "history_feed_and_reactions",
            "lp_monthly_rewind_247",
            "widget_rewind_monthly_schedule",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_videocam",
            true,
            "Monthly Rewind 24/7",
            "Unlocks Locket's Monthly Rewind video recap every day of the month instead of a 2-day end-of-month window"
    ),
    CUSTOM_QUICK_REACTIONS(
            "custom_quick_reactions",
            "custom_quick_reactions",
            "lp_custom_reactions",
            "quick_reaction_params",
            false,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_reactions",
            false,
            "Custom quick reactions",
            "Replaces the default Moment reaction bar with your custom emojis"
    ),
    EXACT_TIMESTAMPS(
            "exact_timestamps",
            "history_feed_and_reactions",
            "lp_exact_timestamps",
            "createdAtString",
            false,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_clock_black_24dp",
            false,
            "Exact timestamps",
            "Shows exact clock times & dates on History, Catch Up, and chat messages"
    ),
    FIX_HISTORY_REACTIONS(
            "fix_history_reactions",
            "history_feed_and_reactions",
            null,
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.PATCH_TIME,
            "ic_heart",
            false,
            "Fix reactions in History",
            "Fixes broken History reactions and keeps emoji rain visible even when Android animations are off — baked at patch time"
    ),
    DOUBLE_TAP_QUICK_REACT(
            "double_tap_quick_react",
            "history_feed_and_reactions",
            "lp_double_tap_quick_react",
            "doubleTap",
            false,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_heart",
            true,
            "Double-tap to quick-react",
            "Double-tap any History photo or video to instantly send your chosen reaction emoji"
    ),
    USERNAME_IN_FRIEND_LISTS(
            "username_in_friend_lists",
            "username_in_friend_lists",
            "lp_username_in_friend_lists",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.PATCH_TIME,
            "ic_search",
            false,
            "Show usernames in friend lists",
            "Always displays @username under display names in search results and friend suggestions — baked at patch time"
    ),
    ACCOUNT_EXPORT_LINK(
            "account_export_link",
            "account_export_link",
            "lp_account_export_link",
            "android_user_data_export_enabled",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_copy_link",
            false,
            "Account export & copy link",
            "Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link"
    ),
    REMOVE_ADS(
            "remove_ads",
            "remove_ads",
            "lp_remove_ads",
            "android_history_ads_enabled",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_block",
            false,
            "Remove ads",
            "Disables History feed ads, ad reporting, eligibility gates, and Nimbus SDK startup"
    ),
    DISABLE_TRACKING(
            "disable_tracking",
            "disable_tracking",
            "lp_disable_tracking",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_shield_locked",
            false,
            "Disable tracking & analytics",
            "Toggles native SDK telemetry & Promise hooks live (manifest & JS flags stay disabled)"
    ),
    BYPASS_UPDATES(
            "bypass_updates",
            "bypass_updates",
            "lp_bypass_updates",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_shield_verified",
            false,
            "Bypass forced updates",
            "Toggles native Play in-app update flows live (JS update/review prompts stay bypassed)"
    ),

    // ── WIDGETS & SYSTEM (6) ─────────────────────────────────────────────────────────────────────

    WIDGET_CONTROL(
            "widget_control",
            "widget_control",
            "lp_widget_control",
            null,
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.LIVE,
            "ic_widget_preview_static",
            false,
            "Widget refresh control",
            "Adjust home-screen widget refresh interval, pause polling, or stealth-open to camera"
    ),
    CLEAN_MINIMAL_WIDGET(
            "clean_minimal_widget",
            "clean_minimal_widget",
            "lp_clean_minimal_widget",
            null,
            false,
            Section.WIDGETS_SYSTEM,
            ToggleMode.LIVE,
            "ic_widget_preview_static",
            true,
            "Minimalist home-screen widget",
            "Hide captions, sender avatar, unread/streak badges, or frame borders on your Locket widget live"
    ),
    STREAK_NUDGE_SILENCER(
            "streak_nudge_silencer",
            "streak_nudge_silencer",
            "lp_streak_nudge_silencer",
            "streak_count",
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.LIVE,
            "ic_notifications",
            false,
            "Streak & nudge silencer",
            "Unlocks Locket's Notifications sheet and silences daily streak reminders & Rollcall prompts live"
    ),
    BYPASS_RECAPTCHA_GATES(
            "bypass_recaptcha_gates",
            "bypass_recaptcha_gates",
            "lp_bypass_recaptcha_gates",
            "android_friending_recaptcha_enabled",
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.RESTART,
            "ic_shield_verified",
            false,
            "Bypass remaining reCAPTCHA gates",
            "Skips broken CAPTCHA verification popups when adding friends, joining groups, picking usernames, exporting data, or signing up"
    ),
    KEEP_SCREEN_AWAKE(
            "keep_screen_awake",
            "settings_menu",
            "lp_keep_screen_awake",
            null,
            false,
            Section.WIDGETS_SYSTEM,
            ToggleMode.LIVE,
            "ic_moon_stars",
            false,
            "Keep screen awake",
            "Prevents the screen from dimming or turning off while Locket is open"
    ),
    REMOTE_CONFIG_EXPLORER(
            "remote_config_explorer",
            "remote_config_explorer",
            "lp_remote_config_explorer",
            null,
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.LIVE,
            "ic_admin_panel_settings",
            true,
            "Remote Config overrides",
            "Apply local Firebase Remote Config overrides (live for native, restart for JS)"
    ),
    USERNAME_LOOKUP_BYPASS(
            "username_lookup_bypass",
            "username_lookup_bypass",
            "lp_username_lookup_bypass",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_search",
            true,
            "Bypass Play Integrity for username search",
            "Restores @username friend search on patched builds when Google Play Integrity is unavailable"
    ),
    SHOW_EMAIL_LOGIN(
            "show_email_login",
            "show_email_login",
            "lp_show_email_login",
            "android_auth_config",
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.RESTART,
            "ic_shield_verified",
            false,
            "Always show email sign-in",
            "Keeps email sign-in & sign-up visible even if Remote Config switches to phone-only"
    ),
    ALWAYS_SHOW_ZOOM_BUTTON(
            "always_show_zoom_button",
            "zoom_tap_stops",
            "lp_always_show_zoom_button",
            "minZoom",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_photo_camera",
            false,
            "Always show camera zoom button",
            "Displays the camera zoom pill even on phones without an ultra-wide lens"
    ),
    PRIVACY_EXIF_SCRUBBER(
            "privacy_exif_scrubber",
            "privacy_exif_scrubber",
            "lp_privacy_exif_scrubber",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_shield_verified",
            true,
            "Privacy EXIF & GPS scrubber",
            "Losslessly strips GPS coordinates, serials & comments from JPEG uploads before sending"
    ),
    DISABLE_PLAY_STORE_UPDATES(
            "disable_play_store_updates",
            "disable_play_store_updates",
            null,
            null,
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.PATCH_TIME,
            "ic_shield_verified",
            false,
            "Disable Play Store auto-updates",
            "Prevents Play Store from overwriting this patched build while still reporting the real Locket version inside the app"
    ),
    MUSIC_CAPTION_SPOOFER(
            "music_caption_spoofer",
            "music_caption_spoofer",
            "lp_music_caption_spoofer",
            null,
            true,
            Section.CAPTIONS,
            ToggleMode.LIVE,
            "ic_music_note",
            true,
            "Now Playing Music spoofer",
            "Live YouTube Music / Spotify / SoundCloud auto-sync with HD cover art & 30s previews, or custom spoofed tracks"
    ),
    POLL_STREAK_ZODIAC_CAPTIONS(
            "poll_streak_zodiac_captions",
            "caption_overlays_and_copy",
            "lp_poll_streak_zodiac_captions",
            "star_sign",
            true,
            Section.CAPTIONS,
            ToggleMode.RESTART,
            "ic_sparkle",
            true,
            "Poll, Streak & 12-Zodiac captions",
            "Unlocks hidden Poll, Live Streak & Zodiac Star Sign captions with year-round sign picker"
    ),
    HISTORY_SPEED_BOOST(
            "history_speed_boost",
            "history_speed_boost",
            "lp_history_speed_boost",
            "android_history_manager_v4_page_size",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_sparkle",
            true,
            "History speed & cache boost",
            "Speeds up History & thumbnail loading with faster parallel downloads, larger offline photo cache, and zero integrity stalls"
    ),
    VIDEO_SPEED_AND_MUTE(
            "video_speed_and_mute",
            "video_toolkit",
            "lp_video_speed_and_mute",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_videocam",
            true,
            "Video speed & mute export",
            "Adjust recorded or gallery video playback speed (0.5x–2.0x) or remove audio cleanly before sending"
    ),
    QUICK_TILE_SHORTCUTS(
            "quick_tile_shortcuts",
            "quick_tile_shortcuts",
            "lp_quick_tile_shortcuts",
            null,
            true,
            Section.WIDGETS_SYSTEM,
            ToggleMode.LIVE,
            "ic_sparkle",
            true,
            "Quick Settings tile & shortcuts",
            "Status-shade 'Locket Snap' tile & 4 app-icon shortcuts (Camera, History, Chat, Settings)"
    ),
    MOMENT_DRAFTS(
            "moment_drafts",
            "moment_drafts",
            "lp_moment_drafts",
            "createDraft",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_save",
            true,
            "Moment drafts",
            "Save captured photos & videos as local drafts with a post-capture DRAFT button, preview badge, and viewfinder launcher"
    ),
    COVER_SCREEN_LAYOUT(
            "cover_screen_layout",
            "cover_screen_layout",
            "lp_cover_screen_layout",
            "screenLayout",
            true,
            Section.APPEARANCE,
            ToggleMode.RESTART,
            "ic_expand_content",
            true,
            "Cover screen & Z Flip layout",
            "Adapts Home camera, Post-Capture, and History for Z Flip / Razr cover screens with Split Studio & Compact Vertical layouts and live fold/unfold"
    ),
    UNLOCK_GROUPS_ROLLCALL(
            "unlock_groups_rollcall",
            "unlock_groups_rollcall",
            "lp_unlock_groups_rollcall",
            "android_rollcall_enabled",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_sparkle",
            true,
            "Unlock Groups, Rollcall & Birthday",
            "Unlocks Groups chat & creation, Rollcall, Birthday profile frame & higher group/friend caps"
    ),
    HISTORY_SEARCH_FILTER(
            "history_search_filter",
            "history_search_and_bookmarks",
            "lp_history_search_filter",
            "filteredHistory",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_search",
            true,
            "History search & filters",
            "Search History captions & overlay text and filter by media type, date range, or bookmarks"
    ),
    BOOKMARKS_VAULT(
            "bookmarks_vault",
            "history_search_and_bookmarks",
            "lp_bookmarks_vault",
            "bookmark",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_heart",
            true,
            "Bookmarks & favorites vault",
            "Bookmark any History moment from its menu with offline cached photo & video backup"
    );

    public enum Section {
        APPEARANCE("APPEARANCE"),
        CAPTIONS("CAPTIONS"),
        CAMERA_MEDIA("CAMERA & MEDIA"),
        FEED_PRIVACY("FEED & PRIVACY"),
        WIDGETS_SYSTEM("WIDGETS & SYSTEM");

        public final String header;

        Section(String header) {
            this.header = header;
        }
    }

    public enum ToggleMode {
        LIVE("LIVE", LocketTheme.COLOR_LIVE_BG, LocketTheme.COLOR_LIVE_TEXT, false),
        RESTART("RESTART", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD, true),
        PATCH_TIME("PATCH-TIME", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE_60, false);

        public final String label;
        public final int bgColor;
        public final int textColor;
        public final boolean needsRestart;

        ToggleMode(String label, int bgColor, int textColor, boolean needsRestart) {
            this.label = label;
            this.bgColor = bgColor;
            this.textColor = textColor;
            this.needsRestart = needsRestart;
        }
    }

    private static final Map<String, LocketPatchFeature> BY_ID;

    static {
        Map<String, LocketPatchFeature> map = new HashMap<>();
        for (LocketPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    public final String id;
    public final String patchGroup;
    public final String prefKey;
    public final String runtimeConfigKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final ToggleMode mode;
    public final String iconDrawable;
    public final boolean goldAccent;
    public final String title;
    public final String subtitle;

    LocketPatchFeature(
            String id,
            String patchGroup,
            String prefKey,
            String runtimeConfigKey,
            boolean defaultEnabled,
            Section section,
            ToggleMode mode,
            String iconDrawable,
            boolean goldAccent,
            String title,
            String subtitle
    ) {
        this.id = id;
        this.patchGroup = patchGroup;
        this.prefKey = prefKey;
        this.runtimeConfigKey = runtimeConfigKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.mode = mode;
        this.iconDrawable = iconDrawable;
        this.goldAccent = goldAccent;
        this.title = title;
        this.subtitle = subtitle;
    }

    public boolean isToggleable() {
        return prefKey != null && mode != ToggleMode.PATCH_TIME;
    }

    public static LocketPatchFeature fromId(String id) {
        return id == null ? null : BY_ID.get(id);
    }
}
