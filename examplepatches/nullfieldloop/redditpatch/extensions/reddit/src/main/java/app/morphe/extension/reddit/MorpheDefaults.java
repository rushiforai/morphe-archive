/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

import java.lang.reflect.Field;

/**
 * Turns on the MorpheApp/morphe-patches settings that redditpatch works best with, once, on first launch.
 *
 * <p>A setting is only written when MorpheApp's Reddit patches are installed and the user has never
 * changed that setting. After the first launch nothing is written again, so the user can turn it off
 * in Morphe's settings and it stays off.
 */
public final class MorpheDefaults {
    private static final String TAG = "redditpatch";

    static final String MORPHE_PREFS = "morphe_prefs";
    static final String MORPHE_SETTINGS_CLASS = "app.morphe.extension.reddit.settings.Settings";
    private static final String MORPHE_UTILS_CLASS = "app.morphe.extension.shared.Utils";

    /** Our own flag: set after the first launch so we never write Morphe's settings again. */
    static final String KEY_APPLIED = "morphe_recommended_applied";

    /** Morphe preference key, value and the static field on MorpheApp's Settings class. */
    static final String[][] RECOMMENDED = {
        {"morphe_home_feed_tabs", "true", "HOME_FEED_TABS"},
    };

    private MorpheDefaults() {}

    /** True when the recommended value should be written for a key. */
    static boolean shouldWrite(boolean alreadyApplied, boolean morpheInstalled, boolean userSetKey) {
        return !alreadyApplied && morpheInstalled && !userSetKey;
    }

