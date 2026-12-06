/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import app.mix.extension.syncforreddit.settings.MorpheSettings;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

/** Sync's translation, available without Sync Ultra and into the chosen language. */
@SuppressWarnings("unused")
public final class Translation {
    static final String TARGET_KEY = "morphe_translate_to";
    private static final String NETWORK_KEY = "morphe_translate_network";
    static final String SERVICE_KEY = "morphe_translate_service";
    static final String GOOGLE = "google";
    /** The languages auto-translate leaves alone, as their codes joined by commas. */
    static final String SKIP_KEY = "morphe_translate_skip";
    private static final String WIFI_ONLY = "wifi";
    // The settings' lists, added by the patch.
    static final String LANGUAGE_NAMES = "morphe_translate_names";
    static final String LANGUAGE_CODES = "morphe_translate_codes";
    static final String SERVICE_NAMES = "morphe_translate_service_names";
    static final String SERVICE_VALUES = "morphe_translate_service_values";

    private Translation() {
    }

    /** Replaces Sync's Ultra and remote switch checks before offering translation. */
    public static boolean available() {
        return true;
    }

    /** Hides the Ultra screen's translation row, which only links to Google Translate. */
    public static boolean inUltraSettings() {
        return false;
    }

    /** Whether auto-translate uses Google Translate online instead of the phone's translator. */
    static boolean online() {
        return GOOGLE.equals(MorpheSettings.withDefaults(SyncPreferences.active()).getString(SERVICE_KEY, null));
    }

    /** The codes of the languages auto-translate leaves alone. */
    static Set<String> skipped() {
        String value = MorpheSettings.withDefaults(SyncPreferences.active()).getString(SKIP_KEY, null);
        Set<String> codes = new LinkedHashSet<>();
        if (value != null) for (String code : value.split(",")) if (!code.isEmpty()) codes.add(code);
        return codes;
    }

    static void setSkipped(Set<String> codes) {
        SyncPreferences.active().edit().putString(SKIP_KEY, String.join(",", codes)).apply();
    }

    /** Whether the detected language [source] is one auto-translate leaves alone. */
    static boolean skips(String source) {
        return source != null && skipped().contains(code(source));
    }

    /**
     * The language Translate all detected. A script after the language marks romanized text the translator
     * has no model for, so it is skipped as undetermined instead of failing the download.
     */
    public static String detected(String source) {
        if (source == null || source.indexOf('-') < 0) return source;
        Log.i("MixTranslate", "Romanized text detected: " + source);
        return HtmlTranslator.UNDETERMINED;
    }

    /** Logs why Sync's language download failed. */
    public static void downloadFailed(Exception error) {
        Log.w("MixTranslate", "Language download failed: " + AutoTranslation.describe(error));
    }

    /** The language code a detected [source] is listed under, such as "zh" for "zh-CN". */
    static String code(String source) {
        int dash = source.indexOf('-');
        String code = (dash < 0 ? source : source.substring(0, dash)).toLowerCase(Locale.ROOT);
        // Google names Hebrew by its old code.
        return "iw".equals(code) ? "he" : code;
    }

    /** The name of the language [code], as listed under Translate to. */
    static String name(Context context, String code) {
        int index = Arrays.asList(array(context, LANGUAGE_CODES)).indexOf(code);
        return index < 0 ? code : array(context, LANGUAGE_NAMES)[index];
    }

    /** Applies the chosen network to a language download's conditions [builder]. */
    public static Object conditions(Object builder) {
        String network = MorpheSettings.withDefaults(SyncPreferences.active()).getString(NETWORK_KEY, null);
        return WIFI_ONLY.equals(network) ? TranslatorBridge.requireWifi(builder) : builder;
    }

    /** The patch's list [name]. */
    static String[] array(Context context, String name) {
        Resources resources = context.getResources();
        return resources.getStringArray(resources.getIdentifier(name, "array", context.getPackageName()));
    }

    /** The language code to translate into: the chosen one, or the phone's language. */
    public static String target() {
        String chosen = MorpheSettings.withDefaults(SyncPreferences.active()).getString(TARGET_KEY, null);
        if (chosen != null && !chosen.isEmpty()) return chosen;
        // Locale codes the translator names differently.
        return switch (Locale.getDefault().getLanguage()) {
            case "iw" -> "he";
            case "in" -> "id";
            case "ji" -> "yi";
            case "nb", "nn" -> "no";
            case "fil" -> "tl";
            case "" -> "en";
            default -> Locale.getDefault().getLanguage();
        };
    }
}
