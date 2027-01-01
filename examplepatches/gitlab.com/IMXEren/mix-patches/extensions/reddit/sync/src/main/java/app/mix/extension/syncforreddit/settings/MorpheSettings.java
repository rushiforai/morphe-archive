/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.XmlResourceParser;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import app.mix.extension.syncforreddit.oauth.OAuthClientSettings;
import app.mix.extension.syncforreddit.web.WebSessionSettingsUi;

import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class MorpheSettings {
    private static final String RESET_MARKER = "morphe_reset_scope";
    private static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";
    private static final String APP_NS = "http://schemas.android.com/apk/res-auto";
    private static final Set<SharedPreferences> SEEDED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final String KEY_PREFIX = "morphe_";
    private static final float DISABLED_ALPHA = 0.4f;
    // Sync's own Links screen, which lists each custom feed's "Links opened in app" setting.
    private static final String SYNC_LINKS_SCREEN = "cat_links";
    // Sync's own Filters screen, which lists the keyword filter matching settings.
    private static final String SYNC_FILTERS_SCREEN = "cat_filters";

    private MorpheSettings() {
    }

    private enum Screen {
        ROOT(-101, "morphe_settings", "Morphe Settings"),
        SPOOF_CLIENT(-102, "morphe_spoof_client", "Spoof client"),
        RESTORE_CONTENT(-103, "morphe_restore", "Restore content"),
        WEBVIEW(-104, "morphe_web", "WebView"),
        CUSTOM_FEED(-105, "morphe_custom_feed", "Custom feed"),
        DIAGNOSTICS(-106, "morphe_diagnostics", "Diagnostics"),
        TRANSLATION(-107, "morphe_translation", "Translation"),
        FONTS(-108, "morphe_fonts", "Fonts");

        final int mode;
        final String resource;
        final String title;

        Screen(int mode, String resource, String title) {
            this.mode = mode;
            this.resource = resource;
            this.title = title;
        }

        static Screen from(int mode) {
            for (Screen screen : values()) {
                if (screen.mode == mode) return screen;
            }
            return null;
        }
    }

    public static int screenResource(Context context, int mode) {
        Screen screen = Screen.from(mode);
        return screen == null ? 0 : context.getResources().getIdentifier(
                screen.resource, "xml", context.getPackageName());
    }

    public static String screenTitle(int mode) {
        Screen screen = Screen.from(mode);
        return screen == null ? null : screen.title;
    }

    public static Object createNative(int mode) {
        return switch (mode) {
            case -101 -> new MorpheFragment();
            case -102 -> new SpoofClientSettingsUi.SpoofFragment();
            case -103 -> new RestoreFragment();
            case -104 -> new WebSessionSettingsUi.WebFragment();
            case -105 -> new CustomFeedFragment();
            case -106 -> new DiagnosticsSettingsUi.DiagnosticsFragment();
            case -107 -> new TranslationFragment();
            case -108 -> new FontsFragment();
            default -> null;
        };
    }

    public static class MorpheFragment {
    }

    public static class RestoreFragment {
    }

    public static class CustomFeedFragment {
    }

    public static class TranslationFragment {
    }

    public static class FontsFragment {
    }

    public static class CacheClickListener {
    }

    public static void prepareRestore(JSONObject backup) throws JSONException {
        PreferenceMigrations.prepareRestore(backup);
    }

    public static void restoreFromBackup(JSONObject backup) throws JSONException {
        OAuthClientSettings.restoreFromBackup(backup);
    }

    public static ArrayList<String> resetKeys(int mode) {
        ArrayList<String> keys = new ArrayList<>();
        Screen screen = Screen.from(mode);
        if (screen == null) return keys;
        collectKeys(Utils.getContext(), screen, keys, new HashSet<>());
        if (screen == Screen.ROOT || screen == Screen.SPOOF_CLIENT) keys.add(RESET_MARKER);
        return keys;
    }

    private static void collectKeys(Context context, Screen screen, ArrayList<String> keys, Set<Screen> seen) {
        if (!seen.add(screen)) return;
        try (XmlResourceParser xml = context.getResources().getXml(screenResource(context, screen.mode))) {
            while (xml.next() != XmlPullParser.END_DOCUMENT) {
                if (xml.getEventType() != XmlPullParser.START_TAG) continue;
                Screen nested = Screen.from(xml.getAttributeIntValue(APP_NS, "preference_ref", 0));
                if (nested != null) collectKeys(context, nested, keys, seen);
                String key = xml.getAttributeValue(ANDROID_NS, "key");
                if (key != null && xml.getAttributeBooleanValue(ANDROID_NS, "persistent", true)) keys.add(key);
            }
        } catch (IOException | XmlPullParserException e) {
            throw new IllegalStateException("Cannot read Morphe Settings XML", e);
        }
    }

    /**
     * The settings with every unset Morphe checkbox and list given its default from the settings XML, so the XML
     * is the only place a default is written. Read them without a fallback.
     */
    public static SharedPreferences withDefaults(SharedPreferences preferences) {
        synchronized (SEEDED) {
            if (!SEEDED.add(preferences)) return preferences;
        }
        Context context = Utils.getContext();
        SharedPreferences.Editor editor = null;
        List<String> resources = new ArrayList<>();
        for (Screen screen : Screen.values()) resources.add(screen.resource);
        resources.add(SYNC_LINKS_SCREEN);
        resources.add(SYNC_FILTERS_SCREEN);
        for (String resource : resources) {
            int id = context.getResources().getIdentifier(resource, "xml", context.getPackageName());
            if (id == 0) continue;
            try (XmlResourceParser xml = context.getResources().getXml(id)) {
                while (xml.next() != XmlPullParser.END_DOCUMENT) {
                    if (xml.getEventType() != XmlPullParser.START_TAG) continue;
                    String key = xml.getAttributeValue(ANDROID_NS, "key");
                    String value = xml.getAttributeValue(ANDROID_NS, "defaultValue");
                    if (key == null || !key.startsWith(KEY_PREFIX) || preferences.contains(key) || value == null) continue;
                    boolean list = xml.getName().endsWith("ListPreference");
                    if (!list && !"true".equals(value) && !"false".equals(value)) continue;
                    if (editor == null) editor = preferences.edit();
                    if (list) editor.putString(key, value);
                    else editor.putBoolean(key, Boolean.parseBoolean(value));
                }
            } catch (IOException | XmlPullParserException e) {
                throw new IllegalStateException("Cannot read settings XML " + resource, e);
            }
        }
        if (editor != null) editor.apply();
        return preferences;
    }

    public static void afterReset(ArrayList<String> keys) {
        if (keys.contains(RESET_MARKER)) OAuthClientSettings.resetStoredSettings();
    }

    public static boolean clearMediaCache() {
        clearNativeMediaCache();
        Toast.makeText(Utils.getContext(), "Media cache cleared", Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void clearNativeMediaCache() {
        throw new IllegalStateException("Sync media cache bridge is not patched");
    }

    /**
     * Fades a setting that depends on one that is off. Sync has no look for that: it keeps the text bright
     * and its colors turn the switch dark.
     */
    public static void showEnabled(View row, String key, boolean enabled) {
        boolean faded = !enabled && key != null && key.startsWith(KEY_PREFIX);
        row.setAlpha(faded ? DISABLED_ALPHA : 1f);
        if (faded) keepSwitchColors(row);
    }

    private static void keepSwitchColors(View view) {
        if (view instanceof CompoundButton) view.setEnabled(true);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) keepSwitchColors(group.getChildAt(i));
    }
}
