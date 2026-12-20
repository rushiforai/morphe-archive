package dev.jason.gboardpatches.extension.spacebarlogo;

import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.util.Log;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import java.util.*;
import java.util.function.Function;

public final class GboardSpacebarLogoSettings {
    private static final String TAG = "GboardPatches";
    public static final String PREF_KEY_ENABLED = "pref_spacebar_logo_enabled", PREF_KEY_COLOR = "pref_spacebar_logo_color",
            PREF_KEY_COLOR_SELECTION = "pref_spacebar_logo_color_selection", PREF_KEY_CUSTOM_COLOR = "pref_spacebar_logo_custom_color",
            PREF_KEY_ICON = "pref_spacebar_logo_icon", PREF_KEY_IMAGE = "pref_spacebar_logo_image",
            PREF_KEY_IMAGE_TINT = "pref_spacebar_logo_image_tint", PREF_KEY_SIZE_PERCENT = "pref_spacebar_logo_size_percent",
            PREF_KEY_LEGACY_SIZE_DP = "pref_spacebar_logo_size_dp", DEFAULT_COLOR_HEX = "#4285F4",
            COLOR_VALUE_AUTO = "AUTO", COLOR_SELECTION_CUSTOM = "CUSTOM", GOOGLE_BLUE = "#4285F4",
            GOOGLE_RED = "#EA4335", GOOGLE_YELLOW = "#FBBC04", GOOGLE_GREEN = "#34A853", BLACK = "#000000", WHITE = "#FFFFFF",
            ICON_GOOGLE_G = GboardSpacebarLogoContract.ICON_GOOGLE_G, ICON_HEART = GboardSpacebarLogoContract.ICON_HEART,
            ICON_EMOJI = GboardSpacebarLogoContract.ICON_EMOJI, ICON_GOOGLE_G_COLOR = GboardSpacebarLogoContract.ICON_GOOGLE_G_COLOR,
            ICON_CUSTOM_IMAGE = GboardSpacebarLogoContract.ICON_CUSTOM_IMAGE, DEFAULT_ICON = GboardSpacebarLogoContract.DEFAULT_ICON;
    public static final boolean DEFAULT_ENABLED = false;
    private static final List<String> PRESET_COLORS = Arrays.asList(GOOGLE_BLUE, GOOGLE_RED, GOOGLE_YELLOW, GOOGLE_GREEN, BLACK, WHITE);

    private GboardSpacebarLogoSettings() {}

    public static boolean readEnabled(SharedPreferences p) { return p != null && enabledValue(p.getAll().get(PREF_KEY_ENABLED)); }
    private static boolean enabledValue(Object raw) {
        if (raw instanceof Boolean b) return b;
        if (raw instanceof String s) { if ("true".equalsIgnoreCase(s)) return true; if ("false".equalsIgnoreCase(s)) return false; }
        return DEFAULT_ENABLED;
    }

    public static String readColorHex(SharedPreferences p) { return normalizeColorValue(str(p, PREF_KEY_COLOR)); }
    public static String readColorSelection(SharedPreferences p) {
        if (p == null) return DEFAULT_COLOR_HEX;
        String norm = normalizeColorSelection(str(p, PREF_KEY_COLOR_SELECTION));
        return norm != null ? norm : selectionForColorValue(readColorHex(p));
    }
    public static String readCustomColorHex(SharedPreferences p) { String s = str(p, PREF_KEY_CUSTOM_COLOR); return s == null ? null : tryNormalizeColorHex(s); }
    public static String readIcon(SharedPreferences p) { return GboardSpacebarLogoContract.normalizeIcon(str(p, PREF_KEY_ICON)); }
    public static String readImage(SharedPreferences p) { return GboardSpacebarLogoContract.boundedImageValue(str(p, PREF_KEY_IMAGE)); }
    public static boolean readImageTint(SharedPreferences p) {
        Object r = p == null ? null : p.getAll().get(PREF_KEY_IMAGE_TINT); return Boolean.TRUE.equals(r) || "true".equalsIgnoreCase(String.valueOf(r));
    }
    public static int readSizePercent(SharedPreferences p) { return sizePercentValue(p == null ? null : p.getAll()); }

