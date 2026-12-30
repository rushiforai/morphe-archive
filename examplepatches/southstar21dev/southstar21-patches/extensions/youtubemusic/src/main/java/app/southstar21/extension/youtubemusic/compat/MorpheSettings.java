package app.southstar21.extension.youtubemusic.compat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.util.Log;

import org.xmlpull.v1.XmlPullParser;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Reads the settings of Morphe Patches' own YouTube Music patches, applied in the same app, so
 * the menu can say which of them clash with these patches, and turns one off when asked to.
 * Never throws: without Morphe Patches every setting reads as off and nothing is in the build.
 * <p>
 * Their settings live in {@code morphe_prefs}, and each one is also an object in their
 * extension that keeps its value in memory. Reading and resetting go through that object, so
 * their code sees the change at once; the preferences are only a fallback. Their extension is
 * there whenever their MicroG support is, so which of their patches were applied comes from
 * their settings screen ({@code res/xml/morphe_prefs.xml}), which lists only those.
 */
final class MorpheSettings {
    /** Holds every Morphe Patches setting for YouTube Music: loading it registers them all. */
    private static final String SETTINGS_CLASS = "app.morphe.extension.music.settings.Settings";
    private static final String SETTING_CLASS = "app.morphe.extension.shared.settings.Setting";
    static final String PREFERENCES = "morphe_prefs";
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";

    private static boolean looked;
    private static Class<?> settingClass;
    private static Method fromPath;
    private static Method get;
    private static Method resetToDefault;
    private static Set<String> keys;
    /** Keys already logged as unknown to their extension, so each is logged once. */
    private static final Set<String> unknown = Collections.synchronizedSet(new HashSet<>());

    private MorpheSettings() {
    }

    /** Whether Morphe Patches' YouTube Music extension is in this app. */
    static boolean installed() {
        return setting() != null;
    }

    /**
     * Whether the Morphe Patches patch behind {@code key} was applied: its settings screen lists
     * it. If that screen can't be read, any key counts as in while their extension is there.
     */
    static boolean inBuild(String key) {
        if (!installed()) return false;
        Set<String> known = keys();
        return known.isEmpty() || known.contains(key);
    }

    /**
     * The value of their boolean setting {@code key}, or {@code fallback} if it can't be read. A
     * key their extension doesn't know (renamed or dropped in another Morphe Patches) reads as
     * {@code fallback}, not as a value left behind in their preferences.
     */
    static boolean bool(String key, boolean fallback) {
        try {
            Object setting = find(key);
            if (setting == null) return fallback;
            Object value = get.invoke(setting);
            if (value instanceof Boolean) return (Boolean) value;
        } catch (Throwable ignored) {
            // Falls back to the preferences.
        }
        SharedPreferences prefs = preferences();
        if (prefs == null) return fallback;
        try {
            return prefs.getBoolean(key, fallback);
        } catch (Throwable t) {
            return fallback;
        }
    }

    /** The value of their setting {@code key} as text (a choice's name), or {@code fallback} if it can't be read. */
    static String text(String key, String fallback) {
        try {
            Object setting = find(key);
            Object value = setting == null ? null : get.invoke(setting);
            return value == null ? fallback : value.toString();
        } catch (Throwable t) {
            return fallback;
        }
    }

    /**
     * Puts their setting {@code key} back to its default (off for every known clash), through
     * their own setting object, so the value they keep in memory changes too. If that can't be
     * found, the key is removed from their preferences, which they read as the default after a
     * restart. False if neither worked.
     */
    static boolean reset(String key) {
        try {
            Object setting = find(key);
            if (setting != null) {
                resetToDefault.invoke(setting);
                return true;
            }
        } catch (Throwable ignored) {
            // Falls back to the preferences.
        }
        SharedPreferences prefs = preferences();
        try {
            return prefs != null && prefs.edit().remove(key).commit();
        } catch (Throwable t) {
            return false;
        }
    }

    static SharedPreferences preferences() {
        Context context = Settings.context();
        return context == null ? null : context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Their setting object for {@code key}, or null. */
    private static Object find(String key) throws Exception {
        if (setting() == null) return null;
        Object found = fromPath.invoke(null, key);
        // A key that clash checks rely on, gone from their extension: those checks read it as
        // off from now on, so say so once.
        if (found == null && unknown.add(key)) {
            Log.w(YouTubeMusicHooks.TAG, "Morphe Patches has no setting " + key + ": its clash check reads it as off");
        }
        return found;
    }

    /** Their Setting class with its methods looked up, once; null without Morphe Patches. */
    private static synchronized Class<?> setting() {
        if (!looked) {
            looked = true;
            try {
                ClassLoader loader = MorpheSettings.class.getClassLoader();
                // Loading their YouTube Music settings registers every one of them by key.
                Class.forName(SETTINGS_CLASS, true, loader);
                Class<?> c = Class.forName(SETTING_CLASS, true, loader);
                fromPath = c.getMethod("getSettingFromPath", String.class);
                get = c.getMethod("get");
                resetToDefault = c.getMethod("resetToDefault");
                settingClass = c;
            } catch (Throwable t) {
                settingClass = null;
                // Their MicroG support, which these patches require, brings their extension:
                // without it found, the Compatibility page can't see any clash.
                Log.w(YouTubeMusicHooks.TAG, "Morphe Patches' settings can't be read", t);
            }
        }
        return settingClass;
    }

    /** The keys their settings screen lists, read once; empty if it can't be read. */
    private static synchronized Set<String> keys() {
        if (keys != null) return keys;
        Set<String> found = new HashSet<>();
        Context context = Settings.context();
        // Not known yet: asked again later rather than kept as unreadable.
        if (context == null) return Collections.emptySet();
        XmlResourceParser parser = null;
        try {
            Resources res = context.getResources();
            int id = Res.id(context, PREFERENCES, "xml");
            if (id != 0) {
                parser = res.getXml(id);
                for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT;
                     event = parser.next()) {
                    if (event != XmlPullParser.START_TAG) continue;
                    String key = parser.getAttributeValue(ANDROID, "key");
                    if (key != null) found.add(key);
                }
            }
        } catch (Throwable ignored) {
            // Unreadable: every key counts as in (see inBuild).
        } finally {
            if (parser != null) parser.close();
        }
        keys = Collections.unmodifiableSet(found);
        return keys;
    }
}
