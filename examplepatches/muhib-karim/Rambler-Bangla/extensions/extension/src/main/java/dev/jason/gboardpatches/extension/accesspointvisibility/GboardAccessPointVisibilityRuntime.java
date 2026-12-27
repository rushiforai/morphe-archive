package dev.jason.gboardpatches.extension.accesspointvisibility;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Filters hidden access points out of the ordered toolbar/menu list built by Gboard. */
public final class GboardAccessPointVisibilityRuntime {
    public static final String PREF_KEY_HIDDEN_TOKENS = "pref_access_point_hidden_tokens";
    private static volatile Field cachedTokenField;
    private static volatile Class<?> cachedTokenOwner;
    private static volatile Context applicationContext;

    private GboardAccessPointVisibilityRuntime() { }

    public static void attachContext(Context context) {
        try {
            Context app = context == null ? null : context.getApplicationContext();
            applicationContext = app != null ? app : context;
        } catch (Throwable ignored) { }
    }

    private static SharedPreferences preferences() {
        Context context = applicationContext;
        if (context != null) {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs != null) return prefs;
        }
        return GboardFlagRuntimeContext.preferencesOrNull();
    }

    /** Bytecode entry point: keeps every access point when no preference is readable. */
    public static List<Object> filterAccessPoints(List<Object> accessPoints) {
        if (accessPoints == null || accessPoints.isEmpty()) return accessPoints;
        try {
            SharedPreferences prefs = preferences();
            Set<String> hidden = readHidden(prefs);
            if (hidden.isEmpty()) return new ArrayList<>(accessPoints);
            android.util.Log.i("GboardPatches", "access point visibility: hiding " + hidden.size() + " token(s)");
            return filterAccessPoints(accessPoints, prefs);
        } catch (Throwable ignored) { return accessPoints; }
    }

    static List<Object> filterAccessPoints(List<?> accessPoints, SharedPreferences prefs) {
        if (accessPoints == null) return null;
        try {
            Set<String> hidden = readHidden(prefs);
            if (hidden.isEmpty()) return new ArrayList<>(accessPoints);
            List<Object> filtered = new ArrayList<>(accessPoints.size());
            for (Object item : accessPoints) {
                String token = accessPointToken(item);
                if (token != null && hidden.contains(token)) continue;
                filtered.add(item);
            }
            // Never leave Gboard with an empty toolbar/menu list; fall back to the full list.
            return filtered.isEmpty() ? new ArrayList<>(accessPoints) : filtered;
        } catch (Throwable ignored) { return new ArrayList<>(accessPoints); }
    }

    public static String accessPointToken(Object accessPoint) {
        if (accessPoint == null) return null;
        try {
            Class<?> type = accessPoint.getClass();
            Field field = cachedTokenField;
            if (field == null || cachedTokenOwner != type) {
                field = GboardReflect.findField(type, "b");
                if (field == null || field.getType() != String.class) return null;
                field.setAccessible(true);
                cachedTokenField = field;
                cachedTokenOwner = type;
            }
            Object value = field.get(accessPoint);
            return value instanceof String s && !s.trim().isEmpty() ? s : null;
        } catch (Throwable ignored) { return null; }
    }

    public static Set<String> readHidden(SharedPreferences prefs) {
        if (prefs == null) return Collections.emptySet();
        try {
            Set<String> stored = prefs.getStringSet(PREF_KEY_HIDDEN_TOKENS, null);
            return stored == null || stored.isEmpty() ? Collections.emptySet() : new HashSet<>(stored);
        } catch (Throwable ignored) { return Collections.emptySet(); }
    }

    public static boolean isHidden(SharedPreferences prefs, String token) {
        return token != null && !token.isEmpty() && readHidden(prefs).contains(token);
    }

    public static boolean setHidden(SharedPreferences prefs, String token, boolean hidden) {
        if (prefs == null || token == null || token.trim().isEmpty()) return false;
        try {
            Set<String> next = new HashSet<>(readHidden(prefs));
            if (hidden) next.add(token); else next.remove(token);
            return prefs.edit().putStringSet(PREF_KEY_HIDDEN_TOKENS, next).commit();
        } catch (Throwable ignored) { return false; }
    }

    public static boolean reset(SharedPreferences prefs) {
        if (prefs == null) return false;
        try { return prefs.edit().remove(PREF_KEY_HIDDEN_TOKENS).commit(); }
        catch (Throwable ignored) { return false; }
    }
}