    private static String str(SharedPreferences p, String k) { return p != null && p.getAll().get(k) instanceof String s ? s : null; }
    private static int sizePercentValue(Map<String, ?> v) {
        if (v == null) return GboardSpacebarLogoContract.DEFAULT_SIZE_PERCENT;
        Integer pct = storedInt(v.get(PREF_KEY_SIZE_PERCENT));
        if (pct != null) return GboardSpacebarLogoContract.normalizeSizePercent(pct);
        Integer legacy = storedInt(v.get(PREF_KEY_LEGACY_SIZE_DP));
        return legacy != null ? GboardSpacebarLogoContract.sizePercentFromLegacyDp(legacy) : GboardSpacebarLogoContract.DEFAULT_SIZE_PERCENT;
    }
    private static Integer storedInt(Object r) {
        if (r instanceof Integer v) return v;
        if (r instanceof String v) { try { return Integer.valueOf(v.trim()); } catch (NumberFormatException ignored) {} }
        return null;
    }

    public static boolean writeSizePercent(SharedPreferences p, int pct) {
        return p != null && GboardSpacebarLogoContract.isValidSizePercent(pct)
                && p.edit().putInt(PREF_KEY_SIZE_PERCENT, pct).remove(PREF_KEY_LEGACY_SIZE_DP).commit();
    }

