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
    );

    public enum Type {
        INT_CHOICE,
        INT_PERCENT_TO_DOUBLE,
        INT_SECONDS_TO_MS,
        INT_MIB_TO_BYTES,
        BOOL,
        EMOJI_TEXT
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
