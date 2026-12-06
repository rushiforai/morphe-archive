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

    UNLOCK_GOLD(
            "unlock_gold",
            "unlock_gold",
            "lp_unlock_gold",
            "android_gold_subscription_override",
            true,
            Section.GOLD_APPEARANCE,
            ToggleMode.RESTART,
            "ic_gold_heart",
            true,
            "Unlock Gold",
            "Client-side Gold features, custom icon/frame persistence & Year of the Horse icon"
    ),
    GOLD_RING(
            "gold_ring",
            "gold_ring_badge",
            "lp_gold_ring",
            "withBorderInGold",
            true,
            Section.GOLD_APPEARANCE,
            ToggleMode.RESTART,
            "ic_sparkle",
            true,
            "Gold avatar ring",
            "Draws Locket's gold #FFB800 ring around avatars locally (preserves custom ring colors)"
    ),
    GOLD_BADGE(
            "gold_badge",
            "gold_ring_badge",
            "lp_gold_badge",
            "gold_badge_enabled",
            false,
            Section.GOLD_APPEARANCE,
            ToggleMode.RESTART,
            "ic_heart",
            true,
            "Gold heart badge",
            "Shows the Gold heart badge on your own Lockets & profile only (friends stay stock)"
    ),
    BACKGROUND_BLUR(
            "background_blur",
            "background_blur",
            "lp_background_blur",
            "android_background_blur_enabled",
            true,
            Section.GOLD_APPEARANCE,
            ToggleMode.RESTART,
            "ic_moon_stars",
            false,
            "Frosted background blur",
            "Enables frosted glass blur across navigation bars, reply bars, and sheets"
    ),
    DISABLE_HAPTICS(
            "disable_haptics",
            "disable_haptics",
            "lp_disable_haptics",
            "android_haptics_enabled",
            false,
            Section.GOLD_APPEARANCE,
            ToggleMode.RESTART,
            "ic_flash_small",
            false,
            "Disable haptic feedback",
            "Turns off vibration feedback on camera, tabs, and UI buttons"
    ),
    FAST_CAMERA(
            "fast_camera",
            "fast_camera",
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
    REMOVE_WATERMARKS(
            "remove_watermarks",
            "remove_watermarks",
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
    VIDEO_UPLOAD(
            "video_upload",
            "video_upload",
            null,
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.PATCH_TIME,
            "ic_videocam",
            false,
            "Upload videos from camera roll",
            "Gallery video picker — adjust max file size below"
    ),
    DEFAULT_BACK_CAMERA(
            "default_back_camera",
            "default_back_camera",
            "lp_default_back_camera",
            "cameraPosition",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_camera_flip",
            false,
            "Default back camera",
            "Starts main camera on the rear lens instead of the front selfie camera"
    ),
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
    UNLOCK_OVERLAYS(
            "unlock_overlays",
            "unlock_overlays",
            "lp_unlock_overlays",
            "android_overlay_items_enabled",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_music_note",
            true,
            "Unlock all caption overlays",
            "Enables Music, Weather, Location, Review, Streak & time-locked overlays 24/7"
    ),
    SAVE_MOMENTS(
            "save_moments",
            "save_moments",
            "lp_save_moments",
            "android_history_share_config",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_save",
            false,
            "Save & share any moment",
            "Unlocks sharing restricted moments, shares raw video Memories & removes Rewind watermarks"
    ),
    UNLIMITED_CAPTIONS(
            "unlimited_captions",
            "unlimited_captions",
            "lp_unlimited_captions",
            "MULTILINE_MAX_CHARS",
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.RESTART,
            "ic_text",
            false,
            "Unlimited captions",
            "Raises text caption caps (12 lines / 1,000 chars) & shows full captions in History"
    ),
    UNMIRROR_SELFIE(
            "unmirror_selfie",
            "unmirror_selfie",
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
    VIDEO_PASSTHROUGH(
            "video_passthrough",
            "video_passthrough",
            "lp_video_passthrough",
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.LIVE,
            "ic_videocam",
            false,
            "Lossless square video passthrough",
            "Skips Media3 re-encoding when a video already matches target square dimensions & size limit"
    ),
    SMOOTH_CAMERA_RENDER(
            "smooth_camera_render",
            "smooth_camera_render",
            null,
            null,
            true,
            Section.CAMERA_MEDIA,
            ToggleMode.PATCH_TIME,
            "ic_photo_camera",
            false,
            "Smooth camera UI render",
            "Moves CameraConfig capture overrides off the synchronous JS render thread"
    ),
    PREVENT_DOUBLE_SHUTTER(
            "prevent_double_shutter",
            "prevent_double_shutter",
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
            "Use volume keys to zoom (or restore stock shutter / system volume) and add a 1–60 s capture countdown"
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
    GHOST_MODE(
            "ghost_mode",
            "ghost_mode",
            "lp_ghost_mode",
            "android_mark_moment_as_viewed",
            false,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_eye_slash",
            true,
            "Ghost mode",
            "Prevents Locket from marking viewed History moments as seen and adds a manual mark-as-viewed icon"
    ),
    CHAT_GHOST_MODE(
            "chat_ghost_mode",
            "chat_ghost_mode",
            "lp_chat_ghost_mode",
            "read_receipts",
            false,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_message_bubble",
            true,
            "Chat ghost mode",
            "Suppresses DM & group read receipts (keeps local badge clearing) and adds a manual mark-as-read icon"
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
            "deletedMessageUids",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_eye_slash",
            true,
            "Anti-unsend (keep retracted messages)",
            "Keeps DM and Group Chat messages when the other person unsends them (with restart persistence & auto-delete)"
    ),
    COPY_TEXT(
            "copy_text",
            "copy_text",
            "lp_copy_text",
            "getBodyText",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_copy_link",
            false,
            "Long-press copy captions",
            "Long-press any moment caption to copy it live, and copy group moment captions from the chat menu"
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
            "unlock_catch_up",
            "lp_unlock_catch_up",
            "android_catch_up_enabled",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_expand_content",
            true,
            "Unlock Catch Up deck",
            "Enables Locket's swipeable Catch Up stack for missed moments & Settings preview"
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
    SCREENSHOT_PRIVACY(
            "screenshot_privacy",
            "screenshot_privacy",
            "lp_screenshot_privacy",
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.LIVE,
            "ic_no_photography",
            false,
            "Screenshot & recording privacy",
            "Blocks Android 14+ screenshot callbacks, FLAG_SECURE & Sentry UI bitmap capture"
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
    HIDE_UPSELLS(
            "hide_upsells",
            "hide_upsells",
            "lp_hide_upsells",
            "android_subscribe_gold_button_enabled",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_sparkle",
            false,
            "Hide upgrade & invite prompts",
            "Hides Gold subscribe buttons, discovery popups, upsells, and referral prompts"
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
    FIX_HISTORY_REACTIONS(
            "fix_history_reactions",
            "fix_history_reactions",
            null,
            null,
            true,
            Section.FEED_PRIVACY,
            ToggleMode.PATCH_TIME,
            "ic_heart",
            false,
            "Fix reactions in History",
            "Adds from_memory: true to History reactions — baked at patch time"
    ),
    EXACT_TIMESTAMPS(
            "exact_timestamps",
            "exact_timestamps",
            "lp_exact_timestamps",
            "createdAtString",
            true,
            Section.FEED_PRIVACY,
            ToggleMode.RESTART,
            "ic_clock_black_24dp",
            false,
            "Exact timestamps",
            "Shows exact clock times & dates on History, Catch Up, and chat messages"
    ),
    REMOTE_CONFIG_EXPLORER(
            "remote_config_explorer",
            "remote_config_explorer",
            "lp_remote_config_explorer",
            null,
            true,
            Section.SYSTEM_TOOLS,
            ToggleMode.LIVE,
            "ic_admin_panel_settings",
            true,
            "Remote Config overrides",
            "Apply local Firebase Remote Config overrides (live for native, restart for JS)"
    ),
    WIDGET_CONTROL(
            "widget_control",
            "widget_control",
            "lp_widget_control",
            null,
            true,
            Section.SYSTEM_TOOLS,
            ToggleMode.LIVE,
            "ic_widget_preview_static",
            false,
            "Widget refresh control",
            "Adjust home-screen widget refresh interval, pause polling, or stealth-open to camera"
    ),
    STREAK_NUDGE_SILENCER(
            "streak_nudge_silencer",
            "streak_nudge_silencer",
            "lp_streak_nudge_silencer",
            "streak_count",
            true,
            Section.SYSTEM_TOOLS,
            ToggleMode.LIVE,
            "ic_notifications",
            false,
            "Streak & nudge silencer",
            "Unlocks Locket's Notifications sheet and silences daily streak reminders & Rollcall prompts live"
    );

    public enum Section {
        GOLD_APPEARANCE("GOLD & APPEARANCE"),
        CAMERA_MEDIA("CAMERA & MEDIA"),
        FEED_PRIVACY("FEED & PRIVACY"),
        SYSTEM_TOOLS("WIDGETS & TOOLS");

        public final String header;

        Section(String header) {
            this.header = header;
        }
    }

    public enum ToggleMode {
        LIVE("LIVE", LocketTheme.COLOR_LIVE_BG, LocketTheme.COLOR_LIVE_TEXT, false),
        RESTART("RESTART", LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD, true),
        PATCH_TIME("PATCH-TIME", LocketTheme.COLOR_WHITE_08, LocketTheme.COLOR_WHITE_50, false);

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
