package dev.jason.gboardpatches.extension.hermetic;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime for FlagManager (V5) HERMETRIC_OVERRIDE hooks.
 *
 * <p>Called from patched Gboard flag factories. It queues overrides until a device-protected
 * context is available (Direct Boot), then applies typed values via reflection.</p>
 */
public final class GboardHermeticFlags {
    private static final String PREFS_NAME = "gboard_patches_hermetic_flags";
    private static final String KEY_PREFIX = "hermetic_";
    private static final Object NONE = new Object();

    private static final Object LOCK = new Object();
    private static volatile Context cachedContext;
    private static final Map<String, WeakHashMap<Object, Boolean>> PENDING = new HashMap<String, WeakHashMap<Object, Boolean>>();
    private static final Map<Class<?>, Object> METHOD_CACHE = Collections.synchronizedMap(new WeakHashMap<Class<?>, Object>());
    private static final Map<Class<?>, Object> ENUM_CACHE = Collections.synchronizedMap(new WeakHashMap<Class<?>, Object>());

    /** Net-new / delta flags ported from bin0culars (#184-#187) for Gboard 18.8.3+. */
    private static final Map<String, Rule> RULES;
    static {
        Map<String, Rule> rules = new HashMap<String, Rule>();
        // Voice / Rambler
        rules.put("config_global_direct_to_dictation", Rule.bool("seamless_voice_typing", true));
        rules.put("show_direct_to_dictation_access_point", Rule.bool("seamless_voice_typing", true));
        rules.put("enable_rambler_voice_correction_list_setting", Rule.bool("rambler_correction_list", true));
        rules.put("enable_rambler_voice_correction_list_import_export", Rule.bool("rambler_correction_list", true));
        rules.put("agentic_dictation_enable_promo_banner", Rule.bool("hide_rambler_promos", false));
        rules.put("agentic_dictation_promo_banner_max_show_count", Rule.longVal("hide_rambler_promos", 0L));
        rules.put("enable_rambler_survey", Rule.bool("hide_rambler_promos", false));
        rules.put("enable_private_command_show_mic_tooltip", Rule.bool("hide_rambler_promos", false));
        rules.put("enable_voice_chip_tooltip", Rule.bool("hide_rambler_promos", false));
        rules.put("enable_rambler_motion_dots", Rule.bool("calm_rambler_animations", false));
        rules.put("rambler_motion_with_gradient_color", Rule.bool("calm_rambler_animations", false));
        rules.put("enable_rambler_al_teleporting_animation", Rule.bool("calm_rambler_animations", false));
        rules.put("enable_rambler_al_show_hide_new_animation", Rule.bool("calm_rambler_animations", false));
        rules.put("enable_s3_auto_punctuation", Rule.bool("voice_auto_punctuation", true));
        rules.put("enable_beep_sound_at_recognition_end", Rule.bool("voice_end_beep", true));
        rules.put("enable_action_key_on_voice_toolbar", Rule.bool("voice_toolbar_enter_key", true));
        rules.put("training_cache_rambler_max_audio_bytes", Rule.longVal("no_rambler_voice_clips", 0L));
        rules.put("enable_rambler_training_cache_logging", Rule.bool("no_rambler_voice_clips", false));

        // Layout
        rules.put("config_keyboard_height_ratio_portrait", Rule.stringSlider("portrait_keyboard_height", 110, 0.01d));
        rules.put("config_keyboard_height_ratio_normal_portrait", Rule.stringSlider("portrait_keyboard_height", 110, 0.01d));
        rules.put("config_keyboard_height_ratio_foldable_portrait", Rule.stringSlider("portrait_keyboard_height", 110, 0.01d));
        rules.put("config_keyboard_height_ratio_landscape", Rule.stringSlider("landscape_keyboard_height", 85, 0.01d));
        rules.put("config_keyboard_height_ratio_normal_landscape", Rule.stringSlider("landscape_keyboard_height", 85, 0.01d));
        rules.put("config_keyboard_height_ratio_foldable_landscape", Rule.stringSlider("landscape_keyboard_height", 85, 0.01d));
        rules.put("config_keyboard_left_padding_landscape", Rule.stringSlider("landscape_keyboard_width", 160, 1.0d));
        rules.put("config_keyboard_right_padding_landscape", Rule.stringSlider("landscape_keyboard_width", 160, 1.0d));
        rules.put("config_keyboard_left_padding_foldable_landscape", Rule.stringSlider("landscape_keyboard_width", 160, 1.0d));
        rules.put("config_keyboard_right_padding_foldable_landscape", Rule.stringSlider("landscape_keyboard_width", 160, 1.0d));
        rules.put("split_keyboard_default_input_area_width_dp", Rule.longSlider("split_keyboard_width", 600, 1.0d));
        rules.put("large_tablet_split_keyboard_default_input_area_width_dp", Rule.longSlider("split_keyboard_width", 600, 1.0d));
        rules.put("free_cursor_in_split_keyboard_gap", Rule.bool("split_gap_trackpad", true));

        // Appearance
        rules.put("top_rounded_keyboard", Rule.bool("rounded_keyboard_corners", true));
        rules.put("always_top_rounded_keyboard_for_debug", Rule.bool("rounded_keyboard_corners", true));
        rules.put("top_rounded_keyboard_radius", Rule.doubleSlider("rounded_keyboard_corners", 20, 1.0d));

        // Typing / clipboard / misc
        rules.put("enable_secondary_digits_preference", Rule.bool("hold_for_numbers_option", true));
        rules.put("protect_manual_capitalization", Rule.bool("keep_manual_capitals", true));
        rules.put("enable_auto_capitalization_on_pk", Rule.bool("pk_auto_cap", true));
        rules.put("enable_handle_expression_moment_standard_emoji_kitchen", Rule.bool("no_emoji_kitchen_suggestions", false));
        rules.put("show_emoji_kitchen_mix_in_expression_moment", Rule.bool("no_emoji_kitchen_suggestions", false));
        rules.put("show_contextual_emoji_kitchen_in_expression_moment", Rule.bool("no_emoji_kitchen_suggestions", false));
        rules.put("enable_plain_text_chip_for_quick_paste", Rule.bool("plain_text_paste_chip", true));
        rules.put("layout_promo_max_display_count", Rule.longVal("hide_tips_and_promos", 0L));
        rules.put("enable_split_layout_promo", Rule.bool("hide_tips_and_promos", false));
        rules.put("enable_full_width_layout_promo", Rule.bool("hide_tips_and_promos", false));
        rules.put("enable_handwriting_promo", Rule.bool("hide_tips_and_promos", false));
        rules.put("enable_suggestion_view_edu_mini_dialog", Rule.bool("hide_tips_and_promos", false));
        rules.put("language_promo_max_display_times", Rule.longVal("hide_tips_and_promos", 0L));
        rules.put("font_size_banner_max_shown_times", Rule.longVal("hide_tips_and_promos", 0L));
        rules.put("personalize_top_bar_banner_max_shown_times", Rule.longVal("hide_tips_and_promos", 0L));
        rules.put("autofill_tooltip_max_display_times", Rule.longVal("hide_tips_and_promos", 0L));

        RULES = Collections.unmodifiableMap(rules);
    }

