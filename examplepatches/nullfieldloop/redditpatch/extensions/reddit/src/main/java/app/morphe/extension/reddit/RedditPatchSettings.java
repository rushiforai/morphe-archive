/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Runtime preferences for redditpatch features, persisted in app-private SharedPreferences.
 */
public final class RedditPatchSettings {
    public static final String PREFS_NAME = "redditpatch_morphe_prefs";
    public static final String KEY_PERSISTENT_INCOGNITO = "persistent_incognito";
    public static final String KEY_SANITIZE_SHARE_LINKS = "sanitize_share_links";
    public static final String KEY_HIDE_DRAWER_CLUTTER = "hide_drawer_clutter";
    public static final String KEY_RIF_BOTTOM_TOOLBAR = "rif_bottom_toolbar";
    public static final String KEY_DISABLE_AUTOPLAY = "disable_autoplay";
    public static final String KEY_COMPACT_FEED = "compact_feed";

    private static volatile SharedPreferences prefs;

    private RedditPatchSettings() {}

    public static void init(Context context) {
        if (context == null) return;
        RAllFeedHelper.init(context);
        IncognitoQuickToggleHelper.init(context);
        FeedViewModeHelper.init(context);
        RifBottomToolbarHelper.init(context);
        MorpheSettingsBridge.init(context);
        SharedPreferences sp = context.getApplicationContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs = sp;
        MorpheDefaults.apply(context, sp);
        IncognitoPersistenceHelper.setPersistenceEnabled(sp.getBoolean(KEY_PERSISTENT_INCOGNITO, true));
    }

    public static boolean isPersistentIncognitoEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_PERSISTENT_INCOGNITO, true);
    }

    public static void setPersistentIncognitoEnabled(boolean enabled) {
        IncognitoPersistenceHelper.setPersistenceEnabled(enabled);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_PERSISTENT_INCOGNITO, enabled).apply();
        }
    }

    public static boolean isSanitizeShareLinksEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_SANITIZE_SHARE_LINKS, true);
    }

    public static void setSanitizeShareLinksEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_SANITIZE_SHARE_LINKS, enabled).apply();
        }
    }

    public static boolean isHideDrawerClutterEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_HIDE_DRAWER_CLUTTER, true);
    }

    public static void setHideDrawerClutterEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_HIDE_DRAWER_CLUTTER, enabled).apply();
        }
    }

    public static boolean isRifBottomToolbarEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_RIF_BOTTOM_TOOLBAR, true);
    }

    public static void setRifBottomToolbarEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_RIF_BOTTOM_TOOLBAR, enabled).apply();
        }
    }

    public static boolean isDisableAutoplayEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_DISABLE_AUTOPLAY, true);
    }

    public static void setDisableAutoplayEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_DISABLE_AUTOPLAY, enabled).apply();
        }
    }

    public static boolean isCompactFeedEnabled() {
        SharedPreferences sp = prefs;
        return sp == null || sp.getBoolean(KEY_COMPACT_FEED, true);
    }

    public static void setCompactFeedEnabled(boolean enabled) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(KEY_COMPACT_FEED, enabled).apply();
        }
    }

    /** Patched Link.isPdpAutoplayAllowed(): no autoplay on post pages while "Disable autoplay" is on. */
    public static boolean filterPdpAutoplay(boolean allowed) {
        return !isDisableAutoplayEnabled() && allowed;
    }

    /**
     * Patched default feed view: keeps the patched Classic/Compact default while the switch is on, otherwise
     * returns Reddit's own default (Card). The enum is looked up by name so no Reddit classes are needed here.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object defaultFeedViewMode(Object patchedDefault) {
        if (patchedDefault == null || isCompactFeedEnabled()) return patchedDefault;
        try {
            return Enum.valueOf((Class) ((Enum<?>) patchedDefault).getDeclaringClass(), "CARD");
        } catch (Throwable t) {
            return patchedDefault;
        }
    }
}
