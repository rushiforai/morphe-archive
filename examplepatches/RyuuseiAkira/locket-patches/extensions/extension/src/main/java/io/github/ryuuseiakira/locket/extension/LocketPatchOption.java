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
            60,
            "15",
            "s",
            "Max recording length",
            "Maximum camera video recording duration (3–60 s)",
            new Preset[]{
                    new Preset("10 s (Stock Gold)", "10"),
                    new Preset("15 s (Default)", "15"),
                    new Preset("30 s", "30"),
                    new Preset("60 s", "60"),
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
    VOLUME_KEY_ACTION(
            "volume_key_action",
            LocketPatchFeature.VOLUME_ZOOM_AND_TIMER,
            "lp_opt_volume_key_action",
            null,
            Type.PRESET_CHOICE,
            0,
            0,
            "zoom_stops",
            "",
            "Volume rocker action",
            "Controls what Volume Up / Down do while the camera viewfinder is active",
            new Preset[]{
                    new Preset("Zoom stops (custom)", "zoom_stops"),
                    new Preset("Smooth zoom (±0.5×)", "zoom_smooth"),
                    new Preset("Stock shutter", "shutter"),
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

    public static LocketPatchOption fromId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static List<LocketPatchOption> forFeature(LocketPatchFeature feature) {
        List<LocketPatchOption> list = feature == null ? null : BY_FEATURE.get(feature);
        return list == null ? Collections.<LocketPatchOption>emptyList() : list;
    }
}
