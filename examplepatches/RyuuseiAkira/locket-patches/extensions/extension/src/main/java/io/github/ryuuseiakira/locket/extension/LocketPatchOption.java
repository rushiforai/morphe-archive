// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchOption.java
// Java / Android API 26+ / Single-source-of-truth declarative registry for runtime-customizable patch options

package io.github.ryuuseiakira.locket.extension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Declares every in-app customizable patch option, pairing its parent {@link LocketPatchFeature},
 * {@code SharedPreferences} key, Hermes {@code RNFBConfigModule} wire key, value bounds, and UI
 * presets. Kept 1-to-1 with Kotlin {@code PatchOptionId} by {@code ExtensionSyncTest}.
 */
public enum LocketPatchOption {

    HQ_IMAGE_SIZE_PX(
            "hq_image_size_px",
            LocketPatchFeature.HIGH_QUALITY_MEDIA,
            "lp_opt_hq_image_size_px",
            "android_upload_thumbnail_image_size",
            Type.INT_CHOICE,
            1020,
            2160,
            "1440",
            "px",
            "Photo upload size",
            "Max photo resolution sent to Locket (1020–2160 px)",
            new Preset[]{
                    new Preset("1020 px (Stock)", "1020"),
                    new Preset("1440 px (Default)", "1440"),
                    new Preset("1920 px (Full HD)", "1920"),
                    new Preset("2160 px (4K — use <= 92% quality)", "2160"),
            }
    ),
    HQ_IMAGE_QUALITY_PCT(
            "hq_image_quality_pct",
            LocketPatchFeature.HIGH_QUALITY_MEDIA,
            "lp_opt_hq_image_quality_pct",
            "android_upload_thumbnail_image_quality",
            Type.INT_PERCENT_TO_DOUBLE,
            80,
            100,
            "92",
            "%",
            "Photo JPEG quality",
            "JPEG compression quality (80–100%)",
            new Preset[]{
                    new Preset("83% (Stock)", "83"),
                    new Preset("90% (Safe for 2160px / 4K)", "90"),
                    new Preset("92% (Default)", "92"),
                    new Preset("95% (High — 1440px–1920px)", "95"),
                    new Preset("100% (Max — may fail above 1440px)", "100"),
            }
    ),
    HQ_VIDEO_RESOLUTION_PX(
            "hq_video_resolution_px",
            LocketPatchFeature.HIGH_QUALITY_MEDIA,
            "lp_opt_hq_video_resolution_px",
            "android_camera_video_recording",
            Type.INT_CHOICE,
            720,
            2160,
            "1080",
            "p",
            "Video recording resolution",
            "Square camera video recording target (720–2160p)",
            new Preset[]{
                    new Preset("720p (Stock)", "720"),
                    new Preset("1080p (Default)", "1080"),
                    new Preset("1440p (2K)", "1440"),
                    new Preset("2160p (4K)", "2160"),
            }
    ),
    HQ_MAX_RECORDING_SEC(
            "hq_max_recording_sec",
            LocketPatchFeature.HIGH_QUALITY_MEDIA,
            "lp_opt_hq_max_recording_sec",
            "maximumDuration",
            Type.INT_SECONDS_TO_MS,
            3,
            120,
            "15",
            "s",
            "Max recording length",
            "Maximum camera video recording duration (3–120 s)",
            new Preset[]{
                    new Preset("10 s (Stock Gold)", "10"),
                    new Preset("15 s (Default)", "15"),
                    new Preset("30 s", "30"),
                    new Preset("60 s", "60"),
                    new Preset("90 s", "90"),
                    new Preset("120 s", "120"),
            }
    ),
    VIDEO_MAX_SIZE_MIB(
            "video_max_size_mib",
            LocketPatchFeature.VIDEO_UPLOAD,
            "lp_opt_video_max_size_mib",
            "maxSize",
            Type.INT_MIB_TO_BYTES,
            16,
            2047,
            "512",
            "MiB",
            "Max gallery video size",
            "Pre-transcode file-size limit for gallery videos (16–2047 MiB)",
            new Preset[]{
                    new Preset("100 MiB (Stock)", "100"),
                    new Preset("256 MiB", "256"),
                    new Preset("512 MiB (Default)", "512"),
                    new Preset("1024 MiB (1 GiB)", "1024"),
            }
    ),
    CAPTIONS_MAX_LINES(
            "captions_max_lines",
            LocketPatchFeature.UNLIMITED_CAPTIONS,
            "lp_opt_captions_max_lines",
            "MULTILINE_MAX_LINES",
            Type.INT_CHOICE,
            4,
            30,
            "12",
            "lines",
            "Max caption lines",
            "Maximum vertical lines in caption composer (4–30)",
            new Preset[]{
                    new Preset("4 lines (Stock)", "4"),
                    new Preset("8 lines", "8"),
                    new Preset("12 lines (Default)", "12"),
                    new Preset("20 lines", "20"),
            }
    ),
    CAPTIONS_MAX_MULTILINE_CHARS(
            "captions_max_multiline_chars",
            LocketPatchFeature.UNLIMITED_CAPTIONS,
            "lp_opt_captions_max_multiline_chars",
            "maxLength",
            Type.INT_CHOICE,
            200,
            5000,
            "1000",
            "chars",
            "Max multiline characters",
            "Character limit for multiline text captions (200–5000)",
            new Preset[]{
                    new Preset("200 chars (Stock)", "200"),
                    new Preset("500 chars", "500"),
                    new Preset("1000 chars (Default)", "1000"),
                    new Preset("2500 chars", "2500"),
            }
    ),
    CAPTIONS_MAX_SINGLE_LINE_CHARS(
            "captions_max_single_line_chars",
            LocketPatchFeature.UNLIMITED_CAPTIONS,
            "lp_opt_captions_max_single_line_chars",
            "MAX_CHARS",
            Type.INT_CHOICE,
            36,
            1000,
            "240",
            "chars",
            "Max single-line characters",
            "Character limit for single-line overlay captions (36–1000)",
            new Preset[]{
                    new Preset("36 chars (Stock)", "36"),
                    new Preset("120 chars", "120"),
                    new Preset("240 chars (Default)", "240"),
                    new Preset("500 chars", "500"),
            }
    ),
    CAPTIONS_UNCAP_HISTORY(
            "captions_uncap_history",
            LocketPatchFeature.UNLIMITED_CAPTIONS,
            "lp_opt_captions_uncap_history",
            "max_lines",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Show full captions in History",
            "Uncap the 4-line ellipsis truncation on History moment cards",
            new Preset[0]
    ),
    QUICK_REACTIONS_EMOJIS(
            "quick_reactions_emojis",
            LocketPatchFeature.CUSTOM_QUICK_REACTIONS,
            "lp_opt_quick_reactions_emojis",
            "default_reactions",
            Type.EMOJI_TEXT,
            1,
            9,
            "❤️ 🔥 😂 😭 💀",
            "",
            "Reaction emojis",
            "1–9 emojis shown on the Moment quick-reaction bar",
            new Preset[]{
                    new Preset("Classic (❤️ 🔥 😂 😭 💀)", "❤️ 🔥 😂 😭 💀"),
                    new Preset("Warm (❤️ 🥰 ✨ 🔥 😂)", "❤️ 🥰 ✨ 🔥 😂"),
                    new Preset("Hype (🔥 💀 😭 💯 🫶)", "🔥 💀 😭 💯 🫶"),
            }
    ),
    QUICK_REACTIONS_PIN_ORDER(
            "quick_reactions_pin_order",
            LocketPatchFeature.CUSTOM_QUICK_REACTIONS,
            "lp_opt_quick_reactions_pin_order",
            "suggestions_enabled",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Pin exact emoji order",
            "Keep your custom order instead of sorting by usage frequency",
            new Preset[0]
    ),
    CATCH_UP_ALWAYS_OPEN(
            "catch_up_always_open",
            LocketPatchFeature.UNLOCK_CATCH_UP,
            "lp_opt_catch_up_always_open",
            "android_catch_up_debug_always_open",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Always open Catch Up on widget tap",
            "Open Catch Up even when there are no new unread friend moments",
            new Preset[0]
    ),
    UNSEND_SKIP_CONFIRMATION(
            "unsend_skip_confirmation",
            LocketPatchFeature.UNSEND_DELETE,
            "lp_opt_unsend_skip_confirmation",
            "unsend_message_confirmation_title",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Skip confirmation prompts",
            "Unsend messages and delete moments immediately without a dialog",
            new Preset[0]
    ),
    GRID_STYLE(
            "grid_style",
            LocketPatchFeature.CAMERA_GRID_OVERLAY,
            "lp_opt_grid_style",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "thirds",
            "",
            "Grid layout",
            "Composition guide drawn over the live camera preview",
            new Preset[]{
                    new Preset("Rule of thirds (3×3)", "thirds"),
                    new Preset("4×4 grid", "grid4"),
                    new Preset("Golden ratio (phi)", "golden"),
                    new Preset("Center crosshair", "crosshair"),
            },
            true
    ),
    GRID_OPACITY_PCT(
            "grid_opacity_pct",
            LocketPatchFeature.CAMERA_GRID_OVERLAY,
            "lp_opt_grid_opacity_pct",
            null,
            Type.INT_CHOICE,
            15,
            90,
            "40",
            "%",
            "Grid opacity",
            "Line opacity over the camera preview (15–90%)",
            new Preset[]{
                    new Preset("25% (Subtle)", "25"),
                    new Preset("40% (Default)", "40"),
                    new Preset("60% (Strong)", "60"),
            },
            true
    ),
    GRID_QUICK_TOGGLE(
            "grid_quick_toggle",
            LocketPatchFeature.CAMERA_GRID_OVERLAY,
            "lp_opt_grid_quick_toggle",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Viewfinder grid button",
            "Show a grid button on the camera viewfinder (tap to toggle, hold to switch style)",
            new Preset[0],
            true
    ),
    ZOOM_TAP_STOPS_LIST(
            "zoom_tap_stops_list",
            LocketPatchFeature.ZOOM_TAP_STOPS,
            "lp_opt_zoom_tap_stops_list",
            "maxZoom",
            Type.ZOOM_STOPS_TEXT,
            2,
            8,
            "0.5, 1, 2, 3",
            "",
            "Zoom tap stops",
            "Custom stop cycle when tapping the zoom pill (2–8 stops, 0.5×–10×)",
            new Preset[]{
                    new Preset("0.5× · 1× · 2×", "0.5, 1, 2"),
                    new Preset("0.5× · 1× · 3×", "0.5, 1, 3"),
                    new Preset("0.5× · 1× · 2× · 3× (Default)", "0.5, 1, 2, 3"),
                    new Preset("0.5× · 1× · 2× · 3× · 5×", "0.5, 1, 2, 3, 5"),
                    new Preset("1× · 2× · 3× (No ultrawide)", "1, 2, 3"),
            },
            false
    ),
    TIMESTAMPS_24_HOUR(
            "timestamps_24_hour",
            LocketPatchFeature.EXACT_TIMESTAMPS,
            "lp_opt_timestamps_24_hour",
            "hour12",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "24-hour clock",
            "Display 14:32 instead of 2:32 PM on exact timestamps",
            new Preset[0],
            false
    ),
    TIMESTAMPS_ALWAYS_IN_CHAT(
            "timestamps_always_in_chat",
            LocketPatchFeature.EXACT_TIMESTAMPS,
            "lp_opt_timestamps_always_in_chat",
            "showsTimestamp",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Always show chat timestamps",
            "Display a timestamp on every DM bubble instead of grouping close messages",
            new Preset[0],
            false
    ),
    WIDGET_REFRESH_MINUTES(
            "widget_refresh_minutes",
            LocketPatchFeature.WIDGET_CONTROL,
            "lp_opt_widget_refresh_minutes",
            null,
            Type.INT_CHOICE,
            0,
            720,
            "15",
            "min",
            "Background refresh interval",
            "0 = Manual only (push updates still work); <15 min uses AlarmManager (Doze may defer)",
            new Preset[]{
                    new Preset("Manual only (0 min)", "0"),
                    new Preset("5 min (Alarm)", "5"),
                    new Preset("8 min (Stock Alarm)", "8"),
                    new Preset("15 min (Default)", "15"),
                    new Preset("30 min", "30"),
                    new Preset("60 min", "60"),
            },
            true
    ),
    ANTI_UNSEND_CHAT_ENABLED(
            "anti_unsend_chat_enabled",
            LocketPatchFeature.ANTI_UNSEND,
            "lp_opt_anti_unsend_chat_enabled",
            "deletedMessageUids",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Keep retracted chat messages",
            "Keeps 1-on-1 DM and Group Chat messages when the other person unsends them",
            new Preset[0],
            false
    ),
    ANTI_UNSEND_MODE(
            "anti_unsend_mode",
            LocketPatchFeature.ANTI_UNSEND,
            "lp_opt_anti_unsend_mode",
            "pendingDeletions",
            Type.PRESET_CHOICE,
            0,
            0,
            "vault",
            "",
            "1-on-1 DM persistence",
            "Full vault catches offline unsends & survives restarts; Live unsends saves caught unsends; Session only stays in RAM",
            new Preset[]{
                    new Preset("Full vault (offline + restart)", "vault"),
                    new Preset("Live unsends (keep on restart)", "live_unsent"),
                    new Preset("Session only (RAM)", "memory"),
            },
            false
    ),
    ANTI_UNSEND_RETENTION_HOURS(
            "anti_unsend_retention_hours",
            LocketPatchFeature.ANTI_UNSEND,
            "lp_opt_anti_unsend_retention_h",
            "ttl",
            Type.INT_CHOICE,
            0,
            8760,
            "168",
            "h",
            "Auto-delete kept messages",
            "Automatically expire saved 1-on-1 & Group unsent messages (0 = Never, or 1–8760 hours)",
            new Preset[]{
                    new Preset("Never (keep forever)", "0"),
                    new Preset("1 hour", "1"),
                    new Preset("24 hours", "24"),
                    new Preset("3 days", "72"),
                    new Preset("7 days (Default)", "168"),
                    new Preset("30 days", "720"),
            },
            false
    ),
    ANTI_UNSEND_SHOW_BADGE(
            "anti_unsend_show_badge",
            LocketPatchFeature.ANTI_UNSEND,
            "lp_opt_anti_unsend_badge",
            "deletedAt",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Mark kept messages as [unsent]",
            "Prepends an [unsent] prefix to messages the other person retracted",
            new Preset[0],
            false
    ),
    ANTI_UNSEND_KEEP_LOCKETS(
            "anti_unsend_keep_lockets",
            LocketPatchFeature.ANTI_UNSEND,
            "lp_opt_anti_unsend_keep_lockets",
            "deletedMoments",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Keep deleted Lockets",
            "Keeps Moments cached in History visible after friends delete them (your own deletes still work)",
            new Preset[0],
            false
    ),
    ANTI_UNSEND_SHOW_LOCKET_BADGE(
            "anti_unsend_show_locket_badge",
            LocketPatchFeature.ANTI_UNSEND,
            "lp_opt_anti_unsend_locket_badge",
            "deleted_moment",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Show Deleted badge on kept Lockets",
            "Displays a top-left crimson Deleted pill badge on preserved deleted Locket moments",
            new Preset[0],
            false
    ),
    VOLUME_KEY_ACTION(
            "volume_key_action",
            LocketPatchFeature.VOLUME_ZOOM_AND_TIMER,
            "lp_opt_volume_key_action",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "shutter",
            "",
            "Volume rocker action",
            "Controls what Volume Up / Down do while the camera viewfinder is active",
            new Preset[]{
                    new Preset("Stock shutter (Default)", "shutter"),
                    new Preset("Zoom stops (custom)", "zoom_stops"),
                    new Preset("Smooth zoom (±0.5×)", "zoom_smooth"),
                    new Preset("System volume", "system"),
            },
            true
    ),
    CAMERA_SELF_TIMER_SEC(
            "camera_self_timer_sec",
            LocketPatchFeature.VOLUME_ZOOM_AND_TIMER,
            "lp_opt_camera_self_timer_sec",
            null,
            Type.INT_CHOICE,
            0,
            60,
            "0",
            "s",
            "Camera self-timer",
            "Countdown before taking a photo or starting video (0 = Off, or 1–60 s; tap shutter again to cancel)",
            new Preset[]{
                    new Preset("Off (0 s)", "0"),
                    new Preset("2 seconds", "2"),
                    new Preset("3 seconds", "3"),
                    new Preset("5 seconds", "5"),
                    new Preset("10 seconds", "10"),
                    new Preset("15 seconds", "15"),
            },
            true
    ),
    TIMER_QUICK_TOGGLE(
            "timer_quick_toggle",
            LocketPatchFeature.VOLUME_ZOOM_AND_TIMER,
            "lp_opt_timer_quick_toggle",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Viewfinder timer button",
            "Show a self-timer button on the camera viewfinder (tap to cycle presets & custom timer, hold to reset)",
            new Preset[0],
            true
    ),
    SILENCE_DAILY_STREAK_REMINDERS(
            "silence_daily_streak_reminders",
            LocketPatchFeature.STREAK_NUDGE_SILENCER,
            "lp_opt_silence_daily_reminders",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Silence daily streak reminders",
            "Blocks local DailyReminder notifications & cancels scheduled daily reminder jobs live",
            new Preset[0],
            true
    ),
    SILENCE_ROLLCALL_PROMPTS(
            "silence_rollcall_prompts",
            LocketPatchFeature.STREAK_NUDGE_SILENCER,
            "lp_opt_silence_rollcall_prompts",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Silence Rollcall prompts",
            "Drops weekly Rollcall prompt nudges live while keeping friends' Rollcall posts & comments",
            new Preset[0],
            true
    ),
    HIDE_STREAK_COUNTERS_UI(
            "hide_streak_counters_ui",
            LocketPatchFeature.STREAK_NUDGE_SILENCER,
            "lp_opt_hide_streak_counters_ui",
            "enableStreakRecord",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Hide streak counters in UI",
            "Hides streak flame counters on the calendar and stats footer (restart to apply)",
            new Preset[0],
            false
    ),
    WIDGET_STEALTH_OPEN(
            "widget_stealth_open",
            LocketPatchFeature.WIDGET_CONTROL,
            "lp_opt_widget_stealth_open",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Stealth widget open",
            "Open directly to camera without auto-launching Catch Up or logging opened_from_widget analytics",
            new Preset[0],
            true
    ),
    APP_LOCK_SCOPE(
            "app_lock_scope",
            LocketPatchFeature.APP_CHAT_LOCK,
            "lp_opt_app_lock_scope",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "both",
            "",
            "Lock scope",
            "Choose whether to lock app launch/resume, Chat tab & threads, or both",
            new Preset[]{
                    new Preset("App & Chat (Default)", "both"),
                    new Preset("App only", "app"),
                    new Preset("Chat only", "chat"),
            },
            true
    ),
    APP_LOCK_TIMEOUT_SEC(
            "app_lock_timeout_sec",
            LocketPatchFeature.APP_CHAT_LOCK,
            "lp_opt_app_lock_timeout_sec",
            null,
            Type.INT_CHOICE,
            0,
            3600,
            "60",
            "s",
            "Re-lock timeout",
            "Grace period before requiring authentication again (0 = immediately, up to 3600 s)",
            new Preset[]{
                    new Preset("Immediately (0 s)", "0"),
                    new Preset("30 seconds", "30"),
                    new Preset("1 minute (Default)", "60"),
                    new Preset("5 minutes", "300"),
                    new Preset("15 minutes", "900"),
            },
            true
    ),
    DEFAULT_START_TAB_TARGET(
            "default_start_tab_target",
            LocketPatchFeature.DEFAULT_START_TAB,
            "lp_opt_default_start_tab",
            "initialPage",
            Type.PRESET_CHOICE,
            0,
            0,
            "camera",
            "",
            "Start tab on launch",
            "Tab opened on a plain launcher cold start (widget taps & notifications stay stock)",
            new Preset[]{
                    new Preset("Camera (Stock)", "camera"),
                    new Preset("History feed", "history"),
                    new Preset("Chat", "chat"),
            },
            false
    ),
    SELFIE_FLASH_TONE(
            "selfie_flash_tone",
            LocketPatchFeature.SELFIE_SCREEN_FLASH,
            "lp_opt_selfie_flash_tone",
            "fauxFlash",
            Type.PRESET_CHOICE,
            0,
            0,
            "white",
            "",
            "Screen-flash color tone",
            "Softbox tint used by the front-camera screen flash (restart to apply tone change)",
            new Preset[]{
                    new Preset("Pure white (#FFFFFF)", "white"),
                    new Preset("Warm softbox (#FFF3DC)", "warm"),
                    new Preset("Rose tint (#FFE6EE)", "rose"),
                    new Preset("Golden hour (#FFE0B2)", "gold"),
            },
            false
    ),
    SELFIE_FLASH_PEAK_BRIGHTNESS(
            "selfie_flash_peak_brightness",
            LocketPatchFeature.SELFIE_SCREEN_FLASH,
            "lp_opt_selfie_flash_peak_brightness",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Boost brightness to 100%",
            "Temporarily raises display brightness to maximum while front-camera flash fires (live)",
            new Preset[0],
            true
    ),
    SELFIE_FLASH_SETTLE_MS(
            "selfie_flash_settle_ms",
            LocketPatchFeature.SELFIE_SCREEN_FLASH,
            "lp_opt_selfie_flash_settle_ms",
            "brightness",
            Type.INT_CHOICE,
            200,
            1000,
            "500",
            "ms",
            "Flash warm-up delay",
            "Wait time after screen lights up before snapping so OLED brightness & front-camera exposure settle (200–1000 ms)",
            new Preset[]{
                    new Preset("200 ms (Stock — fastest)", "200"),
                    new Preset("350 ms (Fast)", "350"),
                    new Preset("500 ms (Default — balanced)", "500"),
                    new Preset("700 ms (Slow OLED / low-light)", "700"),
            },
            false
    ),
    TORCH_HOLD_DELAY_MS(
            "torch_hold_delay_ms",
            LocketPatchFeature.ALWAYS_ON_TORCH,
            "lp_opt_torch_hold_delay_ms",
            "delayLongPress",
            Type.INT_CHOICE,
            200,
            1000,
            "350",
            "ms",
            "Flash icon hold delay",
            "How long to press and hold the flash icon to toggle continuous torch (200–1000 ms)",
            new Preset[]{
                    new Preset("250 ms (Quick)", "250"),
                    new Preset("350 ms (Default)", "350"),
                    new Preset("500 ms (Standard)", "500"),
                    new Preset("750 ms (Long)", "750"),
            },
            false
    ),
    TORCH_AUTO_OFF_AFTER_CAPTURE(
            "torch_auto_off_after_capture",
            LocketPatchFeature.ALWAYS_ON_TORCH,
            "lp_opt_torch_auto_off",
            "enableTorch",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Turn off torch after capture",
            "Reset always-on flash back to off after taking a photo or video instead of re-arming on retake",
            new Preset[0],
            false
    ),
    TORCH_FRONT_BRIGHTNESS_BOOST(
            "torch_front_brightness_boost",
            LocketPatchFeature.ALWAYS_ON_TORCH,
            "lp_opt_torch_front_brightness_boost",
            "useBrightness",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Front-camera brightness boost",
            "Holding the flash icon on the front camera latches 100% screen brightness as a selfie fill-light",
            new Preset[0],
            false
    ),
    FRIEND_MUTE_ALLOW_DMS(
            "friend_mute_allow_dms",
            LocketPatchFeature.FRIEND_NOTIF_MUTE,
            "lp_opt_friend_mute_allow_dms",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Allow 1-on-1 direct messages",
            "Still deliver 1-on-1 DM notifications from muted friends while silencing their moments, groups & Rollcalls",
            new Preset[0],
            true
    ),
    CHAT_EXPORT_FORMAT(
            "chat_export_format",
            LocketPatchFeature.CHAT_EXPORT,
            "lp_opt_chat_export_format",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "txt",
            "",
            "Default export format",
            "Output file format when exporting DM and Group Chat threads",
            new Preset[]{
                    new Preset("Formatted text (.txt)", "txt"),
                    new Preset("Structured JSON (.json)", "json"),
            },
            true
    ),
    VIDEO_AUTOPLAY_MODE(
            "video_autoplay_mode",
            LocketPatchFeature.VIDEO_PLAYBACK_CONTROL,
            "lp_opt_video_autoplay_mode",
            "autoPlay",
            Type.PRESET_CHOICE,
            0,
            0,
            "always",
            "",
            "Video autoplay",
            "When video moments download and play automatically",
            new Preset[]{
                    new Preset("Always autoplay (Stock)", "always"),
                    new Preset("Wi-Fi / unmetered only", "wifi_only"),
                    new Preset("Tap to play (Off)", "off"),
            },
            false
    ),
    VIDEO_START_MUTED(
            "video_start_muted",
            LocketPatchFeature.VIDEO_PLAYBACK_CONTROL,
            "lp_opt_video_start_muted",
            "VOLUME_MUTED",
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Start videos muted",
            "Mute full-screen video moments initially until you tap the speaker icon (OFF = play with sound)",
            new Preset[0],
            false
    ),
    AUTO_SAVE_SENT_SCOPE(
            "auto_save_sent_scope",
            LocketPatchFeature.AUTO_SAVE_SENT_MOMENTS,
            "lp_opt_auto_save_sent_scope",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "all",
            "",
            "Auto-save media types",
            "Choose whether to automatically save both sent photos & videos, photos only, or videos only",
            new Preset[]{
                    new Preset("Photos & Videos", "all"),
                    new Preset("Photos only", "photos"),
                    new Preset("Videos only", "videos"),
            },
            true
    ),
    NOTIF_PRIVACY_MODE(
            "notif_privacy_mode",
            LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD,
            "lp_opt_notif_privacy_mode",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "lockscreen",
            "",
            "Privacy masking mode",
            "Mask previews only on the lockscreen or always hide sender/text even when unlocked",
            new Preset[]{
                    new Preset("Lockscreen only", "lockscreen"),
                    new Preset("Always Stealth", "always"),
            },
            true
    ),
    NOTIF_PRIVACY_TEXT(
            "notif_privacy_text",
            LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD,
            "lp_opt_notif_privacy_text",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "generic",
            "",
            "Masked notification text",
            "Placeholder body displayed instead of the sender name and message preview",
            new Preset[]{
                    new Preset("New Locket activity", "generic"),
                    new Preset("New notification", "minimal"),
                    new Preset("• • •", "dots"),
            },
            true
    ),
    WIDGET_HIDE_CAPTIONS(
            "widget_hide_captions",
            LocketPatchFeature.CLEAN_MINIMAL_WIDGET,
            "lp_opt_widget_hide_captions",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Hide widget captions & overlays",
            "Removes text, music, weather, location, and review overlays on the home-screen widget",
            new Preset[0],
            true
    ),
    WIDGET_HIDE_SENDER_AVATAR(
            "widget_hide_sender_avatar",
            LocketPatchFeature.CLEAN_MINIMAL_WIDGET,
            "lp_opt_widget_hide_sender_avatar",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Hide sender avatar badge",
            "Hides the friend's circular profile avatar in the bottom-left corner of the widget",
            new Preset[0],
            true
    ),
    WIDGET_HIDE_BADGES(
            "widget_hide_badges",
            LocketPatchFeature.CLEAN_MINIMAL_WIDGET,
            "lp_opt_widget_hide_badges",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Hide unread & streak badges",
            "Removes the top-right unread count pill and top-left streak flame badge on the widget",
            new Preset[0],
            true
    ),
    WIDGET_HIDE_FRAME(
            "widget_hide_frame",
            LocketPatchFeature.CLEAN_MINIMAL_WIDGET,
            "lp_opt_widget_hide_frame",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Hide decorative widget frame",
            "Strips decorative seasonal/Gold borders around the home-screen widget photo",
            new Preset[0],
            true
    ),
    HIGH_REFRESH_RATE_MODE(
            "high_refresh_rate_mode",
            LocketPatchFeature.HIGH_REFRESH_RATE,
            "lp_opt_high_refresh_rate_mode",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "max",
            "",
            "Refresh rate target",
            "Choose the maximum refresh rate requested for Locket's window",
            new Preset[]{
                    new Preset("Max available", "max"),
                    new Preset("120 Hz", "120"),
                    new Preset("90 Hz", "90"),
                    new Preset("System default", "system"),
            },
            true
    ),
    FLASHLIST_FAST_GALLERY(
            "flashlist_fast_gallery",
            LocketPatchFeature.HIGH_REFRESH_RATE,
            "lp_opt_flashlist_fast_gallery",
            "android_gallery_flash_list_enabled",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "FlashList fast gallery",
            "Enables the high-performance FlashList recycler for smoother 120Hz scrolling in History (restart to apply)",
            new Preset[0],
            false
    ),
    BACKDROP_THEME_PRESET(
            "backdrop_theme_preset",
            LocketPatchFeature.AMOLED_BACKDROP_THEME,
            "lp_opt_backdrop_theme_preset",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "amoled_black",
            "",
            "Backdrop color theme",
            "Fixed dark surface applied to feed & history backdrops, chrome ramps, and color fills live",
            new Preset[]{
                    new Preset("AMOLED Pure Black (#000000)", "amoled_black"),
                    new Preset("Midnight Navy (#070D19)", "midnight_navy"),
                    new Preset("Obsidian Dark (#111216)", "obsidian_gray"),
                    new Preset("Rose Noir (#170910)", "rose_noir"),
                    new Preset("Emerald Night (#07140E)", "emerald_night"),
                    new Preset("Warm Espresso (#160F0A)", "warm_espresso"),
                    new Preset("Royal Indigo (#0E0A1D)", "royal_indigo"),
            },
            true
    ),
    CAMERA_EXPOSURE_EV_TENTHS(
            "camera_exposure_ev_tenths",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_camera_exposure_ev_tenths",
            null,
            Type.INT_CHOICE,
            -20,
            20,
            "0",
            "EV",
            "Hardware exposure bias (EV)",
            "Adjust camera sensor exposure live (-2.0 EV darker to +2.0 EV brighter)",
            new Preset[]{
                    new Preset("-2.0 EV (Moody Dark)", "-20"),
                    new Preset("-1.5 EV (Deep Shadow)", "-15"),
                    new Preset("-1.0 EV (Underexposed)", "-10"),
                    new Preset("-0.5 EV (Slightly Dark)", "-5"),
                    new Preset("0.0 EV (Auto — Default)", "0"),
                    new Preset("+0.5 EV (Bright)", "5"),
                    new Preset("+1.0 EV (High Key)", "10"),
                    new Preset("+1.5 EV (Very Bright)", "15"),
                    new Preset("+2.0 EV (Max Bright)", "20"),
            },
            true
    ),
    EXPOSURE_QUICK_TOGGLE(
            "exposure_quick_toggle",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_exposure_quick_toggle",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Viewfinder EV exposure button",
            "Show an EV exposure step button inside the camera drawer (tap to cycle, hold to reset 0.0 EV)",
            new Preset[0],
            true
    ),
    MIC_QUICK_TOGGLE(
            "mic_quick_toggle",
            LocketPatchFeature.MICROPHONE_AUDIO,
            "lp_opt_mic_quick_toggle",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Viewfinder microphone button",
            "Show a live microphone toggle button inside the camera drawer",
            new Preset[0],
            true
    ),
    FOCUS_RING_HUD(
            "focus_ring_hud",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_focus_ring_hud",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Golden Tap-to-Focus reticle",
            "Draws an animated gold focus square when tapping the viewfinder to meter/focus",
            new Preset[0],
            true
    ),
    VIP_AUTO_SAVE_ENABLED(
            "vip_auto_save_enabled",
            LocketPatchFeature.BULK_SAVE_MOMENTS,
            "lp_opt_vip_auto_save_enabled",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "VIP friends incoming auto-save",
            "Automatically archives incoming photos & videos from starred VIP friends to DCIM/Locket without duplicates",
            new Preset[0],
            true
    ),
    VIP_AUTO_SAVE_SUBFOLDER(
            "vip_auto_save_subfolder",
            LocketPatchFeature.BULK_SAVE_MOMENTS,
            "lp_opt_vip_auto_save_subfolder",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Save into DCIM/Locket/VIP subfolder",
            "Separates VIP friends' auto-archived moments into a dedicated VIP album folder",
            new Preset[0],
            true
    ),
    SPOOF_WEATHER_ENABLED(
            "spoof_weather_enabled",
            LocketPatchFeature.WEATHER_LOCATION_SPOOFER,
            "lp_opt_spoof_weather_enabled",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Spoof Weather overlay",
            "Returns your custom temperature, condition icon & day/night state to Locket's Weather sticker",
            new Preset[0],
            true
    ),
    SPOOF_WEATHER_TEMP_C(
            "spoof_weather_temp_c",
            LocketPatchFeature.WEATHER_LOCATION_SPOOFER,
            "lp_opt_spoof_weather_temp_c",
            null,
            Type.INT_CHOICE,
            -30,
            50,
            "22",
            "°C",
            "Spoofed temperature",
            "Temperature in Celsius shown on the Weather overlay (-30°C to +50°C)",
            new Preset[]{
                    new Preset("-5 °C (Freezing Snow)", "-5"),
                    new Preset("0 °C (Winter)", "0"),
                    new Preset("10 °C (Chilly)", "10"),
                    new Preset("16 °C (Cool Breeze)", "16"),
                    new Preset("20 °C (Mild)", "20"),
                    new Preset("22 °C (Pleasant — Default)", "22"),
                    new Preset("25 °C (Sunny)", "25"),
                    new Preset("28 °C (Warm)", "28"),
                    new Preset("32 °C (Hot)", "32"),
                    new Preset("36 °C (Heatwave)", "36"),
            },
            true
    ),
    SPOOF_WEATHER_CONDITION(
            "spoof_weather_condition",
            LocketPatchFeature.WEATHER_LOCATION_SPOOFER,
            "lp_opt_spoof_weather_condition",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "clear",
            "",
            "Spoofed weather condition",
            "WeatherKit condition icon shown on the Weather overlay",
            new Preset[]{
                    new Preset("Clear Sky (Default)", "clear"),
                    new Preset("Partly Cloudy", "partly_cloudy"),
                    new Preset("Cloudy", "cloudy"),
                    new Preset("Rain", "rain"),
                    new Preset("Heavy Rain", "heavy_rain"),
                    new Preset("Thunderstorm", "thunderstorm"),
                    new Preset("Snow", "snow"),
                    new Preset("Fog", "fog"),
            },
            true
    ),
    SPOOF_WEATHER_DAYLIGHT(
            "spoof_weather_daylight",
            LocketPatchFeature.WEATHER_LOCATION_SPOOFER,
            "lp_opt_spoof_weather_daylight",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Daytime weather icon",
            "ON shows sun/daytime icons; OFF shows moon/nighttime icons on the Weather sticker",
            new Preset[0],
            true
    ),
    SPOOF_LOCATION_ENABLED(
            "spoof_location_enabled",
            LocketPatchFeature.WEATHER_LOCATION_SPOOFER,
            "lp_opt_spoof_location_enabled",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Spoof Location search",
            "Prepends your custom location name at the top of Locket's Location search picker",
            new Preset[0],
            true
    ),
    CAMERA_JPEG_QUALITY_PCT(
            "camera_jpeg_quality_pct",
            LocketPatchFeature.FASTER_PHOTO_FALLBACK,
            "lp_opt_camera_jpeg_quality_pct",
            null,
            Type.INT_CHOICE,
            60,
            100,
            "85",
            "%",
            "Camera capture JPEG quality",
            "Live JPEG quality passed to VisionCamera's PhotoOutputOptions when capturing full photos (60–100%)",
            new Preset[]{
                    new Preset("60% (Smallest)", "60"),
                    new Preset("70% (Fast)", "70"),
                    new Preset("75% (Fastest / compact)", "75"),
                    new Preset("80% (Balanced light)", "80"),
                    new Preset("85% (Default — balanced)", "85"),
                    new Preset("90% (Crisp)", "90"),
                    new Preset("92% (High quality)", "92"),
                    new Preset("95% (Ultra)", "95"),
                    new Preset("100% (Maximum)", "100"),
            },
            true
    ),
    CUSTOM_CAPTION_PRESETS(
            "custom_caption_presets",
            LocketPatchFeature.UNLOCK_OVERLAYS,
            "lp_opt_custom_caption_presets",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Custom caption presets",
            "Injects your ⭐ Custom gradient caption cards into Locket's caption picker alongside live overlays",
            new Preset[0],
            true
    ),
    NO_CROP_PHOTO_FIT(
            "no_crop_photo_fit",
            LocketPatchFeature.NO_CROP_GALLERY_FIT,
            "lp_opt_no_crop_photo_fit",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "No-Crop photo fit",
            "Keeps portrait/landscape gallery photos uncropped inside a 1:1 blur, Polaroid, or cinema matte frame",
            new Preset[0],
            true
    ),
    NO_CROP_FIT_STYLE(
            "no_crop_fit_style",
            LocketPatchFeature.NO_CROP_GALLERY_FIT,
            "lp_opt_no_crop_fit_style",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "blur_fit",
            "",
            "No-Crop frame style",
            "Background style used to fit uncropped portrait/landscape photos into a 1:1 square",
            new Preset[]{
                    new Preset("Gaussian Blur Fit (Default)", "blur_fit"),
                    new Preset("White Polaroid Frame", "polaroid_white"),
                    new Preset("Black Darkroom Frame", "polaroid_black"),
                    new Preset("Polaroid + Auto Date", "polaroid_date"),
                    new Preset("Cinema Matte Frame", "cinema_matte"),
            },
            true
    ),
    VIDEO_NO_CROP_FIT(
            "video_no_crop_fit",
            LocketPatchFeature.NO_CROP_GALLERY_FIT,
            "lp_opt_video_no_crop_fit",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "No-Crop video fit (letterbox)",
            "Keeps full portrait/landscape uploaded videos uncropped inside 1:1 square instead of center-cropping",
            new Preset[0],
            true
    ),
    GHOST_MOMENTS(
            "ghost_moments",
            LocketPatchFeature.GHOST_MODE,
            "lp_opt_ghost_moments",
            "android_mark_moment_as_viewed",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Locket moments",
            "Hide viewed receipts on History & Catch Up moments and show a manual mark-as-viewed eye icon",
            new Preset[0],
            false
    ),
    GHOST_CHAT(
            "ghost_chat",
            LocketPatchFeature.GHOST_MODE,
            "lp_opt_ghost_chat",
            "read_receipts",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Chat messages",
            "Suppress read receipts in 1-on-1 DMs & Group Chats and show a manual mark-as-read eye icon",
            new Preset[0],
            false
    ),
    GHOST_REACT_UNSEEN(
            "ghost_react_unseen",
            LocketPatchFeature.GHOST_MODE,
            "lp_opt_ghost_react_unseen",
            "reactToMoment",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "React without marking as viewed",
            "Keep moments unviewed even when you react to them (off = reacting marks the moment viewed; reacting still sends a reaction notification)",
            new Preset[0],
            false
    ),
    CUSTOM_FONT_FAMILY(
            "custom_font_family",
            LocketPatchFeature.CUSTOM_FONT,
            "lp_opt_custom_font_family",
            null,
            Type.PRESET_CHOICE,
            0,
            7,
            "default",
            "",
            "System font family",
            "Font family used for Locket UI text (vector icon fonts stay untouched; restart required)",
            new Preset[]{
                    new Preset("Default (Locket)", "default"),
                    new Preset("Sans Serif", "sans-serif"),
                    new Preset("Serif", "serif"),
                    new Preset("Monospace", "monospace"),
                    new Preset("Condensed", "sans-serif-condensed"),
                    new Preset("Light", "sans-serif-light"),
                    new Preset("Medium", "sans-serif-medium"),
                    new Preset("Cursive", "cursive"),
                    new Preset("Imported (.ttf / .otf)", "custom_file"),
            }
    ),
    EXIF_STRIP_CAMERA_MODEL(
            "exif_strip_camera_model",
            LocketPatchFeature.PRIVACY_EXIF_SCRUBBER,
            "lp_opt_exif_strip_camera_model",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Also strip phone make & model",
            "Removes camera brand, model & software EXIF tags in addition to GPS coordinates",
            new Preset[0],
            true
    ),
    MUSIC_AUTO_SYNC_LIVE(
            "music_auto_sync_live",
            LocketPatchFeature.MUSIC_CAPTION_SPOOFER,
            "lp_opt_music_auto_sync_live",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Auto-sync live playing music",
            "Reads live songs from YouTube Music, ReVanced, Spotify & SoundCloud before custom track fallback",
            new Preset[0],
            true
    ),
    MUSIC_SPOOF_PROVIDER(
            "music_spoof_provider",
            LocketPatchFeature.MUSIC_CAPTION_SPOOFER,
            "lp_opt_music_spoof_provider",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "spotify",
            "",
            "Spoofed music platform",
            "Streaming platform badge shown on custom spoofed Now Playing music cards",
            new Preset[]{
                    new Preset("Spotify", "spotify"),
                    new Preset("Apple Music", "apple_music"),
                    new Preset("YouTube Music", "youtube_music"),
            },
            true
    ),
    INCLUDE_POLL_CAPTION(
            "include_poll_caption",
            LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS,
            "lp_opt_include_poll_caption",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Unlock Interactive Poll caption",
            "Adds Locket's native 2-emoji voting Poll creator to the caption picker",
            new Preset[0]
    ),
    INCLUDE_STREAK_CAPTION(
            "include_streak_caption",
            LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS,
            "lp_opt_include_streak_caption",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Unlock Live Streak Flame caption",
            "Adds Locket's native live flame streak badge to the caption picker",
            new Preset[0]
    ),
    INCLUDE_STAR_SIGN_CAPTION(
            "include_star_sign_caption",
            LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS,
            "lp_opt_include_star_sign_caption",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Unlock Zodiac Star Sign caption",
            "Adds Locket's seasonal Zodiac star-sign overlay card to the caption picker",
            new Preset[0]
    ),
    ZODIAC_OVERRIDE_SIGN(
            "zodiac_override_sign",
            LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS,
            "lp_opt_zodiac_override_sign",
            "starSignCaptionImageUrl",
            Type.PRESET_CHOICE,
            0,
            0,
            "auto",
            "",
            "Zodiac Star Sign",
            "Pick any of the 12 native Zodiac signs year-round (or Auto for current season)",
            new Preset[]{
                    new Preset("Auto (Current Season)", "auto"),
                    new Preset("Aries", "aries"),
                    new Preset("Taurus", "taurus"),
                    new Preset("Gemini", "gemini"),
                    new Preset("Cancer", "cancer"),
                    new Preset("Leo", "leo"),
                    new Preset("Virgo", "virgo"),
                    new Preset("Libra", "libra"),
                    new Preset("Scorpio", "scorpio"),
                    new Preset("Sagittarius", "sagittarius"),
                    new Preset("Capricorn", "capricorn"),
                    new Preset("Aquarius", "aquarius"),
                    new Preset("Pisces", "pisces"),
            }
    ),
    JOURNAL_CACHED_MONTHS(
            "journal_cached_months",
            LocketPatchFeature.HISTORY_SPEED_BOOST,
            "lp_opt_journal_cached_months",
            "android_journaling_cached_months",
            Type.INT_CHOICE,
            12,
            60,
            "36",
            "mo",
            "Journal cache depth",
            "Months of offline History journal calendar kept cached locally (12-60)",
            new Preset[]{
                    new Preset("12 months", "12"),
                    new Preset("24 months", "24"),
                    new Preset("36 months (Default)", "36"),
                    new Preset("60 months (Max)", "60"),
            }
    ),
    VIDEO_EXPORT_SPEED(
            "video_export_speed",
            LocketPatchFeature.VIDEO_SPEED_AND_MUTE,
            "lp_opt_video_export_speed",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "1.0",
            "",
            "Video export speed",
            "Playback speed applied to recorded and uploaded videos via Media3",
            new Preset[]{
                    new Preset("0.5x (Slow-Mo)", "0.5"),
                    new Preset("0.75x (Soft Slow-Mo)", "0.75"),
                    new Preset("1.0x (Normal)", "1.0"),
                    new Preset("1.5x (Fast Motion)", "1.5"),
                    new Preset("2.0x (Time-Lapse)", "2.0"),
            },
            true
    ),
    VIDEO_MUTE_EXPORT(
            "video_mute_export",
            LocketPatchFeature.VIDEO_SPEED_AND_MUTE,
            "lp_opt_video_mute_export",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Strip audio on video export",
            "Removes the audio track cleanly during Media3 export when sending silent videos",
            new Preset[0],
            true
    ),
    CAMERA_LOW_LIGHT_BOOST(
            "camera_low_light_boost",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_camera_low_light_boost",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Night Low-Light Boost",
            "Activates hardware low-light camera boost in dim environments when supported",
            new Preset[0],
            true
    ),
    CAMERA_SMOOTH_AUTO_FOCUS(
            "camera_smooth_auto_focus",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_camera_smooth_auto_focus",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Smooth auto-focus",
            "Enables smooth continuous autofocus transitions on supported sensors",
            new Preset[0],
            true
    ),
    CAMERA_DISTORTION_CORRECTION(
            "camera_distortion_correction",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_camera_distortion_correction",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Lens distortion correction",
            "Enables optical lens distortion correction on supported wide/ultrawide lenses",
            new Preset[0],
            true
    ),
    CAMERA_TORCH_STRENGTH_PCT(
            "camera_torch_strength_pct",
            LocketPatchFeature.CAMERA_EXPOSURE_FOCUS,
            "lp_opt_camera_torch_strength_pct",
            null,
            Type.INT_CHOICE,
            10,
            100,
            "100",
            "%",
            "LED torch strength",
            "Hardware LED torch brightness on Android 13+ dimmable flash devices (10-100%)",
            new Preset[]{
                    new Preset("25% (Soft)", "25"),
                    new Preset("50% (Medium)", "50"),
                    new Preset("75% (Bright)", "75"),
                    new Preset("100% (Max - Default)", "100"),
            },
            true
    ),
    DRAFTS_RETURN_TO_CAMERA(
            "drafts_return_to_camera",
            LocketPatchFeature.MOMENT_DRAFTS,
            "lp_opt_drafts_return_to_camera",
            "finishDraft",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Return to camera after saving draft",
            "ON returns straight to camera after tapping DRAFT; OFF stays on preview with the DRAFT badge (restart)",
            new Preset[0],
            false
    ),
    DRAFTS_AUTO_DELETE_ON_SEND(
            "drafts_auto_delete_on_send",
            LocketPatchFeature.MOMENT_DRAFTS,
            "lp_opt_drafts_auto_delete_on_send",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Remove draft after sending",
            "Automatically deletes a saved draft from local storage once you send it to friends",
            new Preset[0],
            true
    ),
    DRAFTS_QUICK_TOGGLE(
            "drafts_quick_toggle",
            LocketPatchFeature.MOMENT_DRAFTS,
            "lp_opt_drafts_quick_toggle",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Show Saved drafts button",
            "Displays a quick Saved drafts button with count badge inside the camera viewfinder drawer",
            new Preset[0],
            true
    ),
    COVER_SCREEN_MODE(
            "cover_screen_mode",
            LocketPatchFeature.COVER_SCREEN_LAYOUT,
            "lp_opt_cover_screen_mode",
            "displayMode",
            Type.PRESET_CHOICE,
            0,
            0,
            "auto",
            "",
            "Cover screen activation",
            "Controls when compact cover-screen layout activates (Auto adapts live on fold/unfold)",
            new Preset[]{
                    new Preset("Auto-detect cover screen (Default)", "auto"),
                    new Preset("Always on (Compact mode)", "always"),
                    new Preset("Off", "off"),
            },
            false
    ),
    COVER_SCREEN_LAYOUT(
            "cover_screen_layout",
            LocketPatchFeature.COVER_SCREEN_LAYOUT,
            "lp_opt_cover_screen_layout",
            "containerLayout",
            Type.PRESET_CHOICE,
            0,
            0,
            "split",
            "",
            "Cover screen layout style",
            "Split Studio places controls beside the viewfinder (clear of Z Flip camera notch); Compact Vertical stacks below",
            new Preset[]{
                    new Preset("Split Studio (Default)", "split"),
                    new Preset("Compact Vertical", "vertical"),
            },
            false
    ),
    COVER_SCREEN_NAV_BAR(
            "cover_screen_nav_bar",
            LocketPatchFeature.COVER_SCREEN_LAYOUT,
            "lp_opt_cover_screen_nav_bar",
            "barStyle",
            Type.PRESET_CHOICE,
            0,
            0,
            "hidden",
            "",
            "Cover screen navigation bar",
            "FloatingNavBar style on cover screens (Auto-hide reclaims maximum viewfinder height; swipe still switches tabs)",
            new Preset[]{
                    new Preset("Auto-hide on cover screen (Default)", "hidden"),
                    new Preset("Compact pill (50dp)", "compact"),
                    new Preset("Stock nav bar", "stock"),
            },
            false
    ),
    COVER_SCREEN_SWIPE_DOWN_HEADER(
            "cover_screen_swipe_down_header",
            LocketPatchFeature.COVER_SCREEN_LAYOUT,
            "lp_opt_cover_screen_swipe_down_header",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Swipe down for top bar",
            "Swipe down on the cover viewfinder to reveal the hidden Friends, Profile/Settings, and Polls top bar (swipe up still opens History)",
            new Preset[0],
            true
    ),
    WIDGET_PRIVACY_BLUR(
            "widget_privacy_blur",
            LocketPatchFeature.CLEAN_MINIMAL_WIDGET,
            "lp_opt_widget_privacy_blur",
            null,
            Type.BOOL,
            0,
            1,
            "false",
            "",
            "Widget Privacy Blur",
            "Blurs the live home-screen widget photo and hides captions/avatar (also toggleable via Quick Settings 'Locket Blur' tile)",
            new Preset[0],
            true
    ),
    WIDGET_BLUR_STRENGTH(
            "widget_blur_strength",
            LocketPatchFeature.CLEAN_MINIMAL_WIDGET,
            "lp_opt_widget_blur_strength",
            null,
            Type.INT_CHOICE,
            20,
            100,
            "75",
            "%",
            "Widget Privacy Blur strength",
            "Frost intensity applied to the home-screen widget photo when Privacy Blur is active (20-100%)",
            new Preset[]{
                    new Preset("Soft (40%)", "40"),
                    new Preset("Strong (75% - Default)", "75"),
                    new Preset("Maximum Frost (100%)", "100"),
            },
            true
    ),
    GROUPS_USER_LIMIT_CAP(
            "groups_user_limit_cap",
            LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL,
            "lp_opt_groups_user_limit_cap",
            "groups_user_limit",
            Type.INT_CHOICE,
            10,
            100,
            "30",
            "members",
            "Group member cap",
            "Client-side max members allowed per Group (10–100)",
            new Preset[]{
                    new Preset("15 members", "15"),
                    new Preset("30 members (Default)", "30"),
                    new Preset("50 members", "50"),
                    new Preset("100 members", "100"),
            },
            false
    ),
    CLIENT_MAX_FRIENDS_CAP(
            "client_max_friends_cap",
            LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL,
            "lp_opt_client_max_friends_cap",
            "max_friends_count",
            Type.INT_CHOICE,
            20,
            100,
            "50",
            "friends",
            "Client friend cap",
            "Client-side friend limit returned by maxFriendsCount (20–100)",
            new Preset[]{
                    new Preset("20 friends (Stock)", "20"),
                    new Preset("50 friends (Default)", "50"),
                    new Preset("75 friends", "75"),
                    new Preset("100 friends", "100"),
            },
            false
    ),
    UNLOCK_BIRTHDAY_CONFIG(
            "unlock_birthday_config",
            LocketPatchFeature.UNLOCK_GROUPS_ROLLCALL,
            "lp_opt_unlock_birthday_config",
            "birthday_feature_config",
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Unlock Birthday config",
            "Enables Birthday profile menu entry and birthday photo frame",
            new Preset[0],
            false
    ),
    RECIPIENTS_MODE(
            "recipients_mode",
            LocketPatchFeature.REMEMBER_RECIPIENTS,
            "lp_opt_recipients_mode",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "remember_last",
            "",
            "Recipient auto-select mode",
            "Restore your last-used recipients or always apply your active friend preset after capture",
            new Preset[]{
                    new Preset("Remember last recipients", "remember_last"),
                    new Preset("Always use active preset", "active_preset"),
            },
            true
    ),
    CONFIRM_SEND_SCOPE(
            "confirm_send_scope",
            LocketPatchFeature.CONFIRM_BEFORE_SEND,
            "lp_opt_confirm_send_scope",
            "everyone",
            Type.PRESET_CHOICE,
            0,
            0,
            "everyone_only",
            "",
            "Confirmation scope",
            "Confirm only when sending to Everyone, or require a second tap on every send",
            new Preset[]{
                    new Preset("Everyone only", "everyone_only"),
                    new Preset("Always confirm", "always"),
            },
            true
    ),
    DOUBLE_TAP_REACT_EMOJI(
            "double_tap_react_emoji",
            LocketPatchFeature.DOUBLE_TAP_QUICK_REACT,
            "lp_opt_double_tap_react_emoji",
            "reactionEmoji",
            Type.EMOJI_TEXT,
            1,
            1,
            "❤️",
            "",
            "Double-tap reaction emoji",
            "Emoji sent when double-tapping a History moment (1 emoji, live)",
            new Preset[]{
                    new Preset("❤️ Heart (Default)", "❤️"),
                    new Preset("🔥 Fire", "🔥"),
                    new Preset("😂 Laugh", "😂"),
                    new Preset("😭 Cry", "😭"),
                    new Preset("💀 Skull", "💀"),
                    new Preset("🫶 Heart hands", "🫶"),
            },
            true
    ),
    SHOW_MOMENT_ACTION_PILL(
            "show_moment_action_pill",
            LocketPatchFeature.BOOKMARKS_VAULT,
            "lp_opt_show_moment_action_pill",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Quick-action pill",
            "Show the floating quick-action pill on History moments & the camera viewfinder (bookmark, search, VIP)",
            new Preset[0],
            true
    ),
    PILL_SHOW_BOOKMARK_ICON(
            "pill_show_bookmark_icon",
            LocketPatchFeature.BOOKMARKS_VAULT,
            "lp_opt_pill_show_bookmark_icon",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Bookmark button",
            "Tap to bookmark moment (icon fills when saved); hold to open Bookmarks feed (on viewfinder, tap opens Bookmarks feed)",
            new Preset[0],
            true
    ),
    PILL_SHOW_SEARCH_ICON(
            "pill_show_search_icon",
            LocketPatchFeature.BOOKMARKS_VAULT,
            "lp_opt_pill_show_search_icon",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Search button",
            "Tap to search & filter History; hold to clear active search",
            new Preset[0],
            true
    ),
    PILL_SHOW_VIP_ICON(
            "pill_show_vip_icon",
            LocketPatchFeature.BOOKMARKS_VAULT,
            "lp_opt_pill_show_vip_icon",
            null,
            Type.BOOL,
            0,
            1,
            "true",
            "",
            "Add to VIP button",
            "Tap on a friend's moment to confirm adding or removing VIP auto-save",
            new Preset[0],
            true
    );