    private GboardHermeticFlags() {
    }

    public static void cacheContextAndFlush(Context context) {
        if (context == null) return;
        Context dp = context.isDeviceProtectedStorage()
                ? context.getApplicationContext()
                : context.createDeviceProtectedStorageContext().getApplicationContext();
        cachedContext = dp;
        flushPending();
    }

    /** Entry point injected into FlagManager (V5) CreateFlag / ResourceFlag. */
    public static void applyOverride(Object flag, String name) {
        if (flag == null || name == null) return;
        Rule rule = RULES.get(name);
        if (rule == null) return;

        Context context = cachedContext;
        if (context == null) {
            queuePending(name, flag);
            return;
        }

        Object value = rule.resolve(context);
        if (value == null) return;
        setOverride(flag, value);
    }

    private static void queuePending(String name, Object flag) {
        synchronized (LOCK) {
            WeakHashMap<Object, Boolean> refs = PENDING.get(name);
            if (refs == null) {
                refs = new WeakHashMap<Object, Boolean>();
                PENDING.put(name, refs);
            }
            refs.put(flag, Boolean.TRUE);
        }
    }

    private static void flushPending() {
        Map<String, WeakHashMap<Object, Boolean>> snapshot;
        synchronized (LOCK) {
            if (PENDING.isEmpty()) return;
            snapshot = new HashMap<String, WeakHashMap<Object, Boolean>>(PENDING);
            PENDING.clear();
        }
        for (Map.Entry<String, WeakHashMap<Object, Boolean>> entry : snapshot.entrySet()) {
            Rule rule = RULES.get(entry.getKey());
            if (rule == null) continue;
            Context context = cachedContext;
            if (context == null) continue;
            Object value = rule.resolve(context);
            if (value == null) continue;
            for (Object flag : entry.getValue().keySet()) {
                if (flag != null) setOverride(flag, value);
            }
        }
    }