    public static void ensureDefaults(SharedPreferences prefs) {
        if (prefs == null) return;
        synchronized (prefs) {
            SharedPreferences.Editor e = prefs.edit(); boolean changed = false;
            if (!prefs.contains(PREF_KEY_ENABLED)) { e.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); changed = true; }
            if (!prefs.contains(PREF_KEY_COLOR)) { e.putString(PREF_KEY_COLOR, DEFAULT_COLOR_HEX); changed = true; }
            if (!prefs.contains(PREF_KEY_COLOR_SELECTION)) {
                String c = readColorHex(prefs), s = selectionForColorValue(c);
                e.putString(PREF_KEY_COLOR_SELECTION, s);
                if (COLOR_SELECTION_CUSTOM.equals(s) && !prefs.contains(PREF_KEY_CUSTOM_COLOR)) e.putString(PREF_KEY_CUSTOM_COLOR, c);
                changed = true;
            }
            if (!prefs.contains(PREF_KEY_ICON)) { e.putString(PREF_KEY_ICON, DEFAULT_ICON); changed = true; }
            if (prefs.contains(PREF_KEY_LEGACY_SIZE_DP)) {
                e.putInt(PREF_KEY_SIZE_PERCENT, readSizePercent(prefs)).remove(PREF_KEY_LEGACY_SIZE_DP); changed = true;
            }
            if (changed) e.commit();
        }
    }

    public static boolean writeEnabled(Context c, boolean on) { return writePref(c, true, p -> writeEnabled(p, on), "write spacebar logo enabled state"); }
    static boolean writeEnabled(SharedPreferences p, boolean on) { return p != null && p.edit().putBoolean(PREF_KEY_ENABLED, on).commit(); }
    public static boolean writeColorHex(Context c, String hex) { return writePref(c, true, p -> writeColorHex(p, hex), "write spacebar logo color"); }
    static boolean writeColorHex(SharedPreferences p, String hex) {
        if (p == null) return false;
        String norm = normalizeColorValue(hex), sel = selectionForColorValue(norm);
        SharedPreferences.Editor e = p.edit().putString(PREF_KEY_COLOR, norm).putString(PREF_KEY_COLOR_SELECTION, sel);
        if (COLOR_SELECTION_CUSTOM.equals(sel)) e.putString(PREF_KEY_CUSTOM_COLOR, norm);
        return e.commit();
    }
    public static boolean writeCustomColor(Context c, String hex) { return writePref(c, true, p -> writeCustomColor(p, hex), "write custom spacebar logo color"); }
    static boolean writeCustomColor(SharedPreferences p, String hex) {
        if (p == null) return false; String norm = normalizeColorHex(hex);
        return p.edit().putString(PREF_KEY_COLOR, norm).putString(PREF_KEY_COLOR_SELECTION, COLOR_SELECTION_CUSTOM)
                .putString(PREF_KEY_CUSTOM_COLOR, norm).commit();
    }
    public static boolean writeIcon(Context c, String icon) { return writePref(c, true, p -> writeIcon(p, icon), "write spacebar logo icon"); }
    static boolean writeIcon(SharedPreferences p, String icon) {
        if (p == null) return false; synchronized (p) { return p.edit().putString(PREF_KEY_ICON, GboardSpacebarLogoContract.normalizeIcon(icon)).commit(); }
    }
    public static boolean writeImage(Context c, String img) {
        try { boolean ok = writeImage(GboardPatchesSettings.preferencesOrNull(c), img); refreshRuntime(c); return ok; }
        catch (Throwable t) { logWarningSafely("Failed to save spacebar image", t); return false; }
    }
    public static boolean removeImage(Context c) { return writePref(c, false, GboardSpacebarLogoSettings::removeImage, "remove spacebar image"); }
    public static boolean writeImageTint(Context c, boolean on) { return writePref(c, false, p -> writeImageTint(p, on), "change spacebar image color mode"); }
    public static boolean writeSizePercent(Context c, int pct) { return writePref(c, false, p -> writeSizePercent(p, pct), "change spacebar image size"); }

    private static boolean writePref(Context c, boolean strict, Function<SharedPreferences, Boolean> writer, String op) {
        try {
            if (strict && c == null) return false;
            boolean ok = writer.apply(strict ? GboardPatchesSettings.preferences(c) : GboardPatchesSettings.preferencesOrNull(c));
            if (ok) refreshRuntime(c); return ok;
        } catch (Throwable t) { logWarningSafely("Failed to " + op, t); return false; }
    }

    public static boolean writeImage(SharedPreferences prefs, String image) {
        String bounded = GboardSpacebarLogoContract.boundedImageValue(image);
        if (prefs == null || bounded.isEmpty()) return false;
        synchronized (prefs) {
            Map<String, ?> prev;
            try { prev = prefs.getAll(); } catch (Throwable t) { logWarningSafely("Failed to capture previous spacebar image", t); return false; }
            try {
                if (prefs.edit().putString(PREF_KEY_IMAGE, bounded).putBoolean(PREF_KEY_IMAGE_TINT, false)
                        .putString(PREF_KEY_ICON, ICON_CUSTOM_IMAGE).commit()) return true;
            } catch (Throwable t) { logWarningSafely("Failed to save spacebar image", t); }
            try {
                SharedPreferences.Editor editor = prefs.edit();
                for (String key : new String[] {PREF_KEY_IMAGE, PREF_KEY_IMAGE_TINT, PREF_KEY_ICON}) restoreImageField(editor, prev, key);
                if (!editor.commit()) logWarningSafely("Failed to persist previous spacebar image", null);
            } catch (Throwable t) { logWarningSafely("Failed to restore previous spacebar image", t); }
            return false;
        }
    }

    private static void restoreImageField(SharedPreferences.Editor e, Map<String, ?> prev, String k) {
        Object v = prev.get(k);
        if (v == null) e.remove(k);
        else if (v instanceof String s) e.putString(k, s);
        else if (v instanceof Boolean b) e.putBoolean(k, b);
        else if (v instanceof Integer n) e.putInt(k, n);
        else if (v instanceof Long n) e.putLong(k, n);
        else if (v instanceof Float n) e.putFloat(k, n);
        else if (v instanceof Set<?> vals) { Set<String> s = new HashSet<>(); for (Object i : vals) s.add((String) i); e.putStringSet(k, s); }
        else throw new IllegalArgumentException("Unsupported stored spacebar image field");
    }

    public static boolean removeImage(SharedPreferences prefs) {
        if (prefs == null) return false;
        synchronized (prefs) {
            SharedPreferences.Editor e = prefs.edit().remove(PREF_KEY_IMAGE).remove(PREF_KEY_IMAGE_TINT);
            if (ICON_CUSTOM_IMAGE.equals(readIcon(prefs))) e.putString(PREF_KEY_ICON, DEFAULT_ICON);
            return e.commit();
        }
    }
    public static boolean writeImageTint(SharedPreferences p, boolean on) {
        if (p == null) return false; synchronized (p) { return p.edit().putBoolean(PREF_KEY_IMAGE_TINT, on).commit(); }
    }
    public static boolean isAutomaticColor(String value) { return COLOR_VALUE_AUTO.equals(normalizeColorValue(value)); }
    public static String normalizeColorValue(String value) {
        String n = value == null ? "" : value.trim();
        return COLOR_VALUE_AUTO.equalsIgnoreCase(n) ? COLOR_VALUE_AUTO : normalizeColorHex(n);
    }
    public static String normalizeColorHex(String value) { String n = tryNormalizeColorHex(value); return n == null ? DEFAULT_COLOR_HEX : n; }
    public static String tryNormalizeColorHex(String value) {
        String n = value == null ? "" : value.trim(); if (n.startsWith("#")) n = n.substring(1);
        return (n.length() == 6 || n.length() == 8) && n.matches("[0-9a-fA-F]+") ? "#" + n.toUpperCase(Locale.ROOT) : null;
    }

    public static GboardSpacebarLogoRuntime.SettingsSnapshot snapshot(Context context) {
        try { return GboardPatchesSettings.readRuntimeSetting(context, GboardSpacebarLogoSettings::snapshotFromPreferences, disabledSnapshot()); }
        catch (Throwable t) { logWarningSafely("Failed to read spacebar logo settings", t); return disabledSnapshot(); }
    }

    static GboardSpacebarLogoRuntime.SettingsSnapshot snapshotFromPreferences(SharedPreferences prefs) {
        if (prefs == null) return disabledSnapshot();
        try {
            Map<String, ?> v = prefs.getAll();
            String color = normalizeColorValue(v.get(PREF_KEY_COLOR) instanceof String s ? s : null);
            return new GboardSpacebarLogoRuntime.SettingsSnapshot(
                    enabledValue(v.get(PREF_KEY_ENABLED)), !isAutomaticColor(color),
                    Color.parseColor(isAutomaticColor(color) ? DEFAULT_COLOR_HEX : color),
                    GboardSpacebarLogoContract.normalizeIcon(v.get(PREF_KEY_ICON) instanceof String s ? s : null),
                    GboardSpacebarLogoContract.boundedImageValue(v.get(PREF_KEY_IMAGE) instanceof String s ? s : null),
                    Boolean.TRUE.equals(v.get(PREF_KEY_IMAGE_TINT)) || "true".equalsIgnoreCase(String.valueOf(v.get(PREF_KEY_IMAGE_TINT))),
                    sizePercentValue(v));
        } catch (Throwable t) { logWarningSafely("Failed to read spacebar logo settings", t); return disabledSnapshot(); }
    }

    public static boolean refreshRuntime(Context context) {
        if (context == null) return false;
        try {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                Context app = context.getApplicationContext(), target = app != null ? app : context;
                return new Handler(Looper.getMainLooper()).post(() -> refreshRuntime(target));
            }
            GboardSpacebarLogoRuntime.refreshBoundSpacebars(snapshot(context)); return true;
        } catch (Throwable t) { logWarningSafely("Failed to refresh spacebar logo settings", t); return false; }
    }

    private static GboardSpacebarLogoRuntime.SettingsSnapshot disabledSnapshot() {
        return new GboardSpacebarLogoRuntime.SettingsSnapshot(false, false, 0, DEFAULT_ICON);
    }
    private static void logWarningSafely(String msg, Throwable t) { try { Log.w(TAG, msg, t); } catch (Throwable ignored) {} }
    private static String normalizeColorSelection(String value) {
        if (value == null) return null; String t = value.trim();
        if (COLOR_SELECTION_CUSTOM.equalsIgnoreCase(t)) return COLOR_SELECTION_CUSTOM;
        if (COLOR_VALUE_AUTO.equalsIgnoreCase(t)) return COLOR_VALUE_AUTO;
        String c = tryNormalizeColorHex(value); return PRESET_COLORS.contains(c) ? c : null;
    }
    private static String selectionForColorValue(String value) {
        if (isAutomaticColor(value)) return COLOR_VALUE_AUTO;
        String n = normalizeColorHex(value); return PRESET_COLORS.contains(n) ? n : COLOR_SELECTION_CUSTOM;
    }
}