    public enum Type {
        INT_CHOICE,
        INT_PERCENT_TO_DOUBLE,
        INT_SECONDS_TO_MS,
        INT_MIB_TO_BYTES,
        BOOL,
        EMOJI_TEXT,
        PRESET_CHOICE,
        ZOOM_STOPS_TEXT
    }

    public static final class Preset {
        public final String label;
        public final String value;

        public Preset(String label, String value) {
            this.label = label;
            this.value = value;
        }
    }

    private static final Map<String, LocketPatchOption> BY_ID;
    private static final Map<LocketPatchFeature, List<LocketPatchOption>> BY_FEATURE;

    static {
        Map<String, LocketPatchOption> byId = new HashMap<>();
        Map<LocketPatchFeature, List<LocketPatchOption>> byFeature = new HashMap<>();
        for (LocketPatchOption opt : values()) {
            byId.put(opt.id, opt);
            List<LocketPatchOption> list = byFeature.get(opt.feature);
            if (list == null) {
                list = new ArrayList<>();
                byFeature.put(opt.feature, list);
            }
            list.add(opt);
        }
        BY_ID = Collections.unmodifiableMap(byId);
        Map<LocketPatchFeature, List<LocketPatchOption>> frozen = new HashMap<>();
        for (Map.Entry<LocketPatchFeature, List<LocketPatchOption>> e : byFeature.entrySet()) {
            frozen.put(e.getKey(), Collections.unmodifiableList(e.getValue()));
        }
        BY_FEATURE = Collections.unmodifiableMap(frozen);
    }

