package dev.jason.gboardpatches.extension.accesspointvisibility;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Filters hidden access points out of the ordered toolbar/menu list built by Gboard. */
public final class GboardAccessPointVisibilityRuntime {
    public static final String PREF_KEY_HIDDEN_TOKENS = "pref_access_point_hidden_tokens";
    private static final String TAG = "GboardPatches";
    private static final int ACCESS_POINTS_PANEL_EDIT_BUTTON_ID = 0x7f0b0089;
    private static volatile Field cachedTokenField;
    private static volatile Class<?> cachedTokenOwner;
    private static volatile Context applicationContext;

    private GboardAccessPointVisibilityRuntime() { }

    /**
     * Keeps the toolbar panel edit button only when the panel has items to edit.
     *
     * Gboard's AccessPointsPanelV2 keeps showing the pencil (field j) after the controller
     * removes every overflow item. {@code o()} is the stock method that reconciles the bottom
     * bar, so this hook runs before it and removes the pencil when field {@code a} is empty.
     */
    public static void onAccessPointsPanelLayout(Object panel) {
        if (!(panel instanceof View view)) return;
        try {
            Object rawItems = GboardReflect.getField(view, "a");
            if (!(rawItems instanceof List<?> items)) return;
            Object fieldButton = null;
            try { fieldButton = GboardReflect.getField(view, "f"); } catch (Throwable ignored) { }
            View editButton = fieldButton instanceof View v ? v : view.findViewById(ACCESS_POINTS_PANEL_EDIT_BUTTON_ID);
            if (editButton == null) return;
            boolean visible = !items.isEmpty();
            if (visible) {
                Object requested = GboardReflect.getField(view, "j");
                if (!(requested instanceof Boolean editButtonRequested)) return;
                visible = editButtonRequested;
            }
            int visibility = visible ? View.VISIBLE : View.GONE;
            if (editButton.getVisibility() != visibility) editButton.setVisibility(visibility);
        } catch (Throwable ignored) { }
    }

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
            return filtered;
        } catch (Throwable ignored) { return new ArrayList<>(accessPoints); }
    }

    /** Rebuild the active Gboard controller's bar and overflow lists immediately after a toggle. */
    public static void refreshLiveController() {
        refreshController(GboardAccessPointContributionsRuntime.activeController());
        try { GboardSecondToolbarRuntime.requestLiveRefresh(); } catch (Throwable ignored) { }
    }

    static void refreshController(Object controller) {
        if (controller == null) return;
        try {
            Class<?> type = controller.getClass();
            Method listMethod = type.getDeclaredMethod("w");
            listMethod.setAccessible(true);
            Object list = listMethod.invoke(controller);
            if (!(list instanceof List<?>)) return;
            try {
                Field panelField = type.getDeclaredField("j");
                panelField.setAccessible(true);
                Method updateMethod = type.getDeclaredMethod("E", List.class);
                updateMethod.setAccessible(true);
                if (panelField.get(controller) != null) {
                    updateMethod.invoke(controller, list);
                    return;
                }
            } catch (NoSuchFieldException | NoSuchMethodException ignored) {
                // Fall through to the controller's own refresh method on target variants.
            }
            Method refreshMethod = type.getDeclaredMethod("G");
            refreshMethod.setAccessible(true);
            refreshMethod.invoke(controller);
        } catch (Throwable failure) {
            Log.w(TAG, "Could not refresh live access point toolbar", failure);
        }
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
            boolean saved = prefs.edit().putStringSet(PREF_KEY_HIDDEN_TOKENS, next).commit();
            if (saved) refreshLiveController();
            return saved;
        } catch (Throwable ignored) { return false; }
    }

    public static boolean reset(SharedPreferences prefs) {
        if (prefs == null) return false;
        try {
            boolean saved = prefs.edit().remove(PREF_KEY_HIDDEN_TOKENS).commit();
            if (saved) refreshLiveController();
            return saved;
        }
        catch (Throwable ignored) { return false; }
    }
}
