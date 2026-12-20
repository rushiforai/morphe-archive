package dev.jason.gboardpatches.extension.symbolfooter;

import android.content.*;
import android.util.Log;
import java.util.*;

public final class GboardSymbolFooterOrderSettings {
    private static final String TAG = "GboardPatches", LOG_LABEL = "expression footer tab order", ORDER_DELIMITER = ",";
    public static final String PREF_FILE = "gboard_symbol_footer_order", PREF_KEY_SYMBOL_FOOTER_ORDER = "pref_symbol_footer_order",
            SYMBOL_FOOTER_TAB_EMOJI = "smiley", SYMBOL_FOOTER_TAB_CUSTOM_SYMBOLS = "jasondev_symbol",
            SYMBOL_FOOTER_TAB_EMOTICON = "emoticon", SYMBOL_FOOTER_TAB_GIF = "gif_search_result",
            SYMBOL_FOOTER_TAB_STICKER = "sticker_search_result";
    public static final List<String> DEFAULT_SYMBOL_FOOTER_ORDER = Collections.unmodifiableList(Arrays.asList(
            SYMBOL_FOOTER_TAB_EMOJI, SYMBOL_FOOTER_TAB_GIF, SYMBOL_FOOTER_TAB_STICKER,
            SYMBOL_FOOTER_TAB_EMOTICON, SYMBOL_FOOTER_TAB_CUSTOM_SYMBOLS));

    private GboardSymbolFooterOrderSettings() {}

    public static SharedPreferences preferences(Context context) {
        Context app = context != null ? context.getApplicationContext() : null, lookup = app != null ? app : context;
        if (lookup == null) return null;
        try { return lookup.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE); }
        catch (Throwable t) { Log.w(TAG, "Failed to resolve preferences for " + LOG_LABEL, t); return null; }
    }

    public static void ensureDefaults(Context c) { if (c != null) ensureDefaults(preferences(c)); }
    public static void ensureDefaults(SharedPreferences prefs) {
        if (prefs == null) return;
        try {
            String stored = readStringPreference(prefs, PREF_KEY_SYMBOL_FOOTER_ORDER, null);
            String normalized = String.join(ORDER_DELIMITER, sanitizeOrder(stored));
            if (!normalized.equals(stored)) prefs.edit().putString(PREF_KEY_SYMBOL_FOOTER_ORDER, normalized).apply();
        } catch (Throwable t) { Log.w(TAG, "Failed to normalize " + LOG_LABEL + " defaults", t); }
    }

    public static List<String> readSymbolFooterOrder(Context c) { return readSymbolFooterOrder(preferences(c)); }
    public static List<String> readSymbolFooterOrder(SharedPreferences prefs) {
        if (prefs == null) return new ArrayList<>(DEFAULT_SYMBOL_FOOTER_ORDER);
        ensureDefaults(prefs);
        try {
            return sanitizeOrder(readStringPreference(prefs, PREF_KEY_SYMBOL_FOOTER_ORDER,
                    String.join(ORDER_DELIMITER, DEFAULT_SYMBOL_FOOTER_ORDER)));
        } catch (Throwable t) { Log.w(TAG, "Failed to read " + LOG_LABEL + "; using defaults", t); return new ArrayList<>(DEFAULT_SYMBOL_FOOTER_ORDER); }
    }

    public static void writeSymbolFooterOrder(Context c, List<String> order) { if (c != null) writeSymbolFooterOrder(preferences(c), order); }
    public static void writeSymbolFooterOrder(SharedPreferences prefs, List<String> order) {
        if (prefs == null) return;
        String persisted = String.join(ORDER_DELIMITER, sanitizeOrder(order));
        try {
            if (!prefs.edit().putString(PREF_KEY_SYMBOL_FOOTER_ORDER, persisted).commit()) {
                Log.w(TAG, "Commit returned false while persisting " + LOG_LABEL + ": " + persisted);
            } else Log.i(TAG, "Persisted " + LOG_LABEL + ": " + persisted);
        } catch (Throwable t) { Log.w(TAG, "Failed to persist " + LOG_LABEL, t); }
        finally { GboardSymbolFooterOrderRuntime.invalidateCachedSettings(); }
    }

    private static String readStringPreference(SharedPreferences prefs, String key, String fallback) {
        if (prefs == null) return fallback;
        try { return prefs.getString(key, fallback); } catch (Throwable ignored) {}
        try { if (prefs.getAll().get(key) instanceof String s) return s; }
        catch (Throwable t) { Log.w(TAG, "Failed to read " + LOG_LABEL + " preference=" + key, t); }
        return fallback;
    }

    private static List<String> sanitizeOrder(String storedValue) {
        return storedValue == null || storedValue.trim().isEmpty()
                ? new ArrayList<>(DEFAULT_SYMBOL_FOOTER_ORDER) : sanitizeOrder(Arrays.asList(storedValue.split(ORDER_DELIMITER)));
    }
    private static List<String> sanitizeOrder(List<String> storedOrder) {
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        if (storedOrder != null) for (String v : storedOrder) {
            String t = v == null ? null : v.trim();
            if (t != null && DEFAULT_SYMBOL_FOOTER_ORDER.contains(t)) normalized.add(t);
        }
        normalized.addAll(DEFAULT_SYMBOL_FOOTER_ORDER);
        return new ArrayList<>(normalized);
    }
}