    public final String id;
    public final LocketPatchFeature feature;
    public final String prefKey;
    public final String valueKey;
    public final Type type;
    public final int minValue;
    public final int maxValue;
    public final String defaultValue;
    public final String unit;
    public final String title;
    public final String subtitle;
    public final Preset[] presets;
    public final boolean live;

    LocketPatchOption(
            String id,
            LocketPatchFeature feature,
            String prefKey,
            String valueKey,
            Type type,
            int minValue,
            int maxValue,
            String defaultValue,
            String unit,
            String title,
            String subtitle,
            Preset[] presets
    ) {
        this(id, feature, prefKey, valueKey, type, minValue, maxValue, defaultValue, unit, title, subtitle, presets, false);
    }

    LocketPatchOption(
            String id,
            LocketPatchFeature feature,
            String prefKey,
            String valueKey,
            Type type,
            int minValue,
            int maxValue,
            String defaultValue,
            String unit,
            String title,
            String subtitle,
            Preset[] presets,
            boolean live
    ) {
        this.id = id;
        this.feature = feature;
        this.prefKey = prefKey;
        this.valueKey = valueKey;
        this.type = type;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.defaultValue = defaultValue;
        this.unit = unit;
        this.title = title;
        this.subtitle = subtitle;
        this.presets = presets;
        this.live = live;
    }