    public static void apply(Context context, SharedPreferences ours) {
        try {
            if (context == null || ours == null || ours.getBoolean(KEY_APPLIED, false)) return;
            ClassLoader loader = MorpheDefaults.class.getClassLoader();
            boolean installed = isPresent(MORPHE_SETTINGS_CLASS, loader);
            if (installed) {
                SharedPreferences morphe = context.getApplicationContext()
                    .getSharedPreferences(MORPHE_PREFS, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = morphe.edit();
                boolean wrote = false;
                for (String[] setting : RECOMMENDED) {
                    if (shouldWrite(false, true, morphe.contains(setting[0]))) {
                        editor.putBoolean(setting[0], Boolean.parseBoolean(setting[1]));
                        wrote = true;
                    }
                }
                if (wrote) {
                    editor.commit();
                    // MorpheApp may have read its settings already this launch. Once its context is set,
                    // ask each setting to reload from preferences so the change applies straight away.
                    new Handler(Looper.getMainLooper()).post(() -> reloadLoadedSettings(loader));
                }
            }
            ours.edit().putBoolean(KEY_APPLIED, true).apply();
        } catch (Throwable t) {
            Log.w(TAG, "Could not apply recommended Morphe settings", t);
        }
    }

    static final String KEY_HOME_FEED_TABS = "morphe_home_feed_tabs";
    private static final String FIELD_HOME_FEED_TABS = "HOME_FEED_TABS";

    /** True when MorpheApp/morphe-patches' Reddit settings are in this app. */
    public static boolean isMorpheInstalled() {
        return isPresent(MORPHE_SETTINGS_CLASS, MorpheDefaults.class.getClassLoader());
    }

    /** MorpheApp's "Home feed tabs" setting (Morphe settings → Feed → Home tabs). */
    public static boolean isHomeFeedTabsEnabled(Context context) {
        if (context == null) return false;
        return context.getApplicationContext().getSharedPreferences(MORPHE_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_HOME_FEED_TABS, false);
    }

    /** Sets MorpheApp's "Home feed tabs" setting, through MorpheApp when it is loaded so its screen agrees. */
    public static void setHomeFeedTabsEnabled(Context context, boolean enabled) {
        setMorpheBoolean(context, KEY_HOME_FEED_TABS, FIELD_HOME_FEED_TABS, enabled);
    }

    static final String KEY_NAVIGATION_BAR_TABS = "morphe_navigation_bar_tabs";
    private static final String FIELD_NAVIGATION_BAR_TABS = "NAVIGATION_BAR_TABS";

    /**
     * MorpheApp's "Edit navigation bar" list: tab names in order, "-" marks a hidden tab, at most 5 shown.
     * redditpatch's Refresh and Anon buttons are Reddit's Answers and Games tabs, so they must be listed as shown.
     */
    static final String RECOMMENDED_NAVIGATION_BAR =
        "Home,Answers,Games,Profile,-UnifiedInbox,-Inbox,-Communities,-Post,-Chat,-MyCommunities";

    /** Further MorpheApp settings the "Apply recommended Morphe settings" button sets (key, value, field). */
    static final String[][] RECOMMENDED_ON_APPLY = {
        {"morphe_disable_bottom_bar_auto_hide", "true", "DISABLE_BOTTOM_BAR_AUTO_HIDE"},
        {"morphe_disable_home_feed_auto_refresh", "true", "DISABLE_HOME_FEED_AUTO_REFRESH"},
        {"morphe_disable_refresh_on_back", "true", "DISABLE_REFRESH_ON_BACK"},
        {"morphe_hide_reddit_pro_shelf", "true", "HIDE_REDDIT_PRO_SHELF"},
        {"morphe_hide_games_on_reddit_shelf", "true", "HIDE_GAMES_ON_REDDIT_SHELF"},
        {"morphe_hide_recently_visited_shelf", "false", "HIDE_RECENTLY_VISITED_SHELF"},
        {"morphe_hide_resources_shelf", "true", "HIDE_RESOURCES_SHELF"},
    };

    /**
     * Sets every recommended setting now, even if the user changed it before: MorpheApp's Home feed tabs on,
     * redditpatch's RIF bottom toolbar on, MorpheApp's navigation bar to Home, Refresh, Anon, Profile, and
     * the settings in {@link #RECOMMENDED_ON_APPLY}.
     */
    public static void applyRecommended(Context context) {
        for (String[] setting : RECOMMENDED) {
            setMorpheBoolean(context, setting[0], setting[2], Boolean.parseBoolean(setting[1]));
        }
        for (String[] setting : RECOMMENDED_ON_APPLY) {
            setMorpheBoolean(context, setting[0], setting[2], Boolean.parseBoolean(setting[1]));
        }
        RedditPatchSettings.setRifBottomToolbarEnabled(true);
        // redditpatch's drawer clutter switch hides Games and Recently visited together. MorpheApp now hides Games,
        // so turn ours off to let Recently visited show.
        RedditPatchSettings.setHideDrawerClutterEnabled(false);
        setMorphe(context, KEY_NAVIGATION_BAR_TABS, FIELD_NAVIGATION_BAR_TABS, RECOMMENDED_NAVIGATION_BAR);
    }

    /** Restarts Reddit so MorpheApp reads its settings again. */
    public static void restartApp(Activity activity) {
        if (activity == null) return;
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null) return;
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(launch);
        activity.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private static void setMorpheBoolean(Context context, String key, String field, boolean value) {
        setMorphe(context, key, field, Boolean.valueOf(value));
    }

    /** Saves a Boolean or String MorpheApp setting, through MorpheApp when it is loaded so its screens agree. */
    private static void setMorphe(Context context, String key, String field, Object value) {
        if (context == null) return;
        try {
            if (saveThroughMorphe(field, value)) return;
        } catch (Throwable t) {
            Log.w(TAG, "Saving " + key + " directly", t);
        }
        SharedPreferences.Editor editor = context.getApplicationContext()
            .getSharedPreferences(MORPHE_PREFS, Context.MODE_PRIVATE).edit();
        if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
        else editor.putString(key, String.valueOf(value));
        editor.commit();
    }

    private static boolean saveThroughMorphe(String field, Object value) throws Exception {
        ClassLoader loader = MorpheDefaults.class.getClassLoader();
        if (!morpheContextReady(loader)) return false;
        Object setting = Class.forName(MORPHE_SETTINGS_CLASS, true, loader).getField(field).get(null);
        if (setting == null) return false;
        Class<?> base = Class.forName("app.morphe.extension.shared.settings.Setting", false, loader);
        base.getMethod("save", Object.class).invoke(setting, value);
        return true;
    }

    /** MorpheApp's settings need its context to initialise; never be the one to initialise them first. */
    private static boolean morpheContextReady(ClassLoader loader) throws Exception {
        Field ctx = Class.forName(MORPHE_UTILS_CLASS, true, loader).getDeclaredField("context");
        ctx.setAccessible(true);
        return ctx.get(null) != null;
    }

    private static boolean isPresent(String name, ClassLoader loader) {
        try {
            Class.forName(name, false, loader);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void reloadLoadedSettings(ClassLoader loader) {
        try {
            if (!morpheContextReady(loader)) return;
            Class<?> settings = Class.forName(MORPHE_SETTINGS_CLASS, true, loader);
            for (String[] setting : RECOMMENDED) {
                Object value = settings.getField(setting[2]).get(null);
                if (value != null) value.getClass().getMethod("load").invoke(value);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Morphe settings will apply on the next launch", t);
        }
    }
}