    private static SharedPreferences prefs(Context context) {
        Context dp = context.isDeviceProtectedStorage()
                ? context
                : context.createDeviceProtectedStorageContext();
        return dp.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean isFeatureEnabled(Context context, String featureKey) {
        return prefs(context).getBoolean(KEY_PREFIX + featureKey + "_enabled", false);
    }

    private static int getSliderValue(Context context, String featureKey, int defaultValue) {
        return prefs(context).getInt(KEY_PREFIX + featureKey + "_value", defaultValue);
    }

    private static void setOverride(Object flag, Object value) {
        try {
            Method method = resolveOverrideMethod(flag.getClass());
            if (method == null) return;
            Object enumConstant = resolveHermeticEnum(method);
            if (enumConstant == null) return;
            method.invoke(flag, enumConstant, value);
        } catch (Throwable ignored) {
            // Never crash Gboard due to an override mismatch.
        }
    }

    private static Method resolveOverrideMethod(Class<?> flagClass) {
        Object cached = METHOD_CACHE.get(flagClass);
        if (cached == NONE) return null;
        if (cached instanceof Method) return (Method) cached;

        Method found = null;
        Class<?> current = flagClass;
        while (current != null && found == null) {
            for (Method method : current.getDeclaredMethods()) {
                Class<?>[] p = method.getParameterTypes();
                if (method.getReturnType() != Boolean.TYPE && method.getReturnType() != Boolean.class) continue;
                if (p.length != 2 || !p[0].isEnum() || p[1] != Object.class) continue;
                if (hasHermeticOverrideConstant(p[0])) {
                    method.setAccessible(true);
                    found = method;
                    break;
                }
            }
            current = current.getSuperclass();
        }
        METHOD_CACHE.put(flagClass, found == null ? NONE : found);
        return found;
    }

    private static boolean hasHermeticOverrideConstant(Class<?> enumType) {
        return resolveHermeticEnumForType(enumType) != null;
    }

    private static Object resolveHermeticEnum(Method method) {
        Class<?> enumType = method.getParameterTypes()[0];
        Object cached = ENUM_CACHE.get(enumType);
        if (cached == NONE) return null;
        if (cached != null) return cached;
        Object value = resolveHermeticEnumForType(enumType);
        ENUM_CACHE.put(enumType, value == null ? NONE : value);
        return value;
    }

    private static Object resolveHermeticEnumForType(Class<?> enumType) {
        try {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Class<? extends Enum> raw = (Class<? extends Enum>) enumType.asSubclass(Enum.class);
            @SuppressWarnings("unchecked")
            Object value = Enum.valueOf(raw, "HERMETRIC_OVERRIDE");
            return value;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String formatScaledString(int progress, double scale) {
        if (Double.compare(scale, 1.0d) == 0) {
            return String.valueOf(progress);
        }
        BigDecimal scaled = BigDecimal.valueOf(progress).multiply(BigDecimal.valueOf(scale)).stripTrailingZeros();
        String text = scaled.toPlainString();
        if ("0".equals(text)) return "0";
        return text;
    }

    private enum Kind {
        BOOL,
        LONG,
        DOUBLE,
        STRING,
        STRING_SLIDER,
        LONG_SLIDER,
        DOUBLE_SLIDER
    }

    private static final class Rule {
        final String featureKey;
        final Kind kind;
        final Object literalValue;
        final int defaultSliderValue;
        final double scale;

        private Rule(String featureKey, Kind kind, Object literalValue, int defaultSliderValue, double scale) {
            this.featureKey = featureKey;
            this.kind = kind;
            this.literalValue = literalValue;
            this.defaultSliderValue = defaultSliderValue;
            this.scale = scale;
        }

        static Rule bool(String featureKey, boolean value) {
            return new Rule(featureKey, Kind.BOOL, Boolean.valueOf(value), 0, 1.0d);
        }

        static Rule longVal(String featureKey, long value) {
            return new Rule(featureKey, Kind.LONG, Long.valueOf(value), 0, 1.0d);
        }

        static Rule stringSlider(String featureKey, int defaultValue, double scale) {
            return new Rule(featureKey, Kind.STRING_SLIDER, null, defaultValue, scale);
        }

        static Rule longSlider(String featureKey, int defaultValue, double scale) {
            return new Rule(featureKey, Kind.LONG_SLIDER, null, defaultValue, scale);
        }

        static Rule doubleSlider(String featureKey, int defaultValue, double scale) {
            return new Rule(featureKey, Kind.DOUBLE_SLIDER, null, defaultValue, scale);
        }

        Object resolve(Context context) {
            if (!isFeatureEnabled(context, featureKey)) return null;
            switch (kind) {
                case BOOL:
                case LONG:
                case DOUBLE:
                case STRING:
                    return literalValue;
                case STRING_SLIDER: {
                    int progress = getSliderValue(context, featureKey, defaultSliderValue);
                    return formatScaledString(progress, scale);
                }
                case LONG_SLIDER: {
                    int progress = getSliderValue(context, featureKey, defaultSliderValue);
                    return Long.valueOf(Math.round(progress * scale));
                }
                case DOUBLE_SLIDER: {
                    int progress = getSliderValue(context, featureKey, defaultSliderValue);
                    return Double.valueOf(progress * scale);
                }
                default:
                    return null;
            }
        }
    }
}