    public boolean isLive() {
        return live;
    }

    public String presetLabelFor(String rawValue) {
        if (rawValue != null) {
            for (Preset preset : presets) {
                if (rawValue.equals(preset.value)) {
                    return preset.label;
                }
            }
        }
        return rawValue == null ? "" : rawValue;
    }

    public boolean isNumeric() {
        return type == Type.INT_CHOICE
                || type == Type.INT_PERCENT_TO_DOUBLE
                || type == Type.INT_SECONDS_TO_MS
                || type == Type.INT_MIB_TO_BYTES;
    }

    public int clampInt(int value) {
        if (value < minValue) {
            return minValue;
        }
        if (value > maxValue) {
            return maxValue;
        }
        return value;
    }

    /** Returns {@code true} when {@code opt} controls visibility of a button inside the viewfinder drawer. */
    public static boolean isViewfinderIconQuickToggle(LocketPatchOption opt) {
        return opt == GRID_QUICK_TOGGLE
                || opt == TIMER_QUICK_TOGGLE
                || opt == MIC_QUICK_TOGGLE
                || opt == EXPOSURE_QUICK_TOGGLE
                || opt == DRAFTS_QUICK_TOGGLE;
    }

    /** Returns {@code true} when {@code opt} belongs to the Master Quick-action pill controls. */
    public static boolean isQuickActionPillOption(LocketPatchOption opt) {
        return opt == SHOW_MOMENT_ACTION_PILL
                || opt == PILL_SHOW_BOOKMARK_ICON
                || opt == PILL_SHOW_SEARCH_ICON
                || opt == PILL_SHOW_VIP_ICON;
    }

    public static LocketPatchOption fromId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static List<LocketPatchOption> forFeature(LocketPatchFeature feature) {
        List<LocketPatchOption> list = feature == null ? null : BY_FEATURE.get(feature);
        return list == null ? Collections.<LocketPatchOption>emptyList() : list;
    }
}
