/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The on/off switches of the patches that can be turned off from the Roveridev patches menu.
 *
 * Each patch registers itself when the app starts, which tells the menu it was applied. A switch
 * is read once per process, at that moment, so a change takes effect after Shopee restarts.
 */
public final class PatchSettings {

    public static final String SPONSORED_ITEMS = "remove_sponsored_items";
    public static final String PROMOTIONAL_POPUPS = "remove_promotional_popups";
    public static final String FLOATING_NAVIGATION_BAR = "floating_navigation_bar";
    public static final String DARK_MODE = "dark_mode";
    public static final String ANALYTICS = "disable_analytics";
    public static final String COOKIES = "reject_cookies";

    private static final String TAG = "PatchSettings";
    private static final String PREFERENCES = "roveridev_patches";

    private static final Set<String> applied = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final Map<String, Boolean> running = new ConcurrentHashMap<>();

    private PatchSettings() {
    }

    /**
     * Called by a patch when the app starts. Records that the patch was applied and returns
     * whether its switch is on.
     */
    public static boolean register(Context context, String key) {
        applied.add(key);
        Boolean enabled = running.get(key);
        if (enabled == null) {
            enabled = read(context, key);
            running.put(key, enabled);
        }
        return enabled;
    }

    /** Whether the patch is on in this process. A patch that never registered is on. */
    public static boolean isEnabled(String key) {
        Boolean enabled = running.get(key);
        return enabled == null || enabled;
    }

    static boolean isApplied(String key) {
        return applied.contains(key);
    }

    /** The saved switch, which may differ from the running one until Shopee restarts. */
    static boolean isSaved(Context context, String key) {
        return read(context, key);
    }

    static void save(Context context, String key, boolean enabled) {
        try {
            preferences(context).edit().putBoolean(key, enabled).apply();
        } catch (Throwable ex) {
            Log.w(TAG, "Could not save " + key, ex);
        }
    }

    /** Whether the saved switch differs from the one this process started with. */
    static boolean needsRestart(Context context, String key) {
        return read(context, key) != isEnabled(key);
    }

    private static boolean read(Context context, String key) {
        if (android.os.Process.isIsolated()) {
            return true;
        }
        try {
            return preferences(context).getBoolean(key, true);
        } catch (Throwable ex) {
            // A process without a data directory keeps the patch on.
            return true;
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
