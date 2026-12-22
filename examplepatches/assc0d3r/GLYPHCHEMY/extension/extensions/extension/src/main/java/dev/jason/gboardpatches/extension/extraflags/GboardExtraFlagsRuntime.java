package dev.jason.gboardpatches.extension.extraflags;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Grouped Gboard flag overrides ported from bin0culars/bin0culars-patches (GPL-3.0).
 *
 * <p>Called from the flag-family hook for every flag definition Gboard creates, so each method
 * answers only for the flags its group owns and hands every other flag's stock value straight
 * back. The answer is shaped by the stock value's own type: a flag that is not a Boolean is never
 * coerced into one, and a zero is only written for a number.</p>
 */
public final class GboardExtraFlagsRuntime {
    private static final Set<String> TYPING_ON = new HashSet<>(Arrays.asList(
            "protect_manual_capitalization",
            "pk_auto_capitalization_default_value"));
    private static final Set<String> TYPING_OFF = new HashSet<>(Arrays.asList(
            "enable_handle_expression_moment_standard_emoji_kitchen",
            "show_emoji_kitchen_mix_in_expression_moment",
            "show_contextual_emoji_kitchen_in_expression_moment"));

    private static final Set<String> CLUTTER_ON = new HashSet<>(Arrays.asList(
            "enable_plain_text_chip_for_quick_paste"));
    private static final Set<String> CLUTTER_OFF = new HashSet<>(Arrays.asList(
            "enable_rambler_training_cache_logging",
            "enable_split_layout_promo",
            "enable_full_width_layout_promo",
            "enable_handwriting_promo",
            "enable_suggestion_view_edu_mini_dialog"));
    private static final Set<String> CLUTTER_ZERO = new HashSet<>(Arrays.asList(
            "training_cache_rambler_max_audio_bytes",
            "layout_promo_max_display_count",
            "language_promo_max_display_times",
            "font_size_banner_max_shown_times",
            "personalize_top_bar_banner_max_shown_times",
            "autofill_tooltip_max_display_times"));

    private static final Set<String> VOICE_ON = new HashSet<>(Arrays.asList(
            "show_direct_to_dictation_access_point",
            "enable_s3_auto_punctuation",
            "enable_beep_sound_at_recognition_end",
            "enable_action_key_on_voice_toolbar"));
    private static final Set<String> VOICE_OFF = new HashSet<>(Arrays.asList(
            "agentic_dictation_enable_promo_banner",
            "enable_rambler_survey",
            "enable_private_command_show_mic_tooltip",
            "enable_voice_chip_tooltip",
            "enable_rambler_motion_dots",
            "rambler_motion_with_gradient_color",
            "enable_rambler_al_teleporting_animation",
            "enable_rambler_al_show_hide_new_animation"));
    private static final Set<String> VOICE_ZERO = new HashSet<>(Arrays.asList(
            "agentic_dictation_promo_banner_max_show_count"));

    private GboardExtraFlagsRuntime() {
    }

    public static Object applyTypingLayoutFlagValue(String flagName, Object stockResult) {
        return apply(flagName, stockResult, TYPING_ON, TYPING_OFF, null);
    }

    public static Object applyClutterFlagValue(String flagName, Object stockResult) {
        return apply(flagName, stockResult, CLUTTER_ON, CLUTTER_OFF, CLUTTER_ZERO);
    }

    public static Object applyVoiceFlagValue(String flagName, Object stockResult) {
        return apply(flagName, stockResult, VOICE_ON, VOICE_OFF, VOICE_ZERO);
    }

    private static Object apply(
            String flagName,
            Object stockResult,
            Set<String> on,
            Set<String> off,
            Set<String> zero) {
        try {
            if (flagName == null) {
                return stockResult;
            }
            if (on.contains(flagName)) {
                return booleanLike(stockResult, true);
            }
            if (off.contains(flagName)) {
                return booleanLike(stockResult, false);
            }
            if (zero != null && zero.contains(flagName)) {
                return zeroLike(stockResult);
            }
            return stockResult;
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    private static Object booleanLike(Object stockResult, boolean value) {
        return stockResult instanceof Boolean ? Boolean.valueOf(value) : stockResult;
    }

    private static Object zeroLike(Object stockResult) {
        if (stockResult instanceof Integer) {
            return Integer.valueOf(0);
        }
        if (stockResult instanceof Long) {
            return Long.valueOf(0L);
        }
        if (stockResult instanceof Float) {
            return Float.valueOf(0f);
        }
        if (stockResult instanceof Double) {
            return Double.valueOf(0d);
        }
        return stockResult;
    }
}
